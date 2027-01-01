// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeSabrStream;
import org.schabi.newpipe.extractor.stream.AudioTrackType;
import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.extractor.stream.StreamingProtocol;
import org.schabi.newpipe.extractor.stream.deliverysource.uri.UriDeliverySource;
import org.schabi.newpipe.extractor.stream.interfaces.ManifestStream;
import org.schabi.newpipe.extractor.stream.interfaces.Stream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseAudioStream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseDemuxedStream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseMuxedStream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseStream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseSubtitlesStream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseVideoStream;
import org.schabi.newpipe.sabr.integration.SabrStream;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Helpers around the polymorphic stream list returned by
 * {@link StreamInfo#getStreams()} and
 * {@link org.schabi.newpipe.extractor.stream.StreamExtractor#getStreams()}.
 *
 * <p>
 * Since the stream API refactor, a service returns a single list of {@link Stream}s instead of the
 * old five parallel lists (video, video-only, audio, subtitles and the manifest URLs). Elements of
 * that list are discriminated by the <i>base</i> interfaces ({@link BaseVideoStream},
 * {@link BaseAudioStream}, …) rather than by the client facing {@code interfaces} ones, because
 * some services — YouTube above all — return stream types which implement the base interfaces and
 * {@link Stream} but not {@code AudioStream}/{@code VideoStream}/{@code SubtitlesStream}.
 * </p>
 *
 * <p>
 * The type views below therefore only keep elements which are both a {@link Stream} (they carry a
 * {@link org.schabi.newpipe.extractor.stream.deliverysource.DeliverySource} and can be played)
 * and of the requested media kind.
 * </p>
 */
public final class StreamHelper {
    /**
     * Resolution used when the resolution of a video stream cannot be determined.
     * Replaces the removed {@code VideoStream.RESOLUTION_UNKNOWN}.
     */
    public static final String RESOLUTION_UNKNOWN = "unknown";

    private StreamHelper() { }

    /*//////////////////////////////////////////////////////////////////////////
    // Type views
    //////////////////////////////////////////////////////////////////////////*/
    // region: type views

    /**
     * Get the streams of the given list which contain video <i>and</i> audio in a single file
     * (muxed streams, e.g. YouTube's legacy itag 18/22 formats).
     *
     * @param streams the stream list to filter, may be {@code null}
     * @return the muxed streams containing video, never {@code null}
     */
    @NonNull
    public static List<Stream> getVideoStreams(@Nullable final List<Stream> streams) {
        return filterStreams(streams, stream -> {
            if (!(stream instanceof BaseMuxedStream muxedStream)) {
                return false;
            }
            final List<? extends BaseVideoStream> videoStreams =
                    muxedStream.getDemuxedVideoStreams();
            return videoStreams != null && !videoStreams.isEmpty();
        });
    }

    /**
     * Get the streams of the given list which carry a video track without any audio track
     * (demuxed video streams).
     *
     * @param streams the stream list to filter, may be {@code null}
     * @return the video-only streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getVideoOnlyStreams(@Nullable final List<Stream> streams) {
        return filterStreams(streams, BaseVideoStream.class::isInstance);
    }

    /**
     * Get the streams of the given list which carry an audio track.
     *
     * @param streams the stream list to filter, may be {@code null}
     * @return the audio streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getAudioStreams(@Nullable final List<Stream> streams) {
        return filterStreams(streams, BaseAudioStream.class::isInstance);
    }

    /**
     * Get the streams of the given list which carry a subtitles track.
     *
     * @param streams the stream list to filter, may be {@code null}
     * @return the subtitles streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getSubtitlesStreams(@Nullable final List<Stream> streams) {
        return filterStreams(streams, BaseSubtitlesStream.class::isInstance);
    }

    /**
     * Get the streams of the given list which are muxed streams, whether they contain video or
     * not.
     *
     * @param streams the stream list to filter, may be {@code null}
     * @return the muxed streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getMuxedStreams(@Nullable final List<Stream> streams) {
        return filterStreams(streams, BaseMuxedStream.class::isInstance);
    }

    /**
     * Get the manifest streams of the given list, optionally restricted to a protocol.
     *
     * @param streams  the stream list to filter, may be {@code null}
     * @param protocol the wanted streaming protocol, or {@code null} for any protocol
     * @return the manifest streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getManifestStreams(@Nullable final List<Stream> streams,
                                                 @Nullable final StreamingProtocol protocol) {
        return filterStreams(streams, stream -> stream instanceof ManifestStream
                && (protocol == null || stream.getStreamingProtocol() == protocol));
    }

    /**
     * @see #getVideoStreams(List)
     *
     * @param info the stream info to get the streams of, may be {@code null}
     * @return the muxed streams containing video, never {@code null}
     */
    @NonNull
    public static List<Stream> getVideoStreams(@Nullable final StreamInfo info) {
        return info == null ? Collections.emptyList() : getVideoStreams(info.getStreams());
    }

    /**
     * @see #getVideoOnlyStreams(List)
     *
     * @param info the stream info to get the streams of, may be {@code null}
     * @return the video-only streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getVideoOnlyStreams(@Nullable final StreamInfo info) {
        return info == null ? Collections.emptyList() : getVideoOnlyStreams(info.getStreams());
    }

    /**
     * @see #getAudioStreams(List)
     *
     * @param info the stream info to get the streams of, may be {@code null}
     * @return the audio streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getAudioStreams(@Nullable final StreamInfo info) {
        return info == null ? Collections.emptyList() : getAudioStreams(info.getStreams());
    }

    /**
     * @see #getSubtitlesStreams(List)
     *
     * @param info the stream info to get the streams of, may be {@code null}
     * @return the subtitles streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getSubtitlesStreams(@Nullable final StreamInfo info) {
        return info == null ? Collections.emptyList() : getSubtitlesStreams(info.getStreams());
    }

    /**
     * @see #getMuxedStreams(List)
     *
     * @param info the stream info to get the streams of, may be {@code null}
     * @return the muxed streams, never {@code null}
     */
    @NonNull
    public static List<Stream> getMuxedStreams(@Nullable final StreamInfo info) {
        return info == null ? Collections.emptyList() : getMuxedStreams(info.getStreams());
    }

    /**
     * Get the manifest stream of the given stream info for the given protocol, if any.
     *
     * @param info     the stream info to look into
     * @param protocol the wanted streaming protocol
     * @return the manifest stream or {@code null} if the stream info has none
     */
    @Nullable
    public static Stream getManifestStream(@Nullable final StreamInfo info,
                                           @NonNull final StreamingProtocol protocol) {
        if (info == null) {
            return null;
        }
        final List<Stream> manifests = getManifestStreams(info.getStreams(), protocol);
        return manifests.isEmpty() ? null : manifests.get(0);
    }

    /**
     * Whether the given stream has no stream at all.
     *
     * <p>The extractor does not throw anymore when a service has no stream to propose, so clients
     * must check this themselves.</p>
     *
     * @param info the stream info to check, may be {@code null}
     * @return whether the stream info carries no stream
     */
    public static boolean isEmpty(@Nullable final StreamInfo info) {
        return info == null || info.getStreams() == null || info.getStreams().isEmpty();
    }

    // endregion: type views

    /*//////////////////////////////////////////////////////////////////////////
    // Predicates
    //////////////////////////////////////////////////////////////////////////*/
    // region: predicates

    /**
     * Whether the given stream uses a streaming protocol which cannot be opened through a plain
     * URI, i.e. a {@link StreamingProtocol#CUSTOM custom} protocol.
     * Such streams are not playable by the legacy, URI-based playback path.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream uses a custom streaming protocol
     */
    public static boolean usesCustomProtocol(@Nullable final Stream stream) {
        return stream != null && stream.getStreamingProtocol() == StreamingProtocol.CUSTOM;
    }

    /**
     * Whether the given stream uses YouTube's {@link StreamingProtocol#CUSTOM custom} SABR
     * protocol.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream uses the custom SABR streaming protocol
     */
    public static boolean usesSabrProtocol(@Nullable final Stream stream) {
        return usesCustomProtocol(stream)
                && (stream instanceof YoutubeSabrStream || stream instanceof SabrStream);
    }

    /**
     * Whether the given stream is a demuxed video track, i.e. a video stream which does not carry
     * any audio track. Replaces the removed {@code VideoStream.isVideoOnly()}.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream is a video-only stream
     */
    public static boolean isVideoOnly(@Nullable final Stream stream) {
        return stream instanceof BaseVideoStream;
    }

    /**
     * Whether the given stream is a playable audio track.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream is an audio stream
     */
    public static boolean isAudio(@Nullable final Stream stream) {
        return stream instanceof BaseAudioStream;
    }

    /**
     * Whether the given stream is a playable video track, whether it carries audio or not.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream is a video stream or a muxed stream carrying video
     */
    public static boolean isVideo(@Nullable final Stream stream) {
        return stream instanceof BaseVideoStream || isMuxedWithVideo(stream);
    }

    /**
     * Whether the given stream is a muxed stream carrying both audio and video.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream is a muxed stream which carries a video track
     */
    public static boolean isMuxedWithVideo(@Nullable final Stream stream) {
        if (!(stream instanceof BaseMuxedStream muxedStream)) {
            return false;
        }
        final List<? extends BaseVideoStream> videoStreams = muxedStream.getDemuxedVideoStreams();
        return videoStreams != null && !videoStreams.isEmpty();
    }

    /**
     * Whether the given stream is a muxed stream, whether it carries video or not.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream is a muxed stream
     */
    public static boolean isMuxed(@Nullable final Stream stream) {
        return stream instanceof BaseMuxedStream;
    }

    /**
     * Whether the given stream is a subtitles track.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream is a subtitles stream
     */
    public static boolean isSubtitles(@Nullable final Stream stream) {
        return stream instanceof BaseSubtitlesStream;
    }

    /**
     * Whether the given stream is a manifest (DASH MPD, HLS playlist…).
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream is a manifest stream
     */
    public static boolean isManifest(@Nullable final Stream stream) {
        return stream instanceof ManifestStream;
    }

    // endregion: predicates

    /*//////////////////////////////////////////////////////////////////////////
    // Delivery
    //////////////////////////////////////////////////////////////////////////*/
    // region: delivery

    /**
     * Get the service assigned ID of the given stream.
     *
     * <p>Replaces the removed {@code Stream.getId()}, which is now only available on the base
     * interfaces.</p>
     *
     * @param stream the stream to get the ID of
     * @return the ID of the stream or {@code null} if it has none
     */
    @Nullable
    public static String getId(@Nullable final Stream stream) {
        return stream instanceof BaseStream baseStream ? baseStream.getId() : null;
    }

    /**
     * Get the user facing name of the given stream.
     *
     * @param stream the stream to get the name of
     * @return the name of the stream or {@code null} if it has none
     */
    @Nullable
    public static String getName(@Nullable final Stream stream) {
        return stream instanceof BaseStream baseStream ? baseStream.getName() : null;
    }

    /**
     * Get the URL of the given stream.
     *
     * <p>Streams do not own their URL anymore: it is carried by their delivery source.</p>
     *
     * @param stream the stream to get the URL of
     * @return the URL of the stream or {@code null} if its delivery source has no URI
     */
    @Nullable
    public static String getUri(@Nullable final Stream stream) {
        if (stream == null || !(stream.getDeliverySource() instanceof UriDeliverySource)) {
            return null;
        }
        return ((UriDeliverySource) stream.getDeliverySource()).getUri().getUri();
    }

    /**
     * Whether the given stream has a URL which can be fetched directly.
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream is delivered by a URI
     */
    public static boolean hasUri(@Nullable final Stream stream) {
        return getUri(stream) != null;
    }

    // endregion: delivery

    /*//////////////////////////////////////////////////////////////////////////
    // Video properties
    //////////////////////////////////////////////////////////////////////////*/
    // region: video properties

    /**
     * Get the resolution of the given video (or muxed) stream as displayed in the quality menus,
     * e.g. {@code "720p"} or {@code "720p60"}.
     *
     * <p>
     * The extractor does not provide this label anymore, so it is derived from the height and the
     * framerate of the stream, falling back to the name reported by the service.
     * </p>
     *
     * @param stream the stream to get the resolution of
     * @return the resolution of the stream, or {@link #RESOLUTION_UNKNOWN} if it is unknown
     */
    @NonNull
    public static String getResolution(@Nullable final Stream stream) {
        if (stream instanceof BaseVideoStream videoStream) {
            return resolutionOf(videoStream.getHeight(), videoStream.getFramerate(),
                    videoStream.getName());
        } else if (stream instanceof BaseMuxedStream muxedStream) {
            final List<? extends BaseVideoStream> videoStreams =
                    muxedStream.getDemuxedVideoStreams();
            if (videoStreams != null) {
                for (final BaseVideoStream videoStream : videoStreams) {
                    final String resolution = resolutionOf(videoStream.getHeight(),
                            videoStream.getFramerate(), muxedStream.getName());
                    if (!RESOLUTION_UNKNOWN.equals(resolution)) {
                        return resolution;
                    }
                }
            }
            return resolutionOf(null, null, muxedStream.getName());
        }
        return RESOLUTION_UNKNOWN;
    }

    @NonNull
    private static String resolutionOf(@Nullable final Integer height,
                                       @Nullable final Integer framerate,
                                       @Nullable final String name) {
        if (height != null && height > 0) {
            final String resolution = height + "p";
            return framerate != null && framerate > 30 ? resolution + framerate : resolution;
        }
        return name == null || name.isEmpty() ? RESOLUTION_UNKNOWN : name;
    }

    // endregion: video properties

    /*//////////////////////////////////////////////////////////////////////////
    // Audio properties
    //////////////////////////////////////////////////////////////////////////*/
    // region: audio properties

    /**
     * Get the average bitrate of the given stream, if known.
     *
     * <p>
     * Replaces the removed {@code AudioStream.getAverageBitrate()}, which returned an {@code int}
     * with an {@code UNKNOWN_BITRATE} sentinel: the new API reports a nullable {@link Integer}.
     * </p>
     *
     * @param stream the stream to get the bitrate of
     * @return the average bitrate in kbit/s or {@code null} if it is unknown
     */
    @Nullable
    public static Integer getAverageBitrate(@Nullable final Stream stream) {
        if (stream instanceof BaseAudioStream audioStream) {
            return audioStream.getAverageBitrate();
        } else if (stream instanceof BaseMuxedStream muxedStream) {
            return muxedStream.getAverageBitrate();
        }
        return null;
    }

    /**
     * Get a stable identifier of the audio track the given stream belongs to.
     *
     * <p>
     * The extractor used to provide a service assigned track ID (YouTube's
     * {@code LANGUAGE.TRACKNUM}, e.g. {@code "en.4"}); the stream API refactor removed it without
     * a replacement, so the app derives one from the locale, the track type and the name of the
     * track. Streams for which all three are unknown are reported as {@code null}, which the
     * callers treat as an unknown track.
     * </p>
     *
     * @param stream the stream to get the audio track ID of
     * @return an app-side audio track ID or {@code null} if the track cannot be identified
     */
    @Nullable
    public static String getAudioTrackId(@Nullable final Stream stream) {
        if (!(stream instanceof BaseAudioStream)) {
            return null;
        }
        final Locale locale = getAudioLocale(stream);
        final AudioTrackType trackType = getAudioTrackType(stream);
        final String name = getAudioTrackName(stream);
        if (locale == null && trackType == null && name == null) {
            return null;
        }
        return locale + "|" + trackType + "|" + name;
    }

    /**
     * Get the locale of the given audio stream.
     *
     * @param stream the stream to get the locale of, may be {@code null}
     * @return the locale of the stream or {@code null} if it is unknown
     * @see BaseDemuxedStream#getLocale()
     */
    @Nullable
    public static Locale getAudioLocale(@Nullable final Stream stream) {
        return stream instanceof BaseAudioStream baseAudioStream
                ? baseAudioStream.getLocale() : null;
    }

    /**
     * Get the track type of the given audio stream.
     *
     * @param stream the stream to get the track type of, may be {@code null}
     * @return the track type of the stream or {@code null} if it is unknown
     * @see BaseAudioStream#getTrackType()
     */
    @Nullable
    public static AudioTrackType getAudioTrackType(@Nullable final Stream stream) {
        return stream instanceof BaseAudioStream baseAudioStream
                ? baseAudioStream.getTrackType() : null;
    }

    /**
     * Get the service provided name of the given audio stream.
     *
     * @param stream the stream to get the name of, may be {@code null}
     * @return the name of the stream or {@code null} if there is none
     */
    @Nullable
    public static String getAudioTrackName(@Nullable final Stream stream) {
        return stream instanceof BaseAudioStream baseAudioStream
                ? baseAudioStream.getName() : null;
    }

    // endregion: audio properties

    /*//////////////////////////////////////////////////////////////////////////
    // Subtitles properties
    //////////////////////////////////////////////////////////////////////////*/
    // region: subtitles properties

    /**
     * Get the locale of the given subtitles stream.
     *
     * @param stream the stream to get the locale of, may be {@code null}
     * @return the locale of the stream or {@code null} if it is unknown
     */
    @Nullable
    public static Locale getSubtitlesLocale(@Nullable final Stream stream) {
        return stream instanceof BaseSubtitlesStream baseSubtitlesStream
                ? baseSubtitlesStream.getLocale() : null;
    }

    /**
     * Get the service provided name of the given subtitles stream.
     *
     * @param stream the stream to get the name of, may be {@code null}
     * @return the name of the stream or {@code null} if there is none
     */
    @Nullable
    public static String getSubtitlesName(@Nullable final Stream stream) {
        return stream instanceof BaseSubtitlesStream baseSubtitlesStream
                ? baseSubtitlesStream.getName() : null;
    }

    /**
     * Get the language tag of the given subtitles stream, e.g. {@code "en"} or {@code "pt-BR"}.
     *
     * <p>
     * Replaces the removed {@code SubtitlesStream.getLanguageTag()}.
     * </p>
     *
     * @param stream the subtitles stream to get the language tag of
     * @return the language tag, falling back to the name of the stream, or an empty string if
     * neither is known
     */
    @NonNull
    public static String getLanguageTag(@Nullable final Stream stream) {
        final Locale locale = getSubtitlesLocale(stream);
        if (locale != null) {
            return locale.toLanguageTag();
        }
        final String name = getSubtitlesName(stream);
        return name == null ? "" : name;
    }

    /**
     * Whether the given stream was automatically generated by the service (e.g. auto-generated
     * captions).
     *
     * @param stream the stream to check, may be {@code null}
     * @return whether the stream was automatically generated by the service
     */
    public static boolean isAutomaticallyServiceGenerated(@Nullable final Stream stream) {
        return stream instanceof BaseDemuxedStream baseDemuxedStream
                && Boolean.TRUE.equals(baseDemuxedStream.isAutomaticallyServiceGenerated());
    }

    // endregion: subtitles properties

    /*//////////////////////////////////////////////////////////////////////////
    // Utils
    //////////////////////////////////////////////////////////////////////////*/
    // region: utils

    @NonNull
    private static List<Stream> filterStreams(@Nullable final List<Stream> streams,
                                              @NonNull final Predicate<Stream> predicate) {
        if (streams == null || streams.isEmpty()) {
            return Collections.emptyList();
        }
        final List<Stream> result = new ArrayList<>(streams.size());
        for (final Stream stream : streams) {
            if (stream != null && predicate.test(stream)) {
                result.add(stream);
            }
        }
        return result;
    }

    // endregion: utils
}
