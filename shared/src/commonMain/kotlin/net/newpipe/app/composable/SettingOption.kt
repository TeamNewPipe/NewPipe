/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.composable

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The displayed name of a [SettingOption], kept unresolved so that both a screen and the settings
 * search can turn it into text
 */
sealed interface OptionLabel {
    data class Resource(val resource: StringResource) : OptionLabel

    data class Plural(val resource: PluralStringResource, val quantity: Int) : OptionLabel

    data class Text(val text: String) : OptionLabel
}

/**
 * One choice of a list setting: the stored [value] and its displayed [label]
 */
data class SettingOption(val value: String, val label: OptionLabel) {
    constructor(value: String, label: StringResource) : this(value, OptionLabel.Resource(label))
}

@Composable
fun OptionLabel.resolve(): String = when (this) {
    is OptionLabel.Resource -> stringResource(resource)
    is OptionLabel.Plural -> pluralStringResource(resource, quantity, quantity)
    is OptionLabel.Text -> text
}

/**
 * Resolves the label outside of composition, e.g. for the settings search
 */
suspend fun OptionLabel.load(): String = when (this) {
    is OptionLabel.Resource -> getString(resource)
    is OptionLabel.Plural -> getPluralString(resource, quantity, quantity)
    is OptionLabel.Text -> text
}

@Composable
fun List<SettingOption>.toEntries(): List<ListPreferenceEntry> = map { option ->
    ListPreferenceEntry(option.value, option.label.resolve())
}

suspend fun List<SettingOption>.loadEntries(): List<ListPreferenceEntry> = map { option ->
    ListPreferenceEntry(option.value, option.label.load())
}
