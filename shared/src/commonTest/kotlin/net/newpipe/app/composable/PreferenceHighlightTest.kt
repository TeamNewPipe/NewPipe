/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.composable

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import net.newpipe.app.navigation.Destination

@OptIn(ExperimentalTestApi::class)
class PreferenceHighlightTest {

    @Test
    fun theRequestedRowTakesTheRequest() = runComposeUiTest {
        val highlight = PreferenceHighlight()
        highlight.request("Theme", Destination.AppearanceSettings)

        setContent {
            CompositionLocalProvider(LocalPreferenceHighlight provides highlight) {
                Column {
                    PreferenceRow(title = "Caption settings")
                    SwitchPreference(title = "Theme", checked = false, onCheckedChange = {})
                }
            }
        }
        waitForIdle()

        assertNull(highlight.request)
    }

    @Test
    fun otherRowsLeaveTheRequest() = runComposeUiTest {
        val highlight = PreferenceHighlight()
        highlight.request("Theme", Destination.AppearanceSettings)

        setContent {
            CompositionLocalProvider(LocalPreferenceHighlight provides highlight) {
                PreferenceRow(title = "Caption settings")
            }
        }
        waitForIdle()

        assertNotNull(highlight.request)
    }

    @Test
    fun leavingTheScreenDropsTheRequest() {
        val highlight = PreferenceHighlight()
        highlight.request("Theme", Destination.AppearanceSettings)

        highlight.clearUnlessShowing(Destination.AppearanceSettings)
        assertEquals("Theme", highlight.request?.title)

        highlight.clearUnlessShowing(Destination.Settings)
        assertNull(highlight.request)
    }
}
