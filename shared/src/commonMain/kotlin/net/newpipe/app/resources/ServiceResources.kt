/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.resources

import androidx.compose.runtime.Composable
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.conferences
import newpipe.shared.generated.resources.duration_live
import newpipe.shared.generated.resources.featured
import newpipe.shared.generated.resources.ic_add_circle_outline
import newpipe.shared.generated.resources.ic_circle
import newpipe.shared.generated.resources.ic_cloud
import newpipe.shared.generated.resources.ic_home
import newpipe.shared.generated.resources.ic_live_tv
import newpipe.shared.generated.resources.ic_movie
import newpipe.shared.generated.resources.ic_music_note
import newpipe.shared.generated.resources.ic_placeholder_bandcamp
import newpipe.shared.generated.resources.ic_placeholder_media_ccc
import newpipe.shared.generated.resources.ic_placeholder_peertube
import newpipe.shared.generated.resources.ic_podcasts
import newpipe.shared.generated.resources.ic_radio
import newpipe.shared.generated.resources.ic_smart_display
import newpipe.shared.generated.resources.ic_stars
import newpipe.shared.generated.resources.ic_thumb_up
import newpipe.shared.generated.resources.ic_videogame_asset
import newpipe.shared.generated.resources.ic_whatshot
import newpipe.shared.generated.resources.local
import newpipe.shared.generated.resources.most_liked
import newpipe.shared.generated.resources.new_and_hot
import newpipe.shared.generated.resources.radio
import newpipe.shared.generated.resources.recent
import newpipe.shared.generated.resources.recently_added
import newpipe.shared.generated.resources.top_50
import newpipe.shared.generated.resources.trending
import newpipe.shared.generated.resources.trending_gaming
import newpipe.shared.generated.resources.trending_movies
import newpipe.shared.generated.resources.trending_music
import newpipe.shared.generated.resources.trending_podcasts
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal fun serviceIcon(serviceId: Int): DrawableResource = when (serviceId) {
    0 -> Res.drawable.ic_smart_display
    1 -> Res.drawable.ic_cloud
    2 -> Res.drawable.ic_placeholder_media_ccc
    3 -> Res.drawable.ic_placeholder_peertube
    4 -> Res.drawable.ic_placeholder_bandcamp
    else -> Res.drawable.ic_circle
}

internal fun kioskIcon(kioskId: String?): DrawableResource = when (kioskId) {
    "Local" -> Res.drawable.ic_home

    "Recently added", "recent" -> Res.drawable.ic_add_circle_outline

    "Most liked" -> Res.drawable.ic_thumb_up

    "live" -> Res.drawable.ic_live_tv

    "Featured" -> Res.drawable.ic_stars

    "Radio" -> Res.drawable.ic_radio

    "trending_gaming" -> Res.drawable.ic_videogame_asset

    "trending_music" -> Res.drawable.ic_music_note

    "trending_movies_and_shows" -> Res.drawable.ic_movie

    "trending_podcasts_episodes" -> Res.drawable.ic_podcasts

    // "Trending", "Top 50", "New & hot", "conferences", and unknown kiosks the legacy screen crashed on
    else -> Res.drawable.ic_whatshot
}

private fun kioskNameResource(kioskId: String): StringResource? = when (kioskId) {
    "Trending" -> Res.string.trending
    "Top 50" -> Res.string.top_50
    "New & hot" -> Res.string.new_and_hot
    "Local" -> Res.string.local
    "Recently added" -> Res.string.recently_added
    "Most liked" -> Res.string.most_liked
    "conferences" -> Res.string.conferences
    "recent" -> Res.string.recent
    "live" -> Res.string.duration_live
    "Featured" -> Res.string.featured
    "Radio" -> Res.string.radio
    "trending_gaming" -> Res.string.trending_gaming
    "trending_music" -> Res.string.trending_music
    "trending_movies_and_shows" -> Res.string.trending_movies
    "trending_podcasts_episodes" -> Res.string.trending_podcasts
    else -> null
}

@Composable
internal fun kioskName(kioskId: String): String = kioskNameResource(kioskId)?.let { resource -> stringResource(resource) } ?: kioskId
