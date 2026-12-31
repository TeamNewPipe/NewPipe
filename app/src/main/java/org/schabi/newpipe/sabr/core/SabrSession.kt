// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import android.util.Log
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.math.abs
import kotlin.math.min
import org.schabi.newpipe.sabr.proto.FormatId
import org.schabi.newpipe.sabr.proto.FormatInitializationMetadata
import org.schabi.newpipe.sabr.proto.NextRequestPolicy
import org.schabi.newpipe.sabr.proto.SabrContextSendingPolicy
import org.schabi.newpipe.sabr.proto.SabrContextUpdate
import org.schabi.newpipe.sabr.proto.SabrError
import org.schabi.newpipe.sabr.proto.SabrRedirect
import org.schabi.newpipe.sabr.proto.SabrSeek
import org.schabi.newpipe.sabr.proto.StreamProtectionStatus

@JvmInline
value class SabrRestartEpoch(val restartCount: Int) {
    operator fun compareTo(other: SabrRestartEpoch) = restartCount.compareTo(other.restartCount)
    fun next() = SabrRestartEpoch(restartCount + 1)
}

class SabrSession(private val config: SabrStreamSpec, private val transport: SabrTransport) {
    private val lock = ReentrantLock()
    private val condition = lock.newCondition()

    private val offeredByKey = config.offeredFormats.associateBy { it.key }
    private val buffers = LinkedHashMap<FormatId, SabrTrackBuffer>()
    private val selectedFormats = LinkedHashSet<FormatId>()

    private data class DemandEntry(val positionUs: Long, val owner: Any?)

    private val demand = LinkedHashMap<FormatId, DemandEntry>()
    private val servedFormats = LinkedHashMap<SabrRole, FormatId>()
    private val lastAcceptable = HashMap<SabrRole, List<FormatId>>()

    private val headerIds = LinkedHashMap<Int, HeaderRef>()

    private var endpoint = config.endpoint

    private var requestNumber = 0

    private var requestAnswered = false

    private var playbackCookie: ByteArray? = null
    private val sabrContexts = LinkedHashMap<Int, ByteArray>()
    private val activeContexts = LinkedHashSet<Int>()

    private var targetAudioReadaheadMs = DEFAULT_READAHEAD_MS
    private var targetVideoReadaheadMs = DEFAULT_READAHEAD_MS

    private var backoffUntilMs = 0L
    private var duplicateBackoffUntilMs = 0L
    private var duplicateResponses = 0
    private var lastDuplicatePositionUs: Long? = null
    private var duplicateHeaderSeenInPump = false
    private var playbackPositionUs = 0L

    private var consecutiveErrors = 0

    private var emptyResponses = 0

    private var nonMediaResponses = 0

    private var attestationRequired = false

    @Volatile
    private var throughputBytesPerSec = 0L

    @Volatile
    private var restartEpoch = SabrRestartEpoch(0)

    private var attestationPending = false

    private var attestationEmptyResponses = 0

    private var attestationMaxRetries = DEFAULT_ATTESTATION_MAX_RETRIES

    @Volatile
    private var released = false

    @Volatile
    private var pumpThread: Thread? = null

    @Volatile
    private var mediaChangedListener: (() -> Unit)? = null

    private var activeResponse: SabrResponse? = null

    @Volatile
    var fatalError: SabrException? = null
        private set

    val durationUs: Long get() = config.durationMs * 1000

    init {
        config.offeredFormats.forEach { format ->
            buffers[format.key] = SabrTrackBuffer(format.key)
        }
        config.selectedFormats.forEach { selectedFormats.add(it.key) }
    }

    fun start() {
        val thread: Thread
        lock.withLock {
            if (released) {
                if (fatalError == null) fatalError = SabrClosedException()
                return
            }
            if (pumpThread != null) return
            thread = Thread({ pumpLoop() }, "SabrSession")
            thread.isDaemon = true
            pumpThread = thread
        }
        try {
            thread.start()
        } catch (e: RuntimeException) {
            lock.withLock { if (pumpThread === thread) pumpThread = null }
            throw e
        }
    }

