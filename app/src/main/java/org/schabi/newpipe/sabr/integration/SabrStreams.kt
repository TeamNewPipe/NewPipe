// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.integration

import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeSabrStream
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamType
import org.schabi.newpipe.extractor.stream.interfaces.Stream
import org.schabi.newpipe.util.ListHelper
import org.schabi.newpipe.util.StreamHelper

object SabrStreams {

    /**
     * Why a SABR stream can or cannot be used for a given [StreamInfo].
     */
    enum class Applicability { APPLICABLE, NO_SABR_STREAM, UNSUPPORTED_STREAM_TYPE, LIVE }

    @JvmStatic
    @Suppress("ktlint:standard:function-signature")
    fun sabrStreamOf(info: StreamInfo): YoutubeSabrStream? =
        info.streams.firstOrNull { it is YoutubeSabrStream } as? YoutubeSabrStream

    @JvmStatic
    @Suppress("ktlint:standard:function-signature")
    fun supportsStreamType(streamType: StreamType?): Boolean =
        streamType == StreamType.VIDEO_STREAM || streamType == StreamType.AUDIO_STREAM

    @JvmStatic
    fun applicabilityOf(info: StreamInfo): Applicability {
        val sabr = sabrStreamOf(info) ?: return Applicability.NO_SABR_STREAM
        return applicabilityOf(info, sabr)
    }

    @JvmStatic
    fun applicabilityOf(info: StreamInfo, sabr: YoutubeSabrStream): Applicability {
        if (!supportsStreamType(info.streamType)) return Applicability.UNSUPPORTED_STREAM_TYPE
        if (SabrDescriptorAdapter.isLive(sabr)) return Applicability.LIVE
        return Applicability.APPLICABLE
    }

    @JvmStatic
    fun videoOnlyStreams(info: StreamInfo): List<Stream> = videoOnlyStreams(info, offeredFormats(info))

    @JvmStatic
    fun videoOnlyStreams(info: StreamInfo, offered: List<SabrOfferedFormat>): List<Stream> = ListHelper.mergeStreamsByQuality(
        ListHelper.getPlayableStreams(StreamHelper.getVideoOnlyStreams(info), info.serviceId),
        offered.filterIsInstance<SabrOfferedFormat.Video>()
            .map { SabrVideoStream(it.format, it.stream) }
    ) { StreamHelper.getResolution(it) }

    @JvmStatic
    fun audioStreams(info: StreamInfo): List<Stream> = audioStreams(info, offeredFormats(info))

    @JvmStatic
    fun audioStreams(info: StreamInfo, offered: List<SabrOfferedFormat>): List<Stream> = ListHelper.mergeStreamsByQuality(
        StreamHelper.getAudioStreams(info),
        offered.filterIsInstance<SabrOfferedFormat.Audio>()
            .map { SabrAudioStream(it.format, it.stream) }
    ) { StreamHelper.getAudioTrackId(it) }

    /**
     * Adapts the SABR formats once, so the stream lists and the playback selector share the
     * same snapshot instead of parsing the descriptor several times per resolution.
     */
    @JvmStatic
    @Suppress("ktlint:standard:function-signature")
    fun offeredFormats(info: StreamInfo): List<SabrOfferedFormat> =
        if (applicabilityOf(info) == Applicability.APPLICABLE) {
            sabrStreamOf(info)?.let { SabrDescriptorAdapter.offeredFormats(it) } ?: emptyList()
        } else {
            emptyList()
        }
}
