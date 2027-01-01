/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_TYPE_NORMAL
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import net.newpipe.app.preview.ThemePreviewProvider
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.cancel
import newpipe.shared.generated.resources.ok
import org.jetbrains.compose.resources.stringResource

/**
 * Asks the user to confirm an action before it happens
 *
 * @param onConfirm Called when the user agrees
 * @param onDismiss Called when the user cancels, taps outside or goes back
 * @param title Optional title
 * @param message Optional explanation under the title
 * @param confirmLabel Text of the confirming button
 */
@Composable
fun ConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    title: String? = null,
    message: String? = null,
    confirmLabel: String = stringResource(Res.string.ok)
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = title?.let { text -> { Text(text = text) } },
        text = message?.let { text -> { Text(text = text) } },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.cancel))
            }
        }
    )
}

@PreviewWrapper(ThemePreviewProvider::class)
@Preview(name = "Light", widthDp = 300, heightDp = 200)
@Preview(name = "Dark", widthDp = 300, heightDp = 200, uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
@Composable
private fun ConfirmationDialogPreview() {
    Box(modifier = Modifier.width(360.dp)) {
        ConfirmationDialog(
            onConfirm = {},
            onDismiss = {},
            title = "Restore defaults",
            message = "Do you want to restore defaults?"
        )
    }
}
