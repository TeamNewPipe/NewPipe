/*
* SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
* SPDX-License-Identifier: GPL-3.0-or-later
*/

package net.newpipe.app.viewmodel.settings

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.StateFlow
import net.newpipe.app.platform.AppearanceActions
import net.newpipe.app.preferences.AppearancePreferences
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class AppearanceSettingsViewModel(
    settings: Settings,
    private val appearanceActions: AppearanceActions
) : PreferenceViewModel(settings) {

    val theme: StateFlow<String>
        field = stringFlow(AppearancePreferences.KEY_THEME, AppearancePreferences.DEFAULT_THEME)

    val nightTheme: StateFlow<String>
        field = stringFlow(AppearancePreferences.KEY_NIGHT_THEME, AppearancePreferences.DEFAULT_NIGHT_THEME)

    val holdToAppend: StateFlow<Boolean>
        field = booleanFlow(AppearancePreferences.KEY_HOLD_TO_APPEND, AppearancePreferences.DEFAULT_HOLD_TO_APPEND)

    val tabletMode: StateFlow<String>
        field = stringFlow(AppearancePreferences.KEY_TABLET_MODE, AppearancePreferences.DEFAULT_TABLET_MODE)

    val listViewMode: StateFlow<String>
        field = stringFlow(AppearancePreferences.KEY_LIST_VIEW_MODE, AppearancePreferences.DEFAULT_LIST_VIEW_MODE)

    val mainTabsPosition: StateFlow<Boolean>
        field = booleanFlow(AppearancePreferences.KEY_MAIN_TABS_POSITION, AppearancePreferences.DEFAULT_MAIN_TABS_POSITION)

    fun setTheme(value: String) {
        theme.persist(AppearancePreferences.KEY_THEME, value)
        appearanceActions.applyThemeChange(value)
    }

    fun setNightTheme(value: String) {
        nightTheme.persist(AppearancePreferences.KEY_NIGHT_THEME, value)
        appearanceActions.applyThemeChange(theme.value)
    }

    fun setHoldToAppend(value: Boolean) {
        holdToAppend.persist(AppearancePreferences.KEY_HOLD_TO_APPEND, value)
    }

    fun setTabletMode(value: String) {
        tabletMode.persist(AppearancePreferences.KEY_TABLET_MODE, value)
    }

    fun setListViewMode(value: String) {
        listViewMode.persist(AppearancePreferences.KEY_LIST_VIEW_MODE, value)
    }

    fun setMainTabsPosition(value: Boolean) {
        mainTabsPosition.persist(AppearancePreferences.KEY_MAIN_TABS_POSITION, value)
    }
}
