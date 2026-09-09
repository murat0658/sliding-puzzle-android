package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp

@Composable
fun GameHeaderBar(
    solveEnabled: Boolean,
    showStop: Boolean,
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
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Slide",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Surface(
                onClick = onPeekClick,
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(10.dp),
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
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
                            .padding(3.dp)
                            .size(16.dp)
                            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                            .padding(2.dp),
                    )
                }
            }
            FilledTonalIconButton(onClick = onUndoClick, enabled = undoEnabled) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Undo last move",
                )
            }
            FilledTonalIconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Puzzle settings",
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onNewGameClick,
                modifier = Modifier.weight(1f),
            ) {
                Text("New puzzle")
            }
            if (showStop) {
                FilledTonalButton(
                    onClick = onStopClick,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Stop")
                }
            } else {
                FilledTonalButton(
                    onClick = onSolveClick,
                    enabled = solveEnabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Solve")
                }
            }
        }
    }
}
