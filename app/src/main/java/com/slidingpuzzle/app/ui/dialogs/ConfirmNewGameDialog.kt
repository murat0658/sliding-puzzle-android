package com.slidingpuzzle.app.ui.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun ConfirmNewGameDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start a new puzzle?") },
        text = { Text("Your current moves and time will be lost.") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("New puzzle") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep playing") }
        },
    )
}
