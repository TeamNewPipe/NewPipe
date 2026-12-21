// SPDX-FileCopyrightText: 2025 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.sabr.integration

import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeBaseAudioDemuxedStream
import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeBaseVideoDemuxedStream
import org.schabi.newpipe.extractor.stream.StreamingProtocol
import org.schabi.newpipe.extractor.stream.deliverysource.DeliverySource
import org.schabi.newpipe.extractor.stream.interfaces.Stream
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseAudioStream
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseVideoStream
import org.schabi.newpipe.sabr.core.SabrFormat

interface SabrStream : Stream {
    val sabrFormat: SabrFormat
}

object SabrDeliverySource : DeliverySource {
    private const val serialVersionUID: Long = 1L
}

class SabrVideoStream(override val sabrFormat: SabrFormat, format: YoutubeBaseVideoDemuxedStream) :
    SabrStream,
    BaseVideoStream by format {

    override fun getDeliverySource(): DeliverySource = SabrDeliverySource

    override fun getStreamingProtocol(): StreamingProtocol = StreamingProtocol.SABR

    override fun equals(other: Any?): Boolean = other is SabrVideoStream && other.sabrFormat == sabrFormat

    override fun hashCode(): Int = sabrFormat.hashCode()

    override fun toString(): String = "SabrVideoStream{format=$sabrFormat}"
}

class SabrAudioStream(override val sabrFormat: SabrFormat, format: YoutubeBaseAudioDemuxedStream) :
    SabrStream,
    BaseAudioStream by format {

    override fun getDeliverySource(): DeliverySource = SabrDeliverySource

    override fun getStreamingProtocol(): StreamingProtocol = StreamingProtocol.SABR

    override fun equals(other: Any?): Boolean = other is SabrAudioStream && other.sabrFormat == sabrFormat

    override fun hashCode(): Int = sabrFormat.hashCode()

    override fun toString(): String = "SabrAudioStream{format=$sabrFormat}"
}
