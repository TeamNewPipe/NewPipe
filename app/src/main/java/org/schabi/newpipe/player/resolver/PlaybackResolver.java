package org.schabi.newpipe.player.resolver;

import static org.schabi.newpipe.player.helper.PlayerDataSource.LIVE_STREAM_EDGE_GAP_MILLIS;

import android.net.Uri;
import android.util.Log;

import androidx.annotation.Nullable;

import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.source.dash.DashMediaSource;
import com.google.android.exoplayer2.source.dash.manifest.DashManifest;
import com.google.android.exoplayer2.source.dash.manifest.DashManifestParser;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;

import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.services.youtube.dashmanifestcreators.CreationException;
import org.schabi.newpipe.extractor.services.youtube.dashmanifestcreators.YoutubePostLiveStreamDvrDashManifestCreator;
import org.schabi.newpipe.extractor.services.youtube.dashmanifestcreators.YoutubeProgressiveDashManifestCreator;
import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeBaseDemuxedStream;
import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.extractor.stream.StreamType;
import org.schabi.newpipe.extractor.stream.StreamingProtocol;
import org.schabi.newpipe.extractor.stream.interfaces.Stream;
import org.schabi.newpipe.player.helper.PlayerDataSource;
import org.schabi.newpipe.player.mediaitem.MediaItemTag;
import org.schabi.newpipe.player.mediaitem.StreamInfoTag;
import org.schabi.newpipe.util.MediaFormat;
import org.schabi.newpipe.util.StreamHelper;
import org.schabi.newpipe.util.StreamTypeUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;

/**
 * This interface is just a shorthand for {@link Resolver} with {@link StreamInfo} as source and
 * {@link MediaSource} as product. It contains many static methods that can be used by classes
 * implementing this interface, and nothing else.
 */
public interface PlaybackResolver extends Resolver<StreamInfo, MediaSource> {
    String TAG = PlaybackResolver.class.getSimpleName();


    //region Cache key generation
    private static StringBuilder commonCacheKeyOf(final StreamInfo info,
                                                  final Stream stream,
                                                  final boolean resolutionOrBitrateUnknown) {
        // stream info service id
        final StringBuilder cacheKey = new StringBuilder(info.getServiceId());

        // stream info id
        cacheKey.append(" ");
        cacheKey.append(info.getId());

        // stream id (even if unknown)
        cacheKey.append(" ");
        cacheKey.append(Objects.toString(StreamHelper.getId(stream), ""));

        // mediaFormat (if not null)
        final MediaFormat mediaFormat = MediaFormat.fromStream(stream);
        if (mediaFormat != null) {
            cacheKey.append(" ");
            cacheKey.append(mediaFormat.getName());
        }

        // content (only if other information is missing)
        // If the media format and the resolution/bitrate are both missing, then we don't have
        // enough information to distinguish this stream from other streams.
        // So, only in that case, we use the content (i.e. url or manifest) to differentiate
        // between streams.
        // Note that if the content were used even when other information is present, then two
        // streams with the same stats but with different contents (e.g. because the url was
        // refreshed) will be considered different (i.e. with a different cacheKey), making the
        // cache useless.
        if (resolutionOrBitrateUnknown && mediaFormat == null) {
            cacheKey.append(" ");
            cacheKey.append(Objects.hash(StreamHelper.getUri(stream),
                    stream.getStreamingProtocol()));
        }

        return cacheKey;
    }

