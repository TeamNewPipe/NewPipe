// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.integration

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.source.MediaSource
import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeBaseDemuxedStream
import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeSabrStream
import org.schabi.newpipe.extractor.stream.AudioTrackType
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.interfaces.Stream
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseAudioStream
import org.schabi.newpipe.player.mediaitem.MediaItemTag
import org.schabi.newpipe.sabr.core.SabrAudioTrackKey
import org.schabi.newpipe.sabr.core.SabrDescriptorException
import org.schabi.newpipe.sabr.core.SabrFormat
import org.schabi.newpipe.sabr.core.SabrRole
import org.schabi.newpipe.sabr.core.SabrTransport
import org.schabi.newpipe.sabr.player.SabrMediaSource
import org.schabi.newpipe.sabr.proto.FormatId
import org.schabi.newpipe.util.ListHelper
import org.schabi.newpipe.util.StreamHelper

fun interface LegacySourceBuilder {
    fun build(stream: Stream, info: StreamInfo, metadata: MediaItemTag): MediaSource?
}

sealed class SabrResolution {
    class Playing(val mediaSource: MediaSource, val hasVideo: Boolean, val hasAudio: Boolean) :
        SabrResolution()

    class Fallback(val mediaSources: List<MediaSource>, val cause: Throwable) : SabrResolution()

    class Failed(val cause: Throwable) : SabrResolution()

    object NotApplicable : SabrResolution()
}

