/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.viewmodel.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.russhwolf.settings.Settings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import net.newpipe.app.composable.loadEntries
import net.newpipe.app.platform.BuildInfo
import net.newpipe.app.platform.PlayerSettingsSections
import net.newpipe.app.screen.settings.model.PreferenceSearchItem
import net.newpipe.app.screen.settings.model.SearchableSetting
import net.newpipe.app.screen.settings.searchableSettings
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray
import org.koin.core.annotation.KoinViewModel

private const val SEARCH_DEBOUNCE_MILLIS = 200L
private const val STOP_TIMEOUT_MILLIS = 5_000L

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@KoinViewModel
class SettingsSearchViewModel(
    settings: Settings,
    buildInfo: BuildInfo,
    playerSettings: PlayerSettingsSections
) : ViewModel() {

    private val query = MutableStateFlow("")

    private val items = viewModelScope.async {
        searchableSettings(
            isReleaseApk = buildInfo.isReleaseApk,
            isDebug = buildInfo.isDebug,
            playerSettings = playerSettings.searchableSettings
        ).map { setting -> setting.toSearchItem(settings) }
    }

    /**
     * Settings matching the query, best matches first, or null while the query is blank
     */
    val results: StateFlow<List<PreferenceSearchItem>?> = query
        // Wait for the user to stop typing, like the legacy search
        .debounce { text -> if (text.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
        .mapLatest { text ->
            if (text.isBlank()) null else PreferenceFuzzySearch.search(items.await(), text)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    fun search(text: String) {
        query.value = text
    }
}

internal suspend fun SearchableSetting.toSearchItem(settings: Settings): PreferenceSearchItem {
    val entries = options.loadEntries()
    val currentValue = valueKey?.let { key -> settings.getString(key, defaultValue.orEmpty()) }
    val currentName = entries.firstOrNull { entry -> entry.value == currentValue }?.title
    val entryNames = entries.map { entry -> entry.title } +
        optionNames?.let { names -> getStringArray(names) }.orEmpty()

    return PreferenceSearchItem(
        title = getString(title),
        summary = when {
            summary == null -> ""
            currentName != null -> getString(summary, currentName)
            else -> getString(summary)
        },
        entries = entryNames.joinToString(","),
        breadcrumbs = breadcrumbs.map { breadcrumb -> getString(breadcrumb) }.joinToString(" > "),
        destination = destination
    )
}
