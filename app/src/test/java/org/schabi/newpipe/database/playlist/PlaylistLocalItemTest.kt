/*
 * SPDX-FileCopyrightText: 2022-2024 NewPipe contributors <https://newpipe.net>
 * SPDX-FileCopyrightText: 2025 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.database.playlist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.schabi.newpipe.database.playlist.model.PlaylistRemoteEntity
import org.schabi.newpipe.local.bookmark.MergedPlaylistManager
import org.schabi.newpipe.local.bookmark.PlaylistSortMode

class PlaylistLocalItemTest {

    @Test
    fun emptyPlaylists() {
        val localPlaylists = listOf<PlaylistMetadataEntry?>()
        val remotePlaylists = listOf<PlaylistRemoteEntity?>()
        val mergedPlaylists = MergedPlaylistManager.merge(localPlaylists, remotePlaylists)
        assertEquals(0, mergedPlaylists.size)
    }

    @Test
    fun onlyLocalPlaylists() {
        val localPlaylists = listOf<PlaylistMetadataEntry?>(
            PlaylistMetadataEntry(1, "name1", "", 0, false, -1, 1),
            PlaylistMetadataEntry(2, "name2", "", 1, false, -1, 1),
            PlaylistMetadataEntry(3, "name3", "", 3, false, -1, 1)
        )
        val remotePlaylists = listOf<PlaylistRemoteEntity?>()
        val mergedPlaylists = MergedPlaylistManager.merge(localPlaylists, remotePlaylists)

        assertEquals(3, mergedPlaylists.size)
        assertEquals(0L, mergedPlaylists[0]!!.displayIndex)
        assertEquals(1L, mergedPlaylists[1]!!.displayIndex)
        assertEquals(3L, mergedPlaylists[2]!!.displayIndex)
    }

    @Test
    fun onlyRemotePlaylists() {
        val localPlaylists = listOf<PlaylistMetadataEntry?>()
        val remotePlaylists = listOf<PlaylistRemoteEntity?>(
            PlaylistRemoteEntity(1, 1, "name1", "url1", "", "", 1, 1),
            PlaylistRemoteEntity(2, 2, "name2", "url2", "", "", 2, 1),
            PlaylistRemoteEntity(3, 3, "name3", "url3", "", "", 4, 1)
        )
        val mergedPlaylists = MergedPlaylistManager.merge(localPlaylists, remotePlaylists)

        assertEquals(3, mergedPlaylists.size)
        assertEquals(1L, mergedPlaylists[0]!!.displayIndex)
        assertEquals(2L, mergedPlaylists[1]!!.displayIndex)
        assertEquals(4L, mergedPlaylists[2]!!.displayIndex)
    }

    @Test
    fun sameIndexWithDifferentName() {
        val localPlaylists = listOf<PlaylistMetadataEntry?>(
            PlaylistMetadataEntry(1, "name1", "", 0, false, -1, 1),
            PlaylistMetadataEntry(2, "name2", "", 1, false, -1, 1)
        )
        val remotePlaylists = listOf<PlaylistRemoteEntity?>(
            PlaylistRemoteEntity(1, 1, "name3", "url1", "", "", 0, 1),
            PlaylistRemoteEntity(2, 2, "name4", "url2", "", "", 1, 1)
        )
        val mergedPlaylists = MergedPlaylistManager.merge(localPlaylists, remotePlaylists)

        assertEquals(4, mergedPlaylists.size)
        assertTrue(mergedPlaylists[0] is PlaylistMetadataEntry)
        assertEquals("name1", (mergedPlaylists[0] as PlaylistMetadataEntry).orderingName)
        assertTrue(mergedPlaylists[1] is PlaylistRemoteEntity)
        assertEquals("name3", (mergedPlaylists[1] as PlaylistRemoteEntity).orderingName)
        assertTrue(mergedPlaylists[2] is PlaylistMetadataEntry)
        assertEquals("name2", (mergedPlaylists[2] as PlaylistMetadataEntry).orderingName)
        assertTrue(mergedPlaylists[3] is PlaylistRemoteEntity)
        assertEquals("name4", (mergedPlaylists[3] as PlaylistRemoteEntity).orderingName)
    }

    @Test
    fun sameNameWithDifferentIndex() {
        val localPlaylists = listOf<PlaylistMetadataEntry?>(
            PlaylistMetadataEntry(1, "name1", "", 1, false, -1, 1),
            PlaylistMetadataEntry(2, "name2", "", 3, false, -1, 1)
        )
        val remotePlaylists = listOf<PlaylistRemoteEntity?>(
            PlaylistRemoteEntity(1, 1, "name1", "url1", "", "", 0, 1),
            PlaylistRemoteEntity(2, 2, "name2", "url2", "", "", 2, 1)
        )
        val mergedPlaylists = MergedPlaylistManager.merge(localPlaylists, remotePlaylists)

        assertEquals(4, mergedPlaylists.size)
        assertTrue(mergedPlaylists[0] is PlaylistRemoteEntity)
        assertEquals("name1", (mergedPlaylists[0] as PlaylistRemoteEntity).orderingName)
        assertTrue(mergedPlaylists[1] is PlaylistMetadataEntry)
        assertEquals("name1", (mergedPlaylists[1] as PlaylistMetadataEntry).orderingName)
        assertTrue(mergedPlaylists[2] is PlaylistRemoteEntity)
        assertEquals("name2", (mergedPlaylists[2] as PlaylistRemoteEntity).orderingName)
        assertTrue(mergedPlaylists[3] is PlaylistMetadataEntry)
        assertEquals("name2", (mergedPlaylists[3] as PlaylistMetadataEntry).orderingName)
    }

    @Test
    fun sortByNameMixesLocalAndRemoteAndPutsNullsLast() {
        val localPlaylists = listOf(
            PlaylistMetadataEntry(1, "banana", "", 0, false, -1, 1),
            PlaylistMetadataEntry(2, null, "", 1, false, -1, 1)
        )
        val remotePlaylists = listOf(
            PlaylistRemoteEntity(1, 1, "Apple", "url1", "", "", 0, 1),
            PlaylistRemoteEntity(2, 2, "cherry", "url2", "", "", 1, 1)
        )

        val sorted = MergedPlaylistManager.sort(
            MergedPlaylistManager.merge(localPlaylists, remotePlaylists),
            PlaylistSortMode.NAME
        )

        assertEquals(listOf("Apple", "banana", "cherry", null), sorted.map { it.orderingName })
    }

    @Test
    fun sortLocalFirstGroupsAndSortsEachGroup() {
        val localPlaylists = listOf(
            PlaylistMetadataEntry(1, "Zebra", "", 0, false, -1, 1),
            PlaylistMetadataEntry(2, "banana", "", 1, false, -1, 1)
        )
        val remotePlaylists = listOf(
            PlaylistRemoteEntity(1, 1, "cherry", "url1", "", "", 0, 1),
            PlaylistRemoteEntity(2, 2, "Apple", "url2", "", "", 1, 1)
        )

        val sorted = MergedPlaylistManager.sort(
            MergedPlaylistManager.merge(localPlaylists, remotePlaylists),
            PlaylistSortMode.LOCAL_FIRST
        )

        assertEquals(
            listOf("banana", "Zebra", "Apple", "cherry"),
            sorted.map { it.orderingName }
        )
        assertTrue(sorted[0] is PlaylistMetadataEntry)
        assertTrue(sorted[1] is PlaylistMetadataEntry)
        assertTrue(sorted[2] is PlaylistRemoteEntity)
        assertTrue(sorted[3] is PlaylistRemoteEntity)
    }

    @Test
    fun sortCustomKeepsDisplayOrder() {
        val localPlaylists = listOf(
            PlaylistMetadataEntry(1, "local", "", 1, false, -1, 1)
        )
        val remotePlaylists = listOf(
            PlaylistRemoteEntity(1, 1, "remote", "url", "", "", 0, 1)
        )

        val sorted = MergedPlaylistManager.sort(
            MergedPlaylistManager.merge(localPlaylists, remotePlaylists),
            PlaylistSortMode.CUSTOM
        )

        assertEquals(listOf("remote", "local"), sorted.map { it.orderingName })
    }

    @Test
    fun onlyCustomModeAllowsManualReordering() {
        assertEquals(
            listOf(PlaylistSortMode.CUSTOM),
            PlaylistSortMode.values().filter { it.allowsManualReorder() }
        )
    }

    @Test
    fun sortByNameComparesNumberedNamesAsText() {
        val localPlaylists = listOf(
            localPlaylist(1, "Playlist 2", 0),
            localPlaylist(2, "Playlist 10", 1),
            localPlaylist(3, "Playlist 1", 2)
        )

        val sorted = MergedPlaylistManager.sort(
            MergedPlaylistManager.merge(localPlaylists, emptyList<PlaylistRemoteEntity>()),
            PlaylistSortMode.NAME
        )

        assertEquals(
            listOf("Playlist 1", "Playlist 10", "Playlist 2"),
            sorted.map { it.orderingName }
        )
    }

    @Test
    fun sortByNamePutsLeadingSpaceBeforeLetters() {
        val localPlaylists = listOf(
            localPlaylist(1, "Playlist", 0),
            localPlaylist(2, " Playlist", 1)
        )

        val sorted = MergedPlaylistManager.sort(
            MergedPlaylistManager.merge(localPlaylists, emptyList<PlaylistRemoteEntity>()),
            PlaylistSortMode.NAME
        )

        assertEquals(listOf(" Playlist", "Playlist"), sorted.map { it.orderingName })
    }

    @Test
    fun sortByNameKeepsMergeOrderWhenNamesDifferOnlyByCase() {
        val localPlaylists = listOf(localPlaylist(1, "apple", 0))
        val remotePlaylists = listOf(remotePlaylist(1, "Apple", 1))

        val sorted = MergedPlaylistManager.sort(
            MergedPlaylistManager.merge(localPlaylists, remotePlaylists),
            PlaylistSortMode.NAME
        )

        assertEquals(listOf("apple", "Apple"), sorted.map { it.orderingName })
        assertTrue(sorted[0] is PlaylistMetadataEntry)
        assertTrue(sorted[1] is PlaylistRemoteEntity)
    }

    @Test
    fun sortByNameFoldsAsciiOnlySoAccentsSortAfterAscii() {
        val localPlaylists = listOf(
            localPlaylist(1, "école", 0),
            localPlaylist(2, "Zebra", 1)
        )

        val sorted = MergedPlaylistManager.sort(
            MergedPlaylistManager.merge(localPlaylists, emptyList<PlaylistRemoteEntity>()),
            PlaylistSortMode.NAME
        )

        assertEquals(listOf("Zebra", "école"), sorted.map { it.orderingName })
    }

    @Test
    fun sortLocalFirstPutsNullNamesLastWithinEachGroup() {
        val localPlaylists = listOf(
            localPlaylist(1, "Zebra", 0),
            localPlaylist(2, null, 1)
        )
        val remotePlaylists = listOf(
            remotePlaylist(1, "Apple", 0),
            remotePlaylist(2, null, 1)
        )

        val sorted = MergedPlaylistManager.sort(
            MergedPlaylistManager.merge(localPlaylists, remotePlaylists),
            PlaylistSortMode.LOCAL_FIRST
        )

        assertEquals(listOf("Zebra", null, "Apple", null), sorted.map { it.orderingName })
    }

    private fun localPlaylist(uid: Long, name: String?, displayIndex: Long) = PlaylistMetadataEntry(uid, name, "", displayIndex, false, -1, 1)

    private fun remotePlaylist(uid: Long, name: String?, displayIndex: Long) = PlaylistRemoteEntity(uid, 1, name, "url$uid", "", "", displayIndex, 1)
}
