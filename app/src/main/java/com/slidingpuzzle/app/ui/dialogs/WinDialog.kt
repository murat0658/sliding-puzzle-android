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
    personalBest: Boolean,
    onDismiss: () -> Unit,
    onNextPuzzle: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    solvedByAutoSolve -> "Solved for you"
                    personalBest -> "New personal best!"
                    else -> "You did it!"
                },
            )
        },
        text = {
            Column {
                if (solvedByAutoSolve) {
                    Text(
                        text = "The solver finished this puzzle. Keep the board, or start a new shuffle.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    StarRow(stars = stars)
                    Spacer(modifier = Modifier.height(12.dp))
                    ResultLine(label = "Score", value = score.toString())
                    ResultLine(label = "Board", value = "${gridSize}×$gridSize")
                    ResultLine(label = "Moves", value = moves.toString())
                    ResultLine(label = "Time", value = formatElapsedGameTime(seconds))
                }
            }
        },
        confirmButton = {
            Button(onClick = onNextPuzzle) { Text("Next puzzle") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep board") }
        },
    )
}

@Composable
private fun StarRow(stars: Int) {
    Row(
        modifier = Modifier.semantics { contentDescription = "$stars of 3 stars" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until 3) {
            AnimatedStar(index = i, filled = i < stars)
        }
    }
}

@Composable
private fun AnimatedStar(index: Int, filled: Boolean) {
    val scale = remember(filled, index) { Animatable(if (filled) 0.2f else 1f) }
    LaunchedEffect(filled, index) {
        if (filled) {
            scale.snapTo(0.2f)
            delay(index * 120L)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        } else {
            scale.snapTo(1f)
        }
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
