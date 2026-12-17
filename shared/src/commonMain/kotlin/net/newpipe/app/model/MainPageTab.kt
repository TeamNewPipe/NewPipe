/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.model

/**
 * A tab on the main page, as saved by the main page content settings
 */
sealed interface MainPageTab {

    data object Blank : MainPageTab

    data object Subscriptions : MainPageTab

    data object Feed : MainPageTab

    data object Bookmarks : MainPageTab

    data object History : MainPageTab

    data object DefaultKiosk : MainPageTab

    data class Kiosk(val serviceId: Int, val kioskId: String) : MainPageTab

    data class Channel(val serviceId: Int, val url: String, val name: String) : MainPageTab

    data class LocalPlaylist(val playlistId: Long, val name: String) : MainPageTab

    data class RemotePlaylist(val serviceId: Int, val url: String, val name: String) : MainPageTab

    data class FeedGroup(val groupId: Long, val name: String, val iconRes: Int?) : MainPageTab
}
