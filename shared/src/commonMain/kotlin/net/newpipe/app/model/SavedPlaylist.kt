/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.model

/**
 * A local or bookmarked remote playlist, as offered by the main page playlist picker
 */
sealed interface SavedPlaylist {
    val name: String

    val thumbnailUrl: String?

    data class Local(
        val playlistId: Long,
        override val name: String,
        override val thumbnailUrl: String?
    ) : SavedPlaylist

    data class Remote(
        val serviceId: Int,
        val url: String,
        override val name: String,
        override val thumbnailUrl: String?
    ) : SavedPlaylist
}

/**
 * The main page tab that shows this playlist
 */
fun SavedPlaylist.toMainPageTab(): MainPageTab = when (this) {
    is SavedPlaylist.Local -> MainPageTab.LocalPlaylist(playlistId, name)
    is SavedPlaylist.Remote -> MainPageTab.RemotePlaylist(serviceId, url, name)
}
