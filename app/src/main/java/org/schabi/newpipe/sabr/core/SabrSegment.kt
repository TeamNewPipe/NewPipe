// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import org.schabi.newpipe.sabr.proto.FormatId

class SabrSegment(
    val sequenceNumber: Int,
    val isInit: Boolean,
    val startUs: Long,
    private val headerId: Int,
    private val formatKey: FormatId,
    private val startDataRange: Long,
    private val contentLength: Long,
    initialDurationUs: Long
) {
    @Volatile
    var durationUs: Long = initialDurationUs
        private set

    private var durationExact: Boolean = initialDurationUs > 0

    private var data: ByteArray = ByteArray(
        if (contentLength in 1..MAX_INITIAL_CAPACITY) contentLength.toInt() else INITIAL_CAPACITY
    )

    @Volatile
    var size: Int = 0
        private set

    @Volatile
    var isComplete: Boolean = false
        private set

    val endUs: Long get() = startUs + durationUs

    @Synchronized
    fun setDuration(us: Long, exact: Boolean) {
        if (us <= 0) return
        if (durationExact && !exact) return
        durationUs = us
        durationExact = exact
    }

    @Synchronized
    fun append(bytes: ByteArray, offset: Int, length: Int) {
        if (length <= 0) return
        if (isComplete) {
            throw SabrProtocolException("Bytes received after segment completion")
        }
        if (contentLength > 0 && (size + length).toLong() > contentLength) {
            throw SabrProtocolException(
                "Segment received ${size + length} bytes, expected $contentLength"
            )
        }
        val required = size + length
        if (required > data.size) {
            var capacity = data.size.coerceAtLeast(INITIAL_CAPACITY)
            while (capacity < required) capacity *= 2
            data = data.copyOf(capacity)
        }
        System.arraycopy(bytes, offset, data, size, length)
        size += length
    }

    @Synchronized
    fun read(position: Int, destination: ByteArray, destinationOffset: Int, length: Int): Int {
        if (position < 0 || position >= size) return 0
        val count = minOf(size - position, length)
        System.arraycopy(data, position, destination, destinationOffset, count)
        return count
    }

    @Synchronized
    fun markComplete() {
        if (contentLength > 0 && size.toLong() != contentLength) {
            throw SabrProtocolException(
                "Segment completed with $size bytes, expected $contentLength"
            )
        }
        isComplete = true
    }

    override fun toString(): String = "SabrSegment(header=$headerId, itag=${formatKey.itag}, " +
        "seq=$sequenceNumber, init=$isInit, start=$startDataRange, len=$contentLength, " +
        "startUs=$startUs, durationUs=$durationUs, received=$size, complete=$isComplete)"

    companion object {
        private const val INITIAL_CAPACITY = 32 * 1024
        private const val MAX_INITIAL_CAPACITY = 1024 * 1024
    }
}
