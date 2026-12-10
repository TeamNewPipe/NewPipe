package org.schabi.newpipe.local.playlist

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.schabi.newpipe.database.AppDatabase
import org.schabi.newpipe.database.playlist.model.PlaylistEntity
import org.schabi.newpipe.database.stream.model.StreamEntity
import org.schabi.newpipe.extractor.stream.StreamType
import org.schabi.newpipe.testUtil.TestDatabase
import org.schabi.newpipe.testUtil.TrampolineSchedulerRule

class LocalPlaylistManagerTest {

    private lateinit var manager: LocalPlaylistManager
    private lateinit var database: AppDatabase

    @get:Rule
    val trampolineScheduler = TrampolineSchedulerRule()

    @Before
    fun setup() {
        database = TestDatabase.createReplacingNewPipeDatabase()
        manager = LocalPlaylistManager(database)
    }

    @After
    fun cleanUp() {
        database.close()
    }

    @Test
    fun createPlaylist() {
        val NEWPIPE_URL = "https://newpipe.net/"
        val stream = StreamEntity(
            serviceId = 1,
            url = NEWPIPE_URL,
            title = "title",
            streamType = StreamType.VIDEO_STREAM,
            duration = 1,
            uploader = "uploader",
            uploaderUrl = NEWPIPE_URL
        )

        val result = manager.createPlaylist("name", listOf(stream))

        // This should not behave like this.
        // Currently list of all stream ids is returned instead of playlist id
        result.test().await().assertValue(listOf(1L))
    }

    @Test
    fun createPlaylist_emptyPlaylistMustReturnEmpty() {
        val result = manager.createPlaylist("name", emptyList())

        // This should not behave like this.
        // It should throw an error because currently the result is null
        result.test().await().assertComplete()
        manager.getPlaylists().test().awaitCount(1).assertValue(mutableListOf())
    }

    @Test()
    fun createPlaylist_nonExistentStreamsAreUpserted() {
        val stream = StreamEntity(
            serviceId = 1,
            url = "https://newpipe.net/",
            title = "title",
            streamType = StreamType.VIDEO_STREAM,
            duration = 1,
            uploader = "uploader",
            uploaderUrl = "https://newpipe.net/"
        )
        database.streamDAO().insert(stream)
        val upserted = StreamEntity(
            serviceId = 1,
            url = "https://newpipe.net/2",
            title = "title2",
            streamType = StreamType.VIDEO_STREAM,
            duration = 1,
            uploader = "uploader",
            uploaderUrl = "https://newpipe.net/"
        )

        val result = manager.createPlaylist("name", listOf(stream, upserted))

        result.test().await().assertComplete()
        database.streamDAO().getAll().test().awaitCount(1).assertValue(listOf(stream, upserted))
    }

    @Test
    fun getPlaylistDuplicates_ordersByNameOrDisplayOrder() {
        val names: List<String?> = listOf("banana", "Apple", "cherry", null, "apple", "", "Zebra")
        names.forEachIndexed { index, name ->
            database.playlistDAO().insert(
                PlaylistEntity(
                    name = name,
                    isThumbnailPermanent = false,
                    thumbnailStreamId = -1,
                    displayIndex = index.toLong()
                )
            )
        }

        val byName = manager.getPlaylistDuplicates("https://newpipe.net/", true)
            .blockingFirst()
        assertEquals(
            listOf("", "Apple", "apple", "banana", "cherry", "Zebra", null),
            byName.map { it.orderingName }
        )

        val byDisplayOrder = manager.getPlaylistDuplicates("https://newpipe.net/", false)
            .blockingFirst()
        assertEquals(
            listOf("banana", "Apple", "cherry", null, "apple", "", "Zebra"),
            byDisplayOrder.map { it.orderingName }
        )
    }

    @Test
    fun getPlaylistDuplicates_sortsNumberedNamesSpacesAndAccentsAsText() {
        val names: List<String?> = listOf(
            "Playlist 2",
            "Zebra",
            " Playlist",
            "Playlist 10",
            "école",
            "Playlist 1"
        )
        names.forEachIndexed { index, name ->
            database.playlistDAO().insert(
                PlaylistEntity(
                    name = name,
                    isThumbnailPermanent = false,
                    thumbnailStreamId = -1,
                    displayIndex = index.toLong()
                )
            )
        }

        val byName = manager.getPlaylistDuplicates("https://newpipe.net/", true)
            .blockingFirst()

        assertEquals(
            listOf(" Playlist", "Playlist 1", "Playlist 10", "Playlist 2", "Zebra", "école"),
            byName.map { it.orderingName }
        )
    }
}
