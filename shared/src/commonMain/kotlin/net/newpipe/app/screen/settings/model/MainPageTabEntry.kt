/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings.model

import net.newpipe.app.model.MainPageTab

/**
 * A row of the main page content screen. The [key] stays the same while the row is moved, and
 * tells apart tabs that were added twice.
 */
data class MainPageTabEntry(val key: Long, val tab: MainPageTab)
