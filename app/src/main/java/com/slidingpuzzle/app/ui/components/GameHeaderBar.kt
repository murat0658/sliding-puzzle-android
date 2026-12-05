package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Back + larger goal peek on the left; undo/settings on the right.
 * Title lives on the home screen so play chrome stays roomy.
 */
@Composable
fun GameHeaderBar(
    undoEnabled: Boolean,
    onHomeClick: () -> Unit,
    onUndoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPeekClick: () -> Unit,
    referencePreview: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalIconButton(
            onClick = onHomeClick,
            modifier = Modifier.size(44.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to home",
            )
        }
        Surface(
            onClick = onPeekClick,
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 2.dp,
            shadowElevation = 3.dp,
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
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .padding(2.dp),
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        FilledTonalIconButton(
            onClick = onUndoClick,
            enabled = undoEnabled,
            modifier = Modifier.size(44.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Undo last move",
            )
        }
        FilledTonalIconButton(
            onClick = onSettingsClick,
            modifier = Modifier.size(44.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Puzzle settings",
            )
        }
    }
}
