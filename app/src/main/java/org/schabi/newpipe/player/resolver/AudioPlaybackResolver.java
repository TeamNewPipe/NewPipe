package org.schabi.newpipe.player.resolver;

import static org.schabi.newpipe.util.ListHelper.getFilteredAudioStreams;
import static org.schabi.newpipe.util.ListHelper.getPlayableStreams;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.exoplayer2.source.MediaSource;

import org.schabi.newpipe.extractor.services.youtube.stream.YoutubeSabrStream;
import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.extractor.stream.interfaces.Stream;
import org.schabi.newpipe.player.helper.PlayerDataSource;
import org.schabi.newpipe.player.mediaitem.MediaItemTag;
import org.schabi.newpipe.player.mediaitem.StreamInfoTag;
import org.schabi.newpipe.sabr.integration.SabrOfferedFormat;
import org.schabi.newpipe.sabr.integration.SabrPlaybackSelector;
import org.schabi.newpipe.sabr.integration.SabrResolution;
import org.schabi.newpipe.sabr.integration.SabrStreams;
import org.schabi.newpipe.sabr.integration.OkHttpSabrTransport;
import org.schabi.newpipe.util.ListHelper;
import org.schabi.newpipe.util.StreamHelper;

import java.util.List;

public class AudioPlaybackResolver implements PlaybackResolver {
    private static final String TAG = AudioPlaybackResolver.class.getSimpleName();

    @NonNull
    private final Context context;
    @NonNull
    private final PlayerDataSource dataSource;
    @NonNull
    private final SabrPlaybackSelector sabrSelector;
    @Nullable
    private String audioTrack;

    public AudioPlaybackResolver(@NonNull final Context context,
                                 @NonNull final PlayerDataSource dataSource) {
        this.context = context;
        this.dataSource = dataSource;
        this.sabrSelector = new SabrPlaybackSelector(
            context,
            this::buildLegacyMediaSource,
            OkHttpSabrTransport::usingSharedClient
        );
    }

    /**
     * Builds a legacy media source for the given stream, used as the SABR fallback legacy
     * source builder.
     *
     * @param stream   the stream to build a source for
     * @param info     the stream info
     * @param metadata the media item tag
     * @return the legacy media source, or null if it could not be built
     */
    private MediaSource buildLegacyMediaSource(@NonNull final Stream stream,
                                               @NonNull final StreamInfo info,
                                               @NonNull final MediaItemTag metadata) {
        try {
            return PlaybackResolver.buildMediaSource(dataSource, stream, info,
                    PlaybackResolver.cacheKeyOf(info, stream), metadata);
        } catch (final PlaybackResolver.ResolverException e) {
            Log.w(TAG, "Unable to create the legacy source of "
                    + stream.getClass().getSimpleName(), e);
            return null;
        }
    }

    /**
     * Get a media source providing audio. If a service has no separate audio streams we
     * use a video stream as audio source to support audio background playback.
     *
     * @param info of the stream
     * @return the audio source to use or null if none could be found
     */
    @Override
    @Nullable
    public MediaSource resolve(@NonNull final StreamInfo info) {
        final MediaSource liveSource = PlaybackResolver.maybeBuildLiveMediaSource(dataSource, info);
        if (liveSource != null) {
            return liveSource;
        }

        final YoutubeSabrStream sabrStream = SabrStreams.sabrStreamOf(info);
        if (sabrStream != null
                && SabrStreams.applicabilityOf(info, sabrStream)
                == SabrStreams.Applicability.APPLICABLE) {
            final List<SabrOfferedFormat> sabrFormats = SabrStreams.offeredFormats(info);
            final List<Stream> sabrAudioStreams =
                    getFilteredAudioStreams(context, SabrStreams.audioStreams(info, sabrFormats));
            final int audioIndex =
                    ListHelper.getAudioFormatIndex(context, sabrAudioStreams, audioTrack);
            final Stream selectedAudio = getStreamForIndex(audioIndex, sabrAudioStreams);
            final MediaItemTag tag = StreamInfoTag.of(info, sabrAudioStreams, audioIndex);

            final SabrResolution resolution =
                    sabrSelector.selectAudioOnly(info, sabrStream, sabrFormats, selectedAudio, tag);
            if (resolution instanceof SabrResolution.Playing) {
                return ((SabrResolution.Playing) resolution).getMediaSource();
            }
            if (resolution instanceof SabrResolution.Fallback) {
                final List<MediaSource> sources =
                        ((SabrResolution.Fallback) resolution).getMediaSources();
                if (!sources.isEmpty()) {
                    return sources.get(0);
                }
            }
            if (resolution instanceof SabrResolution.Failed) {
                Log.e(TAG, "Unable to play the SABR audio stream and no legacy stream "
                        + "can take over", ((SabrResolution.Failed) resolution).getCause());
                return null;
            }
            // SabrResolution.NotApplicable: fall through to the legacy path below.
        }

        final List<Stream> audioStreams =
                getFilteredAudioStreams(context, StreamHelper.getAudioStreams(info));
        final Stream stream;
        final MediaItemTag tag;

        if (!audioStreams.isEmpty()) {
            final int audioIndex =
                    ListHelper.getAudioFormatIndex(context, audioStreams, audioTrack);
            stream = getStreamForIndex(audioIndex, audioStreams);
            tag = StreamInfoTag.of(info, audioStreams, audioIndex);
        } else {
            final List<Stream> videoStreams =
                    getPlayableStreams(StreamHelper.getVideoStreams(info), info.getServiceId());
            if (!videoStreams.isEmpty()) {
                final int index = ListHelper.getDefaultResolutionIndex(context, videoStreams);
                stream = getStreamForIndex(index, videoStreams);
                tag = StreamInfoTag.of(info);
            } else {
                return null;
            }
        }

        try {
            return PlaybackResolver.buildMediaSource(
                    dataSource, stream, info, PlaybackResolver.cacheKeyOf(info, stream), tag);
        } catch (final ResolverException e) {
            Log.e(TAG, "Unable to create audio source", e);
            return null;
        }
    }

    @Nullable
    Stream getStreamForIndex(final int index, @NonNull final List<? extends Stream> streams) {
        if (index >= 0 && index < streams.size()) {
            return streams.get(index);
        }
        return null;
    }

    @Nullable
    public String getAudioTrack() {
        return audioTrack;
    }

    public void setAudioTrack(@Nullable final String audioLanguage) {
        this.audioTrack = audioLanguage;
    }
}
