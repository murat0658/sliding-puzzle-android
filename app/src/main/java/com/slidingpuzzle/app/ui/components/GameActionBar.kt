package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Play chrome stays quiet: board is primary.
 * Help and new-puzzle are secondary actions of equal weight.
 */
@Composable
fun GameActionBar(
    solveEnabled: Boolean,
    solveUnlocked: Boolean,
    showStop: Boolean,
    stopIsSkip: Boolean,
    onSolveClick: () -> Unit,
    onStopClick: () -> Unit,
    onNewGameClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (showStop) {
                FilledTonalButton(
                    onClick = onStopClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(if (stopIsSkip) "Skip ahead" else "Stop helping")
                }
            } else {
                OutlinedButton(
                    onClick = onSolveClick,
                    enabled = solveEnabled && solveUnlocked,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    Text("Need a hand?")
                }
            }
            OutlinedButton(
                onClick = onNewGameClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text("New puzzle")
            }
        }
        if (!showStop && solveEnabled && !solveUnlocked) {
            Text(
                text = "Make a few more moves to unlock help",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
