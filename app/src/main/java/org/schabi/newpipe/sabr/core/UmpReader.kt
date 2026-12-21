// SPDX-FileCopyrightText: 2025 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import java.io.Closeable
import java.io.IOException
import java.io.InputStream

enum class UmpPartType(val id: Int) {
    ONESIE_HEADER(10),
    ONESIE_DATA(11),
    ONESIE_ENCRYPTED_MEDIA(12),
    MEDIA_HEADER(20),
    MEDIA(21),
    MEDIA_END(22),
    LIVE_METADATA(31),
    HOSTNAME_CHANGE_HINT(32),
    NEXT_REQUEST_POLICY(35),
    USTREAMER_VIDEO_AND_FORMAT_DATA(36),
    FORMAT_SELECTION_CONFIG(37),
    USTREAMER_SELECTED_MEDIA_STREAM(38),
    FORMAT_INITIALIZATION_METADATA(42),
    SABR_REDIRECT(43),
    SABR_ERROR(44),
    SABR_SEEK(45),
    RELOAD_PLAYER_RESPONSE(46),
    PLAYBACK_START_POLICY(47),
    ALLOWED_CACHED_FORMATS(48),
    START_BW_SAMPLING_HINT(49),
    PAUSE_BW_SAMPLING_HINT(50),
    SELECTABLE_FORMATS(51),
    REQUEST_IDENTIFIER(52),
    REQUEST_CANCELLATION_POLICY(53),
    ONESIE_PREFETCH_REJECTION(54),
    TIMELINE_CONTEXT(55),
    REQUEST_PIPELINING(56),
    SABR_CONTEXT_UPDATE(57),
    STREAM_PROTECTION_STATUS(58),
    SABR_CONTEXT_SENDING_POLICY(59),
    LAWNMOWER_POLICY(60),
    SABR_ACK(61),
    END_OF_TRACK(62),
    CACHE_LOAD_POLICY(63),
    LAWNMOWER_MESSAGING_POLICY(64),
    PREWARM_CONNECTION(65),
    PLAYBACK_DEBUG_INFO(66),
    SNACKBAR_MESSAGE(67),
    NETWORK_TIMING(68),
    STITCHED_REGIONS_OF_INTEREST(70),
    STITCHED_SEGMENTS_METADATA_LIST(71),
    PROBE_SUCCESS(72);

    companion object {
        private val BY_ID = entries.associateBy(UmpPartType::id)

        @JvmStatic
        fun fromId(id: Int): UmpPartType? = BY_ID[id]
    }
}

class UmpPart(@JvmField val wireType: Int, @JvmField val data: ByteArray) {
    @JvmField val type: UmpPartType? = UmpPartType.fromId(wireType)
}

class UmpTruncatedException(message: String, cause: Throwable? = null) :
    SabrProtocolException(message, cause)

class UmpReader(private val input: InputStream) : Closeable {
    private var closed = false

    @Throws(IOException::class)
    fun next(): UmpPart? {
        if (closed) throw IOException("UmpReader is closed")
        val wireType = readVarIntOrNull() ?: return null
        val length = readVarInt()
            ?: throw UmpTruncatedException("UMP part $wireType ended before its length")
        if (length < 0 || length > MAX_PART_SIZE) {
            throw SabrProtocolException("UMP part $wireType has implausible length $length")
        }
        val data = ByteArray(length)
        var read = 0
        while (read < length) {
            val count = input.read(data, read, length - read)
            if (count < 0) {
                throw UmpTruncatedException(
                    "UMP part $wireType truncated: got $read of $length data bytes"
                )
            }
            read += count
        }
        return UmpPart(wireType, data)
    }

    override fun close() {
        if (!closed) {
            closed = true
            input.close()
        }
    }

    private fun readVarIntOrNull(): Int? {
        val first = input.read()
        if (first < 0) return null
        return readVarInt(first)
    }

    private fun readVarInt(): Int? {
        val first = input.read()
        if (first < 0) return null
        return readVarInt(first)
    }

    private fun readVarInt(first: Int): Int {
        val size = sizeOf(first)
        if (size == 1) return first
        var trailing = 0
        for (index in 0 until size - 1) {
            val next = input.read()
            if (next < 0) throw UmpTruncatedException("UMP compact integer truncated")
            trailing = trailing or (next shl (8 * index))
        }
        if (size == 5) return trailing
        val valueBits = 8 - size
        val head = first and ((1 shl valueBits) - 1)
        return head or (trailing shl valueBits)
    }

    companion object {
        private const val MAX_PART_SIZE = 64 * 1024 * 1024

        @JvmStatic
        fun sizeOf(firstByte: Int): Int = when {
            firstByte < 128 -> 1
            firstByte < 192 -> 2
            firstByte < 224 -> 3
            firstByte < 240 -> 4
            else -> 5
        }

        @JvmStatic
        fun decodeVarInt(bytes: ByteArray, offset: Int): Pair<Int, Int>? {
            if (offset < 0 || offset >= bytes.size) return null
            val first = bytes[offset].toInt() and 0xFF
            val size = sizeOf(first)
            if (offset + size > bytes.size) return null
            if (size == 1) return Pair(first, offset + 1)
            var trailing = 0
            for (index in 0 until size - 1) {
                trailing =
                    trailing or ((bytes[offset + 1 + index].toInt() and 0xFF) shl (8 * index))
            }
            if (size == 5) return Pair(trailing, offset + 5)
            val valueBits = 8 - size
            val head = first and ((1 shl valueBits) - 1)
            return Pair(head or (trailing shl valueBits), offset + size)
        }
    }
}
