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
        title = { Text("How to play") },
        text = {
            Column {
                Text("• Slide tiles into the empty space — tap or swipe.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("• The small picture is your goal — tap it anytime.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("• Hints and praise sounds are on by default. Change them in Settings.")
                Spacer(modifier = Modifier.height(8.dp))
                Text("• Your progress is saved if you leave the app.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Let's play") }
        },
    )
}
