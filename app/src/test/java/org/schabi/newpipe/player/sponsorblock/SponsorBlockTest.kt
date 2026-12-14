/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package org.schabi.newpipe.player.sponsorblock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SponsorBlockTest {

    // region SponsorBlockApiClient: hash prefix & URL building

    @Test
    fun sha256HashPrefix_isFirstFiveHexChars() {
        // SHA-256("dQw4w9WgXcQ") = 5f6b0... (verified with an independent tool)
        assertEquals("5f6b0", SponsorBlockApiClient.sha256HashPrefix("dQw4w9WgXcQ"))
        assertEquals(5, SponsorBlockApiClient.sha256HashPrefix("abc123XYZ").length)
    }

    @Test
    fun buildHashPrefixUrl_containsPrefixCategoriesAndSkipAction() {
        val url = SponsorBlockApiClient.buildHashPrefixUrl(
            "https://sponsor.ajay.app/",
            "dQw4w9WgXcQ",
            setOf("sponsor", "intro")
        )
        assertTrue(url.startsWith("https://sponsor.ajay.app/api/skipSegments/5f6b0?"))
        assertTrue(url.contains("service=YouTube"))
        // URL-encoded JSON arrays decode back to the expected payloads.
        val query = url.substringAfter('?')
        val params = query.split('&').associate {
            it.substringBefore('=') to java.net.URLDecoder.decode(
                it.substringAfter('='),
                "UTF-8"
            )
        }
        assertEquals("[\"sponsor\",\"intro\"]", params["categories"])
        assertEquals("[\"skip\"]", params["actionTypes"])
    }

    // endregion

    // region SponsorBlockApiClient: response parsing

    private val fixtureJson = """
        [
          {
            "videoID": "dQw4w9WgXcQ",
            "segments": [
              {
                "segment": [90.5, 120.25],
                "UUID": "uuid-interaction",
                "category": "interaction",
                "actionType": "skip",
                "videoDuration": 200.0,
                "votes": 5,
                "locked": 0,
                "description": ""
              },
              {
                "segment": [10, 30],
                "UUID": "uuid-sponsor",
                "category": "sponsor",
                "actionType": "skip",
                "videoDuration": 200.0,
                "votes": 42,
                "locked": 1,
                "description": "ad read"
              },
              {
                "segment": [50, 60],
                "UUID": "uuid-mute",
                "category": "sponsor",
                "actionType": "mute",
                "videoDuration": 200.0,
                "votes": 1,
                "locked": 0,
                "description": ""
              },
              {
                "segment": [70, 80],
                "UUID": "uuid-unknown",
                "category": "something_new",
                "actionType": "skip",
                "videoDuration": 200.0,
                "votes": 0,
                "locked": false,
                "description": ""
              }
            ]
          },
          {
            "videoID": "anotherVideo1",
            "segments": [
              {
                "segment": [0, 15],
                "UUID": "uuid-other-video",
                "category": "intro",
                "actionType": "skip",
                "videoDuration": 100.0,
                "votes": 3,
                "locked": 0,
                "description": ""
              }
            ]
          }
        ]
    """.trimIndent()

    @Test
    fun parseResponse_filtersByVideoIdSortsAndSkipsNonSkipActions() {
        val segments = SponsorBlockApiClient.parseResponse(fixtureJson, "dQw4w9WgXcQ")

        assertEquals(3, segments.size)
        // Sorted by start time, mute segment excluded, other video excluded.
        assertEquals(
            listOf("uuid-sponsor", "uuid-unknown", "uuid-interaction"),
            segments.map { it.uuid }
        )

        val sponsor = segments[0]
        assertEquals(SponsorCategory.SPONSOR, sponsor.category)
        assertEquals(SponsorActionType.SKIP, sponsor.actionType)
        assertEquals(10_000L, sponsor.startMs)
        assertEquals(30_000L, sponsor.endMs)
        assertEquals(42, sponsor.votes)
        assertTrue(sponsor.locked)
        assertEquals(200f, sponsor.videoDurationSec)
        assertEquals("ad read", sponsor.description)

        val interaction = segments[2]
        assertEquals(90_500L, interaction.startMs)
        assertEquals(120_250L, interaction.endMs)
        assertEquals(SponsorCategory.INTERACTION, interaction.category)

        // Unknown categories fall back instead of failing.
        assertEquals(SponsorCategory.UNKNOWN, segments[1].category)
    }

    @Test
    fun parseResponse_unknownVideoAndMalformedJsonReturnEmpty() {
        assertTrue(SponsorBlockApiClient.parseResponse(fixtureJson, "nopeNope123").isEmpty())
        assertTrue(SponsorBlockApiClient.parseResponse("not json", "dQw4w9WgXcQ").isEmpty())
        assertTrue(SponsorBlockApiClient.parseResponse("", "dQw4w9WgXcQ").isEmpty())
    }

    @Test
    fun fetchSegments_404AndErrorsDegradeToEmpty() {
        val notFound = SponsorBlockApiClient(
            SponsorBlockApiClient.Fetcher { SponsorBlockApiClient.FetchResult(404, null) }
        )
        assertTrue(
            notFound.fetchSegments("dQw4w9WgXcQ", setOf("sponsor"), "https://sponsor.ajay.app")
                .isEmpty()
        )

        val serverError = SponsorBlockApiClient(
            SponsorBlockApiClient.Fetcher { SponsorBlockApiClient.FetchResult(500, "boom") }
        )
        assertTrue(
            serverError.fetchSegments("dQw4w9WgXcQ", setOf("sponsor"), "https://sponsor.ajay.app")
                .isEmpty()
        )

        val throwing = SponsorBlockApiClient(
            SponsorBlockApiClient.Fetcher { throw RuntimeException("network down") }
        )
        assertTrue(
            throwing.fetchSegments("dQw4w9WgXcQ", setOf("sponsor"), "https://sponsor.ajay.app")
                .isEmpty()
        )
    }

    @Test
    fun extractYouTubeVideoId_handlesCommonUrlForms() {
        assertEquals("dQw4w9WgXcQ", SponsorBlockApiClient.extractYouTubeVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=42s"))
        assertEquals("dQw4w9WgXcQ", SponsorBlockApiClient.extractYouTubeVideoId("https://youtu.be/dQw4w9WgXcQ"))
        assertEquals("abc123XYZ_-", SponsorBlockApiClient.extractYouTubeVideoId("https://www.youtube.com/shorts/abc123XYZ_-"))
        assertEquals("abc123XYZ", SponsorBlockApiClient.extractYouTubeVideoId("https://music.youtube.com/watch?v=abc123XYZ"))
        assertNull(SponsorBlockApiClient.extractYouTubeVideoId("https://example.com/watch?x=1"))
        assertNull(SponsorBlockApiClient.extractYouTubeVideoId(null))
        assertNull(SponsorBlockApiClient.extractYouTubeVideoId(""))
    }

    // endregion

    // region SponsorBlockPreferences: server address validation

    @Test
    fun normalizeServerAddress_trimsTrailingSlashAndValidatesHttps() {
        assertEquals(
            "https://sponsor.ajay.app",
            SponsorBlockPreferences.normalizeServerAddress(" https://sponsor.ajay.app/ ")
        )
        assertEquals(
            "https://example.com/sub",
            SponsorBlockPreferences.normalizeServerAddress("https://example.com/sub///")
        )
        assertNull(SponsorBlockPreferences.normalizeServerAddress("http://sponsor.ajay.app"))
        assertNull(SponsorBlockPreferences.normalizeServerAddress("sponsor.ajay.app"))
        assertNull(SponsorBlockPreferences.normalizeServerAddress(""))
        assertNull(SponsorBlockPreferences.normalizeServerAddress(null))
        assertNull(SponsorBlockPreferences.normalizeServerAddress("https://?query=1"))
    }

    // endregion

    // region SponsorBlockSkipController

    private fun segment(
        uuid: String,
        startMs: Long,
        endMs: Long,
        category: SponsorCategory = SponsorCategory.SPONSOR
    ) = SponsorSegment(uuid = uuid, category = category, startMs = startMs, endMs = endMs)

    private fun controllerWith(vararg segments: SponsorSegment): SponsorBlockSkipController {
        val controller = SponsorBlockSkipController()
        controller.onNewVideo("video1")
        controller.setSegments(segments.toList())
        return controller
    }

    @Test
    fun skipInsideSegment_jumpsToSegmentEndOnce() {
        val controller = controllerWith(segment("a", 10_000, 30_000))

        val skip = controller.getSkipTarget(15_000, 200_000)
        assertEquals(30_000L, skip?.targetMs)
        assertEquals(listOf("a"), skip?.segments?.map { it.uuid })

        // Already skipped: no second skip at the same place.
        assertNull(controller.getSkipTarget(15_000, 200_000))
    }

    @Test
    fun skipBoundaries_startInclusiveEndExclusive() {
        val controller = controllerWith(segment("a", 10_000, 30_000))
        assertEquals(30_000L, controller.getSkipTarget(10_000, 200_000)?.targetMs)

        val controller2 = controllerWith(segment("a", 10_000, 30_000))
        assertNull(controller2.getSkipTarget(30_000, 200_000))
        assertNull(controller2.getSkipTarget(9_999, 200_000))
    }

    @Test
    fun skipOverlappingSegments_jumpsToFarthestEnd() {
        val controller = controllerWith(
            segment("a", 10_000, 30_000),
            segment("b", 25_000, 45_000, SponsorCategory.SELF_PROMO),
            segment("c", 44_000, 50_000, SponsorCategory.INTERACTION),
            segment("d", 100_000, 110_000)
        )
        val skip = controller.getSkipTarget(15_000, 200_000)
        assertEquals(50_000L, skip?.targetMs)
        assertEquals(listOf("a", "b", "c"), skip?.segments?.map { it.uuid })
        assertEquals(SponsorCategory.SPONSOR, skip?.category)
    }

    @Test
    fun manualSeekIntoSegment_suppressesSkipWithoutRecordingSkipped() {
        val controller = controllerWith(segment("a", 10_000, 30_000))

        // User manually seeks into the middle of the segment: no auto-skip.
        controller.onManualSeek(20_000)
        assertNull(controller.getSkipTarget(21_000, 200_000))

        // Seeking back before the segment clears the suppression (the segment
        // was never recorded as skipped), so playing through it skips again.
        controller.onManualSeek(5_000)
        assertEquals(30_000L, controller.getSkipTarget(11_000, 200_000)?.targetMs)
    }

    @Test
    fun manualSeekBackAfterAutoSkip_doesNotSkipAgain() {
        val controller = controllerWith(segment("a", 10_000, 30_000))
        assertEquals(30_000L, controller.getSkipTarget(12_000, 200_000)?.targetMs)

        // User seeks back before (and into) the already-skipped segment:
        // skip history is retained, so it is not skipped a second time.
        controller.onManualSeek(8_000)
        assertNull(controller.getSkipTarget(15_000, 200_000))
    }

    @Test
    fun noSkipForUnknownDurationOrSegmentEndingAtDuration() {
        val controller = controllerWith(segment("a", 10_000, 30_000))
        assertNull(controller.getSkipTarget(15_000, -1))
        assertNull(controller.getSkipTarget(15_000, 0))

        val outroController = controllerWith(
            segment("outro", 180_000, 200_000, SponsorCategory.OUTRO)
        )
        // Skipping would jump to the very end of the stream: do not skip.
        assertNull(outroController.getSkipTarget(190_000, 200_000))
    }

    @Test
    fun newVideoResetsSkipHistory() {
        val controller = controllerWith(segment("a", 10_000, 30_000))
        assertEquals(30_000L, controller.getSkipTarget(15_000, 200_000)?.targetMs)

        controller.onNewVideo("video2")
        controller.setSegments(listOf(segment("a", 10_000, 30_000)))
        assertEquals(30_000L, controller.getSkipTarget(15_000, 200_000)?.targetMs)
    }

    // endregion
}
