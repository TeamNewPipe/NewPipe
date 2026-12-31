// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import org.schabi.newpipe.sabr.proto.FormatId

class SabrTimelineSegment(
    val sequenceNumber: Int,
    val startUs: Long,
    val endUs: Long,
    val size: Int,
    val isComplete: Boolean,
    private val isInit: Boolean
) {
    @Suppress("ktlint:standard:function-signature")
    override fun toString(): String =
        "SabrTimelineSegment(seq=$sequenceNumber, startUs=$startUs, endUs=$endUs, init=$isInit, " +
            "size=$size, complete=$isComplete)"
}

class SabrTimeline internal constructor(
    val formatKey: FormatId,
    val initSegment: SabrTimelineSegment?,
    val mediaSegments: List<SabrTimelineSegment>
) {
    @Suppress("ktlint:standard:function-signature")
    fun segment(sequenceNumber: Int): SabrTimelineSegment? =
        mediaSegments.firstOrNull { it.sequenceNumber == sequenceNumber }

    @Suppress("ktlint:standard:function-signature")
    fun segmentCovering(positionUs: Long): SabrTimelineSegment? =
        mediaSegments.firstOrNull { it.startUs <= positionUs && positionUs < it.endUs }

    @Suppress("ktlint:standard:function-signature")
    override fun toString(): String =
        "SabrTimeline(itag=${formatKey.itag}, init=${initSegment != null}, segments=${mediaSegments.size})"
}

internal fun SabrSegment.toTimelineSegment(): SabrTimelineSegment = SabrTimelineSegment(
    sequenceNumber = sequenceNumber,
    startUs = startUs,
    endUs = endUs,
    size = size,
    isComplete = isComplete,
    isInit = isInit
)
