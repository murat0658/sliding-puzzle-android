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
        title = { Text("Solve this puzzle?") },
        text = {
            Text(
                "The solver will finish the board for you. You can stop anytime and return to your own attempt.",
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Solve") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep playing") }
        },
    )
}
