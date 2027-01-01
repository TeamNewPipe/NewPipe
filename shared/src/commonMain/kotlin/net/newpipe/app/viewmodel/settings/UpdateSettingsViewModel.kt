/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.viewmodel.settings

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.StateFlow
import net.newpipe.app.platform.UpdateActions
import net.newpipe.app.preferences.UpdatePreferences.DEFAULT_UPDATE_APP
import net.newpipe.app.preferences.UpdatePreferences.KEY_UPDATE_APP
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class UpdateSettingsViewModel(
    settings: Settings,
    private val updateActions: UpdateActions
) : PreferenceViewModel(settings) {

    val updateChecksEnabled: StateFlow<Boolean>
        field = booleanFlow(KEY_UPDATE_APP, DEFAULT_UPDATE_APP)

    fun setUpdateChecksEnabled(value: Boolean) {
        updateChecksEnabled.persist(KEY_UPDATE_APP, value)
        if (value) {
            updateActions.checkForUpdates()
        }
    }
}
