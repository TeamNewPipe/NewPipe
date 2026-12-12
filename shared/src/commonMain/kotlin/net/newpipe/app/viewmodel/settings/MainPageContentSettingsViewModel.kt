/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.viewmodel.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.Json
import net.newpipe.app.model.FeedGroupInfo
import net.newpipe.app.model.MainPageTab
import net.newpipe.app.model.SavedPlaylist
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.model.SubscribedChannel
import net.newpipe.app.platform.ContentActions
import net.newpipe.app.preferences.MainPageTabsPreferences
import net.newpipe.app.preferences.MainPageTabsPreferences.DEFAULT_TABS
import net.newpipe.app.preferences.MainPageTabsPreferences.KEY_SAVED_TABS
import net.newpipe.app.screen.settings.model.MainPageTabEntry
import org.koin.core.annotation.KoinViewModel

private const val STOP_TIMEOUT_MILLIS = 5_000L

@KoinViewModel
class MainPageContentSettingsViewModel(
    private val settings: Settings,
    contentActions: ContentActions,
    private val json: Json
) : ViewModel() {

    val services: List<StreamingServiceInfo> = contentActions.streamingServices()

    val defaultKioskId: String? = contentActions.defaultKioskId()

    /**
     * The host's drawable resources, as feed group tabs store them, mapped to FeedGroupIcon ids
     */
    val feedGroupIconIds: Map<Int, Int> = contentActions.feedGroupIconResources()
        .entries
        .associate { (iconId, iconRes) -> iconRes to iconId }

    // The picker lists are null while loading, so the pickers can show a spinner like the legacy ones
    val channels: StateFlow<List<SubscribedChannel>?> = contentActions.subscribedChannels()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val playlists: StateFlow<List<SavedPlaylist>?> = contentActions.savedPlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val feedGroups: StateFlow<List<FeedGroupInfo>?> = contentActions.feedGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private var nextKey = 0L

    private val savedTabs = MainPageTabsPreferences.decodeTabs(json, settings.getStringOrNull(KEY_SAVED_TABS))

    val savedTabsInvalid: StateFlow<Boolean>
        field = MutableStateFlow(savedTabs == null)

    val tabs: StateFlow<List<MainPageTabEntry>>
        field = MutableStateFlow((savedTabs ?: DEFAULT_TABS).map(::entry))

    fun add(tab: MainPageTab) = save(tabs.value + entry(tab))

    fun remove(key: Long) {
        val remaining = tabs.value.filterNot { entry -> entry.key == key }
        save(remaining.ifEmpty { listOf(entry(MainPageTab.Blank)) })
    }

    fun move(fromKey: Long, toKey: Long) {
        val reordered = tabs.value.toMutableList()
        val from = reordered.indexOfFirst { entry -> entry.key == fromKey }
        val to = reordered.indexOfFirst { entry -> entry.key == toKey }
        if (from < 0 || to < 0) {
            return
        }
        reordered.add(to, reordered.removeAt(from))
        save(reordered)
    }

    fun restoreDefaults() {
        settings.remove(KEY_SAVED_TABS)
        tabs.value = DEFAULT_TABS.map(::entry)
    }

    fun onSavedTabsInvalidShown() {
        savedTabsInvalid.value = false
    }

    private fun entry(tab: MainPageTab) = MainPageTabEntry(key = nextKey++, tab = tab)

    private fun save(entries: List<MainPageTabEntry>) {
        settings.putString(KEY_SAVED_TABS, MainPageTabsPreferences.encodeTabs(json, entries.map { entry -> entry.tab }))
        tabs.value = entries
    }
}
