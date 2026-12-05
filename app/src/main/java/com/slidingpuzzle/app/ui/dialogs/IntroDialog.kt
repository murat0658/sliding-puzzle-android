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
                Text("Tap or swipe a tile into the empty space.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Use the small picture up top to peek at the goal anytime.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your progress is saved automatically.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Let's play") }
        },
    )
}
