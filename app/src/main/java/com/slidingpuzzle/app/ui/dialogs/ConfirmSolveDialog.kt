package com.slidingpuzzle.app.ui.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun ConfirmSolveDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Need a hand?") },
        text = {
            Text(
                "The helper can finish this board for you. It won’t count as a personal clear. You can stop anytime and keep playing.",
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Help me finish") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep playing") }
        },
    )
}