    /**
     * Builds the cache key of a video (or muxed) stream.
     *
     * <p>
     * A cache key is unique to the features of the provided video stream, and when possible
     * independent of <i>transient</i> parameters (such as the URL of the stream).
     * This ensures that there are no conflicts, but also that the cache is used as much as
     * possible: the same cache should be used for two streams which have the same features but
     * e.g. a different URL, since the URL might have been reloaded in the meantime, but the stream
     * actually referenced by the URL is still the same.
     * </p>
     *
     * @param info        the {@link StreamInfo stream info}, to distinguish between streams with
     *                    the same features but coming from different stream infos
     * @param videoStream the video stream for which the cache key should be created
     * @return a key to be used to store the cache of the provided video stream
     */
    static String cacheKeyOfVideo(final StreamInfo info, final Stream videoStream) {
        final String resolution = StreamHelper.getResolution(videoStream);
        final boolean resolutionUnknown =
                StreamHelper.RESOLUTION_UNKNOWN.equals(resolution);
        final StringBuilder cacheKey = commonCacheKeyOf(info, videoStream, resolutionUnknown);

        // resolution (if known)
        if (!resolutionUnknown) {
            cacheKey.append(" ");
            cacheKey.append(resolution);
        }

        // isVideoOnly
        cacheKey.append(" ");
        cacheKey.append(StreamHelper.isVideoOnly(videoStream));

        return cacheKey.toString();
    }

    /**
     * Builds the cache key of an audio stream.
     *
     * <p>
     * A cache key is unique to the features of the provided audio stream, and when possible
     * independent of <i>transient</i> parameters (such as the URL of the stream).
     * This ensures that there are no conflicts, but also that the cache is used as much as
     * possible: the same cache should be used for two streams which have the same features but
     * e.g. a different URL, since the URL might have been reloaded in the meantime, but the stream
     * actually referenced by the URL is still the same.
     * </p>
     *
     * @param info        the {@link StreamInfo stream info}, to distinguish between streams with
     *                    the same features but coming from different stream infos
     * @param audioStream the audio stream for which the cache key should be created
     * @return a key to be used to store the cache of the provided audio stream
     */
    static String cacheKeyOfAudio(final StreamInfo info, final Stream audioStream) {
        final Integer averageBitrate = StreamHelper.getAverageBitrate(audioStream);
        final boolean averageBitrateUnknown = averageBitrate == null;
        final StringBuilder cacheKey =
                commonCacheKeyOf(info, audioStream, averageBitrateUnknown);

        // averageBitrate (if known)
        if (!averageBitrateUnknown) {
            cacheKey.append(" ");
            cacheKey.append(averageBitrate);
        }

        final String audioTrackId = StreamHelper.getAudioTrackId(audioStream);
        if (audioTrackId != null) {
            cacheKey.append(" ");
            cacheKey.append(audioTrackId);
        }

        final Locale audioLocale = StreamHelper.getAudioLocale(audioStream);
        if (audioLocale != null) {
            cacheKey.append(" ");
            cacheKey.append(audioLocale.getISO3Language());
        }

        return cacheKey.toString();
    }

    /**
     * Use common base type {@link Stream} to handle audio and video streams transparently. For
     * more info see {@link #cacheKeyOfAudio(StreamInfo, Stream)} or
     * {@link #cacheKeyOfVideo(StreamInfo, Stream)}.
     *
     * @param info   the {@link StreamInfo stream info}, to distinguish between streams with
     *               the same features but coming from different stream infos
     * @param stream the stream for which the cache key should be created
     * @return a key to be used to store the cache of the provided {@link Stream}
     */
    static String cacheKeyOf(final StreamInfo info, final Stream stream) {
        if (StreamHelper.isVideo(stream)) {
            return cacheKeyOfVideo(info, stream);
        } else if (StreamHelper.isAudio(stream)) {
            return cacheKeyOfAudio(info, stream);
        } else if (StreamHelper.isMuxed(stream)) {
            // Muxed streams which carry no video track only have audio to cache
            return cacheKeyOfAudio(info, stream);
        }
        return commonCacheKeyOf(info, stream, true).toString();
    }
    //endregion


