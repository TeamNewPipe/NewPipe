// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.integration

import android.util.Log
import okio.ByteString.Companion.decodeBase64
import org.schabi.newpipe.extractor.services.youtube.stream.Itag
import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeBaseAudioDemuxedStream
import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeBaseVideoDemuxedStream
import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeSabrStream
import org.schabi.newpipe.extractor.stream.AudioTrackType
import org.schabi.newpipe.extractor.stream.deliverysource.uri.HttpDeliverySource
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseStream
import org.schabi.newpipe.sabr.core.SabrAudioTrackKey
import org.schabi.newpipe.sabr.core.SabrClientInfo
import org.schabi.newpipe.sabr.core.SabrDescriptorException
import org.schabi.newpipe.sabr.core.SabrEndpoint
import org.schabi.newpipe.sabr.core.SabrFormat
import org.schabi.newpipe.sabr.core.SabrRole
import org.schabi.newpipe.sabr.core.SabrStreamSpec
import org.schabi.newpipe.sabr.proto.FormatId

sealed class SabrOfferedFormat {
    abstract val format: SabrFormat

    data class Video(override val format: SabrFormat, val stream: YoutubeBaseVideoDemuxedStream) :
        SabrOfferedFormat()

    data class Audio(override val format: SabrFormat, val stream: YoutubeBaseAudioDemuxedStream) :
        SabrOfferedFormat()
}

data class SabrDescriptor(val config: SabrStreamSpec, val offered: List<SabrOfferedFormat>) {
    val formats: List<SabrFormat> get() = offered.map { it.format }
}

object SabrDescriptorAdapter {
    private const val TAG = "SabrDescriptorAdapter"

    fun adapt(
        stream: YoutubeSabrStream,
        durationMs: Long = 0L,
        offered: List<SabrOfferedFormat> = offeredFormats(stream)
    ): SabrDescriptor {
        val data = stream.sabrData
        val ustreamerConfig = data.ustreamerConfig.decodeBase64()?.toByteArray()
            ?: throw SabrDescriptorException("the ustreamer config is not valid base 64")
        val poToken = stream.poToken?.let { poToken ->
            poToken.decodeBase64()?.toByteArray()
                ?: throw SabrDescriptorException("the PO token is not valid base 64")
        }
        val resolvedEndpoint = endpoint(stream)

        return SabrDescriptor(
            config = SabrStreamSpec(
                endpoint = resolvedEndpoint,
                ustreamerConfig = ustreamerConfig,
                clientInfo = SabrClientInfo(data.clientId, data.clientVersion),
                offeredFormats = offered.map { it.format },
                selectedFormats = emptyList(),
                poToken = poToken,
                durationMs = durationMs.takeIf { it > 0 }
                    ?: offered.mapNotNull { it.format.durationMs.takeIf { d -> d > 0 } }
                        .maxOrNull()
                    ?: 0L,
                transportFactory = { OkHttpSabrTransport.usingSharedClient() }
            ),
            offered = offered
        )
    }

    fun offeredFormats(stream: YoutubeSabrStream): List<SabrOfferedFormat> = videoFormats(stream) + audioFormats(stream)

    fun isLive(stream: YoutubeSabrStream): Boolean = stream.isLive

    private fun videoFormats(stream: YoutubeSabrStream): List<SabrOfferedFormat> = stream.demuxedVideoStreams.mapNotNull { demuxed ->
        val video = demuxed as? YoutubeBaseVideoDemuxedStream
        if (video == null) {
            dropDemuxed(demuxed, "video", "it is not a demuxed video stream")
            return@mapNotNull null
        }
        val key = keyOf(video.itag)
        SabrOfferedFormat.Video(
            format = SabrFormat(
                role = SabrRole.VIDEO,
                itag = key.itag,
                lastModified = key.lastModified,
                xtags = key.xtags,
                mimeType = video.mediaFormat.mimeType,
                codecs = video.codec,
                bitrate = video.averageBitrate ?: 0,
                width = video.width ?: 0,
                height = video.height ?: 0,
                fps = video.framerate ?: 0,
                durationMs = video.itag.approximateDuration ?: 0L
            ),
            stream = video
        )
    }

    private fun audioFormats(stream: YoutubeSabrStream): List<SabrOfferedFormat> = stream.demuxedAudioStreams.mapNotNull { demuxed ->
        val audio = demuxed as? YoutubeBaseAudioDemuxedStream
        if (audio == null) {
            dropDemuxed(demuxed, "audio", "it is not a demuxed audio stream")
            return@mapNotNull null
        }
        val key = keyOf(audio.itag)
        val language = audio.locale?.toLanguageTag()
        val trackType = audio.trackType?.name ?: AudioTrackType.ORIGINAL.name
        SabrOfferedFormat.Audio(
            format = SabrFormat(
                role = SabrRole.AUDIO,
                itag = key.itag,
                lastModified = key.lastModified,
                xtags = key.xtags,
                mimeType = audio.mediaFormat.mimeType,
                codecs = audio.codec,
                bitrate = audio.averageBitrate ?: 0,
                audioChannels = audio.channelsCount ?: 0,
                audioSampleRate = audio.sampleRate ?: 0,
                language = language,
                isOriginalAudio = trackType == AudioTrackType.ORIGINAL.name,
                isDrc = audio.isUsingDrc == true,
                durationMs = audio.itag.approximateDuration ?: 0L,
                audioTrackKey = SabrAudioTrackKey(
                    language = language,
                    trackType = trackType,
                    xtags = key.xtags
                )
            ),
            stream = audio
        )
    }

    private fun <S : BaseStream> dropDemuxed(demuxed: S?, kind: String, reason: String) {
        Log.w(TAG, "Dropping SABR $kind stream ${demuxed?.javaClass?.simpleName}: $reason")
    }

    fun keyOf(itag: Itag): FormatId {
        return FormatId.newBuilder().setItag(itag.id)
            .setLastModified(itag.lastModifiedTimestamp ?: 0L).setXtags(itag.xtags ?: "").build()
    }

    private fun endpoint(stream: YoutubeSabrStream): SabrEndpoint {
        val delivery = stream.deliverySource as? HttpDeliverySource
            ?: throw SabrDescriptorException(
                "The SABR stream does not carry an HTTP delivery source"
            )
        if (delivery.httpMethod != HttpDeliverySource.HttpMethod.POST) {
            throw SabrDescriptorException(
                "The SABR stream uses ${delivery.httpMethod}, but SABR needs POST"
            )
        }
        return SabrEndpoint(
            url = delivery.uri.uri,
            alternateUrls = delivery.alternateUris.map { it.uri },
            headers = delivery.httpHeaders.mapValues { (_, values) -> values.joinToString(", ") }
        )
    }
}
