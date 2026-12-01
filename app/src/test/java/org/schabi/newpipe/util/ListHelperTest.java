package org.schabi.newpipe.util;

import org.junit.Test;
import org.schabi.newpipe.extractor.stream.AudioTrackType;
import org.schabi.newpipe.extractor.stream.StreamingProtocol;
import org.schabi.newpipe.extractor.stream.deliverysource.uri.HttpDeliverySource;
import org.schabi.newpipe.extractor.stream.deliverysource.uri.UriObject;
import org.schabi.newpipe.extractor.stream.impl.UriAudioStream;
import org.schabi.newpipe.extractor.stream.impl.UriMuxedStream;
import org.schabi.newpipe.extractor.stream.impl.UriVideoStream;
import org.schabi.newpipe.extractor.stream.interfaces.Stream;
import org.schabi.newpipe.extractor.stream.interfaces.base.BaseVideoStream;
import org.schabi.newpipe.extractor.stream.mediaformat.AudioMediaFormat;
import org.schabi.newpipe.extractor.stream.mediaformat.VideoMediaFormat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class ListHelperTest {
    private static final String BEST_RESOLUTION_KEY = "best_resolution";
    private static final List<Stream> AUDIO_STREAMS_TEST_LIST = List.of(
            generateAudioStream("m4a-128-1", MediaFormat.M4A, 128),
            generateAudioStream("webma-192", MediaFormat.WEBMA, 192),
            generateAudioStream("mp3-64", MediaFormat.MP3, 64),
            generateAudioStream("webma-192-2", MediaFormat.WEBMA, 192),
            generateAudioStream("m4a-128-2", MediaFormat.M4A, 128),
            generateAudioStream("mp3-128", MediaFormat.MP3, 128),
            generateAudioStream("webma-64", MediaFormat.WEBMA, 64),
            generateAudioStream("m4a-320", MediaFormat.M4A, 320),
            generateAudioStream("mp3-192", MediaFormat.MP3, 192),
            generateAudioStream("webma-320", MediaFormat.WEBMA, 320));

    private static final List<Stream> AUDIO_TRACKS_TEST_LIST = List.of(
            generateAudioTrack("en.or", Locale.ENGLISH, AudioTrackType.ORIGINAL),
            generateAudioTrack("en.du", Locale.ENGLISH, AudioTrackType.DUBBED),
            generateAudioTrack("en.ds", Locale.ENGLISH, AudioTrackType.DESCRIPTIVE),
            generateAudioTrack("unknown", null, null),
            generateAudioTrack("de.du", Locale.GERMAN, AudioTrackType.DUBBED),
            generateAudioTrack("de.ds", Locale.GERMAN, AudioTrackType.DESCRIPTIVE)
    );

    private static final List<Stream> VIDEO_STREAMS_TEST_LIST = List.of(
            generateVideoStream("mpeg_4-720", MediaFormat.MPEG_4, "720p", false),
            generateVideoStream("v3gpp-240", MediaFormat.v3GPP, "240p", false),
            generateVideoStream("webm-480", MediaFormat.WEBM, "480p", false),
            generateVideoStream("v3gpp-144", MediaFormat.v3GPP, "144p", false),
            generateVideoStream("mpeg_4-360", MediaFormat.MPEG_4, "360p", false),
            generateVideoStream("webm-360", MediaFormat.WEBM, "360p", false));

    private static final List<Stream> VIDEO_ONLY_STREAMS_TEST_LIST = List.of(
            generateVideoStream("mpeg_4-720-1", MediaFormat.MPEG_4, "720p", true),
            generateVideoStream("mpeg_4-720-2", MediaFormat.MPEG_4, "720p", true),
            generateVideoStream("mpeg_4-2160", MediaFormat.MPEG_4, "2160p", true),
            generateVideoStream("mpeg_4-1440_60", MediaFormat.MPEG_4, "1440p60", true),
            generateVideoStream("webm-720_60", MediaFormat.WEBM, "720p60", true),
            generateVideoStream("mpeg_4-2160_60", MediaFormat.MPEG_4, "2160p60", true),
            generateVideoStream("mpeg_4-720_60", MediaFormat.MPEG_4, "720p60", true),
            generateVideoStream("mpeg_4-1080", MediaFormat.MPEG_4, "1080p", true),
            generateVideoStream("mpeg_4-1080_60", MediaFormat.MPEG_4, "1080p60", true));

    @Test
    public void getSortedStreamVideosListTest() {
        List<Stream> result = ListHelper.getSortedStreamVideosList(MediaFormat.MPEG_4, true,
                VIDEO_STREAMS_TEST_LIST, VIDEO_ONLY_STREAMS_TEST_LIST, true, false);

        List<String> expected = List.of("144p", "240p", "360p", "480p", "720p", "720p60",
                "1080p", "1080p60", "1440p60", "2160p", "2160p60");

        assertEquals(expected.size(), result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(StreamHelper.getResolution(result.get(i)), expected.get(i));
            assertEquals(expected.get(i), StreamHelper.getResolution(result.get(i)));
        }

        ////////////////////
        // Reverse Order //
        //////////////////

        result = ListHelper.getSortedStreamVideosList(MediaFormat.MPEG_4, true,
                VIDEO_STREAMS_TEST_LIST, VIDEO_ONLY_STREAMS_TEST_LIST, false, false);
        expected = List.of("2160p60", "2160p", "1440p60", "1080p60", "1080p", "720p60",
                "720p", "480p", "360p", "240p", "144p");
        assertEquals(expected.size(), result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(expected.get(i), StreamHelper.getResolution(result.get(i)));
        }
    }

    @Test
    public void getSortedStreamVideosListWithPreferVideoOnlyStreamsTest() {
        List<Stream> result = ListHelper.getSortedStreamVideosList(MediaFormat.MPEG_4, true,
                null, VIDEO_ONLY_STREAMS_TEST_LIST, true, true);

        List<String> expected =
                List.of("720p", "720p60", "1080p", "1080p60", "1440p60", "2160p", "2160p60");

        assertEquals(expected.size(), result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(expected.get(i), StreamHelper.getResolution(result.get(i)));
            assertTrue(StreamHelper.isVideoOnly(result.get(i)));
        }

        //////////////////////////////////////////////////////////
        // No video only streams -> should return mixed streams //
        //////////////////////////////////////////////////////////

        result = ListHelper.getSortedStreamVideosList(MediaFormat.MPEG_4, true,
                VIDEO_STREAMS_TEST_LIST, null, false, true);
        expected = List.of("720p", "480p", "360p", "240p", "144p");
        assertEquals(expected.size(), result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(expected.get(i), StreamHelper.getResolution(result.get(i)));
            assertFalse(StreamHelper.isVideoOnly(result.get(i)));
        }

        /////////////////////////////////////////////////////////////////
        // Both types of  streams -> should return correct one streams //
        /////////////////////////////////////////////////////////////////

        result = ListHelper.getSortedStreamVideosList(MediaFormat.MPEG_4, true,
                VIDEO_STREAMS_TEST_LIST, VIDEO_ONLY_STREAMS_TEST_LIST, true, true);
        expected = List.of("144p", "240p", "360p", "480p", "720p", "720p60",
                "1080p", "1080p60", "1440p60", "2160p", "2160p60");
        final List<String> expectedVideoOnly =
                List.of("720p", "720p60", "1080p", "1080p60", "1440p60", "2160p", "2160p60");

        assertEquals(expected.size(), result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(expected.get(i), StreamHelper.getResolution(result.get(i)));
            assertEquals(expectedVideoOnly.contains(StreamHelper.getResolution(result.get(i))),
                    StreamHelper.isVideoOnly(result.get(i)));
        }
    }

    @Test
    public void getSortedStreamVideosExceptHighResolutionsTest() {
        ////////////////////////////////////
        // Don't show Higher resolutions //
        //////////////////////////////////

        final List<Stream> result = ListHelper.getSortedStreamVideosList(MediaFormat.MPEG_4,
                false, VIDEO_STREAMS_TEST_LIST, VIDEO_ONLY_STREAMS_TEST_LIST, false, false);
        final List<String> expected = List.of(
                "1080p60", "1080p", "720p60", "720p", "480p", "360p", "240p", "144p");
        assertEquals(expected.size(), result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(expected.get(i), StreamHelper.getResolution(result.get(i)));
        }
    }

    @Test
    public void getDefaultResolutionTest() {
        final List<Stream> testList = new ArrayList<>(List.of(
                generateVideoStream("mpeg_4-720", MediaFormat.MPEG_4, "720p", false),
                generateVideoStream("v3gpp-240", MediaFormat.v3GPP, "240p", false),
                generateVideoStream("webm-480",  MediaFormat.WEBM, "480p", false),
                generateVideoStream("webm-240", MediaFormat.WEBM, "240p", false),
                generateVideoStream("mpeg_4-240", MediaFormat.MPEG_4, "240p", false),
                generateVideoStream("webm-144", MediaFormat.WEBM, "144p", false),
                generateVideoStream("mpeg_4-360", MediaFormat.MPEG_4, "360p", false),
                generateVideoStream("webm-360", MediaFormat.WEBM, "360p", false)));
        Stream result = testList.get(ListHelper.getDefaultResolutionIndex(
                "720p", BEST_RESOLUTION_KEY, MediaFormat.MPEG_4, testList));
        assertEquals("720p", StreamHelper.getResolution(result));
        assertEquals(MediaFormat.MPEG_4, MediaFormat.fromStream(result));

        // Have resolution and the format
        result = testList.get(ListHelper.getDefaultResolutionIndex(
                "480p", BEST_RESOLUTION_KEY, MediaFormat.WEBM, testList));
        assertEquals("480p", StreamHelper.getResolution(result));
        assertEquals(MediaFormat.WEBM, MediaFormat.fromStream(result));

        // Have resolution but not the format
        result = testList.get(ListHelper.getDefaultResolutionIndex(
                "480p", BEST_RESOLUTION_KEY, MediaFormat.MPEG_4, testList));
        assertEquals("480p", StreamHelper.getResolution(result));
        assertEquals(MediaFormat.WEBM, MediaFormat.fromStream(result));

        // Have resolution and the format
        result = testList.get(ListHelper.getDefaultResolutionIndex(
                "240p", BEST_RESOLUTION_KEY, MediaFormat.WEBM, testList));
        assertEquals("240p", StreamHelper.getResolution(result));
        assertEquals(MediaFormat.WEBM, MediaFormat.fromStream(result));

        // The best resolution
        result = testList.get(ListHelper.getDefaultResolutionIndex(
                BEST_RESOLUTION_KEY, BEST_RESOLUTION_KEY, MediaFormat.WEBM, testList));
        assertEquals("720p", StreamHelper.getResolution(result));
        assertEquals(MediaFormat.MPEG_4, MediaFormat.fromStream(result));

        // Doesn't have the 60fps variant and format
        result = testList.get(ListHelper.getDefaultResolutionIndex(
                "720p60", BEST_RESOLUTION_KEY, MediaFormat.WEBM, testList));
        assertEquals("720p", StreamHelper.getResolution(result));
        assertEquals(MediaFormat.MPEG_4, MediaFormat.fromStream(result));

        // Doesn't have the 60fps variant
        result = testList.get(ListHelper.getDefaultResolutionIndex(
                "480p60", BEST_RESOLUTION_KEY, MediaFormat.WEBM, testList));
        assertEquals("480p", StreamHelper.getResolution(result));
        assertEquals(MediaFormat.WEBM, MediaFormat.fromStream(result));

        // Doesn't have the resolution, will return the best one
        result = testList.get(ListHelper.getDefaultResolutionIndex(
                "2160p60", BEST_RESOLUTION_KEY, MediaFormat.WEBM, testList));
        assertEquals("720p", StreamHelper.getResolution(result));
        assertEquals(MediaFormat.MPEG_4, MediaFormat.fromStream(result));
    }

    @Test
    public void getHighestQualityAudioFormatTest() {
        Comparator<Stream> cmp = ListHelper.getAudioFormatComparator(MediaFormat.M4A, false);
        Stream stream = AUDIO_STREAMS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                        AUDIO_STREAMS_TEST_LIST, cmp));
        assertEquals(Integer.valueOf(320), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.M4A, MediaFormat.fromStream(stream));

        cmp = ListHelper.getAudioFormatComparator(MediaFormat.WEBMA, false);
        stream = AUDIO_STREAMS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_STREAMS_TEST_LIST, cmp));
        assertEquals(Integer.valueOf(320), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.WEBMA, MediaFormat.fromStream(stream));

        cmp = ListHelper.getAudioFormatComparator(MediaFormat.MP3, false);
        stream = AUDIO_STREAMS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_STREAMS_TEST_LIST, cmp));
        assertEquals(Integer.valueOf(192), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.MP3, MediaFormat.fromStream(stream));
    }

    @Test
    public void getHighestQualityAudioFormatPreferredAbsent() {
        final Comparator<Stream> cmp =
                ListHelper.getAudioFormatComparator(MediaFormat.MP3, false);

        //////////////////////////////////////////
        // Doesn't contain the preferred format //
        ////////////////////////////////////////

        List<Stream> testList = List.of(
                generateAudioStream("m4a-128", MediaFormat.M4A, 128),
                generateAudioStream("webma-192", MediaFormat.WEBMA, 192));
        // List doesn't contains this format
        // It should fallback to the highest bitrate audio no matter what format it is
        Stream stream = testList.get(ListHelper.getAudioIndexByHighestRank(testList, cmp));
        assertEquals(Integer.valueOf(192), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.WEBMA, MediaFormat.fromStream(stream));

        ////////////////////////////////////////////////////////
        // Multiple not-preferred-formats and equal bitrates //
        //////////////////////////////////////////////////////

        testList = new ArrayList<>(List.of(
                generateAudioStream("webma-192-1", MediaFormat.WEBMA, 192),
                generateAudioStream("m4a-192-1", MediaFormat.M4A, 192),
                generateAudioStream("webma-192-2", MediaFormat.WEBMA, 192),
                generateAudioStream("m4a-192-2", MediaFormat.M4A, 192),
                generateAudioStream("webma-192-3", MediaFormat.WEBMA, 192),
                generateAudioStream("m4a-192-3", MediaFormat.M4A, 192),
                generateAudioStream("webma-192-4", MediaFormat.WEBMA, 192)));
        // List doesn't contains this format, it should fallback to the highest bitrate audio and
        // the highest quality format.
        stream =
                testList.get(ListHelper.getAudioIndexByHighestRank(testList, cmp));
        assertEquals(Integer.valueOf(192), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.M4A, MediaFormat.fromStream(stream));

        // Adding a new format and bitrate. Adding another stream will have no impact since
        // it's not a preferred format.
        testList.add(generateAudioStream("webma-192-5", MediaFormat.WEBMA, 192));
        stream =
                testList.get(ListHelper.getAudioIndexByHighestRank(testList, cmp));
        assertEquals(Integer.valueOf(192), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.M4A, MediaFormat.fromStream(stream));
    }

    @Test
    public void getHighestQualityAudioNull() {
        final Comparator<Stream> cmp = ListHelper.getAudioFormatComparator(null, false);
        assertEquals(-1, ListHelper.getAudioIndexByHighestRank(null, cmp));
        assertEquals(-1, ListHelper.getAudioIndexByHighestRank(new ArrayList<>(), cmp));
    }

    @Test
    public void getLowestQualityAudioFormatTest() {
        Comparator<Stream> cmp = ListHelper.getAudioFormatComparator(MediaFormat.M4A, true);
        Stream stream = AUDIO_STREAMS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_STREAMS_TEST_LIST, cmp));
        assertEquals(Integer.valueOf(128), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.M4A, MediaFormat.fromStream(stream));

        cmp = ListHelper.getAudioFormatComparator(MediaFormat.WEBMA, true);
        stream = AUDIO_STREAMS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_STREAMS_TEST_LIST, cmp));
        assertEquals(Integer.valueOf(64), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.WEBMA, MediaFormat.fromStream(stream));

        cmp = ListHelper.getAudioFormatComparator(MediaFormat.MP3, true);
        stream = AUDIO_STREAMS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_STREAMS_TEST_LIST, cmp));
        assertEquals(Integer.valueOf(64), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.MP3, MediaFormat.fromStream(stream));
    }

    @Test
    public void getLowestQualityAudioFormatPreferredAbsent() {
        Comparator<Stream> cmp = ListHelper.getAudioFormatComparator(MediaFormat.MP3, true);

        //////////////////////////////////////////
        // Doesn't contain the preferred format //
        ////////////////////////////////////////

        List<Stream> testList = new ArrayList<>(List.of(
                generateAudioStream("m4a-128", MediaFormat.M4A, 128),
                generateAudioStream("webma-192-1", MediaFormat.WEBMA, 192)));
        // List doesn't contains this format
        // It should fallback to the most compact audio no matter what format it is.
        Stream stream = testList.get(ListHelper.getAudioIndexByHighestRank(testList, cmp));
        assertEquals(Integer.valueOf(128), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.M4A, MediaFormat.fromStream(stream));

        // WEBMA is more compact than M4A
        testList.add(generateAudioStream("webma-192-2", MediaFormat.WEBMA, 128));
        stream = testList.get(ListHelper.getAudioIndexByHighestRank(testList, cmp));
        assertEquals(Integer.valueOf(128), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.WEBMA, MediaFormat.fromStream(stream));

        ////////////////////////////////////////////////////////
        // Multiple not-preferred-formats and equal bitrates //
        //////////////////////////////////////////////////////

        testList = new ArrayList<>(List.of(
                generateAudioStream("webma-192-1", MediaFormat.WEBMA, 192),
                generateAudioStream("m4a-192-1",   MediaFormat.M4A, 192),
                generateAudioStream("webma-256", MediaFormat.WEBMA, 256),
                generateAudioStream("m4a-192-2", MediaFormat.M4A, 192),
                generateAudioStream("webma-192-2", MediaFormat.WEBMA, 192),
                generateAudioStream("m4a-192-3", MediaFormat.M4A, 192)));
        // List doesn't contain this format
        // It should fallback to the most compact audio no matter what format it is.
        stream = testList.get(
                ListHelper.getAudioIndexByHighestRank(testList, cmp));
        assertEquals(Integer.valueOf(192), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.WEBMA, MediaFormat.fromStream(stream));

        // Should be same as above
        cmp = ListHelper.getAudioFormatComparator(null, true);
        stream = testList.get(
                ListHelper.getAudioIndexByHighestRank(testList, cmp));
        assertEquals(Integer.valueOf(192), StreamHelper.getAverageBitrate(stream));
        assertEquals(MediaFormat.WEBMA, MediaFormat.fromStream(stream));
    }

    @Test
    public void getLowestQualityAudioNull() {
        final Comparator<Stream> cmp = ListHelper.getAudioFormatComparator(null, false);
        assertEquals(-1, ListHelper.getAudioIndexByHighestRank(null, cmp));
        assertEquals(-1, ListHelper.getAudioIndexByHighestRank(new ArrayList<>(), cmp));
    }

    @Test
    public void getAudioTrack() {
        // English language
        Comparator<Stream> cmp =
                ListHelper.getAudioTrackComparator(Locale.ENGLISH, false, false);
        Stream stream = AUDIO_TRACKS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_TRACKS_TEST_LIST, cmp));
        assertEquals("en.or", StreamHelper.getId(stream));

        // German language
        cmp = ListHelper.getAudioTrackComparator(Locale.GERMAN, false, false);
        stream = AUDIO_TRACKS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_TRACKS_TEST_LIST, cmp));
        assertEquals("de.du", StreamHelper.getId(stream));

        // German language, but prefer original
        cmp = ListHelper.getAudioTrackComparator(Locale.GERMAN, true, false);
        stream = AUDIO_TRACKS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_TRACKS_TEST_LIST, cmp));
        assertEquals("en.or", StreamHelper.getId(stream));

        // Prefer descriptive audio
        cmp = ListHelper.getAudioTrackComparator(Locale.ENGLISH, false, true);
        stream = AUDIO_TRACKS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_TRACKS_TEST_LIST, cmp));
        assertEquals("en.ds", StreamHelper.getId(stream));

        // Japanese language, fall back to original
        cmp = ListHelper.getAudioTrackComparator(Locale.JAPANESE, true, false);
        stream = AUDIO_TRACKS_TEST_LIST.get(ListHelper.getAudioIndexByHighestRank(
                AUDIO_TRACKS_TEST_LIST, cmp));
        assertEquals("en.or", StreamHelper.getId(stream));
    }

    @Test
    public void getVideoDefaultStreamIndexCombinations() {
        final List<Stream> testList = List.of(
                generateVideoStream("mpeg_4-1080", MediaFormat.MPEG_4, "1080p",  false),
                generateVideoStream("mpeg_4-720_60", MediaFormat.MPEG_4, "720p60", false),
                generateVideoStream("mpeg_4-720", MediaFormat.MPEG_4, "720p",   false),
                generateVideoStream("webm-480", MediaFormat.WEBM, "480p",   false),
                generateVideoStream("mpeg_4-360", MediaFormat.MPEG_4, "360p",   false),
                generateVideoStream("webm-360", MediaFormat.WEBM, "360p",   false),
                generateVideoStream("v3gpp-240_60", MediaFormat.v3GPP, "240p60", false),
                generateVideoStream("webm-144", MediaFormat.WEBM, "144p",   false));

        // exact matches
        assertEquals(1, ListHelper.getVideoStreamIndex("720p60", MediaFormat.MPEG_4, testList));
        assertEquals(2, ListHelper.getVideoStreamIndex("720p", MediaFormat.MPEG_4, testList));

        // match but not refresh
        assertEquals(0, ListHelper.getVideoStreamIndex("1080p60", MediaFormat.MPEG_4, testList));
        assertEquals(6, ListHelper.getVideoStreamIndex("240p", MediaFormat.v3GPP, testList));

        // match but not format
        assertEquals(1, ListHelper.getVideoStreamIndex("720p60", MediaFormat.WEBM, testList));
        assertEquals(2, ListHelper.getVideoStreamIndex("720p", MediaFormat.WEBM, testList));
        assertEquals(1, ListHelper.getVideoStreamIndex("720p60", null, testList));
        assertEquals(2, ListHelper.getVideoStreamIndex("720p", null, testList));

        // match but not format and not refresh
        assertEquals(0, ListHelper.getVideoStreamIndex("1080p60", MediaFormat.WEBM, testList));
        assertEquals(6, ListHelper.getVideoStreamIndex("240p", MediaFormat.WEBM, testList));
        assertEquals(0, ListHelper.getVideoStreamIndex("1080p60", null, testList));
        assertEquals(6, ListHelper.getVideoStreamIndex("240p", null, testList));

        // match closest lower resolution
        assertEquals(7, ListHelper.getVideoStreamIndex("200p", MediaFormat.WEBM, testList));
        assertEquals(7, ListHelper.getVideoStreamIndex("200p60", MediaFormat.WEBM, testList));
        assertEquals(7, ListHelper.getVideoStreamIndex("200p", MediaFormat.MPEG_4, testList));
        assertEquals(7, ListHelper.getVideoStreamIndex("200p60", MediaFormat.MPEG_4, testList));
        assertEquals(7, ListHelper.getVideoStreamIndex("200p", null, testList));
        assertEquals(7, ListHelper.getVideoStreamIndex("200p60", null, testList));

        // Can't find a match
        assertEquals(-1, ListHelper.getVideoStreamIndex("100p", null, testList));
    }

    /*//////////////////////////////////////////////////////////////////////////
    // Stream fixtures
    //////////////////////////////////////////////////////////////////////////*/

    @NonNull
    private static HttpDeliverySource deliverySourceOf(@NonNull final String id) {
        return new HttpDeliverySource(
                new UriObject("https://example.invalid/" + id,
                        UriObject.EXPIRATION_TIMESTAMP_UNKNOWN, null),
                List.of(), Map.of(), HttpDeliverySource.HttpMethod.GET, null);
    }

    @Nullable
    private static AudioMediaFormat audioMediaFormatOf(@Nullable final MediaFormat mediaFormat) {
        if (mediaFormat == null) {
            return null;
        }
        switch (mediaFormat) {
            case M4A:
                return AudioMediaFormat.M4A;
            case MP3:
                return AudioMediaFormat.MP3;
            case WEBMA:
            case WEBMA_OPUS:
                return AudioMediaFormat.WEBM;
            default:
                return null;
        }
    }

    @Nullable
    private static VideoMediaFormat videoMediaFormatOf(@Nullable final MediaFormat mediaFormat) {
        if (mediaFormat == null) {
            return null;
        }
        switch (mediaFormat) {
            case MPEG_4:
                return VideoMediaFormat.MP4;
            case v3GPP:
                return VideoMediaFormat.THREE_GPP;
            case WEBM:
                return VideoMediaFormat.WEBM;
            default:
                return null;
        }
    }

    /**
     * Build an audio-only stream. The bitrate and the format are the only two features the audio
     * comparators under test look at.
     *
     * @param id            the service assigned ID of the stream
     * @param mediaFormat   the container of the stream
     * @param averageBitrate the average bitrate of the stream, in kbit/s
     * @return the generated stream
     */
    @NonNull
    private static Stream generateAudioStream(@NonNull final String id,
                                              @Nullable final MediaFormat mediaFormat,
                                              final int averageBitrate) {
        final AudioMediaFormat audioMediaFormat = audioMediaFormatOf(mediaFormat);
        if (audioMediaFormat == null) {
            throw new IllegalArgumentException("Unsupported audio media format: " + mediaFormat);
        }
        return new UriAudioStream(id, null, null, null, audioMediaFormat, averageBitrate,
                null, null, null, null, null, deliverySourceOf(id),
                StreamingProtocol.PROGRESSIVE);
    }

    /**
     * Build an audio track carrying the locale and the track type the audio track comparator
     * ranks on. The service assigned track ID does not exist anymore, so the fixture only sets
     * the two properties which are still reported by the extractor.
     *
     * @param id       the service assigned ID of the stream
     * @param locale   the locale of the audio track, or {@code null} if it is unknown
     * @param trackType the type of the audio track, or {@code null} if it is unknown
     * @return the generated audio track
     */
    private static Stream generateAudioTrack(
            @NonNull final String id,
            @Nullable final Locale locale,
            @Nullable final AudioTrackType trackType) {
        return new UriAudioStream(id, null, locale, null, AudioMediaFormat.M4A, 128,
                null, null, trackType, null, null, deliverySourceOf(id),
                StreamingProtocol.PROGRESSIVE);
    }

    /**
     * Build a video stream.
     *
     * <p>A video stream which is <i>not</i> video-only carries its audio track, which in the
     * stream API refactor means it is a muxed stream: {@link StreamHelper#isVideoOnly(Stream)}
     * only reports {@code true} for demuxed video tracks.</p>
     *
     * @param id            the service assigned ID of the stream
     * @param mediaFormat   the container of the stream
     * @param resolution    the resolution label the fixture is asserted on
     * @param isVideoOnly   whether the stream carries an audio track
     * @return the generated stream
     */
    @NonNull
    private static Stream generateVideoStream(@NonNull final String id,
                                              @Nullable final MediaFormat mediaFormat,
                                              @NonNull final String resolution,
                                              final boolean isVideoOnly) {
        final VideoMediaFormat videoMediaFormat = videoMediaFormatOf(mediaFormat);
        if (videoMediaFormat == null) {
            throw new IllegalArgumentException("Unsupported video media format: " + mediaFormat);
        }

        final UriVideoStream videoTrack = new UriVideoStream(id + "-track", null, null, null,
                videoMediaFormat, BaseVideoStream.ProjectionType.RECTANGULAR, null,
                null, null, null, null, null, deliverySourceOf(id),
                StreamingProtocol.PROGRESSIVE);

        if (isVideoOnly) {
            // The resolution label is reported as the name of the stream, since the fixture does
            // not model a height nor a frame rate.
            return new UriVideoStream(id, resolution, null, null, videoMediaFormat,
                    BaseVideoStream.ProjectionType.RECTANGULAR, null, null, null, null, null,
                    null, deliverySourceOf(id), StreamingProtocol.PROGRESSIVE);
        }

        return new UriMuxedStream(id, resolution, null, List.<BaseVideoStream>of(videoTrack),
                null, null, null, deliverySourceOf(id), StreamingProtocol.PROGRESSIVE);
    }
}