    //region Live media sources
    @Nullable
    static MediaSource maybeBuildLiveMediaSource(final PlayerDataSource dataSource,
                                                 final StreamInfo info) {
        if (!StreamTypeUtil.isLiveStream(info.getStreamType())) {
            return null;
        }

        try {
            final StreamInfoTag tag = StreamInfoTag.of(info);
            // Prefer DASH over HLS because of an exoPlayer bug that causes the background player to
            // also fetch the video stream even if it is supposed to just fetch the audio stream.
            final String dashManifestUrl =
                    manifestUrlOf(info, StreamingProtocol.DASH);
            if (dashManifestUrl != null) {
                return buildLiveMediaSource(
                        dataSource, dashManifestUrl, C.CONTENT_TYPE_DASH, tag);
            }
            final String hlsManifestUrl =
                    manifestUrlOf(info, StreamingProtocol.HLS);
            if (hlsManifestUrl != null) {
                return buildLiveMediaSource(dataSource, hlsManifestUrl, C.CONTENT_TYPE_HLS, tag);
            }
        } catch (final Exception e) {
            Log.w(TAG, "Error when generating live media source, falling back to standard sources",
                    e);
        }

        return null;
    }

    /**
     * Get the URL of the manifest stream of the given protocol, if the stream info has one.
     *
     * @param info     the stream info to look into
     * @param protocol the wanted streaming protocol
     * @return the URL of the manifest stream or {@code null} if there is none
     */
    @Nullable
    static String manifestUrlOf(final StreamInfo info, final StreamingProtocol protocol) {
        final Stream manifest = StreamHelper.getManifestStream(info, protocol);
        if (manifest == null) {
            return null;
        }
        final String url = StreamHelper.getUri(manifest);
        return url == null || url.isEmpty() ? null : url;
    }

    static MediaSource buildLiveMediaSource(final PlayerDataSource dataSource,
                                            final String sourceUrl,
                                            @C.ContentType final int type,
                                            final MediaItemTag metadata) throws ResolverException {
        final MediaSource.Factory factory;
        switch (type) {
            case C.CONTENT_TYPE_DASH:
                if (metadata.getServiceId() == ServiceList.YouTube.getServiceId()) {
                    factory = dataSource.getLiveYoutubeDashMediaSourceFactory();
                } else {
                    factory = dataSource.getLiveDashMediaSourceFactory();
                }
                break;
            case C.CONTENT_TYPE_HLS:
                factory = dataSource.getLiveHlsMediaSourceFactory();
                break;
            case C.CONTENT_TYPE_OTHER:
            case C.CONTENT_TYPE_RTSP:
            default:
                throw new ResolverException("Unsupported type: " + type);
        }

        return factory.createMediaSource(
                new MediaItem.Builder()
                        .setTag(metadata)
                        .setUri(Uri.parse(sourceUrl))
                        .setLiveConfiguration(
                                new MediaItem.LiveConfiguration.Builder()
                                        .setTargetOffsetMs(LIVE_STREAM_EDGE_GAP_MILLIS)
                                        .build())
                        .build());
    }
    //endregion


    //region Generic media sources
    static MediaSource buildMediaSource(final PlayerDataSource dataSource,
                                        final Stream stream,
                                        final StreamInfo streamInfo,
                                        final String cacheKey,
                                        final MediaItemTag metadata) throws ResolverException {
        if (streamInfo.getService() == ServiceList.YouTube) {
            return createYoutubeMediaSource(stream, streamInfo, dataSource, cacheKey, metadata);
        }

        final StreamingProtocol protocol = stream.getStreamingProtocol();
        switch (protocol) {
            case PROGRESSIVE:
                return buildProgressiveMediaSource(dataSource, stream, cacheKey, metadata);
            case DASH:
                return buildDashMediaSource(dataSource, stream, cacheKey, metadata);
            case HLS:
                return buildHlsMediaSource(dataSource, stream, cacheKey, metadata);
            // Custom protocols (e.g. YouTube's SABR) are not implemented by the app
            case CUSTOM:
            default:
                throw new ResolverException("Unsupported streaming protocol " + protocol
                        + " for stream type " + stream.getClass().getSimpleName());
        }
    }

    private static ProgressiveMediaSource buildProgressiveMediaSource(
            final PlayerDataSource dataSource,
            final Stream stream,
            final String cacheKey,
            final MediaItemTag metadata) throws ResolverException {
        final String url = requireUri(stream);
        return dataSource.getProgressiveMediaSourceFactory().createMediaSource(
                new MediaItem.Builder()
                        .setTag(metadata)
                        .setUri(Uri.parse(url))
                        .setCustomCacheKey(cacheKey)
                        .build());
    }

