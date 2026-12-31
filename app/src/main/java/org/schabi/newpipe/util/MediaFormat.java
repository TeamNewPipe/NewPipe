// SPDX-FileCopyrightText: 2015 Adam Howawrd <achdisposable1@gmail.com>
// SPDX-FileCopyrightText: 2015 Christian Schabesberger <chris.schabesberger@mailbox.org>
// SPDX-FileCopyrightText: 2015 - 2024 NewPipe Extractor contributors
// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.schabi.newpipe.extractor.stream.interfaces.Stream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseAudioStream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseMuxedStream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseSubtitlesStream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseVideoStream;
import org.schabi.newpipe.extractor.stream.mediaformat.AudioMediaFormat;
import org.schabi.newpipe.extractor.stream.mediaformat.SubtitlesMediaFormat;
import org.schabi.newpipe.extractor.stream.mediaformat.VideoMediaFormat;

import java.util.Arrays;
import java.util.List;

/**
 * Static data about the media formats supported by NewPipe, e.g. MIME type, suffix and
 * display name.
 *
 * <p>
 * The extractor used to expose an equivalent enum
 * ({@code org.schabi.newpipe.extractor.MediaFormat})
 * which was removed by the stream API refactor: formats are now reported per media kind as
 * {@link VideoMediaFormat}, {@link AudioMediaFormat} and {@link SubtitlesMediaFormat}, and those
 * only carry a MIME type and suffixes — the human-readable names, the ID based lookups and the
 * suffix/MIME based lookups the app relies on are gone. This enum mirrors the old table so the
 * app can keep a single format type for ranking, display and download naming, and converts the
 * per-kind extractor formats into it via {@link #fromStream(Stream)}.
 * </p>
 */
@SuppressWarnings("MethodParamPad") // we want the media format table below to be aligned
public enum MediaFormat {
    // @formatter:off
    // video and audio combined formats
    //         id     name         suffix  mimeType
    MPEG_4    (0x0,   "MPEG-4",    "mp4",  "video/mp4"),
    v3GPP     (0x10,  "3GPP",      "3gp",  "video/3gpp"),
    WEBM      (0x20,  "WebM",      "webm", "video/webm"),
    // audio formats
    M4A       (0x100, "m4a",       "m4a",  "audio/mp4"),
    WEBMA     (0x200, "WebM",      "webm", "audio/webm"),
    WEBMA_OPUS(0x200, "WebM Opus", "webm", "audio/webm"),
    MP3       (0x300, "MP3",       "mp3",  "audio/mpeg"),
    OPUS      (0x400, "opus",      "opus", "audio/opus"),
    OGG       (0x500, "ogg",       "ogg",  "audio/ogg"),
    AIFF      (0x600, "AIFF",      "aiff", "audio/aiff"),
    WAV       (0x700, "WAV",       "wav",  "audio/wav"),
    FLAC      (0x800, "FLAC",      "flac", "audio/flac"),
    ALAC      (0x900, "ALAC",      "alac", "audio/alac"),
    // subtitles formats
    VTT        (0x1000, "WebVTT",                     "vtt",  "text/vtt"),
    TTML       (0x2000, "Timed Text Markup Language", "ttml", "application/ttml+xml"),
    TRANSCRIPT1(0x3000, "TranScript v1",              "srv1", "text/xml"),
    TRANSCRIPT2(0x4000, "TranScript v2",              "srv2", "text/xml"),
    TRANSCRIPT3(0x5000, "TranScript v3",              "srv3", "text/xml"),
    SRT        (0x6000, "SubRip file format",         "srt",  "text/srt"),
    TEXT_MP4   (0x7000, "MP4",                        "mp4",  "text/mp4");
    // @formatter:on

    public final int id;
    public final String name;
    public final String suffix;
    public final String mimeType;

    MediaFormat(final int id, final String name, final String suffix, final String mimeType) {
        this.id = id;
        this.name = name;
        this.suffix = suffix;
        this.mimeType = mimeType;
    }

    /**
     * Get the name of the format.
     *
     * @return the name of the format
     */
    @NonNull
    public String getName() {
        return name;
    }

    /**
     * Get the filename extension.
     *
     * @return the filename extension
     */
    @NonNull
    public String getSuffix() {
        return suffix;
    }

    /**
     * Get the MIME type.
     *
     * @return the MIME type
     */
    @NonNull
    public String getMimeType() {
        return mimeType;
    }

    /**
     * Get the first media format that has the given suffix/file extension.
     *
     * @param suffix the suffix/file extension to search for
     * @return the matching {@link MediaFormat} or {@code null} if no associated format is found
     */
    @Nullable
    public static MediaFormat getFromSuffix(final String suffix) {
        return Arrays.stream(MediaFormat.values())
                .filter(mediaFormat -> mediaFormat.suffix.equals(suffix))
                .findFirst()
                .orElse(null);
    }

