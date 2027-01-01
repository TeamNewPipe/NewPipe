/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.composable

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

/**
 * Shows a one-off message as a snackbar
 *
 * @param message Text to show, or null when there is nothing to show
 * @param snackbarHostState State of the screen's snackbar host
 * @param onShown Called once the message was handed over, so that it is not shown again
 */
@Composable
fun SnackbarMessageEffect(
    message: String?,
    snackbarHostState: SnackbarHostState,
    onShown: () -> Unit
) {
    val scope = rememberCoroutineScope()

    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect
        // Shown from the outer scope, because onShown() restarts this effect and would cancel it
        scope.launch { snackbarHostState.showSnackbar(message) }
        onShown()
    }
}
