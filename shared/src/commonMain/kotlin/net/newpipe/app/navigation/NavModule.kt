/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.navigation

import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.staticCompositionLocalOf
import co.touchlab.kermit.Logger
import net.newpipe.app.screen.about.AboutScreen
import net.newpipe.app.screen.settings.AppearanceSettingsScreen
import net.newpipe.app.screen.settings.BackupRestoreSettingsScreen
import net.newpipe.app.screen.settings.ChannelNotificationSettingsScreen
import net.newpipe.app.screen.settings.ContentSettingsScreen
import net.newpipe.app.screen.settings.DebugSettingsScreen
import net.newpipe.app.screen.settings.DownloadSettingsScreen
import net.newpipe.app.screen.settings.HistorySettingsScreen
import net.newpipe.app.screen.settings.MainPageContentSettingsScreen
import net.newpipe.app.screen.settings.NotificationSettingsScreen
import net.newpipe.app.screen.settings.PeertubeInstanceSettingsScreen
import net.newpipe.app.screen.settings.PlayerNotificationSettingsScreen
import net.newpipe.app.screen.settings.PlayerSettingsScreen
import net.newpipe.app.screen.settings.SettingsHomeScreen
import net.newpipe.app.screen.settings.SettingsSearchScreen
import net.newpipe.app.screen.settings.UpdateSettingsScreen
import net.newpipe.app.screen.settings.VideoAudioSettingsScreen
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

/**
 * Navigation module to make navigation easier with nav3
 *
 * There is currently no annotation to handle this so we are using DSL API of Koin
 */
@OptIn(KoinExperimentalAPI::class)
fun navModule() = module {
    navigation<Destination.About> {
        AboutScreen()
    }

    navigation<Destination.Settings> {
        SettingsHomeScreen()
    }

    navigation<Destination.AppearanceSettings> {
        AppearanceSettingsScreen()
    }

    navigation<Destination.VideoAudioSettings> {
        VideoAudioSettingsScreen()
    }

    navigation<Destination.PlayerSettings> {
        PlayerSettingsScreen()
    }

    navigation<Destination.DebugSettings> {
        DebugSettingsScreen()
    }

    navigation<Destination.DownloadSettings> {
        DownloadSettingsScreen()
    }

    navigation<Destination.HistorySettings> {
        HistorySettingsScreen()
    }

    navigation<Destination.ContentSettings> {
        ContentSettingsScreen()
    }

    navigation<Destination.NotificationSettings> {
        NotificationSettingsScreen()
    }

    navigation<Destination.UpdateSettings> {
        UpdateSettingsScreen()
    }

    navigation<Destination.BackupRestoreSettings> {
        BackupRestoreSettingsScreen()
    }

    navigation<Destination.PlayerNotificationSettings> {
        PlayerNotificationSettingsScreen()
    }

    navigation<Destination.ChannelNotificationSettings> {
        ChannelNotificationSettingsScreen()
    }

    navigation<Destination.PeertubeInstanceSettings> {
        PeertubeInstanceSettingsScreen()
    }

    navigation<Destination.MainPageContentSettings> {
        MainPageContentSettingsScreen()
    }

    navigation<Destination.SettingsSearch> {
        SettingsSearchScreen()
    }
}

/**
 * Helper to navigate up and to different destinations in compose
 * @param backstack Backstack shown by the [NavDisplay] owning this navigator
 * @param onCloseRequest Closes the host once there is nothing left to navigate up to
 */
class Navigator(
    val backstack: SnapshotStateList<Destination>,
    private val onCloseRequest: () -> Unit
) {

    /**
     * Navigates to the given destination, unless it is already shown
     */
    fun navigateTo(destination: Destination) {
        if (backstack.lastOrNull() != destination) {
            backstack.add(destination)
        }
    }

    /**
     * Navigates to the given destination, which takes the place of the current one in the backstack
     */
    fun replaceCurrent(destination: Destination) {
        backstack[backstack.lastIndex] = destination
    }

    /**
     * Navigates to the previous entry in the backstack
     */
    fun navigateUp() = when {
        backstack.size > 1 -> backstack.removeLastOrNull()

        else -> {
            Logger.i(messageString = "Cannot remove the only entry in backstack!")
            onCloseRequest()
        }
    }
}

/**
 * Navigator of the closest [NavDisplay]
 */
val LocalNavigator = staticCompositionLocalOf<Navigator> {
    error("No Navigator provided, the screen must be shown inside NavDisplay")
}
