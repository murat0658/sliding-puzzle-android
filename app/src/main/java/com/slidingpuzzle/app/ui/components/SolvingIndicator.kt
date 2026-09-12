package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class SolveStatusMode {
    Searching,
    PlayingSolution,
    Replaying,
}

@Composable
fun SolvingIndicator(
    mode: SolveStatusMode,
    elapsedMs: Long,
    step: Int = 0,
    totalSteps: Int = 0,
    modifier: Modifier = Modifier,
) {
    val title = when (mode) {
        SolveStatusMode.Searching -> "Finding a solution…"
        SolveStatusMode.PlayingSolution -> "Playing solution…"
        SolveStatusMode.Replaying -> "Replaying your moves…"
    }
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (mode == SolveStatusMode.Searching) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
            Text(
                text = "Working for ${formatWorkingTime(elapsedMs)}",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
        } else {
            val progress = if (totalSteps > 0) {
                (step.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
            Text(
                text = if (totalSteps > 0) "Step $step of $totalSteps" else "Almost there…",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
        }
    }
}

private fun formatWorkingTime(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    val m = s / 60
    val r = s % 60
    return if (m > 0) "%d:%02d".format(m, r) else "${r}s"
}
