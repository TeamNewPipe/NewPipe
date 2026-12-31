// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import com.google.protobuf.InvalidProtocolBufferException
import org.schabi.newpipe.sabr.proto.FormatId
import org.schabi.newpipe.sabr.proto.MediaHeader

internal fun ticksToUs(ticks: Long, timescale: Int): Long? = if (timescale > 0) ticks * 1_000_000L / timescale else null

data class SabrMediaHeader(
    val headerId: Int,
    val formatKey: FormatId,
    val startDataRange: Long,
    val isInitSegment: Boolean,
    val sequenceNumber: Int,
    val contentLength: Long,
    val startUs: Long,
    val durationUs: Long
) {
    companion object {
        fun parse(payload: ByteArray): SabrMediaHeader {
            val proto = parseProto("media header") { MediaHeader.parseFrom(payload) }
            val timeRange = if (proto.hasTimeRange()) proto.timeRange else null
            val timescale = timeRange?.timescale ?: 0

            val startUs = if (timeRange != null && timeRange.startTicks != 0L) {
                ticksToUs(timeRange.startTicks, timescale) ?: (proto.startMs * 1000L)
            } else {
                proto.startMs * 1000L
            }

            val durationUs = if (timeRange != null && timeRange.durationTicks != 0L) {
                ticksToUs(timeRange.durationTicks, timescale) ?: (proto.durationMs * 1000L)
            } else {
                proto.durationMs * 1000L
            }

            return SabrMediaHeader(
                headerId = proto.headerId,
                formatKey = FormatId.newBuilder().setItag(proto.itag).setLastModified(proto.lmt)
                    .setXtags(proto.xtags).build(),
                startDataRange = proto.segmentByteRangeStart,
                isInitSegment = proto.isInitializationSegment,
                sequenceNumber = proto.segmentNum,
                contentLength = proto.segmentLengthBytes,
                startUs = startUs,
                durationUs = durationUs
            )
        }
    }
}

enum class SabrProtectionStatus(val id: Int) {
    UNKNOWN(0),

    // ID 1 is reserved/unused in the protobuf schema
    ATTESTATION_PENDING(2),

    ATTESTATION_REQUIRED(3);

    companion object {
        private val BY_ID = entries.associateBy(SabrProtectionStatus::id)

        @JvmStatic
        fun fromId(id: Int): SabrProtectionStatus = BY_ID[id] ?: UNKNOWN
    }
}

/**
 * Runs a protobuf parse and translates its failure into the SABR core error model.
 */
internal inline fun <T> parseProto(what: String, block: () -> T): T = try {
    block()
} catch (error: InvalidProtocolBufferException) {
    throw SabrProtocolException("Malformed SABR $what", error)
}
