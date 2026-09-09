package com.slidingpuzzle.app.ui.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun IntroDialog(
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("How to play") },
        text = {
            Text(
                "Slide a tile into the empty space — tap it or swipe toward the gap. " +
                    "The small picture is the goal; tap it to see the full image. " +
                    "A glowing tile is a suggested move; you can ignore it.",
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Got it") }
        },
    )
}
