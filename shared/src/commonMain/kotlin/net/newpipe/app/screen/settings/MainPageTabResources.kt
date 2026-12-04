/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings

import androidx.compose.runtime.Composable
import net.newpipe.app.model.MainPageTab
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.screen.settings.model.MainPageTabType
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.blank_page_summary
import newpipe.shared.generated.resources.channel_page_summary
import newpipe.shared.generated.resources.conferences
import newpipe.shared.generated.resources.default_kiosk_page_summary
import newpipe.shared.generated.resources.duration_live
import newpipe.shared.generated.resources.featured
import newpipe.shared.generated.resources.feed_group_page_summary
import newpipe.shared.generated.resources.feed_groups_header_title
import newpipe.shared.generated.resources.fragment_feed_title
import newpipe.shared.generated.resources.ic_add_circle_outline
import newpipe.shared.generated.resources.ic_asterisk
import newpipe.shared.generated.resources.ic_attach_money
import newpipe.shared.generated.resources.ic_backup
import newpipe.shared.generated.resources.ic_bookmark
import newpipe.shared.generated.resources.ic_campaign
import newpipe.shared.generated.resources.ic_child_care
import newpipe.shared.generated.resources.ic_circle
import newpipe.shared.generated.resources.ic_cloud
import newpipe.shared.generated.resources.ic_computer
import newpipe.shared.generated.resources.ic_crop_portrait
import newpipe.shared.generated.resources.ic_directions_bike
import newpipe.shared.generated.resources.ic_directions_car
import newpipe.shared.generated.resources.ic_explore
import newpipe.shared.generated.resources.ic_fastfood
import newpipe.shared.generated.resources.ic_favorite
import newpipe.shared.generated.resources.ic_fitness_center
import newpipe.shared.generated.resources.ic_headset
import newpipe.shared.generated.resources.ic_history
import newpipe.shared.generated.resources.ic_home
import newpipe.shared.generated.resources.ic_insert_emoticon
import newpipe.shared.generated.resources.ic_live_tv
import newpipe.shared.generated.resources.ic_mic
import newpipe.shared.generated.resources.ic_motorcycle
import newpipe.shared.generated.resources.ic_movie
import newpipe.shared.generated.resources.ic_music_note
import newpipe.shared.generated.resources.ic_palette
import newpipe.shared.generated.resources.ic_people
import newpipe.shared.generated.resources.ic_person
import newpipe.shared.generated.resources.ic_pets
import newpipe.shared.generated.resources.ic_placeholder_bandcamp
import newpipe.shared.generated.resources.ic_placeholder_media_ccc
import newpipe.shared.generated.resources.ic_placeholder_peertube
import newpipe.shared.generated.resources.ic_podcasts
import newpipe.shared.generated.resources.ic_public
import newpipe.shared.generated.resources.ic_radio
import newpipe.shared.generated.resources.ic_restaurant
import newpipe.shared.generated.resources.ic_rss_feed
import newpipe.shared.generated.resources.ic_school
import newpipe.shared.generated.resources.ic_shopping_cart
import newpipe.shared.generated.resources.ic_smart_display
import newpipe.shared.generated.resources.ic_stars
import newpipe.shared.generated.resources.ic_subscriptions
import newpipe.shared.generated.resources.ic_telescope
import newpipe.shared.generated.resources.ic_thumb_up
import newpipe.shared.generated.resources.ic_trending_up
import newpipe.shared.generated.resources.ic_tv
import newpipe.shared.generated.resources.ic_videogame_asset
import newpipe.shared.generated.resources.ic_watch_later
import newpipe.shared.generated.resources.ic_wb_sunny
import newpipe.shared.generated.resources.ic_whatshot
import newpipe.shared.generated.resources.ic_work
import newpipe.shared.generated.resources.kiosk_page_summary
import newpipe.shared.generated.resources.local
import newpipe.shared.generated.resources.most_liked
import newpipe.shared.generated.resources.new_and_hot
import newpipe.shared.generated.resources.playlist_page_summary
import newpipe.shared.generated.resources.radio
import newpipe.shared.generated.resources.recent
import newpipe.shared.generated.resources.recently_added
import newpipe.shared.generated.resources.tab_bookmarks
import newpipe.shared.generated.resources.tab_subscriptions
import newpipe.shared.generated.resources.title_activity_history
import newpipe.shared.generated.resources.top_50
import newpipe.shared.generated.resources.trending
import newpipe.shared.generated.resources.trending_gaming
import newpipe.shared.generated.resources.trending_movies
import newpipe.shared.generated.resources.trending_music
import newpipe.shared.generated.resources.trending_podcasts
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val UNKNOWN_SERVICE_NAME = "<unknown>"

/**
 * Indexed by the id of the host's FeedGroupIcon entries
 */
