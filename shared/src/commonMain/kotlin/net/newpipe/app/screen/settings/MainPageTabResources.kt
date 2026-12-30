/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings

import androidx.compose.runtime.Composable
import net.newpipe.app.model.MainPageTab
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.resources.feedGroupIcon
import net.newpipe.app.resources.kioskIcon
import net.newpipe.app.resources.kioskName
import net.newpipe.app.screen.settings.model.MainPageTabType
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.blank_page_summary
import newpipe.shared.generated.resources.channel_page_summary
import newpipe.shared.generated.resources.default_kiosk_page_summary
import newpipe.shared.generated.resources.feed_group_page_summary
import newpipe.shared.generated.resources.feed_groups_header_title
import newpipe.shared.generated.resources.fragment_feed_title
import newpipe.shared.generated.resources.ic_asterisk
import newpipe.shared.generated.resources.ic_bookmark
import newpipe.shared.generated.resources.ic_crop_portrait
import newpipe.shared.generated.resources.ic_history
import newpipe.shared.generated.resources.ic_subscriptions
import newpipe.shared.generated.resources.ic_tv
import newpipe.shared.generated.resources.ic_whatshot
import newpipe.shared.generated.resources.kiosk_page_summary
import newpipe.shared.generated.resources.local
import newpipe.shared.generated.resources.playlist_page_summary
import newpipe.shared.generated.resources.tab_bookmarks
import newpipe.shared.generated.resources.tab_subscriptions
import newpipe.shared.generated.resources.title_activity_history
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

private const val UNKNOWN_SERVICE_NAME = "<unknown>"

/**
 * @param feedGroupIconIds the host's drawable resources mapped to FeedGroupIcon ids
 */
internal fun MainPageTab.icon(defaultKioskId: String?, feedGroupIconIds: Map<Int, Int>): DrawableResource = when (this) {
    MainPageTab.Blank -> Res.drawable.ic_crop_portrait
    MainPageTab.Subscriptions -> Res.drawable.ic_tv
    MainPageTab.Feed -> Res.drawable.ic_subscriptions
    MainPageTab.Bookmarks -> Res.drawable.ic_bookmark
    MainPageTab.History -> Res.drawable.ic_history
    MainPageTab.DefaultKiosk -> kioskIcon(defaultKioskId)
    is MainPageTab.Kiosk -> kioskIcon(kioskId)
    is MainPageTab.Channel -> Res.drawable.ic_tv
    is MainPageTab.LocalPlaylist, is MainPageTab.RemotePlaylist -> Res.drawable.ic_bookmark
    is MainPageTab.FeedGroup -> feedGroupIcon(iconRes?.let(feedGroupIconIds::get))
}

/**
 * Names the tab like the legacy screen, with picked tabs prefixed by their service or origin
 */
@Composable
internal fun MainPageTab.title(services: List<StreamingServiceInfo>): String {
    fun serviceName(serviceId: Int) = services.firstOrNull { service -> service.serviceId == serviceId }?.name
        ?: UNKNOWN_SERVICE_NAME

    return when (this) {
        MainPageTab.Blank -> stringResource(Res.string.blank_page_summary)
        MainPageTab.Subscriptions -> stringResource(Res.string.tab_subscriptions)
        MainPageTab.Feed -> stringResource(Res.string.fragment_feed_title)
        MainPageTab.Bookmarks -> stringResource(Res.string.tab_bookmarks)
        MainPageTab.History -> stringResource(Res.string.title_activity_history)
        MainPageTab.DefaultKiosk -> stringResource(Res.string.default_kiosk_page_summary)
        is MainPageTab.Kiosk -> "${serviceName(serviceId)}/${kioskName(kioskId)}"
        is MainPageTab.Channel -> "${serviceName(serviceId)}/$name"
        is MainPageTab.LocalPlaylist -> "${stringResource(Res.string.local)}/$name"
        is MainPageTab.RemotePlaylist -> "${serviceName(serviceId)}/$name"
        is MainPageTab.FeedGroup -> "${stringResource(Res.string.feed_groups_header_title)}/$name"
    }
}

internal fun MainPageTabType.icon(): DrawableResource = when (this) {
    MainPageTabType.KIOSK, MainPageTabType.DEFAULT_KIOSK -> Res.drawable.ic_whatshot
    MainPageTabType.CHANNEL -> Res.drawable.ic_tv
    MainPageTabType.PLAYLIST -> Res.drawable.ic_bookmark
    MainPageTabType.FEED_GROUP -> Res.drawable.ic_asterisk
    else -> checkNotNull(simpleTab).icon(defaultKioskId = null, feedGroupIconIds = emptyMap())
}

@Composable
internal fun MainPageTabType.title(): String = when (this) {
    MainPageTabType.KIOSK -> stringResource(Res.string.kiosk_page_summary)
    MainPageTabType.CHANNEL -> stringResource(Res.string.channel_page_summary)
    MainPageTabType.PLAYLIST -> stringResource(Res.string.playlist_page_summary)
    MainPageTabType.FEED_GROUP -> stringResource(Res.string.feed_group_page_summary)
    else -> checkNotNull(simpleTab).title(services = emptyList())
}
