/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package org.schabi.newpipe.player.sponsorblock

/**
 * Result of a skip decision: seek to [targetMs]; all segments in [segments]
 * (overlapping chain merged into one skip) are considered skipped.
 */
data class SponsorBlockSkip(
    val targetMs: Long,
    val segments: List<SponsorSegment>
) {
    /** Category of the first (earliest) skipped segment, used for user feedback. */
    val category: SponsorCategory get() = segments.first().category
}

/**
 * Pure skip logic for SponsorBlock, kept free of Android dependencies so it can
 * be unit tested. The player owns one instance for its lifetime.
 *
 * Skip history ([skippedUuids]) is kept per video: once a segment has been
 * auto-skipped it is not skipped again, even if the user manually seeks back
 * before it. Manual seeks into a segment suppress auto-skipping for that
 * entry only (and are never recorded as skipped), so seeking back before the
 * segment and playing through it again will skip it then.
 */
class SponsorBlockSkipController {

    private var currentVideoId: String? = null
    private var segments: List<SponsorSegment> = emptyList()
    private val skippedUuids = mutableSetOf<String>()
    private val manuallyEnteredUuids = mutableSetOf<String>()

    /** In-memory per-session cache: videoId -> segments. Cleared by [clear]. */
    private val cache = mutableMapOf<String, List<SponsorSegment>>()

    /** Segments of the currently loaded video, sorted by start time. */
    val currentSegments: List<SponsorSegment> get() = segments

    /**
     * Starts tracking a new video. Returns the cached segments for [videoId],
     * or null on a cache miss. Resets the skip history when the video changes.
     */
    fun onNewVideo(videoId: String): List<SponsorSegment>? {
        if (videoId != currentVideoId) {
            currentVideoId = videoId
            skippedUuids.clear()
            manuallyEnteredUuids.clear()
            segments = cache[videoId] ?: emptyList()
        }
        return cache[videoId]
    }

    /** Stores [newSegments] for the current video (and caches them). */
    fun setSegments(newSegments: List<SponsorSegment>) {
        segments = newSegments.sortedBy { it.startMs }
        currentVideoId?.let { cache[it] = segments }
    }

    fun clear() {
        currentVideoId = null
        segments = emptyList()
        skippedUuids.clear()
        manuallyEnteredUuids.clear()
        cache.clear()
    }

    /**
     * Records a manual seek to [positionMs]. Landing inside a segment marks it
     * as manually entered (suppressing an immediate auto-skip and not recording
     * it as skipped); landing before a manually entered segment clears the
     * suppression so playing through it again can skip it. Auto-skip history
     * is intentionally not cleared.
     */
    fun onManualSeek(positionMs: Long) {
        for (segment in segments) {
            when {
                segment.contains(positionMs) -> manuallyEnteredUuids.add(segment.uuid)
                positionMs < segment.startMs -> manuallyEnteredUuids.remove(segment.uuid)
            }
        }
    }

    /**
     * Returns a skip decision if playback at [positionMs] should jump over a
     * segment, or null if no skip should happen right now.
     *
     * Overlapping segments are merged: playback jumps to the end of the
     * farthest overlapping segment in the chain. Returns null when
     * [durationMs] is unknown (<= 0, e.g. livestreams) or when the merged end
     * is at/after the duration (skipping the outro would end playback).
     * On a non-null result the involved segments are recorded as skipped.
     */
    fun getSkipTarget(positionMs: Long, durationMs: Long): SponsorBlockSkip? {
        if (durationMs <= 0) return null
        val containing = segments.firstOrNull {
            it.contains(positionMs) &&
                it.uuid !in skippedUuids &&
                it.uuid !in manuallyEnteredUuids
        } ?: return null

        // Extend the skip target over the overlapping chain.
        var targetMs = containing.endMs
        val merged = mutableListOf(containing)
        var extended = true
        while (extended) {
            extended = false
            for (segment in segments) {
                if (segment in merged) continue
                if (segment.uuid in skippedUuids || segment.uuid in manuallyEnteredUuids) continue
                if (segment.startMs < targetMs && segment.endMs > containing.startMs) {
                    merged.add(segment)
                    if (segment.endMs > targetMs) {
                        targetMs = segment.endMs
                        extended = true
                    }
                }
            }
        }

        if (targetMs >= durationMs) return null

        val sortedMerged = merged.sortedBy { it.startMs }
        sortedMerged.forEach { skippedUuids.add(it.uuid) }
        return SponsorBlockSkip(targetMs = targetMs, segments = sortedMerged)
    }
}
