package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun GameHeaderBar(
    solveEnabled: Boolean,
    showStop: Boolean,
    stopIsSkip: Boolean,
    undoEnabled: Boolean,
    onSolveClick: () -> Unit,
    onStopClick: () -> Unit,
    onNewGameClick: () -> Unit,
    onUndoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPeekClick: () -> Unit,
    referencePreview: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "Slide",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(
            onClick = onPeekClick,
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(9.dp),
            tonalElevation = 2.dp,
            shadowElevation = 1.dp,
        ) {
            Box {
                Box(modifier = Modifier.fillMaxSize()) {
                    referencePreview()
                }
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = "Show completed picture",
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                        .size(14.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                        .padding(1.dp),
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        FilledTonalIconButton(
            onClick = onUndoClick,
            enabled = undoEnabled,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Undo last move",
            )
        }
        FilledTonalIconButton(
            onClick = onSettingsClick,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Puzzle settings",
            )
        }
        if (showStop) {
            FilledTonalButton(
                onClick = onStopClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(if (stopIsSkip) "Skip" else "Stop")
            }
        } else {
            FilledTonalButton(
                onClick = onSolveClick,
                enabled = solveEnabled,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text("Solve")
            }
        }
        Button(
            onClick = onNewGameClick,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text("New")
        }
    }
}