    fun release() {
        val thread: Thread?
        val response: SabrResponse?
        lock.withLock {
            if (released) return
            released = true
            if (fatalError == null) fatalError = SabrClosedException()
            thread = pumpThread
            response = activeResponse
            activeResponse = null
            condition.signalAll()
            buffers.values.forEach { buffer ->
                buffer.abort()
                buffer.clear()
            }
        }
        transport.cancel()
        response?.closeQuietly()
        thread?.interrupt()
    }

    fun wakePump() {
        lock.withLock { condition.signalAll() }
    }

    fun setSegmentsChangedListener(listener: (() -> Unit)?) {
        mediaChangedListener = listener
    }

    fun setPlaybackPosition(positionUs: Long) {
        lock.withLock {
            val lastDupPos = lastDuplicatePositionUs
            if (lastDupPos != null &&
                abs(positionUs - lastDupPos) >= DUPLICATE_RESET_POSITION_DELTA_US
            ) {
                resetDuplicateBackoffLocked()
            }
            playbackPositionUs = positionUs
            evictBuffersLocked()
            condition.signalAll()
        }
    }

    fun demandFormatInitially(formatKey: FormatId, positionUs: Long) {
        lock.withLock {
            if (released || fatalError != null) return
            demand[formatKey] = DemandEntry(positionUs, owner = null)
            condition.signalAll()
        }
    }

    fun setDemandForRole(
        role: SabrRole,
        formats: List<FormatId>,
        positionUs: Long,
        owner: Any?
    ) {
        lock.withLock {
            if (released || fatalError != null) return
            val acceptable = formats.filter { roleOf(it) == role }
            if (acceptable.isEmpty()) return
            val previous = lastAcceptable.put(role, acceptable)
            if (previous != null && previous != acceptable) {
                servedFormats.remove(role)
            }
            val chosen = servedFormats[role]
                ?: acceptable.firstOrNull { it in selectedFormats }
                ?: acceptable.first()
            installDemandLocked(role, chosen, positionUs, owner)
            condition.signalAll()
        }
    }

    private fun installDemandLocked(
        role: SabrRole,
        formatKey: FormatId,
        positionUs: Long,
        owner: Any?
    ) {
        demand.keys.removeAll { it != formatKey && roleOf(it) == role }
        selectedFormats.removeAll { it != formatKey && roleOf(it) == role }
        demand[formatKey] = DemandEntry(positionUs, owner)
        selectedFormats.add(formatKey)
    }

    fun clearDemand(role: SabrRole, owner: Any?) {
        lock.withLock {
            demand.entries.removeIf { entry ->
                roleOf(entry.key) == role && entry.value.owner == owner
            }
            if (demand.keys.none { roleOf(it) == role }) {
                selectedFormats.removeAll { roleOf(it) == role }
            }
            condition.signalAll()
        }
    }

    fun seekTo(positionUs: Long) {
        val abandoned = lock.withLock {
            val allCovered = demand.keys.all { formatKey ->
                bufferFor(formatKey)?.timeline()?.segmentCovering(positionUs) != null
            }
            if (!allCovered && positionUs != playbackPositionUs) {
                restartLocked(positionUs)
            } else {
                seekLocked(positionUs)
                null
            }
        }
        abandoned?.closeQuietly()
    }

    private fun moveToPositionLocked(positionUs: Long) {
        playbackPositionUs = positionUs
        for (entry in demand.entries) {
            entry.setValue(entry.value.copy(positionUs = positionUs))
        }
    }

    private fun seekLocked(positionUs: Long) {
        resetDuplicateBackoffLocked()
        moveToPositionLocked(positionUs)
        evictBuffersLocked()
        condition.signalAll()
    }

    private fun restartLocked(positionUs: Long): SabrResponse? {
        moveToPositionLocked(positionUs)
        restartEpoch = restartEpoch.next()
        emptyResponses = 0
        nonMediaResponses = 0
        resetDuplicateBackoffLocked()
        consecutiveErrors = 0
        attestationPending = false
        attestationRequired = false
        attestationEmptyResponses = 0
        val abandoned = activeResponse
        activeResponse = null
        headerIds.clear()
        buffers.values.forEach { it.clear() }
        condition.signalAll()
        return abandoned
    }

    private fun isAbandoned(epoch: SabrRestartEpoch): Boolean = restartEpoch != epoch

