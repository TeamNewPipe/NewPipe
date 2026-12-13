/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings.model

import net.newpipe.app.composable.SettingOption
import net.newpipe.app.navigation.Destination
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.StringResource

/**
 * A row of a settings screen that the settings search can find
 *
 * @param title Title of the row, which is also how the row is found again to highlight it
 * @param destination Screen that shows the row
 * @param breadcrumbs Where the row is, e.g. "Video and audio > Player"
 * @param summary Summary of the row; a placeholder in it is filled with the current option's name
 * @param options Options of a list setting, so that their names can be searched too
 * @param optionNames Names of a list setting's options that come from a string array, e.g. languages
 * @param valueKey Preference key of the list setting whose current option the summary shows
 * @param defaultValue Value of [valueKey] while it is not set
 */
data class SearchableSetting(
    val title: StringResource,
    val destination: Destination,
    val breadcrumbs: List<StringResource>,
    val summary: StringResource? = null,
    val options: List<SettingOption> = emptyList(),
    val optionNames: StringArrayResource? = null,
    val valueKey: String? = null,
    val defaultValue: String? = null
)
