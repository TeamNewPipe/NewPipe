/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import net.newpipe.app.extensions.withKoin
import net.newpipe.app.model.FeedGroupInfo
import net.newpipe.app.model.MainPageTab
import net.newpipe.app.model.SavedPlaylist
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.model.SubscribedChannel
import net.newpipe.app.screen.settings.model.MainPageTabEntry
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.blank_page_summary
import newpipe.shared.generated.resources.channel_page_summary
import newpipe.shared.generated.resources.feed_group_page_summary
import newpipe.shared.generated.resources.fragment_feed_title
import newpipe.shared.generated.resources.kiosk_page_summary
import newpipe.shared.generated.resources.local
import newpipe.shared.generated.resources.no_channel_subscribed_yet
import newpipe.shared.generated.resources.ok
import newpipe.shared.generated.resources.playlist_page_summary
import newpipe.shared.generated.resources.restore_defaults
import newpipe.shared.generated.resources.tab_choose
import newpipe.shared.generated.resources.tab_subscriptions
import newpipe.shared.generated.resources.title_activity_history
import newpipe.shared.generated.resources.trending
import org.jetbrains.compose.resources.getString
import org.koin.dsl.module

@OptIn(ExperimentalTestApi::class)
class MainPageContentSettingsScreenTest {

    private val emptySettings = module {
        single<Settings> { MapSettings() }
    }

    private val youtube = StreamingServiceInfo(serviceId = 0, name = "YouTube", kioskIds = listOf("Trending"))

    private fun entries(vararg tabs: MainPageTab) = tabs.mapIndexed { index, tab -> MainPageTabEntry(index.toLong(), tab) }

    @Test
    fun rendersTheTabsWithTheirOrigin() = runComposeUiTest {
        withKoin(
            modules = listOf(emptySettings),
            content = {
                MainPageContentSettingsScreenContent(
                    tabs = entries(
                        MainPageTab.Feed,
                        MainPageTab.Kiosk(serviceId = 0, kioskId = "Trending"),
                        MainPageTab.LocalPlaylist(playlistId = 1, name = "Music")
                    ),
                    services = listOf(youtube)
                )
            },
            onContent = {
                onNodeWithText(getString(Res.string.fragment_feed_title)).assertIsDisplayed()
                onNodeWithText("YouTube/${getString(Res.string.trending)}").assertIsDisplayed()
                onNodeWithText("${getString(Res.string.local)}/Music").assertIsDisplayed()
            }
        )
    }

    @Test
    fun addDialogOffersWhatLegacyOffersForTheDefaultTabs() = runComposeUiTest {
        withKoin(
            modules = listOf(emptySettings),
            content = { MainPageContentSettingsScreenContent() },
            onContent = {
                onNodeWithContentDescription(getString(Res.string.tab_choose)).performClick()
                listOf(
                    Res.string.blank_page_summary,
                    Res.string.title_activity_history,
                    Res.string.kiosk_page_summary,
                    Res.string.channel_page_summary,
                    Res.string.playlist_page_summary,
                    Res.string.feed_group_page_summary
                ).forEach { title -> onNodeWithText(getString(title)).assertIsDisplayed() }
            }
        )
    }

    @Test
    fun addDialogLeavesOutSimpleTabsAlreadyShown() = runComposeUiTest {
        var added: MainPageTab? = null
        withKoin(
            modules = listOf(emptySettings),
            content = {
                MainPageContentSettingsScreenContent(
                    tabs = entries(MainPageTab.Feed),
                    onAdd = { tab -> added = tab }
                )
            },
            onContent = {
                onNodeWithContentDescription(getString(Res.string.tab_choose)).performClick()
                // Only the row itself, the dialog leaves the feed out
                onAllNodesWithText(getString(Res.string.fragment_feed_title)).assertCountEquals(1)
                onNodeWithText(getString(Res.string.tab_subscriptions)).performClick()
                assertEquals(MainPageTab.Subscriptions, added)
            }
        )
    }

