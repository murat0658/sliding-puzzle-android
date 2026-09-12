package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slidingpuzzle.app.ui.util.formatElapsedGameTime

/**
 * In-screen win summary that uses the tall-phone space under the board
 * instead of stranding CTAs at the gesture bar.
 */
@Composable
fun PostWinPanel(
    score: Int?,
    stars: Int?,
    moves: Int,
    seconds: Long,
    solvedByAutoSolve: Boolean,
    personalBest: Boolean,
    isDaily: Boolean,
    canReplay: Boolean,
    onNextPuzzle: () -> Unit,
    onReplay: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = when {
                    solvedByAutoSolve -> "Solved for you"
                    personalBest -> "New personal best!"
                    isDaily -> "Daily cleared!"
                    else -> "Nice clear!"
                },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            if (!solvedByAutoSolve && stars != null && score != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.semantics { contentDescription = "$stars of 3 stars" },
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    repeat(3) { i ->
                        Icon(
                            imageVector = if (i < stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$score pts · $moves moves · ${formatElapsedGameTime(seconds)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Start a fresh shuffle whenever you’re ready.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onNextPuzzle,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text("Next puzzle")
                }
                if (canReplay) {
                    FilledTonalButton(
                        onClick = onReplay,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text("Replay")
                    }
                }
            }
            if (!solvedByAutoSolve) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                ) {
                    Text("Share")
                }
            }
        }
    }
}
