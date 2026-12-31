// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import java.io.InterruptedIOException
import java.util.TreeMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import org.schabi.newpipe.sabr.proto.FormatId

/**
 * A contiguous run of complete buffered media, as reported to the SABR server in requests.
 *
 * It is produced by [SabrTrackBuffer.bufferedRanges] and consumed by [SabrRequestBuilder].
 */
data class SabrBufferedRange(
    val formatKey: FormatId,
    val startTimeMs: Long,
    val durationMs: Long,
    val startSegmentIndex: Int,
    val endSegmentIndex: Int
)

/**
 * Result of waiting for segment bytes.
 */
sealed interface AwaitResult {
    data class Available(val bytesAvailable: Int) : AwaitResult
    data class Complete(val finalSize: Int) : AwaitResult
    object Evicted : AwaitResult
    object Aborted : AwaitResult
    object TimedOut : AwaitResult
}

class SabrTrackBuffer(private val formatKey: FormatId) {
    private val lock = ReentrantLock()
    private val changed = lock.newCondition()
    private val segments = TreeMap<Int, SabrSegment>()

    private val leases = HashMap<SabrSegment, Int>()

    @Volatile
    var initSegment: SabrSegment? = null
        private set

    @Volatile
    var evictedThroughUs: Long = 0
        private set

    @Volatile
    var endSegmentNumber: Int = -1
        private set

    @Volatile
    private var endTimeMs: Long = -1

    val endUs: Long
        get() = if (endTimeMs > 0) endTimeMs * 1000 else 0L

    @Volatile
    var formatComplete: Boolean = false
        private set

    @Volatile
    var receivedEndUs: Long = 0
        private set

    private var reachedEndTimeMs: Long = -1

    @Volatile
    private var aborted: Boolean = false

    /** Number of announced media segments; the init segment is not counted. */
    val segmentCount: Int get() = lock.withLock { segments.size }

    fun announce(segment: SabrSegment): Boolean {
        lock.withLock {
            if (segment.isInit) {
                val existing = initSegment
                if (existing != null && existing.isComplete) {
                    return false
                }
                initSegment = segment
            } else {
                val existing = segments[segment.sequenceNumber]
                if (existing != null && existing.isComplete) {
                    return false
                }
                segments[segment.sequenceNumber] = segment
                backfillDurationsLocked()
            }
            updateCompletionLocked()
            changed.signalAll()
            return true
        }
    }

    fun get(sequenceNumber: Int): SabrSegment? = lock.withLock {
        segments[sequenceNumber]
    }

    fun holds(segment: SabrSegment): Boolean = lock.withLock {
        if (segment.isInit) {
            initSegment === segment
        } else {
            segments[segment.sequenceNumber] === segment
        }
    }

    fun bufferedRanges(): List<SabrBufferedRange> = lock.withLock {
        val ranges = ArrayList<SabrBufferedRange>()
        var runFirst: SabrSegment? = null
        var runLast: SabrSegment? = null
        fun flushRun() {
            val start = runFirst ?: return
            val end = runLast ?: return
            ranges.add(
                SabrBufferedRange(
                    formatKey = formatKey,
                    startTimeMs = start.startUs / 1000,
                    durationMs = (end.endUs - start.startUs) / 1000,
                    startSegmentIndex = start.sequenceNumber,
                    endSegmentIndex = end.sequenceNumber
                )
            )
            runFirst = null
            runLast = null
        }
        for (segment in segments.values) {
            if (!segment.isComplete || segment.durationUs <= 0) {
                flushRun()
                continue
            }
            val last = runLast
            if (last != null && segment.sequenceNumber == last.sequenceNumber + 1) {
                runLast = segment
            } else {
                flushRun()
                runFirst = segment
                runLast = segment
            }
        }
        flushRun()
        ranges
    }

    fun timeline(): SabrTimeline = lock.withLock {
        SabrTimeline(
            formatKey = formatKey,
            initSegment = initSegment?.toTimelineSegment(),
            mediaSegments = segments.values.map { it.toTimelineSegment() }
        )
    }

    fun setEndSegmentNumber(value: Int) {
        lock.withLock {
            if (value > 0) endSegmentNumber = value
            updateCompletionLocked()
            changed.signalAll()
        }
    }

    fun setEndTimeMs(value: Long) {
        lock.withLock {
            if (value > 0) {
                endTimeMs = value
                backfillDurationsLocked()
                updateCompletionLocked()
            }
            changed.signalAll()
        }
    }

    fun markCompleteIfReady() {
        lock.withLock {
            updateCompletionLocked()
            changed.signalAll()
        }
    }

    fun awaitBytes(segment: SabrSegment, position: Int, timeoutMs: Long): AwaitResult {
        lock.withLock {
            var remainingNs = TimeUnit.MILLISECONDS.toNanos(timeoutMs)
            while (segment.size <= position && !segment.isComplete) {
                if (aborted) return AwaitResult.Aborted
                if (!holds(segment)) return AwaitResult.Evicted
                if (remainingNs <= 0) return AwaitResult.TimedOut
                remainingNs = awaitChange(remainingNs, "interrupted while waiting for SABR bytes")
            }
        }
        return if (segment.isComplete) {
            AwaitResult.Complete(segment.size)
        } else {
            AwaitResult.Available(segment.size)
        }
    }