class SabrPlaybackSelector(
    private val context: Context,
    private val legacySourceBuilder: LegacySourceBuilder,
    private val transportFactory: () -> SabrTransport = { OkHttpSabrTransport.usingSharedClient() }
) {
    fun select(
        info: StreamInfo,
        sabr: YoutubeSabrStream,
        offered: List<SabrOfferedFormat>,
        selectedVideo: Stream?,
        selectedAudio: Stream?,
        metadata: MediaItemTag
    ): SabrResolution {
        val streamType = info.streamType
        if (!SabrStreams.supportsStreamType(streamType)) {
            Log.w(
                TAG,
                "SABR does not apply to ${info.id}: the stream type $streamType is not supported"
            )
            return SabrResolution.NotApplicable
        }

        val descriptor = try {
            SabrDescriptorAdapter.adapt(sabr, info.duration * 1000L, offered)
        } catch (e: SabrDescriptorException) {
            Log.w(TAG, "The SABR descriptor of ${info.id} cannot be played", e)
            return fallbackFromSelectedStreams(info, selectedVideo, selectedAudio, metadata, e)
        }

        if (SabrStreams.applicabilityOf(info, sabr) == SabrStreams.Applicability.LIVE) {
            Log.w(TAG, "SABR does not apply to ${info.id}: the descriptor describes a livestream")
            return SabrResolution.NotApplicable
        }

        val videos = descriptor.formats.filter { it.role == SabrRole.VIDEO }
        val audios = descriptor.formats.filter { it.role == SabrRole.AUDIO }

        val videoFormat = when {
            selectedVideo == null || selectedVideo is YoutubeSabrStream -> null

            selectedVideo is SabrStream ->
                videos.firstOrNull { it.key == selectedVideo.sabrFormat.key }
                    ?: return notApplicable(info, selectedVideo, selectedAudio, metadata)

            else -> videos.firstOrNull { it.key.itag == itagOf(selectedVideo) }
                ?: return notApplicable(info, selectedVideo, selectedAudio, metadata)
        }
        val audioFormat = selectedAudio?.let {
            matchAudioFormat(audios, selectedAudio) ?: return notApplicable(
                info,
                selectedVideo,
                selectedAudio,
                metadata
            )
        }

        val video = videoFormat ?: bestVideo(videos)
        val audio = audioFormat ?: originalAudio(audios)

        if (video == null && audio == null) {
            val failure = SabrDescriptorException("The SABR descriptor offers no playable format")
            Log.w(TAG, "The SABR descriptor of ${info.id} offers no format", failure)
            return fallbackFromSelectedStreams(
                info,
                selectedVideo,
                selectedAudio,
                metadata,
                failure
            )
        }

        return playing(info, descriptor, metadata, video, audio)
    }

    /**
     * Select an audio-only SABR playback resolution. No video format is demanded or offered,
     * so the resulting media source carries audio tracks only. When SABR cannot play the audio,
     * falls back to a legacy audio stream (or a muxed video stream when no separate audio exists).
     */
    fun selectAudioOnly(
        info: StreamInfo,
        sabr: YoutubeSabrStream,
        offered: List<SabrOfferedFormat>,
        selectedAudio: Stream?,
        metadata: MediaItemTag
    ): SabrResolution {
        val descriptor = try {
            SabrDescriptorAdapter.adapt(sabr, info.duration * 1000L, offered)
        } catch (e: SabrDescriptorException) {
            Log.w(TAG, "The SABR descriptor of ${info.id} cannot be played", e)
            return audioFallbackFromSelectedStreams(info, selectedAudio, metadata, e)
        }

        val audios = descriptor.formats.filter { it.role == SabrRole.AUDIO }

        val audioFormat = selectedAudio?.let {
            matchAudioFormat(audios, it) ?: return notApplicableAudio(
                info,
                selectedAudio,
                metadata
            )
        }

        val audio = audioFormat ?: originalAudio(audios)

        if (audio == null) {
            val failure = SabrDescriptorException("The SABR descriptor offers no audio format")
            Log.w(TAG, "The SABR descriptor of ${info.id} offers no audio format", failure)
            return audioFallbackFromSelectedStreams(info, selectedAudio, metadata, failure)
        }

        return playing(info, descriptor, metadata, null, audio)
    }

    /**
     * Builds the SABR media source for the given formats and wraps it in a
     * [SabrResolution].
     */
    private fun playing(
        info: StreamInfo,
        descriptor: SabrDescriptor,
        metadata: MediaItemTag,
        video: SabrFormat?,
        audio: SabrFormat?
    ): SabrResolution {
        val spec = descriptor.config.copy(
            videoFormats = listOfNotNull(video),
            audioFormats = listOfNotNull(audio),
            selectedFormats = listOfNotNull(video, audio),
            transportFactory = transportFactory
        )
        val probeStartedAt = System.currentTimeMillis()
        val session = spec.createSession()
        val failure = try {
            session.start()
            session.awaitReady(DEFAULT_READY_TIMEOUT_MS)
        } finally {
            session.release()
        }
        if (failure != null) {
            Log.w(
                TAG,
                "probe: NOT ready after ${System.currentTimeMillis() - probeStartedAt}ms" +
                    " (${failure.message}) - falling back to legacy streams"
            )
            return fallback(info, video, audio, metadata, failure)
        }

        return SabrResolution.Playing(
            SabrMediaSource(
                mediaItem = mediaItem(info, descriptor, metadata),
                spec = spec
            ),
            hasVideo = video != null,
            hasAudio = audio != null
        )
    }

    /**
     * Finds the offered audio format that corresponds to the audio stream selected by the user:
     * the exact SABR format for a [SabrStream], otherwise the matching audio track and, failing
     * that, the matching itag.
     */
    private fun matchAudioFormat(audios: List<SabrFormat>, selectedAudio: Stream): SabrFormat? = if (selectedAudio is SabrStream) {
        audios.firstOrNull { it.key == selectedAudio.sabrFormat.key }
    } else {
        audios.firstOrNull { it.audioTrackKey == audioTrackKeyOf(selectedAudio) }
            ?: audios.firstOrNull { it.key.itag == itagOf(selectedAudio) }
    }

    private fun notApplicable(
        info: StreamInfo,
        selectedVideo: Stream?,
        selectedAudio: Stream?,
        metadata: MediaItemTag
    ): SabrResolution {
        if (selectedVideo !is SabrStream && selectedAudio !is SabrStream) {
            return SabrResolution.NotApplicable
        }
        val cause = SabrDescriptorException("SABR does not offer the selected format")
        Log.w(TAG, "SABR does not offer the format selected for ${info.id}", cause)
        return fallbackFromSelectedStreams(info, selectedVideo, selectedAudio, metadata, cause)
    }

    private fun fallbackFromSelectedStreams(
        info: StreamInfo,
        selectedVideo: Stream?,
        selectedAudio: Stream?,
        metadata: MediaItemTag,
        cause: Throwable
    ): SabrResolution {
        val legacyVideo = selectedLegacyStream(info, selectedVideo, SabrRole.VIDEO)
        val legacyAudio = selectedLegacyStream(info, selectedAudio, SabrRole.AUDIO)
        val selected = when {
            legacyVideo != null && !StreamHelper.isVideoOnly(legacyVideo) -> listOf(legacyVideo)
            else -> listOfNotNull(legacyVideo, legacyAudio)
        }
        val candidates = selected.ifEmpty { recoverableLegacyStreams(info) }
        return finishFallback(info, candidates, metadata, cause, requireAll = false)
    }

    private fun finishFallback(
        info: StreamInfo,
        candidates: List<Stream>,
        metadata: MediaItemTag,
        cause: Throwable,
        requireAll: Boolean
    ): SabrResolution {
        val sources = candidates.mapNotNull { legacySourceBuilder.build(it, info, metadata) }
        if (sources.isEmpty() || (requireAll && sources.size != candidates.size)) {
            Log.w(TAG, "The legacy streams of ${info.id} cannot be played", cause)
            return SabrResolution.Failed(cause)
        }
        return SabrResolution.Fallback(sources, cause)
    }

    private fun selectedLegacyStream(info: StreamInfo, selected: Stream?, role: SabrRole): Stream? {
        if (selected == null) return null

        if (selected is SabrStream) {
            return legacyStreamOf(
                info,
                selected.sabrFormat,
                role
            )?.takeIf { isUsableLegacy(it) }
        }

        return selected.takeIf { isUsableLegacy(it) }
    }

    private fun recoverableLegacyStreams(info: StreamInfo): List<Stream> {
        val video = recoverableVideo(info)
        val audio = recoverableAudio(info)
        return when {
            video == null -> listOfNotNull(audio)
            StreamHelper.isVideoOnly(video) -> listOfNotNull(video, audio)
            else -> listOf(video)
        }
    }

    private fun recoverableVideo(info: StreamInfo): Stream? {
        val videos = ListHelper.getSortedStreamVideosList(
            context,
            usableLegacyStreams(StreamHelper.getVideoStreams(info), info.serviceId),
            usableLegacyStreams(StreamHelper.getVideoOnlyStreams(info), info.serviceId),
            false,
            true
        )
        if (videos.isEmpty()) return null
        return videos.getOrNull(ListHelper.getDefaultResolutionIndex(context, videos))
    }

    private fun recoverableAudio(info: StreamInfo): Stream? {
        val audios = ListHelper.getFilteredAudioStreams(
            context,
            usableLegacyStreams(StreamHelper.getAudioStreams(info), info.serviceId)
        )
        if (audios.isEmpty()) return null
        return audios.getOrNull(ListHelper.getDefaultAudioFormat(context, audios))
    }

    /**
     * Audio-only fallback: ignores video-only streams, uses the selected legacy audio or the
     * recoverable default audio, and when no separate audio stream exists falls back to a muxed
     * legacy video (playing its audio track) like {@code AudioPlaybackResolver} does.
     */
    private fun audioFallbackFromSelectedStreams(
        info: StreamInfo,
        selectedAudio: Stream?,
        metadata: MediaItemTag,
        cause: Throwable
    ): SabrResolution {
        val legacyAudio = selectedLegacyStream(info, selectedAudio, SabrRole.AUDIO)
        val recoveredAudio = recoverableAudio(info)
        val candidates = when {
            legacyAudio != null -> listOf(legacyAudio)
            recoveredAudio != null -> listOf(recoveredAudio)
            else -> recoverableMuxedLegacy(info)
        }
        return finishFallback(info, candidates, metadata, cause, requireAll = true)
    }

    /**
     * Called by [notApplicableAudio] when the selected audio stream is a SABR stream that the
     * descriptor does not offer. Falls back to legacy streams; if the selected stream is not a
     * SABR stream, there is no SABR fallback to try and the caller falls through to legacy.
     */
    private fun notApplicableAudio(
        info: StreamInfo,
        selectedAudio: Stream?,
        metadata: MediaItemTag
    ): SabrResolution {
        if (selectedAudio !is SabrStream) {
            return SabrResolution.NotApplicable
        }
        val cause = SabrDescriptorException("SABR does not offer the selected audio format")
        Log.w(TAG, "SABR does not offer the format selected for ${info.id}", cause)
        return audioFallbackFromSelectedStreams(info, selectedAudio, metadata, cause)
    }

    /**
     * Recovers a muxed legacy video stream to play as audio-only when no separate audio stream
     * exists, mirroring {@code AudioPlaybackResolver}'s behavior.
     */
    private fun recoverableMuxedLegacy(info: StreamInfo): List<Stream> {
        val videos = ListHelper.getSortedStreamVideosList(
            context,
            usableLegacyStreams(StreamHelper.getVideoStreams(info), info.serviceId),
            emptyList<Stream>(),
            false,
            false
        )
        if (videos.isEmpty()) return emptyList()
        return listOfNotNull(
            videos.getOrNull(
                ListHelper.getDefaultResolutionIndex(
                    context,
                    videos
                )
            )
        )
    }

    private fun usableLegacyStreams(streams: List<Stream>, serviceId: Int): List<Stream> = ListHelper.getPlayableStreams(ListHelper.getUriStreams(streams), serviceId)
        .filter { StreamHelper.hasUri(it) }

    private fun isUsableLegacy(stream: Stream): Boolean = !StreamHelper.usesCustomProtocol(stream) && StreamHelper.getUri(stream) != null

    private fun mediaItem(
        info: StreamInfo,
        descriptor: SabrDescriptor,
        metadata: MediaItemTag
    ): MediaItem = MediaItem.Builder()
        .setMediaId(info.id)
        .setTag(metadata)
        .setUri(descriptor.config.endpoint.url.toUri())
        .setCustomCacheKey("$SABR_CACHE_KEY_PREFIX${info.id}")
        .build()

    private fun itagOf(stream: Stream): Int? = stream.let { it as? YoutubeBaseDemuxedStream }?.itag?.id

    private fun audioTrackKeyOf(stream: Stream): SabrAudioTrackKey? {
        val audio = stream as? BaseAudioStream ?: return null
        val itag = (stream as? YoutubeBaseDemuxedStream)?.itag
        return SabrAudioTrackKey(
            language = audio.locale?.toLanguageTag(),
            trackType = audio.trackType?.name ?: AudioTrackType.ORIGINAL.name,
            xtags = itag?.xtags ?: ""
        )
    }

    private fun legacyStreamOf(info: StreamInfo, format: SabrFormat, role: SabrRole): Stream? {
        val candidates = info.streams
            .asSequence()
            .filter { it is YoutubeBaseDemuxedStream }
            .filter { roleOf(it) == role }
            .filter { StreamHelper.getUri(it) != null }
        return candidates.firstOrNull { formatKeyOf(it) == format.key }
            ?: candidates.firstOrNull {
                (it as YoutubeBaseDemuxedStream).itag.id == format.key.itag
            }
    }

    private fun formatKeyOf(stream: Stream): FormatId? {
        val demuxed = stream as? YoutubeBaseDemuxedStream ?: return null
        return SabrDescriptorAdapter.keyOf(demuxed.itag)
    }

    private fun roleOf(stream: Stream): SabrRole? = when {
        StreamHelper.isVideoOnly(stream) -> SabrRole.VIDEO
        StreamHelper.isAudio(stream) -> SabrRole.AUDIO
        else -> null
    }

    private fun bestVideo(formats: List<SabrFormat>): SabrFormat? = formats.maxWithOrNull(
        compareBy<SabrFormat> { it.height }.thenBy { it.width }.thenBy { it.bitrate }
    )

    private fun originalAudio(formats: List<SabrFormat>): SabrFormat? = formats.firstOrNull { it.isOriginalAudio } ?: formats.firstOrNull()

    private fun fallback(
        info: StreamInfo,
        videoFormat: SabrFormat?,
        audioFormat: SabrFormat?,
        metadata: MediaItemTag,
        cause: Throwable
    ): SabrResolution {
        val legacyVideo = videoFormat?.let { legacyStreamOf(info, it, SabrRole.VIDEO) }
        val legacyAudio = audioFormat?.let { legacyStreamOf(info, it, SabrRole.AUDIO) }
        if ((videoFormat != null && legacyVideo == null) ||
            (audioFormat != null && legacyAudio == null)
        ) {
            return SabrResolution.Failed(cause)
        }

        val legacy = listOfNotNull(legacyVideo, legacyAudio)
        return finishFallback(info, legacy, metadata, cause, requireAll = true)
    }

    companion object {
        private const val TAG = "SabrPlaybackSelector"

        private const val SABR_CACHE_KEY_PREFIX = "sabr-"

        private const val DEFAULT_READY_TIMEOUT_MS = 10_000L
    }
}
