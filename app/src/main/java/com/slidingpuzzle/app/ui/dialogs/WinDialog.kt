package com.slidingpuzzle.app.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.slidingpuzzle.app.ui.util.formatElapsedGameTime

@Composable
fun WinDialog(
    score: Int,
    stars: Int,
    moves: Int,
    seconds: Long,
    gridSize: Int,
    onDismiss: () -> Unit,
    onReplay: () -> Unit,
    onPlayAgain: () -> Unit,
) {
    val starLine = "★".repeat(stars) + "☆".repeat(3 - stars)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(starLine, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column {
                Text(
                    text = "$score · ${gridSize}×${gridSize} · $moves · ${formatElapsedGameTime(seconds)}",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) { Text("Again") }
        },
        dismissButton = {
            Column {
                Button(onClick = onReplay) { Text("Replay") }
                Button(onClick = onDismiss) { Text("Close") }
            }
        },
    )
}
