/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.platform

import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import net.newpipe.app.model.FeedGroupInfo
import net.newpipe.app.model.PeertubeInstance
import net.newpipe.app.model.SavedPlaylist
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.model.SubscribedChannel

interface ContentActions {
    val usesSystemAppLanguageSettings: Boolean

    fun systemAppLanguageName(): String?

    fun openSystemAppLanguageSettings()

    fun applyAppLanguage(languageCode: String)

    fun applyImageQuality(quality: String)

    fun applyYoutubeRestrictedMode(enabled: Boolean)

    fun applyContentLocalization()

    suspend fun fetchPeertubeInstanceName(url: String): String?

    fun applyPeertubeInstance(instance: PeertubeInstance)

    fun streamingServices(): List<StreamingServiceInfo>

    fun defaultKioskId(): String?

    fun feedGroupIconResources(): Map<Int, Int>

    fun subscribedChannels(): Flow<List<SubscribedChannel>>

    fun savedPlaylists(): Flow<List<SavedPlaylist>>

    fun feedGroups(): Flow<List<FeedGroupInfo>>
}

internal object NoOpContentActions : ContentActions {

    override val usesSystemAppLanguageSettings = false

    override fun systemAppLanguageName(): String? = null

    override fun openSystemAppLanguageSettings() = logUnsupported("openSystemAppLanguageSettings")

    override fun applyAppLanguage(languageCode: String) = logUnsupported("applyAppLanguage")

    override fun applyImageQuality(quality: String) = logUnsupported("applyImageQuality")

    override fun applyYoutubeRestrictedMode(enabled: Boolean) = logUnsupported("applyYoutubeRestrictedMode")

    override fun applyContentLocalization() = logUnsupported("applyContentLocalization")

    override suspend fun fetchPeertubeInstanceName(url: String): String? = null

    override fun applyPeertubeInstance(instance: PeertubeInstance) = logUnsupported("applyPeertubeInstance")

    override fun streamingServices(): List<StreamingServiceInfo> = emptyList()

    override fun defaultKioskId(): String? = null

    override fun feedGroupIconResources(): Map<Int, Int> = emptyMap()

    // Empty lists rather than no emission, so the pickers show their empty text instead of loading forever
    override fun subscribedChannels(): Flow<List<SubscribedChannel>> = flowOf(emptyList())

    override fun savedPlaylists(): Flow<List<SavedPlaylist>> = flowOf(emptyList())

    override fun feedGroups(): Flow<List<FeedGroupInfo>> = flowOf(emptyList())

    private fun logUnsupported(action: String) = Logger.w(
        messageString = "Content action '$action' is unsupported on this platform"
    )
}