    private static DashMediaSource buildDashMediaSource(final PlayerDataSource dataSource,
                                                        final Stream stream,
                                                        final String cacheKey,
                                                        final MediaItemTag metadata)
            throws ResolverException {
        final String url = requireUri(stream);
        return dataSource.getDashMediaSourceFactory().createMediaSource(
                new MediaItem.Builder()
                        .setTag(metadata)
                        .setUri(Uri.parse(url))
                        .setCustomCacheKey(cacheKey)
                        .build());
    }

    private static HlsMediaSource buildHlsMediaSource(final PlayerDataSource dataSource,
                                                      final Stream stream,
                                                      final String cacheKey,
                                                      final MediaItemTag metadata)
            throws ResolverException {
        final String url = requireUri(stream);
        return dataSource.getHlsMediaSourceFactory(null).createMediaSource(
                new MediaItem.Builder()
                        .setTag(metadata)
                        .setUri(Uri.parse(url))
                        .setCustomCacheKey(cacheKey)
                        .build());
    }
    //endregion


    //region YouTube media sources
    private static MediaSource createYoutubeMediaSource(final Stream stream,
                                                        final StreamInfo streamInfo,
                                                        final PlayerDataSource dataSource,
                                                        final String cacheKey,
                                                        final MediaItemTag metadata)
            throws ResolverException {
        if (!(StreamHelper.isVideo(stream) || StreamHelper.isAudio(stream)
                || StreamHelper.isMuxed(stream) || StreamHelper.isSubtitles(stream))) {
            throw new ResolverException("Generation of YouTube DASH manifest for "
                    + stream.getClass().getSimpleName() + " is not supported");
        }

        final StreamType streamType = streamInfo.getStreamType();
        if (streamType == StreamType.VIDEO_STREAM) {
            return createYoutubeMediaSourceOfVideoStreamType(dataSource, stream, streamInfo,
                    cacheKey, metadata);
        } else if (streamType == StreamType.POST_LIVE_STREAM) {
            // If the stream type of the stream is a post live stream, it means that the stream is
            // an ended livestream so we need to generate the manifest corresponding to the content
            // (which is the last segment of the stream)
            if (!(stream instanceof YoutubeBaseDemuxedStream)) {
                throw new ResolverException("YouTube post live stream is not a demuxed stream: "
                        + stream.getClass().getSimpleName());
            }

            try {
                final String manifestString = YoutubePostLiveStreamDvrDashManifestCreator
                        .fromPostLiveStreamDvrStreamingUrl(requireUri(stream),
                                (YoutubeBaseDemuxedStream) stream,
                                streamInfo.getDuration());
                return buildYoutubeManualDashMediaSource(dataSource,
                        createDashManifest(manifestString, requireUri(stream)), stream, cacheKey,
                        metadata);
            } catch (final CreationException | IOException | NullPointerException e) {
                throw new ResolverException(
                        "Error when generating the DASH manifest of YouTube ended live stream", e);
            }
        } else {
            throw new ResolverException(
                    "DASH manifest generation of YouTube livestreams is not supported");
        }
    }

