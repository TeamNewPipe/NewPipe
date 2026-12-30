/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.model

/**
 * A channel group, as offered by the main page channel group picker
 *
 * @param iconId the id of the host's FeedGroupIcon, used to show the icon
 * @param iconRes the host's drawable resource of the icon, which the legacy tab JSON stores
 */
data class FeedGroupInfo(
    val groupId: Long,
    val name: String,
    val iconId: Int,
    val iconRes: Int
)
