/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import kotlin.test.Test
import kotlin.test.assertEquals
import net.newpipe.app.extensions.withKoin
import net.newpipe.app.navigation.Destination
import net.newpipe.app.screen.settings.model.PreferenceSearchItem
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.clear
import newpipe.shared.generated.resources.search_no_results
import org.jetbrains.compose.resources.getString
import org.koin.dsl.module

@OptIn(ExperimentalTestApi::class)
class SettingsSearchTest {

    private val emptySettings = module {
        single<Settings> { MapSettings() }
    }

    private val result = PreferenceSearchItem(
        title = "Default resolution",
        summary = "Resolution summary",
        entries = "720p",
        breadcrumbs = "Video and audio",
        destination = Destination.VideoAudioSettings
    )

    @Test
    fun showsTitleSummaryAndBreadcrumbsOfResults() = runComposeUiTest {
        withKoin(
            modules = listOf(emptySettings),
            content = { SettingsSearchScreenContent(results = listOf(result)) },
            onContent = {
                onNodeWithText("Default resolution").assertIsDisplayed()
                onNodeWithText("Resolution summary").assertIsDisplayed()
                onNodeWithText("Video and audio").assertIsDisplayed()
            }
        )
    }

    @Test
    fun showsWhenNothingWasFound() = runComposeUiTest {
        withKoin(
            modules = listOf(emptySettings),
            content = { SettingsSearchScreenContent(results = emptyList()) },
            onContent = {
                onNodeWithText(getString(Res.string.search_no_results)).assertIsDisplayed()
            }
        )
    }

    @Test
    fun clickingAResultOpensIt() = runComposeUiTest {
        var clicked: PreferenceSearchItem? = null
        withKoin(
            modules = listOf(emptySettings),
            content = {
                SettingsSearchScreenContent(results = listOf(result), onResultClick = { clicked = it })
            },
            onContent = {
                onNodeWithText("Default resolution").performClick()
                assertEquals(result, clicked)
            }
        )
    }

    @Test
    fun typingAndClearingUpdatesTheQuery() = runComposeUiTest {
        var query = ""
        withKoin(
            modules = listOf(emptySettings),
            content = {
                SettingsSearchScreenContent(
                    queryState = rememberTextFieldState(),
                    onQueryChange = { query = it }
                )
            },
            onContent = {
                onNode(hasSetTextAction()).performTextInput("theme")
                waitForIdle()
                assertEquals("theme", query)

                onNodeWithContentDescription(getString(Res.string.clear)).performClick()
                waitForIdle()
                assertEquals("", query)
            }
        )
    }
}
