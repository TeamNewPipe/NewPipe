// SPDX-FileCopyrightText: 2025 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.sabr.integration

import android.util.Log
import java.util.Base64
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
import org.schabi.newpipe.sabr.core.SabrFormatKey
import org.schabi.newpipe.sabr.core.SabrRole
import org.schabi.newpipe.sabr.core.SabrStreamSpec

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
        videoId: String,
        durationMs: Long = 0L,
        offered: List<SabrOfferedFormat> = offeredFormats(stream)
    ): SabrDescriptor {
        val data = stream.sabrData
        val ustreamerConfig = decodeBase64(data.ustreamerConfig, "the ustreamer config")
        val poToken = stream.poToken?.let { decodeBase64(it, "the PO token") }
        val resolvedEndpoint = endpoint(stream)

        return SabrDescriptor(
            config = SabrStreamSpec(
                videoId = videoId,
                endpoint = resolvedEndpoint,
                ustreamerConfig = ustreamerConfig,
                clientInfo = SabrClientInfo(data.clientId, data.clientVersion),
                offeredFormats = offered.map { it.format },
                selectedFormats = emptyList(),
                poToken = poToken,
                durationMs = durationMs.takeIf { it > 0 }
                    ?: offered.mapNotNull { it.format.durationMs.takeIf { d -> d > 0 } }
                        .maxOrNull()
                    ?: 0L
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
        if (key == null) {
            dropItagless(video, "video")
            return@mapNotNull null
        }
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
                isAutomaticallyGenerated = video.isAutomaticallyServiceGenerated == true,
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
        if (key == null) {
            dropItagless(audio, "audio")
            return@mapNotNull null
        }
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
                trackType = trackType,
                isOriginalAudio = trackType == AudioTrackType.ORIGINAL.name,
                isDrc = audio.isUsingDrc == true,
                isAutomaticallyGenerated = audio.isAutomaticallyServiceGenerated == true,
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

    private fun <S : BaseStream> dropItagless(stream: S, kind: String) {
        Log.w(TAG, "Dropping SABR $kind stream ${stream.name}: its itag has no id")
    }

    fun keyOf(itag: Itag): SabrFormatKey? {
        @Suppress("SENSELESS_COMPARISON")
        val id: Int? = itag.id
        if (id == null) return null
        return SabrFormatKey(
            itag = id,
            lastModified = itag.lastModifiedTimestamp ?: 0L,
            xtags = itag.xtags ?: ""
        )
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

    private fun decodeBase64(value: String, what: String): ByteArray {
        val trimmed = value.trim()
        return try {
            Base64.getUrlDecoder().decode(trimmed)
        } catch (urlFailure: IllegalArgumentException) {
            try {
                Base64.getDecoder().decode(trimmed)
            } catch (standardFailure: IllegalArgumentException) {
                throw SabrDescriptorException("$what is not valid base 64", standardFailure)
            }
        }
    }
}