    fun bufferFor(formatKey: FormatId): SabrTrackBuffer? = lock.withLock {
        buffers[formatKey]
    }

    fun bufferFor(format: SabrFormat): SabrTrackBuffer? = bufferFor(format.key)

    fun timelineFor(formatKey: FormatId): SabrTimeline? = bufferFor(formatKey)?.timeline()

    fun roleOf(formatKey: FormatId): SabrRole? = offeredByKey[formatKey]?.role

    fun hasSeparateInit(format: SabrFormat): Boolean = lock.withLock {
        buffers[format.key]?.initSegment != null
    }

    fun isComplete(format: SabrFormat): Boolean = lock.withLock {
        buffers[format.key]?.formatComplete == true
    }

    fun isEvictedPosition(formatKey: FormatId, positionUs: Long): Boolean = lock.withLock {
        positionUs < (buffers[formatKey]?.evictedThroughUs ?: 0L)
    }

    fun isFetchablePosition(formatKey: FormatId, positionUs: Long): Boolean = lock.withLock {
        val buffer = buffers[formatKey] ?: return false
        if (buffer.bufferedEndUs(positionUs) != Long.MIN_VALUE) return false
        val receivedTo = buffer.receivedEndUs
        if (receivedTo > 0) return positionUs < receivedTo
        val endUs = endUsOf(formatKey)
        endUs > 0 && positionUs < endUs
    }

    fun endUsOf(formatKey: FormatId): Long = lock.withLock {
        val served = buffers[formatKey]?.endUs ?: 0L
        if (served > 0) served else durationUs
    }

    fun awaitReady(timeoutMs: Long): SabrException? {
        val startedAtNs = System.nanoTime()
        val deadlineNs = startedAtNs + timeoutMs * 1_000_000L
        lock.withLock {
            while (true) {
                fatalError?.let {
                    val elapsedMs = (System.nanoTime() - startedAtNs) / 1_000_000
                    Log.w(TAG, "awaitReady: failed after ${elapsedMs}ms: $it")
                    return it
                }
                if (released) {
                    return SabrClosedException()
                }
                if (demand.keys.any { buffers[it]?.initSegment?.isComplete == true }) {
                    return null
                }
                val remainingNs = deadlineNs - System.nanoTime()
                if (remainingNs <= 0) {
                    return SabrTransportException("SABR session did not become ready in time")
                }
                if (!waitLocked((remainingNs / 1_000_000).coerceAtLeast(1))) {
                    return SabrClosedException("SABR session readiness wait was interrupted")
                }
            }
        }
    }

    /**
     * Waits on the session condition for up to [timeoutMs], or until signalled if it is 0 or less.
     * Returns false if interrupted, leaving the thread's interrupt status set.
     */
    private fun waitLocked(timeoutMs: Long = 0): Boolean = try {
        if (timeoutMs > 0) {
            condition.await(timeoutMs, TimeUnit.MILLISECONDS)
        } else {
            condition.await()
        }
        true
    } catch (e: InterruptedException) {
        Thread.currentThread().interrupt()
        false
    }

    private fun pumpLoop() {
        try {
            pumpLoopInner()
        } catch (e: InterruptedException) {
            // The session is being released or the thread was interrupted
            Log.d(TAG, "pump interrupted", e)
        } catch (e: Throwable) {
            Log.w(TAG, "pump crashed", e)
            lock.withLock {
                if (!released) {
                    failLocked(
                        e as? SabrException
                            ?: SabrTransportException("SABR session failed unexpectedly", e)
                    )
                }
            }
            if (e is Error) throw e
        } finally {
            lock.withLock {
                if (pumpThread === Thread.currentThread()) pumpThread = null
                condition.signalAll()
            }
        }
    }

    private fun pumpLoopInner() {
        while (true) {
            val snapshot = awaitNextRequest() ?: return
            try {
                pump(snapshot)
            } catch (e: SabrException) {
                lock.withLock {
                    if (released) return
                    if (isFatalError(e) || ++consecutiveErrors >= MAX_CONSECUTIVE_ERRORS) {
                        failLocked(e)
                        return
                    }
                    val delayMs = backoffMs(
                        ERROR_BACKOFF_BASE_MS,
                        consecutiveErrors,
                        MAX_SERVER_BACKOFF_MS.toLong()
                    )
                    backOffLocked(delayMs)
                    Log.w(TAG, "pump error #$consecutiveErrors, backoff ${delayMs}ms", e)
                }
            }
        }
    }

