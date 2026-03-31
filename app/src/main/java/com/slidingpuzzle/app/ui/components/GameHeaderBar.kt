package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GameHeaderBar(
    solveEnabled: Boolean,
    showCancel: Boolean,
    onSolveClick: () -> Unit,
    onCancelClick: () -> Unit,
    onPickImageClick: () -> Unit,
    onNewGameClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Slide",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilledTonalIconButton(onClick = onPickImageClick) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = "Pick photo",
                    modifier = Modifier.size(24.dp),
                )
            }
            if (showCancel) {
                FilledTonalIconButton(onClick = onCancelClick) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cancel solving",
                        modifier = Modifier.size(24.dp),
                    )
                }
            } else {
                FilledTonalIconButton(
                    onClick = onSolveClick,
                    enabled = solveEnabled,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Solve puzzle",
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            IconButton(onClick = onNewGameClick) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Shuffle new puzzle",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
