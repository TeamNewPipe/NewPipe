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
import net.newpipe.app.model.MainPageTab
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.screen.settings.model.MainPageTabEntry
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.fragment_feed_title
import newpipe.shared.generated.resources.kiosk_page_summary
import newpipe.shared.generated.resources.local
import newpipe.shared.generated.resources.ok
import newpipe.shared.generated.resources.restore_defaults
import newpipe.shared.generated.resources.tab_choose
import newpipe.shared.generated.resources.tab_subscriptions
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
    fun addDialogOnlyOffersSimpleTabsNotShownYet() = runComposeUiTest {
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