    private fun awaitNextRequest(): Snapshot? {
        lock.withLock {
            while (!released && fatalError == null) {
                val backoffLeftMs = effectiveBackoffUntilMs() - System.currentTimeMillis()
                val waitMs = when {
                    !needsDataLocked() -> 0L
                    backoffLeftMs > 0 -> backoffLeftMs.coerceAtMost(MAX_BACKOFF_SLEEP_MS)
                    else -> return nextSnapshotLocked()
                }
                if (!waitLocked(waitMs)) break
            }
            return null
        }
    }

    private fun nextSnapshotLocked(): Snapshot {
        duplicateHeaderSeenInPump = false
        if (requestAnswered) {
            requestNumber += 1
            requestAnswered = false
        }
        val urls = (listOf(endpoint.url) + endpoint.alternateUrls)
            .map { withRequestNumber(it, requestNumber) }
        return Snapshot(urls, endpoint.headers, buildRequestInputLocked(), restartEpoch)
    }

    /** Sends one request and applies the response, unless a release or restart overtakes it. */
    private fun pump(snapshot: Snapshot) {
        val body = SabrRequestBuilder.build(snapshot.input)
        var response: SabrResponse? = null
        var mediaBytes = 0L
        try {
            response = transport.execute(SabrHttpRequest(snapshot.urls, snapshot.headers, body))
            lock.withLock {
                if (released) return
                activeResponse = response
                requestAnswered = true
            }

            val reader = UmpReader(response.body)
            val responseStartMs = System.currentTimeMillis()
            var pacingParts = 0
            while (!released && !isAbandoned(snapshot.epoch)) {
                val part = reader.next() ?: break
                if (part.type in PACING_PART_TYPES) pacingParts++
                mediaBytes += dispatch(part, snapshot.epoch)
            }
            val elapsedMs = System.currentTimeMillis() - responseStartMs

            lock.withLock {
                if (isAbandoned(snapshot.epoch)) return
                checkAttestationProgressLocked(mediaBytes, pacingParts)
                recordOutcomeLocked(mediaBytes, pacingParts, elapsedMs)
            }
        } catch (e: Exception) {
            val fatal = e is SabrException && isFatalError(e)
            if (!fatal && lock.withLock { isAbandoned(snapshot.epoch) }) return
            throw when (e) {
                is UmpTruncatedException -> SabrProtocolException("Truncated SABR response", e)
                is SabrException -> e
                else -> SabrTransportException("SABR response failed", e)
            }
        } finally {
            response?.closeQuietly()
            lock.withLock {
                if (activeResponse === response) activeResponse = null
                evictBuffersLocked()
                condition.signalAll()
            }
        }
    }

    private fun SabrResponse.closeQuietly() {
        try {
            close()
        } catch (e: Exception) {
            Log.d(TAG, "closing response failed", e)
        }
    }

    private fun recordOutcomeLocked(mediaBytes: Long, pacingParts: Int, elapsedMs: Long) {
        consecutiveErrors = 0
        when {
            mediaBytes > 0 -> {
                emptyResponses = 0
                nonMediaResponses = 0
                resetDuplicateBackoffLocked()
                updateThroughputLocked(mediaBytes, elapsedMs)
            }

            duplicateHeaderSeenInPump -> {
                duplicateResponses++
                lastDuplicatePositionUs = playbackPositionUs
                duplicateBackoffUntilMs = System.currentTimeMillis() + backoffMs(
                    DUPLICATE_RESPONSE_BACKOFF_BASE_MS,
                    duplicateResponses,
                    MAX_DUPLICATE_BACKOFF_MS
                )
            }

            pacingParts > 0 -> {
                nonMediaResponses++
                if (nonMediaResponses >= MAX_NON_MEDIA_RESPONSES) {
                    val note = if (attestationRequired) {
                        " (attestation required, status 3, unresolved)"
                    } else {
                        ""
                    }
                    failLocked(
                        SabrBlockedException(
                            "SABR session blocked: $nonMediaResponses consecutive answers " +
                                "carried only pacing or metadata, no media$note"
                        )
                    )
                }
            }

            else -> {
                emptyResponses++
                if (emptyResponses >= MAX_EMPTY_RESPONSES) {
                    failLocked(
                        SabrBlockedException(
                            "SABR session blocked: $emptyResponses answers without media"
                        )
                    )
                } else {
                    backOffLocked(
                        backoffMs(
                            EMPTY_RESPONSE_BACKOFF_BASE_MS,
                            emptyResponses,
                            MAX_SERVER_BACKOFF_MS.toLong()
                        )
                    )
                }
            }
        }
    }

