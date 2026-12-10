/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.local.bookmark

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.schabi.newpipe.database.AppDatabase
import org.schabi.newpipe.database.playlist.PlaylistLocalItem
import org.schabi.newpipe.database.playlist.PlaylistMetadataEntry
import org.schabi.newpipe.database.playlist.model.PlaylistEntity
import org.schabi.newpipe.database.playlist.model.PlaylistRemoteEntity
import org.schabi.newpipe.local.playlist.LocalPlaylistManager
import org.schabi.newpipe.local.playlist.RemotePlaylistManager
import org.schabi.newpipe.testUtil.TestDatabase
import org.schabi.newpipe.testUtil.TrampolineSchedulerRule

class BookmarkPlaylistOrderTest {

    private lateinit var database: AppDatabase
    private lateinit var localPlaylistManager: LocalPlaylistManager
    private lateinit var remotePlaylistManager: RemotePlaylistManager

    @get:Rule
    val trampolineScheduler = TrampolineSchedulerRule()

    @Before
    fun setup() {
        database = TestDatabase.createReplacingNewPipeDatabase()
        localPlaylistManager = LocalPlaylistManager(database)
        remotePlaylistManager = RemotePlaylistManager(database)
    }

    @After
    fun cleanUp() {
        database.close()
    }

    @Test
    fun customOrderInterleavesLocalAndRemoteByDisplayIndex() {
        insertPlaylists()

        assertEquals(listOf("Apple", "Zebra", "banana", "Mango"), namesInCustomOrder())
        assertEquals(
            listOf("Apple", "banana", "Mango", "Zebra"),
            namesIn(PlaylistSortMode.NAME)
        )
        assertEquals(
            listOf("banana", "Zebra", "Mango", "Apple"),
            namesIn(PlaylistSortMode.TYPE)
        )
    }

    @Test
    fun manualOrderSurvivesSwitchingToNameAndBack() {
        insertPlaylists()
        saveVisibleOrder(listOf("banana", "Mango", "Apple", "Zebra"))

        assertEquals(
            listOf("banana", "Mango", "Apple", "Zebra"),
            namesInCustomOrder()
        )

        // Name and Type are views over the stored order, not a new stored order.
        assertEquals(
            listOf("Apple", "banana", "Mango", "Zebra"),
            namesIn(PlaylistSortMode.NAME)
        )
        assertEquals(
            listOf("banana", "Zebra", "Mango", "Apple"),
            namesIn(PlaylistSortMode.TYPE)
        )

        // Reading again, as returning to Custom does, still yields the manual order.
        assertEquals(
            listOf("banana", "Mango", "Apple", "Zebra"),
            namesInCustomOrder()
        )
        assertEquals(listOf(0L, 1L, 2L, 3L), mergedItems().map { it.displayIndex })
    }

    private fun insertPlaylists() {
        // display indexes are interleaved across both tables and do not follow the names
        database.playlistDAO().insert(localPlaylist("Zebra", 1))
        database.playlistDAO().insert(localPlaylist("banana", 2))
        database.playlistRemoteDAO().insert(remotePlaylist("Apple", 1, 0))
        database.playlistRemoteDAO().insert(remotePlaylist("Mango", 0, 3))
    }

    private fun localPlaylist(name: String, displayIndex: Long) = PlaylistEntity(
        name = name,
        isThumbnailPermanent = false,
        thumbnailStreamId = PlaylistEntity.DEFAULT_THUMBNAIL_ID,
        displayIndex = displayIndex
    )

    private fun remotePlaylist(
        name: String,
        serviceId: Int,
        displayIndex: Long
    ): PlaylistRemoteEntity {
        return PlaylistRemoteEntity(
            serviceId = serviceId,
            orderingName = name,
            url = "https://example.com/$name",
            thumbnailUrl = "",
            uploader = "",
            displayIndex = displayIndex,
            streamCount = 1
        )
    }

    /**
     * Writes the visible order the way the bookmarks list saves a drag in Custom mode.
     */
    private fun saveVisibleOrder(names: List<String>) {
        val itemsByName = mergedItems().associateBy { it.orderingName }
        val localUpdates = mutableListOf<PlaylistMetadataEntry>()
        val remoteUpdates = mutableListOf<PlaylistRemoteEntity>()

        names.forEachIndexed { index, name ->
            val item = requireNotNull(itemsByName[name])
            if (item.displayIndex == index.toLong()) {
                return@forEachIndexed
            }

            when (item) {
                is PlaylistMetadataEntry -> {
                    item.displayIndex = index.toLong()
                    localUpdates.add(item)
                }

                is PlaylistRemoteEntity -> {
                    item.displayIndex = index.toLong()
                    remoteUpdates.add(item)
                }
            }
        }

        localPlaylistManager.updatePlaylists(localUpdates, emptyList()).blockingAwait()
        remotePlaylistManager.updatePlaylists(remoteUpdates, emptyList()).blockingAwait()
    }

    private fun mergedItems(): List<PlaylistLocalItem> = MergedPlaylistManager.merge(
        localPlaylistManager.getPlaylists().blockingFirst(),
        remotePlaylistManager.playlists.blockingFirst()
    )

    private fun namesInCustomOrder() = namesIn(PlaylistSortMode.CUSTOM)

    private fun namesIn(sortMode: PlaylistSortMode): List<String?> {
        return MergedPlaylistManager.sort(mergedItems(), sortMode, false).map { it.orderingName }
    }
}
