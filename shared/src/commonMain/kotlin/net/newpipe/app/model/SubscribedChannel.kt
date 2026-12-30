/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.model

/**
 * A channel the user is subscribed to, as offered by the main page channel picker
 *
 * @param avatarUrl null when there is none or images are turned off
 */
data class SubscribedChannel(
    val serviceId: Int,
    val url: String,
    val name: String,
    val avatarUrl: String?
)
