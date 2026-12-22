/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.platform

import android.app.LocaleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import net.newpipe.app.model.FeedGroupInfo
import net.newpipe.app.model.PeertubeInstance
import net.newpipe.app.model.SavedPlaylist
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.model.SubscribedChannel
import net.newpipe.app.preferences.ContentPreferences
import org.koin.core.annotation.Singleton

@Singleton(binds = [ContentActions::class])
class AndroidContentActions(private val context: Context) : ContentActions {

    private val host: ContentHost? = loadHost(context, HOST_CLASS)

    // Android 13 moved per-app languages into the system settings
    override val usesSystemAppLanguageSettings: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    override fun systemAppLanguageName(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return null
        }
        val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
        return if (locales.isEmpty) null else locales[0].displayName
    }

    override fun openSystemAppLanguageSettings() {
        try {
            context.startActivity(
                Intent(
                    AndroidSettings.ACTION_APP_LOCALE_SETTINGS,
                    Uri.fromParts(SCHEME_PACKAGE, context.packageName, null)
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (exception: ActivityNotFoundException) {
            Logger.e(messageString = "No activity found for app language settings", throwable = exception)
        }
    }

    override fun applyAppLanguage(languageCode: String) = AppCompatDelegate.setApplicationLocales(
        when (languageCode) {
            ContentPreferences.DEFAULT_LOCALIZATION -> LocaleListCompat.getEmptyLocaleList()
            else -> LocaleListCompat.forLanguageTags(languageCode)
        }
    )

    override fun applyImageQuality(quality: String) {
        host?.applyImageQuality(quality)
    }

    override fun applyYoutubeRestrictedMode(enabled: Boolean) {
        host?.applyYoutubeRestrictedMode(enabled)
    }

    override fun applyContentLocalization() {
        host?.applyContentLocalization()
    }

    override suspend fun fetchPeertubeInstanceName(url: String): String? = host?.fetchPeertubeInstanceName(url)

    override fun applyPeertubeInstance(instance: PeertubeInstance) {
        host?.applyPeertubeInstance(instance.url, instance.name)
    }

    override fun streamingServices(): List<StreamingServiceInfo> = host?.streamingServices().orEmpty()

    override fun defaultKioskId(): String? = host?.defaultKioskId()

    override fun feedGroupIconResources(): Map<Int, Int> = host?.feedGroupIconResources().orEmpty()

    override fun subscribedChannels(): Flow<List<SubscribedChannel>> = host?.subscribedChannels() ?: flowOf(emptyList())

    override fun savedPlaylists(): Flow<List<SavedPlaylist>> = host?.savedPlaylists() ?: flowOf(emptyList())

    override fun feedGroups(): Flow<List<FeedGroupInfo>> = host?.feedGroups() ?: flowOf(emptyList())

    private companion object {
        const val HOST_CLASS = "org.schabi.newpipe.settings.ComposeContentHost"
        const val SCHEME_PACKAGE = "package"
    }
}
