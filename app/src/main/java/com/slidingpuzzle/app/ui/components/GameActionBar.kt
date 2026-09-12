package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Primary play actions, separated from the icon chrome so Solve/New are hard to miss-tap.
 */
@Composable
fun GameActionBar(
    solveEnabled: Boolean,
    showStop: Boolean,
    stopIsSkip: Boolean,
    onSolveClick: () -> Unit,
    onStopClick: () -> Unit,
    onNewGameClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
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
                Text(if (stopIsSkip) "Skip ahead" else "Stop solving")
            }
        } else {
            FilledTonalButton(
                onClick = onSolveClick,
                enabled = solveEnabled,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text("Solve")
            }
        }
        Button(
            onClick = onNewGameClick,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text("New puzzle")
        }
    }
}