    private fun updateThroughputLocked(bytes: Long, elapsedMs: Long) {
        if (elapsedMs <= 0) return
        val measured = bytes * 1000L / elapsedMs
        if (measured <= 0) return
        throughputBytesPerSec = if (throughputBytesPerSec > 0) {
            (throughputBytesPerSec * 70 + measured * 30) / 100
        } else {
            measured
        }
    }

    private fun checkAttestationProgressLocked(mediaBytes: Long, pacingParts: Int) {
        if (!attestationPending) return
        if (mediaBytes > 0) {
            attestationPending = false
            attestationRequired = false
            attestationEmptyResponses = 0
            return
        }

        if (pacingParts > 0 && !attestationRequired) return
        attestationEmptyResponses++
        if (attestationEmptyResponses < attestationMaxRetries) return

        val failure = SabrBlockedException(
            if (attestationRequired) {
                "SABR session blocked: attestation required " +
                    "(status ${SabrProtectionStatus.ATTESTATION_REQUIRED.id}) " +
                    "did not resolve after $attestationEmptyResponses answers " +
                    "without media — the stream is protected and needs a " +
                    "valid attestation (PO token)"
            } else {
                "SABR session blocked: the attestation did not resolve after " +
                    "$attestationEmptyResponses answers"
            }
        )
        failLocked(failure)
        throw failure
    }

    /** Ends the session, keeping the first failure, and wakes every waiter. */
    private fun failLocked(error: SabrException) {
        if (fatalError == null) fatalError = error
        Log.w(TAG, "session failed at request #$requestNumber: ${fatalError?.message}")
        buffers.values.forEach { it.abort() }
        condition.signalAll()
    }

    private fun isFatalError(error: SabrException): Boolean = error is SabrBlockedException || error is SabrDescriptorException

    private fun backoffMs(baseMs: Long, attempt: Int, maxMs: Long): Long = (baseMs shl min(attempt - 1, MAX_BACKOFF_SHIFT)).coerceAtMost(maxMs)

    private fun backOffLocked(delayMs: Long) {
        backoffUntilMs = maxOf(backoffUntilMs, System.currentTimeMillis() + delayMs)
    }

    private fun effectiveBackoffUntilMs(): Long = maxOf(backoffUntilMs, duplicateBackoffUntilMs)

    private fun resetDuplicateBackoffLocked() {
        duplicateResponses = 0
        duplicateBackoffUntilMs = 0L
        lastDuplicatePositionUs = null
    }

    /** Applies [part] unless its response is stale. Returns the media bytes it added. */
    private fun dispatch(part: UmpPart, epoch: SabrRestartEpoch): Long {
        val bytes = lock.withLock {
            if (released || isAbandoned(epoch)) return 0
            applyLocked(part)
        }
        if (part.type in MEDIA_PART_TYPES) notifyMediaChanged()
        return bytes
    }