    /**
     * Get all media formats which have the given MIME type.
     *
     * @param mimeType the MIME type to search for
     * @return a modifiable {@link List} which contains the {@link MediaFormat}s that have the
     * given MIME type
     */
    @NonNull
    public static List<MediaFormat> getAllFromMimeType(final String mimeType) {
        return Arrays.stream(MediaFormat.values())
                .filter(mediaFormat -> mediaFormat.mimeType.equals(mimeType))
                .toList();
    }

    /**
     * Convert a {@link VideoMediaFormat} reported by the extractor into its app-side equivalent.
     *
     * @param format the video media format or {@code null}
     * @return the corresponding {@link MediaFormat} or {@code null} if there is none
     */
    @Nullable
    public static MediaFormat from(@Nullable final VideoMediaFormat format) {
        if (format == null) {
            return null;
        }
        switch (format) {
            case MP4:
                return MPEG_4;
            case WEBM:
                return WEBM;
            case THREE_GPP:
                return v3GPP;
            default:
                return null;
        }
    }

    /**
     * Convert an {@link AudioMediaFormat} reported by the extractor into its app-side equivalent.
     *
     * <p>
     * {@link AudioMediaFormat#WEBM} covers both the old {@link #WEBMA} and {@link #WEBMA_OPUS}
     * constants, which the extractor no longer distinguishes; {@link #WEBMA} is used as the
     * fallback. Use {@link #fromStream(Stream)} when the codec of the stream is known, so a WebM
     * audio track can be reported as {@link #WEBMA_OPUS} again.
     * </p>
     *
     * @param format the audio media format or {@code null}
     * @return the corresponding {@link MediaFormat} or {@code null} if there is none
     */
    @Nullable
    public static MediaFormat from(@Nullable final AudioMediaFormat format) {
        if (format == null) {
            return null;
        }
        switch (format) {
            case M4A:
                return M4A;
            case MP3:
                return MP3;
            case WEBM:
                return WEBMA;
            case OPUS:
                return OPUS;
            case OGG:
                return OGG;
            case AIFF:
                return AIFF;
            case WAV:
                return WAV;
            case FLAC:
                return FLAC;
            case ALAC:
                return ALAC;
            default:
                return null;
        }
    }

    /**
     * Convert a {@link SubtitlesMediaFormat} reported by the extractor into its app-side
     * equivalent.
     *
     * @param format the subtitles media format or {@code null}
     * @return the corresponding {@link MediaFormat} or {@code null} if there is none
     */
    @Nullable
    public static MediaFormat from(@Nullable final SubtitlesMediaFormat format) {
        if (format == null) {
            return null;
        }
        switch (format) {
            case WEBVTT:
                return VTT;
            case TTML:
                return TTML;
            case SRT:
                return SRT;
            case TRANSCRIPT1:
                return TRANSCRIPT1;
            case TRANSCRIPT2:
                return TRANSCRIPT2;
            case TRANSCRIPT3:
                return TRANSCRIPT3;
            case MP4:
                return TEXT_MP4;
            default:
                return null;
        }
    }

    /**
     * Get the app-side format of the given stream, no matter its media kind.
     *
     * <p>
     * For muxed streams, the format of their first video track is used (falling back to their
     * audio track), which matches the container of the muxed file.
     * </p>
     *
     * @param stream the stream to get the format of
     * @return the {@link MediaFormat} of the stream or {@code null} if the stream has no known
     * format (for instance because it is not a media track)
     */
    @Nullable
    public static MediaFormat fromStream(@Nullable final Stream stream) {
        if (stream instanceof BaseAudioStream audioStream) {
            return fromAudioStream(audioStream);
        } else if (stream instanceof BaseVideoStream videoStream) {
            return from(videoStream.getMediaFormat());
        } else if (stream instanceof BaseSubtitlesStream subtitlesStream) {
            return from(subtitlesStream.getMediaFormat());
        } else if (stream instanceof BaseMuxedStream muxedStream) {
            final List<? extends BaseVideoStream> videoStreams =
                    muxedStream.getDemuxedVideoStreams();
            if (videoStreams != null) {
                for (final BaseVideoStream videoStream : videoStreams) {
                    final MediaFormat format = from(videoStream.getMediaFormat());
                    if (format != null) {
                        return format;
                    }
                }
            }
            final List<? extends BaseAudioStream> audioStreams =
                    muxedStream.getDemuxedAudioStreams();
            if (audioStreams != null && !audioStreams.isEmpty()) {
                return fromAudioStream(audioStreams.get(0));
            }
            return null;
        }
        return null;
    }

    /**
     * Get the app-side format of an audio track, distinguishing Opus in WebM from Vorbis in WebM
     * through the codec of the track when it is known.
     *
     * @param audioStream the audio track to get the format of
     * @return the {@link MediaFormat} of the track or {@code null} if it has no known format
     */
    @Nullable
    private static MediaFormat fromAudioStream(@NonNull final BaseAudioStream audioStream) {
        final MediaFormat format = from(audioStream.getMediaFormat());
        if (format == WEBMA && "opus".equalsIgnoreCase(audioStream.getCodec())) {
            // The extractor reports Opus in WebM as AudioMediaFormat.WEBM, which the old API
            // distinguished from Vorbis in WebM
            return WEBMA_OPUS;
        }
        return format;
    }
}
