package org.schabi.newpipe.local.bookmark

import android.content.Context
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PlaylistSortModeTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = PreferenceManager.getDefaultSharedPreferences(context)

    @Before
    @After
    fun removeSortPreference() {
        preferences.edit().remove(PlaylistSortMode.PREFERENCE_KEY).commit()
    }

    @Test
    fun missingPreferenceDefaultsToCustom() {
        assertEquals(PlaylistSortMode.CUSTOM, PlaylistSortMode.fromPreferences(context))
    }

    @Test
    fun explicitNameIsHonored() {
        PlaylistSortMode.NAME.save(context)
        assertEquals(PlaylistSortMode.NAME, PlaylistSortMode.fromPreferences(context))
    }

    @Test
    fun explicitLocalFirstIsHonored() {
        PlaylistSortMode.LOCAL_FIRST.save(context)
        assertEquals(PlaylistSortMode.LOCAL_FIRST, PlaylistSortMode.fromPreferences(context))
    }

    @Test
    fun explicitCustomIsHonored() {
        PlaylistSortMode.CUSTOM.save(context)
        assertEquals(PlaylistSortMode.CUSTOM, PlaylistSortMode.fromPreferences(context))
    }
}
