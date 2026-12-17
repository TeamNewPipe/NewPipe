/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Destinations for navigation in compose
 */
@Serializable
sealed interface Destination : NavKey {

    @Serializable
    data object SettingsSearch : Destination

    @Serializable
    data object PeertubeInstanceSettings : Destination

    @Serializable
    data object MainPageContentSettings : Destination

    @Serializable
    data object ChannelNotificationSettings : Destination

    @Serializable
    data object BackupRestoreSettings : Destination

    @Serializable
    data object PlayerNotificationSettings : Destination

    @Serializable
    data object UpdateSettings : Destination

    @Serializable
    data object ContentSettings : Destination

    @Serializable
    data object HistorySettings : Destination

    @Serializable
    data object NotificationSettings : Destination

    @Serializable
    data object DownloadSettings : Destination

    @Serializable
    data object DebugSettings : Destination

    @Serializable
    data object PlayerSettings : Destination

    @Serializable
    data object VideoAudioSettings : Destination

    @Serializable
    data object AppearanceSettings : Destination

    @Serializable
    data object Settings : Destination

    @Serializable
    data object About : Destination
}
