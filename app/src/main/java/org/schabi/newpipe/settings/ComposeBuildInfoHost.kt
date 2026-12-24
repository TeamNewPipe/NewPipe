/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.settings

import android.content.Context
import net.newpipe.app.platform.BuildInfoHost
import org.schabi.newpipe.MainActivity

@Suppress("unused")
class ComposeBuildInfoHost(@Suppress("UNUSED_PARAMETER") context: Context) : BuildInfoHost {
    override val isDebug = MainActivity.DEBUG
}
