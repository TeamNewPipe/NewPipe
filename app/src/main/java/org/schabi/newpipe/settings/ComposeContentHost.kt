/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.settings

import android.content.Context
import coil3.SingletonImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.withContext
import net.newpipe.app.model.FeedGroupInfo
import net.newpipe.app.model.SavedPlaylist
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.model.SubscribedChannel
import net.newpipe.app.platform.ContentHost
import org.schabi.newpipe.DownloaderImpl
import org.schabi.newpipe.NewPipeDatabase
import org.schabi.newpipe.database.playlist.PlaylistMetadataEntry
import org.schabi.newpipe.database.playlist.model.PlaylistRemoteEntity
import org.schabi.newpipe.error.ErrorUtil
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.services.peertube.PeertubeInstance
import org.schabi.newpipe.local.bookmark.MergedPlaylistManager
import org.schabi.newpipe.local.playlist.LocalPlaylistManager
import org.schabi.newpipe.local.playlist.RemotePlaylistManager
import org.schabi.newpipe.local.subscription.FeedGroupIcon
import org.schabi.newpipe.local.subscription.SubscriptionManager
import org.schabi.newpipe.player.helper.PlayerHelper
import org.schabi.newpipe.util.Localization
import org.schabi.newpipe.util.ServiceHelper
import org.schabi.newpipe.util.image.ImageStrategy
import org.schabi.newpipe.util.image.PreferredImageQuality

class ComposeContentHost(private val context: Context) : ContentHost {

    private val database by lazy { NewPipeDatabase.getInstance(context) }

    override fun applyImageQuality(quality: String) {
        ImageStrategy.setPreferredImageQuality(PreferredImageQuality.fromPreferenceKey(context, quality))
        val loader = SingletonImageLoader.get(context)
        loader.memoryCache?.clear()
        loader.diskCache?.clear()
    }

    override fun applyYoutubeRestrictedMode(enabled: Boolean) = DownloaderImpl.getInstance().updateYoutubeRestrictedModeCookies(enabled)

    override fun applyContentLocalization() {
        NewPipe.setupLocalization(
            Localization.getPreferredLocalization(context),
            Localization.getPreferredContentCountry(context)
        )
        PlayerHelper.resetFormat()
    }

    override suspend fun fetchPeertubeInstanceName(url: String): String? = withContext(Dispatchers.IO) {
        runCatching { PeertubeInstance(url).apply { fetchInstanceMetaData() }.name }.getOrNull()
    }

    override fun applyPeertubeInstance(url: String, name: String) {
        ServiceList.PeerTube.instance = PeertubeInstance(url, name)
    }

    override fun streamingServices(): List<StreamingServiceInfo> = NewPipe.getServices().map { service ->
        StreamingServiceInfo(
            serviceId = service.serviceId,
            name = service.serviceInfo.name,
            kioskIds = runCatching { service.kioskList.availableKiosks.toList() }.getOrDefault(emptyList())
        )
    }

    override fun defaultKioskId(): String? = runCatching {
        NewPipe.getService(ServiceHelper.getSelectedServiceId(context)).kioskList.defaultKioskId
    }.getOrNull()

    override fun feedGroupIconResources(): Map<Int, Int> = FeedGroupIcon.entries.associate { icon ->
        icon.id to icon.drawableResource
    }

    override fun subscribedChannels(): Flow<List<SubscribedChannel>> = SubscriptionManager(context)
        .subscriptions()
        .asFlow()
        .map { subscriptions ->
            subscriptions.map { subscription ->
                SubscribedChannel(
                    serviceId = subscription.serviceId,
                    url = subscription.url.orEmpty(),
                    name = subscription.name.orEmpty(),
                    avatarUrl = subscription.avatarUrl.loadableImageUrl()
                )
            }
        }
        .reportErrors("Loading subscription")

    override fun savedPlaylists(): Flow<List<SavedPlaylist>> = MergedPlaylistManager
        .getMergedOrderedPlaylists(LocalPlaylistManager(database), RemotePlaylistManager(database))
        .asFlow()
        .map { playlists ->
            playlists.mapNotNull { playlist ->
                when (playlist) {
                    is PlaylistMetadataEntry -> SavedPlaylist.Local(
                        playlistId = playlist.uid,
                        name = playlist.orderingName.orEmpty(),
                        thumbnailUrl = playlist.thumbnailUrl.loadableImageUrl()
                    )

                    is PlaylistRemoteEntity -> SavedPlaylist.Remote(
                        serviceId = playlist.serviceId,
                        url = playlist.url.orEmpty(),
                        name = playlist.orderingName.orEmpty(),
                        thumbnailUrl = playlist.thumbnailUrl.loadableImageUrl()
                    )

                    else -> null
                }
            }
        }
        .reportErrors("Loading playlists")

    override fun feedGroups(): Flow<List<FeedGroupInfo>> = database.feedGroupDAO()
        .getAll()
        .asFlow()
        .map { groups ->
            groups.map { group ->
                FeedGroupInfo(
                    groupId = group.uid,
                    name = group.name,
                    iconId = group.icon.id,
                    iconRes = group.icon.drawableResource
                )
            }
        }
        .reportErrors("Loading Feed Groups")

    // Database urls skip ImageStrategy's quality choice, so check it here like CoilHelper does
    private fun String?.loadableImageUrl(): String? = takeIf { url -> !url.isNullOrEmpty() && ImageStrategy.shouldLoadImages() }

    // Reports like the legacy pickers, then shows the empty text instead of loading forever
    private fun <T> Flow<List<T>>.reportErrors(request: String): Flow<List<T>> = catch { error ->
        ErrorUtil.showUiErrorSnackbar(context, request, error)
        emit(emptyList())
    }
}
