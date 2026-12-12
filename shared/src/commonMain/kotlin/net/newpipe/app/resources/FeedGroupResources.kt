/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.resources

import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.ic_asterisk
import newpipe.shared.generated.resources.ic_attach_money
import newpipe.shared.generated.resources.ic_backup
import newpipe.shared.generated.resources.ic_bookmark
import newpipe.shared.generated.resources.ic_campaign
import newpipe.shared.generated.resources.ic_child_care
import newpipe.shared.generated.resources.ic_computer
import newpipe.shared.generated.resources.ic_directions_bike
import newpipe.shared.generated.resources.ic_directions_car
import newpipe.shared.generated.resources.ic_explore
import newpipe.shared.generated.resources.ic_fastfood
import newpipe.shared.generated.resources.ic_favorite
import newpipe.shared.generated.resources.ic_fitness_center
import newpipe.shared.generated.resources.ic_headset
import newpipe.shared.generated.resources.ic_insert_emoticon
import newpipe.shared.generated.resources.ic_mic
import newpipe.shared.generated.resources.ic_motorcycle
import newpipe.shared.generated.resources.ic_movie
import newpipe.shared.generated.resources.ic_music_note
import newpipe.shared.generated.resources.ic_palette
import newpipe.shared.generated.resources.ic_people
import newpipe.shared.generated.resources.ic_person
import newpipe.shared.generated.resources.ic_pets
import newpipe.shared.generated.resources.ic_public
import newpipe.shared.generated.resources.ic_radio
import newpipe.shared.generated.resources.ic_restaurant
import newpipe.shared.generated.resources.ic_rss_feed
import newpipe.shared.generated.resources.ic_school
import newpipe.shared.generated.resources.ic_shopping_cart
import newpipe.shared.generated.resources.ic_stars
import newpipe.shared.generated.resources.ic_subscriptions
import newpipe.shared.generated.resources.ic_telescope
import newpipe.shared.generated.resources.ic_trending_up
import newpipe.shared.generated.resources.ic_tv
import newpipe.shared.generated.resources.ic_videogame_asset
import newpipe.shared.generated.resources.ic_watch_later
import newpipe.shared.generated.resources.ic_wb_sunny
import newpipe.shared.generated.resources.ic_whatshot
import newpipe.shared.generated.resources.ic_work
import org.jetbrains.compose.resources.DrawableResource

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
