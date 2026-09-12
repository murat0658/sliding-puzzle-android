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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Back/home + brand + goal peek on the left; undo/settings on the right.
 * Primary actions (Solve / New) live in [GameActionBar].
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
        Text(
            text = "Slide",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(
            onClick = onPeekClick,
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(11.dp),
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
                        .size(14.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                        .padding(1.5.dp),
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
