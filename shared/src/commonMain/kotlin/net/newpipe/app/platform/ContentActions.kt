/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.platform

import co.touchlab.kermit.Logger
import net.newpipe.app.model.PeertubeInstance
import net.newpipe.app.model.StreamingServiceInfo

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

    private fun logUnsupported(action: String) = Logger.w(messageString = "Content action '$action' is unsupported on this platform")

    override fun streamingServices(): List<StreamingServiceInfo> = emptyList()

    override fun defaultKioskId(): String? = null

    override fun feedGroupIconResources(): Map<Int, Int> = emptyMap()
}
