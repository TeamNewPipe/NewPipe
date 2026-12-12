/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.platform

import kotlinx.coroutines.flow.Flow
import net.newpipe.app.model.FeedGroupInfo
import net.newpipe.app.model.SavedPlaylist
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.model.SubscribedChannel

/**
 * Hooks into the image, network, extractor and database helpers that still live in the current Android app
 */
interface ContentHost {

    fun applyImageQuality(quality: String)

    fun applyYoutubeRestrictedMode(enabled: Boolean)

    fun applyContentLocalization()

    suspend fun fetchPeertubeInstanceName(url: String): String?

    fun applyPeertubeInstance(url: String, name: String)

    fun streamingServices(): List<StreamingServiceInfo>

    fun defaultKioskId(): String?

    fun feedGroupIconResources(): Map<Int, Int>

    fun subscribedChannels(): Flow<List<SubscribedChannel>>

    fun savedPlaylists(): Flow<List<SavedPlaylist>>

    fun feedGroups(): Flow<List<FeedGroupInfo>>
}