    @Test
    fun kioskPickerAddsTheChosenKiosk() = runComposeUiTest {
        var added: MainPageTab? = null
        withKoin(
            modules = listOf(emptySettings),
            content = {
                MainPageContentSettingsScreenContent(
                    services = listOf(youtube),
                    onAdd = { tab -> added = tab }
                )
            },
            onContent = {
                onNodeWithContentDescription(getString(Res.string.tab_choose)).performClick()
                onNodeWithText(getString(Res.string.kiosk_page_summary)).performClick()
                onNodeWithText("YouTube/${getString(Res.string.trending)}").performClick()
                assertEquals(MainPageTab.Kiosk(serviceId = 0, kioskId = "Trending"), added)
            }
        )
    }

    @Test
    fun channelPickerAddsTheChosenChannel() = runComposeUiTest {
        var added: MainPageTab? = null
        withKoin(
            modules = listOf(emptySettings),
            content = {
                MainPageContentSettingsScreenContent(
                    channels = listOf(
                        SubscribedChannel(serviceId = 0, url = "https://example.com/c", name = "NewPipe", avatarUrl = null)
                    ),
                    onAdd = { tab -> added = tab }
                )
            },
            onContent = {
                onNodeWithContentDescription(getString(Res.string.tab_choose)).performClick()
                onNodeWithText(getString(Res.string.channel_page_summary)).performClick()
                onNodeWithText("NewPipe").performClick()
                assertEquals(MainPageTab.Channel(serviceId = 0, url = "https://example.com/c", name = "NewPipe"), added)
            }
        )
    }

    @Test
    fun playlistPickerAddsLocalAndRemotePlaylists() = runComposeUiTest {
        val added = mutableListOf<MainPageTab>()
        withKoin(
            modules = listOf(emptySettings),
            content = {
                MainPageContentSettingsScreenContent(
                    playlists = listOf(
                        SavedPlaylist.Local(playlistId = 3, name = "Music", thumbnailUrl = null),
                        SavedPlaylist.Remote(serviceId = 0, url = "https://example.com/p", name = "Talks", thumbnailUrl = null)
                    ),
                    onAdd = { tab -> added += tab }
                )
            },
            onContent = {
                listOf("Music", "Talks").forEach { name ->
                    onNodeWithContentDescription(getString(Res.string.tab_choose)).performClick()
                    onNodeWithText(getString(Res.string.playlist_page_summary)).performClick()
                    onNodeWithText(name).performClick()
                }
                assertEquals(
                    listOf(
                        MainPageTab.LocalPlaylist(playlistId = 3, name = "Music"),
                        MainPageTab.RemotePlaylist(serviceId = 0, url = "https://example.com/p", name = "Talks")
                    ),
                    added
                )
            }
        )
    }

    @Test
    fun feedGroupPickerStoresTheHostIcon() = runComposeUiTest {
        var added: MainPageTab? = null
        withKoin(
            modules = listOf(emptySettings),
            content = {
                MainPageContentSettingsScreenContent(
                    feedGroups = listOf(FeedGroupInfo(groupId = 1, name = "News", iconId = 2, iconRes = 1234)),
                    onAdd = { tab -> added = tab }
                )
            },
            onContent = {
                onNodeWithContentDescription(getString(Res.string.tab_choose)).performClick()
                onNodeWithText(getString(Res.string.feed_group_page_summary)).performClick()
                onNodeWithText("News").performClick()
                assertEquals(MainPageTab.FeedGroup(groupId = 1, name = "News", iconRes = 1234), added)
            }
        )
    }

    @Test
    fun pickerWithoutOptionsShowsTheEmptyText() = runComposeUiTest {
        withKoin(
            modules = listOf(emptySettings),
            content = { MainPageContentSettingsScreenContent(channels = emptyList()) },
            onContent = {
                onNodeWithContentDescription(getString(Res.string.tab_choose)).performClick()
                onNodeWithText(getString(Res.string.channel_page_summary)).performClick()
                onNodeWithText(getString(Res.string.no_channel_subscribed_yet)).assertIsDisplayed()
            }
        )
    }

    @Test
    fun restoreDefaultsAsksFirst() = runComposeUiTest {
        var restored = false
        withKoin(
            modules = listOf(emptySettings),
            content = { MainPageContentSettingsScreenContent(onRestoreDefaults = { restored = true }) },
            onContent = {
                onNodeWithContentDescription(getString(Res.string.restore_defaults)).performClick()
                assertFalse(restored)
                onNodeWithText(getString(Res.string.ok)).performClick()
                assertTrue(restored)
            }
        )
    }
}
