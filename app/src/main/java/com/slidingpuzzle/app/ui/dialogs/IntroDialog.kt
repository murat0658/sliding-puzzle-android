package com.slidingpuzzle.app.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IntroDialog(
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Welcome to Slide") },
        text = {
            Column {
                Text("Slide tiles into the empty space — tap or swipe.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("The small picture is your goal. Peek anytime from the header.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Hints and praise sounds are on by default. Change them in Settings.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your progress is saved if you leave. Finish puzzles yourself when you can — “Need a hand?” is there if you get stuck.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Let's go") }
        },
    )
}