    private fun applyLocked(part: UmpPart): Long {
        when (part.type) {
            UmpPartType.MEDIA -> return handleMediaLocked(part.data)

            UmpPartType.MEDIA_HEADER -> handleMediaHeaderLocked(part.data)

            UmpPartType.MEDIA_END -> handleMediaEndLocked(part.data)

            UmpPartType.FORMAT_INITIALIZATION_METADATA -> handleFormatInitializationLocked(part.data)

            UmpPartType.NEXT_REQUEST_POLICY -> handleNextRequestPolicyLocked(part.data)

            UmpPartType.SABR_CONTEXT_UPDATE -> handleContextUpdateLocked(part.data)

            UmpPartType.SABR_CONTEXT_SENDING_POLICY -> handleContextSendingPolicyLocked(part.data)

            UmpPartType.SABR_REDIRECT -> handleRedirectLocked(part.data)

            UmpPartType.SABR_SEEK -> handleSeekLocked(part.data)

            UmpPartType.STREAM_PROTECTION_STATUS -> handleStreamProtectionLocked(part.data)

            UmpPartType.RELOAD_PLAYER_RESPONSE -> Log.w(
                TAG,
                "server RELOAD_PLAYER_RESPONSE: player response stale, re-extraction required"
            )

            UmpPartType.SABR_ERROR -> {
                val error = parseProto("error data") { SabrError.parseFrom(part.data) }
                Log.w(TAG, "server SABR_ERROR type=${error.type} code=${error.code}")
                throw SabrServerErrorException(error.type, error.code)
            }

            else -> Unit
        }
        return 0
    }

    private fun notifyMediaChanged() {
        try {
            mediaChangedListener?.invoke()
        } catch (e: RuntimeException) {
            Log.w(TAG, "media listener failed", e)
        }
    }

    private fun handleMediaHeaderLocked(payload: ByteArray) {
        val header = SabrMediaHeader.parse(payload)
        val buffer = buffers[header.formatKey]
        if (buffer == null) {
            Log.w(TAG, "header for unoffered format itag=${header.formatKey.itag} ignored")
            return
        }
        val segment = SabrSegment(
            headerId = header.headerId,
            formatKey = header.formatKey,
            sequenceNumber = header.sequenceNumber,
            isInit = header.isInitSegment,
            startDataRange = header.startDataRange,
            contentLength = header.contentLength,
            startUs = header.startUs,
            initialDurationUs = header.durationUs
        )
        if (!buffer.announce(segment)) {
            duplicateHeaderSeenInPump = true
            headerIds.remove(header.headerId)
            return
        }
        headerIds[header.headerId] = HeaderRef(buffer, segment)
        val role = roleOf(header.formatKey)
        if (role != null && header.formatKey in lastAcceptable[role].orEmpty()) {
            servedFormats[role] = header.formatKey
            moveDemandToServedLocked(role, header.formatKey)
        }
        condition.signalAll()
    }

    private fun moveDemandToServedLocked(role: SabrRole, served: FormatId) {
        val entry = demand.entries
            .filter { roleOf(it.key) == role }
            .minByOrNull { it.value.positionUs } ?: return
        installDemandLocked(role, served, entry.value.positionUs, entry.value.owner)
    }

    private fun handleMediaLocked(payload: ByteArray): Long {
        val (headerId, offset) = UmpReader.decodeVarInt(payload, 0) ?: return 0
        val ref = headerIds[headerId]
        if (ref == null || ref.segment.isComplete) return 0
        val length = payload.size - offset
        ref.segment.append(payload, offset, length)
        ref.buffer.notifyChanged()
        return length.toLong()
    }

    private fun handleMediaEndLocked(payload: ByteArray) {
        val headerId = UmpReader.decodeVarInt(payload, 0)?.first ?: return
        val ref = headerIds.remove(headerId) ?: return
        ref.segment.markComplete()
        ref.buffer.markCompleteIfReady()
        ref.buffer.notifyChanged()
        condition.signalAll()
    }

    private fun handleFormatInitializationLocked(payload: ByteArray) {
        val initialization = parseProto("format initialization") {
            FormatInitializationMetadata.parseFrom(payload)
        }
        buffers[initialization.formatId]?.let { buffer ->
            buffer.setEndSegmentNumber(initialization.endSegmentNum.toInt())
            buffer.setEndTimeMs(initialization.endTimeMs)
        }
        condition.signalAll()
    }

