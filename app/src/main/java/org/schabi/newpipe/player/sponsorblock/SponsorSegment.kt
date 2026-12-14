/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package org.schabi.newpipe.player.sponsorblock

/**
 * SponsorBlock categories. [apiName] is the value used by the SponsorBlock API,
 * [color] is the default seek-bar marker color (ARGB) and [defaultEnabled]
 * mirrors the default of the corresponding settings switch.
 */
enum class SponsorCategory(
    val apiName: String,
    val color: Int,
    val defaultEnabled: Boolean
) {
    SPONSOR("sponsor", 0xFF00D400.toInt(), true),
    SELF_PROMO("selfpromo", 0xFFFFFF00.toInt(), true),
    INTERACTION("interaction", 0xFFCC00FF.toInt(), true),
    INTRO("intro", 0xFF00FFFF.toInt(), true),
    OUTRO("outro", 0xFF0202ED.toInt(), true),
    MUSIC_OFFTOPIC("music_offtopic", 0xFFFF9900.toInt(), false),
    PREVIEW("preview", 0xFF008FD6.toInt(), false),
    UPCOMING("upcoming", 0xFF7A0000.toInt(), false),
    EXCLUSIVE_ACCESS("exclusive_access", 0xFFA800FF.toInt(), false),
    POI_HIGHLIGHT("poi_highlight", 0xFFFF1684.toInt(), false),
    UNKNOWN("unknown", 0xFF808080.toInt(), false);

    companion object {
        fun fromApiName(apiName: String?): SponsorCategory = entries.firstOrNull { it.apiName.equals(apiName, ignoreCase = true) } ?: UNKNOWN

        /** Categories enabled by default, as API names. */
        val defaultEnabledApiNames: Set<String> =
            entries.filter { it.defaultEnabled }.map { it.apiName }.toSet()
    }
}

/** SponsorBlock action types. Only [SKIP] is implemented in the MVP. */
enum class SponsorActionType(val apiName: String) {
    SKIP("skip"),
    MUTE("mute"),
    FULL("full"),
    POI("poi"),
    UNKNOWN("unknown");

    companion object {
        fun fromApiName(apiName: String?): SponsorActionType = entries.firstOrNull { it.apiName.equals(apiName, ignoreCase = true) } ?: UNKNOWN
    }
}

/**
 * A single SponsorBlock segment. Times are stored in milliseconds; the API
 * reports seconds as floats.
 */
data class SponsorSegment(
    val uuid: String,
    val category: SponsorCategory,
    val startMs: Long,
    val endMs: Long,
    val actionType: SponsorActionType = SponsorActionType.SKIP,
    val votes: Int = 0,
    val locked: Boolean = false,
    val videoDurationSec: Float = 0f,
    val description: String = ""
) {
    /** Whether [positionMs] is inside `[startMs, endMs)`. */
    fun contains(positionMs: Long): Boolean = positionMs >= startMs && positionMs < endMs
}
