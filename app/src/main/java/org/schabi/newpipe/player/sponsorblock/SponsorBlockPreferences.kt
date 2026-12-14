/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package org.schabi.newpipe.player.sponsorblock

import android.content.Context
import androidx.annotation.StringRes
import androidx.preference.PreferenceManager
import java.net.URI
import org.schabi.newpipe.R

/**
 * Reads SponsorBlock settings from the default [android.content.SharedPreferences].
 * Keys are the string resources from `settings_keys.xml`, following the repo
 * convention. Category switches are stored as one boolean per category.
 */
object SponsorBlockPreferences {

    const val DEFAULT_SERVER_ADDRESS = "https://sponsor.ajay.app"

    @JvmStatic
    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(context.getString(R.string.sponsorblock_enabled_key), false)

    @JvmStatic
    fun showMarkers(context: Context): Boolean = prefs(context).getBoolean(context.getString(R.string.sponsorblock_show_markers_key), true)

    @JvmStatic
    fun serverAddress(context: Context): String {
        val stored = prefs(context).getString(
            context.getString(R.string.sponsorblock_server_address_key),
            DEFAULT_SERVER_ADDRESS
        )
        return normalizeServerAddress(stored) ?: DEFAULT_SERVER_ADDRESS
    }

    /** API names of the categories the user enabled (defaults apply if unset). */
    @JvmStatic
    fun enabledCategoryApiNames(context: Context): Set<String> = enabledCategories(context).map { it.apiName }.toSet()

    @JvmStatic
    fun enabledCategories(context: Context): Set<SponsorCategory> {
        val preferences = prefs(context)
        return SponsorCategory.entries
            .filter { it != SponsorCategory.UNKNOWN }
            .filter { category ->
                preferences.getBoolean(
                    context.getString(categoryKeyRes(category)),
                    category.defaultEnabled
                )
            }
            .toSet()
    }

    @JvmStatic
    fun isPrivacyAcknowledged(context: Context): Boolean = prefs(context).getBoolean(
        context.getString(R.string.sponsorblock_privacy_acknowledged_key),
        false
    )

    @JvmStatic
    @StringRes
    fun categoryKeyRes(category: SponsorCategory): Int = when (category) {
        SponsorCategory.SPONSOR -> R.string.sponsorblock_category_sponsor_key
        SponsorCategory.SELF_PROMO -> R.string.sponsorblock_category_selfpromo_key
        SponsorCategory.INTERACTION -> R.string.sponsorblock_category_interaction_key
        SponsorCategory.INTRO -> R.string.sponsorblock_category_intro_key
        SponsorCategory.OUTRO -> R.string.sponsorblock_category_outro_key
        SponsorCategory.MUSIC_OFFTOPIC -> R.string.sponsorblock_category_music_offtopic_key
        SponsorCategory.PREVIEW -> R.string.sponsorblock_category_preview_key
        SponsorCategory.UPCOMING -> R.string.sponsorblock_category_upcoming_key
        SponsorCategory.EXCLUSIVE_ACCESS -> R.string.sponsorblock_category_exclusive_access_key
        SponsorCategory.POI_HIGHLIGHT -> R.string.sponsorblock_category_poi_highlight_key
        SponsorCategory.UNKNOWN -> R.string.sponsorblock_category_sponsor_key
    }

    @JvmStatic
    @StringRes
    fun categoryTitleRes(category: SponsorCategory): Int = when (category) {
        SponsorCategory.SPONSOR -> R.string.sponsorblock_category_sponsor_title
        SponsorCategory.SELF_PROMO -> R.string.sponsorblock_category_selfpromo_title
        SponsorCategory.INTERACTION -> R.string.sponsorblock_category_interaction_title
        SponsorCategory.INTRO -> R.string.sponsorblock_category_intro_title
        SponsorCategory.OUTRO -> R.string.sponsorblock_category_outro_title
        SponsorCategory.MUSIC_OFFTOPIC -> R.string.sponsorblock_category_music_offtopic_title
        SponsorCategory.PREVIEW -> R.string.sponsorblock_category_preview_title
        SponsorCategory.UPCOMING -> R.string.sponsorblock_category_upcoming_title
        SponsorCategory.EXCLUSIVE_ACCESS -> R.string.sponsorblock_category_exclusive_access_title
        SponsorCategory.POI_HIGHLIGHT -> R.string.sponsorblock_category_poi_highlight_title
        SponsorCategory.UNKNOWN -> R.string.sponsorblock_category_sponsor_title
    }

    /**
     * Normalizes a server address for storage: trims whitespace and trailing
     * slashes. Returns null if [raw] is not a valid `https` URL with a host.
     */
    @JvmStatic
    fun normalizeServerAddress(raw: String?): String? {
        val trimmed = raw?.trim()?.trimEnd('/') ?: return null
        if (trimmed.isEmpty()) return null
        val uri = try {
            URI(trimmed)
        } catch (e: Exception) {
            return null
        }
        if (!"https".equals(uri.scheme, ignoreCase = true)) return null
        if (uri.host.isNullOrEmpty()) return null
        if (uri.rawQuery != null || uri.rawFragment != null) return null
        return trimmed
    }

    private fun prefs(context: Context) = PreferenceManager.getDefaultSharedPreferences(context)
}