    private fun handleNextRequestPolicyLocked(payload: ByteArray) {
        val policy = parseProto("next request policy") { NextRequestPolicy.parseFrom(payload) }
        if (policy.targetAudioReadaheadMs > 0) {
            targetAudioReadaheadMs = policy.targetAudioReadaheadMs
        }
        if (policy.targetVideoReadaheadMs > 0) {
            targetVideoReadaheadMs = policy.targetVideoReadaheadMs
        }
        if (policy.backoffTimeMs > 0) {
            val backoffMs = policy.backoffTimeMs.coerceAtMost(MAX_SERVER_BACKOFF_MS)
            backoffUntilMs = System.currentTimeMillis() + backoffMs
        }
        if (!policy.playbackCookie.isEmpty()) {
            playbackCookie = policy.playbackCookie.toByteArray()
        }
        condition.signalAll()
    }

    private fun handleContextUpdateLocked(payload: ByteArray) {
        val update = parseProto("context update") { SabrContextUpdate.parseFrom(payload) }
        sabrContexts[update.type] = update.value.toByteArray()
        if (update.sendByDefault) activeContexts.add(update.type)
        condition.signalAll()
    }

    private fun handleContextSendingPolicyLocked(payload: ByteArray) {
        val policy = parseProto("context sending policy") {
            SabrContextSendingPolicy.parseFrom(payload)
        }
        activeContexts.addAll(policy.startPolicyList)
        activeContexts.removeAll(policy.stopPolicyList.toSet())
        policy.discardPolicyList.forEach {
            sabrContexts.remove(it)
            activeContexts.remove(it)
        }
        condition.signalAll()
    }

    private fun handleRedirectLocked(payload: ByteArray) {
        val redirect = parseProto("redirect") { SabrRedirect.parseFrom(payload) }
        if (redirect.url.isBlank()) return
        endpoint = endpoint.copy(url = redirect.url)
        condition.signalAll()
    }

    private fun handleSeekLocked(payload: ByteArray) {
        val seek = parseProto("seek") { SabrSeek.parseFrom(payload) }
        val positionUs = ticksToUs(seek.seekMediaTime, seek.seekMediaTimescale) ?: return
        seekLocked(positionUs)
    }

    private fun handleStreamProtectionLocked(payload: ByteArray) {
        val protection = parseProto("stream protection status") {
            StreamProtectionStatus.parseFrom(payload)
        }
        val status = SabrProtectionStatus.fromId(protection.status)
        if (status == SabrProtectionStatus.UNKNOWN) return
        if (protection.maxRetries > 0) {
            attestationMaxRetries = protection.maxRetries
        }
        if (status == SabrProtectionStatus.ATTESTATION_REQUIRED && !attestationRequired) {
            attestationRequired = true
            Log.w(
                TAG,
                "stream protection: attestation required (status ${status.id}) — entering " +
                    "grace: up to $attestationMaxRetries answers without media before the " +
                    "session is declared blocked"
            )
        }
        attestationPending = true
        condition.signalAll()
    }

    private fun buildRequestInputLocked(): SabrRequestInput {
        val selected = selectedFormats.mapNotNull { offeredByKey[it] }
        val demanded = demand.keys.mapNotNull { offeredByKey[it] }
        return SabrRequestInput(
            ustreamerConfig = config.ustreamerConfig,
            clientInfo = config.clientInfo,
            heldFormats = demanded.map { it.key }.filter { isHeldLocked(it) },
            selectedAudioFormat = selected.firstOrNull { it.role == SabrRole.AUDIO }?.key,
            selectedVideoFormat = selected.firstOrNull { it.role == SabrRole.VIDEO }?.key,
            playerTimeMs = playbackPositionUs / 1000,
            bandwidthEstimate = bandwidthEstimateLocked(selected),
            bufferedRanges = demand.keys.flatMap { buffers[it]?.bufferedRanges().orEmpty() },
            playbackCookie = playbackCookie,
            sabrContexts = sabrContexts.filterKeys { it in activeContexts }
                .map { (type, value) -> SabrContext(type, value) },
            unsentSabrContextTypes = sabrContexts.keys.filter { it !in activeContexts },
            poToken = config.poToken
        )
    }

    private fun isHeldLocked(key: FormatId): Boolean {
        val buffer = buffers[key] ?: return false
        return buffer.initSegment?.isComplete == true &&
            buffer.segmentCount >= 1 &&
            buffer.endSegmentNumber >= 0
    }