    private static MediaSource createYoutubeMediaSourceOfVideoStreamType(
            final PlayerDataSource dataSource,
            final Stream stream,
            final StreamInfo streamInfo,
            final String cacheKey,
            final MediaItemTag metadata) throws ResolverException {
        final StreamingProtocol protocol = stream.getStreamingProtocol();
        switch (protocol) {
            case PROGRESSIVE:
                // Legacy progressive muxed streams (and subtitles, which are handled by
                // VideoPlaybackResolver): play them as they are
                return buildYoutubeProgressiveMediaSource(dataSource, stream, cacheKey, metadata);
            case DASH:
                // Adaptive streams (audio-only or video-only) are single media files: wrap them
                // in a generated DASH manifest so ExoPlayer can handle them properly.
                if (stream instanceof YoutubeBaseDemuxedStream youtubeStream) {
                    final String url = requireUri(stream);
                    try {
                        final String manifestString = YoutubeProgressiveDashManifestCreator
                                .fromProgressiveStreamingUrl(url, youtubeStream,
                                        streamInfo.getDuration());
                        return buildYoutubeManualDashMediaSource(dataSource,
                                createDashManifest(manifestString, url), stream, cacheKey,
                                metadata);
                    } catch (final CreationException | IOException | NullPointerException e) {
                        Log.w(TAG, "Error when generating or parsing DASH manifest of "
                                + "YouTube progressive stream, falling back to a "
                                + "ProgressiveMediaSource.", e);
                        return buildYoutubeProgressiveMediaSource(dataSource, stream, cacheKey,
                                metadata);
                    }
                }
                // Anything else delivered over DASH (e.g. a manifest stream) is played by URL
                return buildDashMediaSource(dataSource, stream, cacheKey, metadata);
            case HLS:
                return dataSource.getYoutubeHlsMediaSourceFactory().createMediaSource(
                        new MediaItem.Builder()
                                .setTag(metadata)
                                .setUri(Uri.parse(requireUri(stream)))
                                .setCustomCacheKey(cacheKey)
                                .build());
            case CUSTOM:
            default:
                throw new ResolverException("Unsupported streaming protocol "
                        + protocol + " for " + stream.getClass().getSimpleName());
        }
    }

    private static DashMediaSource buildYoutubeManualDashMediaSource(
            final PlayerDataSource dataSource,
            final DashManifest dashManifest,
            final Stream stream,
            final String cacheKey,
            final MediaItemTag metadata) {
        return dataSource.getYoutubeDashMediaSourceFactory().createMediaSource(dashManifest,
                new MediaItem.Builder()
                        .setTag(metadata)
                        .setUri(Uri.parse(Objects.requireNonNullElse(
                                StreamHelper.getUri(stream), "")))
                        .setCustomCacheKey(cacheKey)
                        .build());
    }

    private static ProgressiveMediaSource buildYoutubeProgressiveMediaSource(
            final PlayerDataSource dataSource,
            final Stream stream,
            final String cacheKey,
            final MediaItemTag metadata) throws ResolverException {
        final String url = requireUri(stream);
        return dataSource.getYoutubeProgressiveMediaSourceFactory()
                .createMediaSource(new MediaItem.Builder()
                        .setTag(metadata)
                        .setUri(Uri.parse(url))
                        .setCustomCacheKey(cacheKey)
                        .build());
    }
    //endregion


    //region Utils
    private static DashManifest createDashManifest(final String manifestContent,
                                                   final String manifestUrl) throws IOException {
        return new DashManifestParser().parse(manifestUrlToUri(manifestUrl),
                new ByteArrayInputStream(manifestContent.getBytes(StandardCharsets.UTF_8)));
    }

    private static Uri manifestUrlToUri(final String manifestUrl) {
        return Uri.parse(Objects.requireNonNullElse(manifestUrl, ""));
    }

    /**
     * Get the URL the given stream is delivered by.
     *
     * @param stream the stream to get the URL of
     * @return the URL of the stream
     * @throws ResolverException if the stream is not delivered by a usable URI
     */
    private static String requireUri(final Stream stream) throws ResolverException {
        final String url = StreamHelper.getUri(stream);
        throwResolverExceptionIfUrlNullOrEmpty(url);
        return url;
    }

    private static void throwResolverExceptionIfUrlNullOrEmpty(@Nullable final String url)
            throws ResolverException {
        if (url == null) {
            throw new ResolverException("Null stream URL");
        } else if (url.isEmpty()) {
            throw new ResolverException("Empty stream URL");
        }
    }
    //endregion


    //region Resolver exception
    final class ResolverException extends Exception {
        public ResolverException(final String message) {
            super(message);
        }

        public ResolverException(final String message, final Throwable cause) {
            super(message, cause);
        }
    }
    //endregion
}
