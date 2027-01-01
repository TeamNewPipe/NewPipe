/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings

import androidx.compose.runtime.Composable
import net.newpipe.app.composable.SettingsScaffold
import net.newpipe.app.navigation.LocalNavigator
import net.newpipe.app.navigation.Navigator
import net.newpipe.app.platform.PlayerSettingsSections
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.settings_category_exoplayer_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun PlayerSettingsScreen(
    navigator: Navigator = LocalNavigator.current,
    sections: PlayerSettingsSections = koinInject()
) {
    SettingsScaffold(
        title = stringResource(Res.string.settings_category_exoplayer_title),
        onNavigateUp = { navigator.navigateUp() }
    ) {
        sections.Render()
    }
}
