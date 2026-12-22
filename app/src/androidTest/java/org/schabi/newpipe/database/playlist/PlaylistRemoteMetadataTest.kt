/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.database.playlist

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.schabi.newpipe.database.AppDatabase
import org.schabi.newpipe.database.playlist.dao.PlaylistRemoteDAO
import org.schabi.newpipe.database.playlist.model.PlaylistRemoteEntity
import org.schabi.newpipe.testUtil.TestDatabase

class PlaylistRemoteMetadataTest {

    private lateinit var database: AppDatabase
    private lateinit var remotePlaylistDAO: PlaylistRemoteDAO

    @Before
    fun setup() {
        database = TestDatabase.createReplacingNewPipeDatabase()
        remotePlaylistDAO = database.playlistRemoteDAO()
    }

    @After
    fun cleanUp() {
        database.close()
    }

    @Test
    fun metadataUpdateKeepsDisplayIndex() {
        val playlistId = remotePlaylistDAO.insert(remotePlaylist("Old name", 3))

        val updated = remotePlaylistDAO.updateMetadata(
            playlistId = playlistId,
            name = "New name",
            thumbnailUrl = "https://example.com/thumbnail",
            uploader = "Uploader",
            streamCount = 5
        )

        assertEquals(1, updated)
        val playlist = remotePlaylistDAO.getPlaylist(playlistId).blockingFirst()
        assertEquals(3L, playlist.displayIndex)
        assertEquals("New name", playlist.orderingName)
        assertEquals("https://example.com/thumbnail", playlist.thumbnailUrl)
        assertEquals("Uploader", playlist.uploader)
        assertEquals(5L, playlist.streamCount)
    }

    @Test
    fun metadataUpdateKeepsStoredThumbnailWhenNewOneIsMissing() {
        val playlistId = remotePlaylistDAO.insert(
            remotePlaylist("name", 3).copy(thumbnailUrl = "https://example.com/stored")
        )

        remotePlaylistDAO.updateMetadata(
            playlistId = playlistId,
            name = "name",
            thumbnailUrl = null,
            uploader = "",
            streamCount = 2
        )

        val playlist = remotePlaylistDAO.getPlaylist(playlistId).blockingFirst()
        assertEquals("https://example.com/stored", playlist.thumbnailUrl)
        assertEquals(3L, playlist.displayIndex)
    }

    private fun remotePlaylist(name: String, displayIndex: Long): PlaylistRemoteEntity {
        return PlaylistRemoteEntity(
            serviceId = 1,
            orderingName = name,
            url = "https://example.com/$name",
            thumbnailUrl = "",
            uploader = "",
            displayIndex = displayIndex,
            streamCount = 2
        )
    }
}