    private fun bandwidthEstimateLocked(selected: List<SabrFormat>): Long = when {
        throughputBytesPerSec > 0 -> throughputBytesPerSec
        selected.any { it.bitrate <= 0 } -> 0L
        else -> selected.sumOf { it.bitrate.toLong() } * 2 / BITS_PER_BYTE
    }

    private fun withRequestNumber(url: String, number: Int): String {
        val base = url.substringBefore('#')
        val fragment = url.removePrefix(base)
        val params = base.substringAfter('?', "")
            .split('&')
            .filter { it.isNotEmpty() && !it.startsWith("rn=") }
        val query = (params + "rn=$number").joinToString("&")
        return "${base.substringBefore('?')}?$query$fragment"
    }

    private fun evictBuffersLocked() {
        for (buffer in buffers.values) {
            buffer.evictBefore(playbackPositionUs, BACK_BUFFER_US)
        }
    }

    private fun needsDataLocked(): Boolean = demand.any { (key, entry) -> trackNeedsDataLocked(key, entry.positionUs) }

    private fun trackNeedsDataLocked(key: FormatId, positionUs: Long): Boolean {
        val buffer = buffers[key] ?: return false
        if (buffer.initSegment?.isComplete != true) return true

        val endUs = endUsOf(key)
        if (endUs > 0 && positionUs >= endUs) return false

        val bufferedEnd = buffer.bufferedEndUs(positionUs)
        if (bufferedEnd == Long.MIN_VALUE) {
            return if (buffer.formatComplete) {
                isFetchablePosition(key, positionUs) || buffer.hasHolesBefore(positionUs)
            } else {
                endUs <= 0 || buffer.receivedEndUs < endUs
            }
        }

        val wantedEnd = positionUs + readaheadUsFor(key)
        return bufferedEnd < if (endUs > 0) minOf(wantedEnd, endUs) else wantedEnd
    }

    private fun readaheadUsFor(formatKey: FormatId): Long {
        val role = roleOf(formatKey) ?: return DEFAULT_READAHEAD_MS * 1000L
        val ms = if (role == SabrRole.AUDIO) targetAudioReadaheadMs else targetVideoReadaheadMs
        return ms * 1000L
    }

    private data class HeaderRef(val buffer: SabrTrackBuffer, val segment: SabrSegment)

    private data class Snapshot(
        val urls: List<String>,
        val headers: Map<String, String>,
        val input: SabrRequestInput,
        val epoch: SabrRestartEpoch
    )

    companion object {
        private const val TAG = "SabrSession"

        private const val BITS_PER_BYTE = 8

        private const val DEFAULT_READAHEAD_MS = 15_000
        private const val MAX_BACKOFF_SLEEP_MS = 1_000L
        private const val MAX_SERVER_BACKOFF_MS = 30_000
        private const val MAX_BACKOFF_SHIFT = 5

        private const val BACK_BUFFER_US = 30_000_000L

        private const val MAX_CONSECUTIVE_ERRORS = 4

        private const val MAX_EMPTY_RESPONSES = 8

        private const val MAX_NON_MEDIA_RESPONSES = 60

        private val PACING_PART_TYPES = setOf(
            UmpPartType.NEXT_REQUEST_POLICY,
            UmpPartType.SABR_CONTEXT_UPDATE,
            UmpPartType.SABR_CONTEXT_SENDING_POLICY,
            UmpPartType.SABR_REDIRECT,
            UmpPartType.SABR_SEEK,
            UmpPartType.RELOAD_PLAYER_RESPONSE,
            UmpPartType.FORMAT_INITIALIZATION_METADATA
        )

        private val MEDIA_PART_TYPES = setOf(
            UmpPartType.MEDIA_HEADER,
            UmpPartType.MEDIA,
            UmpPartType.MEDIA_END
        )

        private const val ERROR_BACKOFF_BASE_MS = 1_000L

        private const val EMPTY_RESPONSE_BACKOFF_BASE_MS = 500L

        private const val DUPLICATE_RESPONSE_BACKOFF_BASE_MS = 1_000L
        private const val MAX_DUPLICATE_BACKOFF_MS = 8_000L
        private const val DUPLICATE_RESET_POSITION_DELTA_US = 2_000_000L

        private const val DEFAULT_ATTESTATION_MAX_RETRIES = 3
    }
}