    fun awaitAndAcquire(sequenceNumber: Int, isInit: Boolean, timeoutMs: Long): SabrSegment? {
        lock.withLock {
            var remainingNs = TimeUnit.MILLISECONDS.toNanos(timeoutMs)
            while (true) {
                val segment = if (isInit) initSegment else segments[sequenceNumber]
                if (segment != null) {
                    leases[segment] = (leases[segment] ?: 0) + 1
                    return segment
                }
                if (aborted) return null
                if (remainingNs <= 0) return null
                remainingNs =
                    awaitChange(remainingNs, "interrupted while waiting for a SABR segment")
            }
        }
    }

    private fun awaitChange(remainingNs: Long, message: String): Long {
        try {
            return changed.awaitNanos(remainingNs)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            throw InterruptedIOException(message).also { it.addSuppressed(e) }
        }
    }

    fun release(segment: SabrSegment) {
        lock.withLock {
            val held = leases[segment] ?: return
            if (held > 1) {
                leases[segment] = held - 1
            } else {
                leases.remove(segment)
            }
        }
    }

    fun evictBefore(positionUs: Long, keepBackUs: Long) {
        lock.withLock {
            val cutoff = positionUs - keepBackUs
            if (cutoff > evictedThroughUs) evictedThroughUs = cutoff
            val iterator = segments.entries.iterator()
            while (iterator.hasNext()) {
                val segment = iterator.next().value
                if (!segment.isComplete || segment.durationUs <= 0 || segment.endUs >= cutoff) {
                    continue
                }
                if (leases.containsKey(segment)) continue
                if (segment.endUs > receivedEndUs) receivedEndUs = segment.endUs
                iterator.remove()
            }
        }
    }

    fun notifyChanged() {
        lock.withLock { changed.signalAll() }
    }

    fun abort() {
        lock.withLock {
            aborted = true
            changed.signalAll()
        }
    }

    fun bufferedEndUs(fromUs: Long): Long = lock.withLock {
        var expected = -1
        var end = Long.MIN_VALUE
        for ((sequence, segment) in segments) {
            if (expected == -1) {
                if (segment.endUs <= fromUs) continue
                if (segment.startUs > fromUs) return Long.MIN_VALUE
            } else if (sequence != expected) {
                break
            }
            if (!segment.isComplete || segment.durationUs <= 0) break
            end = segment.endUs
            expected = sequence + 1
        }
        end
    }

    fun hasHolesBefore(positionUs: Long): Boolean = lock.withLock {
        var expected = 1
        var previousEndUs = 0L
        for ((sequence, segment) in segments) {
            if (segment.startUs >= positionUs) {
                return@withLock sequence != expected && previousEndUs < positionUs
            }
            if (sequence != expected) return@withLock true // Gap in sequence numbers
            if (!segment.isComplete) return@withLock true // Incomplete segment before position
            expected = sequence + 1
            previousEndUs = segment.endUs
        }
        false
    }

    fun clear() {
        lock.withLock {
            segments.clear()
            leases.clear()
            initSegment = null
            formatComplete = false
            receivedEndUs = 0
            reachedEndTimeMs = -1
            evictedThroughUs = 0
            changed.signalAll()
        }
    }

    private fun updateCompletionLocked() {
        val mediaEndUs = endUs
        var endReached = false
        var latestCompleteEndUs = 0L
        for (segment in segments.values) {
            if (!segment.isComplete) continue
            latestCompleteEndUs = maxOf(latestCompleteEndUs, segment.endUs)
            if (mediaEndUs > 0 && segment.endUs >= mediaEndUs) endReached = true
        }
        if (latestCompleteEndUs > receivedEndUs) receivedEndUs = latestCompleteEndUs
        if (endReached) reachedEndTimeMs = endTimeMs
        if (formatComplete) return
        val init = initSegment ?: return
        if (!init.isComplete) return

        val lastSegment = endSegmentNumber
        var contiguousComplete = true
        if (lastSegment > 0) {
            for (seq in 1..lastSegment) {
                val seg = segments[seq]
                if (seg == null || !seg.isComplete) {
                    contiguousComplete = false
                    break
                }
            }
        } else {
            contiguousComplete = false
        }

        val mediaEndReached = endTimeMs > 0 && reachedEndTimeMs == endTimeMs
        if (contiguousComplete || mediaEndReached) formatComplete = true
    }

    private fun backfillDurationsLocked() {
        var previous: SabrSegment? = null
        for (segment in segments.values) {
            val prior = previous
            if (prior != null &&
                prior.durationUs <= 0 &&
                segment.sequenceNumber == prior.sequenceNumber + 1 &&
                segment.startUs > prior.startUs
            ) {
                prior.setDuration(segment.startUs - prior.startUs, false)
            }
            previous = segment
        }
        val last = previous
        if (last != null && last.durationUs <= 0) {
            val lastSeq = endSegmentNumber
            if (lastSeq > 0 && last.sequenceNumber == lastSeq && endTimeMs > last.startUs / 1000) {
                last.setDuration(endTimeMs * 1000 - last.startUs, false)
            }
        }
    }
}