private val FEED_GROUP_ICONS = listOf(
    Res.drawable.ic_asterisk,
    Res.drawable.ic_music_note,
    Res.drawable.ic_school,
    Res.drawable.ic_fitness_center,
    Res.drawable.ic_telescope,
    Res.drawable.ic_computer,
    Res.drawable.ic_videogame_asset,
    Res.drawable.ic_directions_bike,
    Res.drawable.ic_campaign,
    Res.drawable.ic_favorite,
    Res.drawable.ic_directions_car,
    Res.drawable.ic_motorcycle,
    Res.drawable.ic_trending_up,
    Res.drawable.ic_movie,
    Res.drawable.ic_backup,
    Res.drawable.ic_palette,
    Res.drawable.ic_person,
    Res.drawable.ic_people,
    Res.drawable.ic_attach_money,
    Res.drawable.ic_child_care,
    Res.drawable.ic_fastfood,
    Res.drawable.ic_insert_emoticon,
    Res.drawable.ic_explore,
    Res.drawable.ic_restaurant,
    Res.drawable.ic_mic,
    Res.drawable.ic_headset,
    Res.drawable.ic_radio,
    Res.drawable.ic_shopping_cart,
    Res.drawable.ic_watch_later,
    Res.drawable.ic_work,
    Res.drawable.ic_whatshot,
    Res.drawable.ic_tv,
    Res.drawable.ic_bookmark,
    Res.drawable.ic_pets,
    Res.drawable.ic_public,
    Res.drawable.ic_stars,
    Res.drawable.ic_wb_sunny,
    Res.drawable.ic_rss_feed,
    Res.drawable.ic_subscriptions
)

internal fun feedGroupIcon(iconId: Int?): DrawableResource = iconId?.let(FEED_GROUP_ICONS::getOrNull) ?: Res.drawable.ic_asterisk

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

/**
 * @param feedGroupIconIds the host's drawable resources mapped to FeedGroupIcon ids
 */
internal fun MainPageTab.icon(defaultKioskId: String?, feedGroupIconIds: Map<Int, Int>): DrawableResource = when (this) {
    MainPageTab.Blank -> Res.drawable.ic_crop_portrait
    MainPageTab.Subscriptions -> Res.drawable.ic_tv
    MainPageTab.Feed -> Res.drawable.ic_subscriptions
    MainPageTab.Bookmarks -> Res.drawable.ic_bookmark
    MainPageTab.History -> Res.drawable.ic_history
    MainPageTab.DefaultKiosk -> kioskIcon(defaultKioskId)
    is MainPageTab.Kiosk -> kioskIcon(kioskId)
    is MainPageTab.Channel -> Res.drawable.ic_tv
    is MainPageTab.LocalPlaylist, is MainPageTab.RemotePlaylist -> Res.drawable.ic_bookmark
    is MainPageTab.FeedGroup -> feedGroupIcon(iconRes?.let(feedGroupIconIds::get))
}

/**
 * Names the tab like the legacy screen, with picked tabs prefixed by their service or origin
 */
@Composable
internal fun MainPageTab.title(services: List<StreamingServiceInfo>): String {
    fun serviceName(serviceId: Int) = services.firstOrNull { service -> service.serviceId == serviceId }?.name
        ?: UNKNOWN_SERVICE_NAME

    return when (this) {
        MainPageTab.Blank -> stringResource(Res.string.blank_page_summary)
        MainPageTab.Subscriptions -> stringResource(Res.string.tab_subscriptions)
        MainPageTab.Feed -> stringResource(Res.string.fragment_feed_title)
        MainPageTab.Bookmarks -> stringResource(Res.string.tab_bookmarks)
        MainPageTab.History -> stringResource(Res.string.title_activity_history)
        MainPageTab.DefaultKiosk -> stringResource(Res.string.default_kiosk_page_summary)
        is MainPageTab.Kiosk -> "${serviceName(serviceId)}/${kioskName(kioskId)}"
        is MainPageTab.Channel -> "${serviceName(serviceId)}/$name"
        is MainPageTab.LocalPlaylist -> "${stringResource(Res.string.local)}/$name"
        is MainPageTab.RemotePlaylist -> "${serviceName(serviceId)}/$name"
        is MainPageTab.FeedGroup -> "${stringResource(Res.string.feed_groups_header_title)}/$name"
    }
}

internal fun MainPageTabType.icon(): DrawableResource = when (this) {
    MainPageTabType.KIOSK, MainPageTabType.DEFAULT_KIOSK -> Res.drawable.ic_whatshot
    MainPageTabType.CHANNEL -> Res.drawable.ic_tv
    MainPageTabType.PLAYLIST -> Res.drawable.ic_bookmark
    MainPageTabType.FEED_GROUP -> Res.drawable.ic_asterisk
    else -> checkNotNull(simpleTab).icon(defaultKioskId = null, feedGroupIconIds = emptyMap())
}

@Composable
internal fun MainPageTabType.title(): String = when (this) {
    MainPageTabType.KIOSK -> stringResource(Res.string.kiosk_page_summary)
    MainPageTabType.CHANNEL -> stringResource(Res.string.channel_page_summary)
    MainPageTabType.PLAYLIST -> stringResource(Res.string.playlist_page_summary)
    MainPageTabType.FEED_GROUP -> stringResource(Res.string.feed_group_page_summary)
    else -> checkNotNull(simpleTab).title(services = emptyList())
}
