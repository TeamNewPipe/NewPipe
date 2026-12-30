/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings.model

import net.newpipe.app.navigation.Destination

/**
 * A [SearchableSetting] with its texts resolved, as the settings search matches and shows it
 *
 * @param title Title of the setting, e.g. "Default resolution"
 * @param summary Summary of the setting, or empty
 * @param entries Names of the setting's options joined by commas, or empty
 * @param breadcrumbs Where the setting is, e.g. "Video and audio > Player"
 * @param destination Screen that shows the setting
 */
data class PreferenceSearchItem(
    val title: String,
    val summary: String,
    val entries: String,
    val breadcrumbs: String,
    val destination: Destination
) {
    val allRelevantSearchFields: List<String>
        get() = listOf(title, summary, entries, breadcrumbs)
}
