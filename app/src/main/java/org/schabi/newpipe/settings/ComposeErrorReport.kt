/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.settings

import android.content.Context
import android.content.Intent
import org.schabi.newpipe.error.ErrorActivity
import org.schabi.newpipe.error.ErrorInfo

/**
 * Opens the error report screen directly
 */
internal fun Context.openErrorReport(errorInfo: ErrorInfo) = startActivity(
    Intent(this, ErrorActivity::class.java)
        .putExtra(ErrorActivity.ERROR_INFO, errorInfo)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
)
