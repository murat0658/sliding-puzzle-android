package com.slidingpuzzle.app.ui.dialogs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.slidingpuzzle.app.ui.util.formatElapsedGameTime
import kotlinx.coroutines.delay

@Composable
fun WinDialog(
    score: Int,
    stars: Int,
    moves: Int,
    seconds: Long,
    gridSize: Int,
    solvedByAutoSolve: Boolean,
    onDismiss: () -> Unit,
    onReplay: () -> Unit,
    onPlayAgain: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (solvedByAutoSolve) "Solved for you" else "Puzzle complete")
        },
        text = {
            Column {
                if (solvedByAutoSolve) {
                    Text(
                        text = "The solver finished this puzzle. Start a new one whenever you like.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    StarRow(stars = stars)
                    Spacer(modifier = Modifier.height(12.dp))
                    ResultLine(label = "Score", value = score.toString())
                    ResultLine(label = "Board", value = "${gridSize}×$gridSize")
                    ResultLine(label = "Moves", value = moves.toString())
                    ResultLine(label = "Time", value = formatElapsedGameTime(seconds))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Fewer moves and less time give a higher score.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onPlayAgain) { Text("Play again") }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onReplay) { Text("Watch replay") }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
    )
}

@Composable
private fun StarRow(stars: Int) {
    Row(
        modifier = Modifier.semantics { contentDescription = "$stars of 3 stars" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { i ->
            val filled = i < stars
            val scale = remember(stars, i) { Animatable(if (filled) 0.2f else 1f) }
            LaunchedEffect(stars, i) {
                if (!filled) {
                    scale.snapTo(1f)
                    return@LaunchedEffect
                }
                scale.snapTo(0.2f)
                delay(i * 120L)
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            Icon(
                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(28.dp)
                    .scale(scale.value),
            )
        }
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().height(28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
