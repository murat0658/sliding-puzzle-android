package com.slidingpuzzle.app.ui

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.slidingpuzzle.app.presentation.PuzzleThemes
import com.slidingpuzzle.app.presentation.PuzzleUiState
import com.slidingpuzzle.app.ui.artwork.PuzzleCompleteImage
import com.slidingpuzzle.app.ui.components.DifficultySection
import com.slidingpuzzle.app.ui.components.GridSizeSection
import com.slidingpuzzle.app.ui.util.formatElapsedGameTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    state: PuzzleUiState,
    onContinue: () -> Unit,
    onNewPuzzle: () -> Unit,
    onPlay: () -> Unit,
    onDaily: () -> Unit,
    onOpenSettings: () -> Unit,
    onPickPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    onSelectGrid3: () -> Unit,
    onSelectGrid4: () -> Unit,
    onEasy: () -> Unit,
    onNormal: () -> Unit,
    onHard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val galleryBitmap = rememberHomeGalleryBitmap(context, state.galleryImageUri)
    val canContinue = state.moves > 0 && !state.gameWon
    val pictureLabel = when {
        state.galleryImageUri != null -> "Your photo"
        else -> PuzzleThemes.names.getOrElse(state.themeIndex) { "Puzzle" }
    }
    val difficultyLabel = when (state.difficulty) {
        0 -> "Easy"
        2 -> "Hard"
        else -> "Normal"
    }
    var showHowTo by remember { mutableStateOf(false) }
    val movesLabel = if (state.moves == 1) "1 move" else "${state.moves} moves"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Slide",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Match the picture by sliding tiles",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.68f),
                    )
                }
                FilledTonalIconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Puzzle settings",
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .aspectRatio(1f),
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
            ) {
                PuzzleCompleteImage(
                    themeIndex = state.themeIndex,
                    galleryImage = galleryBitmap,
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 24.dp,
                    contentDescription = "Current puzzle picture",
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "$pictureLabel · ${state.gridSize}×${state.gridSize} · $difficultyLabel",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(onClick = onPickPhoto) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.galleryImageUri != null) "Change photo" else "Use your photo")
                }
                if (state.galleryImageUri != null) {
                    TextButton(onClick = onClearPhoto) {
                        Text("Built-in")
                    }
                }
            }

            if (canContinue) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                ) {
                    Text(
                        text = "In progress · $movesLabel · ${formatElapsedGameTime(state.elapsedSeconds)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Board",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
            )
            GridSizeSection(
                selectedSize = state.gridSize,
                onSelect3 = onSelectGrid3,
                onSelect4 = onSelectGrid4,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(6.dp))
            DifficultySection(
                difficulty = state.difficulty,
                onEasy = onEasy,
                onNormal = onNormal,
                onHard = onHard,
                showCaption = false,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))
            DailyCard(
                clearedToday = state.dailyClearedToday,
                streak = state.dailyStreak,
                onDaily = onDaily,
            )

            if (state.careerClears > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                CareerStrip(state = state)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HowToPlayCard(
                expanded = showHowTo,
                onToggle = { showHowTo = !showHowTo },
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        HomeActionDock(
            canContinue = canContinue,
            gameWon = state.gameWon,
            onContinue = onContinue,
            onNewPuzzle = onNewPuzzle,
            onPlay = onPlay,
        )
    }
}

@Composable
private fun HomeActionDock(
    canContinue: Boolean,
    gameWon: Boolean,
    onContinue: () -> Unit,
    onNewPuzzle: () -> Unit,
    onPlay: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
        ) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 12.dp),
            )
            if (canContinue) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                ) {
                    Text("Continue puzzle")
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onNewPuzzle,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Start a new puzzle instead")
                }
            } else {
                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                ) {
                    Text(if (gameWon) "Play again" else "Play")
                }
                Spacer(modifier = Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = onNewPuzzle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text("Shuffle new board")
                }
            }
        }
    }
}

@Composable
private fun CareerStrip(state: PuzzleUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = "Your bests",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CareerStat(label = "Clears", value = state.careerClears.toString())
                CareerStat(label = "Best score", value = state.careerBestScore?.toString() ?: "—")
                CareerStat(
                    label = "Best time",
                    value = state.careerBestTimeSeconds?.let { formatElapsedGameTime(it) } ?: "—",
                )
                CareerStat(
                    label = "Fewest moves",
                    value = state.careerBestMoves?.toString() ?: "—",
                )
            }
            state.careerBestStars?.let { stars ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Best rating: ${"★".repeat(stars)}${"☆".repeat(3 - stars)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (state.dailyStreak > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (state.dailyStreak == 1) {
                        "Daily streak: 1 day"
                    } else {
                        "Daily streak: ${state.dailyStreak} days"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
private fun DailyCard(
    clearedToday: Boolean,
    streak: Int,
    onDaily: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Today’s puzzle",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = when {
                        clearedToday && streak > 1 -> "Cleared · $streak-day streak"
                        clearedToday -> "Cleared for today"
                        streak > 0 -> "Keep your $streak-day streak"
                        else -> "Shared 3×3 for everyone"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                )
            }
            OutlinedButton(
                onClick = onDaily,
                modifier = Modifier.heightIn(min = 40.dp),
            ) {
                Text(if (clearedToday) "Again" else "Play")
            }
        }
    }
}

@Composable
private fun CareerStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        )
    }
}

@Composable
private fun HowToPlayCard(
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "How to play",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Hide how to play" else "Show how to play",
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    HowToLine("Tap or swipe a tile next to the empty space.")
                    HowToLine("Peek the goal picture from the small preview.")
                    HowToLine("Hints and praise sounds help you along the way.")
                    HowToLine("Progress is saved if you leave the app.")
                }
            }
        }
    }
}

@Composable
private fun HowToLine(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
        )
    }
}

@Composable
private fun rememberHomeGalleryBitmap(
    context: android.content.Context,
    uriString: String?,
): ImageBitmap? {
    val s = uriString ?: return null
    val state = produceState<ImageBitmap?>(initialValue = GalleryImageCache.get(s), key1 = s) {
        val cached = GalleryImageCache.get(s)
        if (cached != null) {
            value = cached
            return@produceState
        }
        val uri = runCatching { Uri.parse(s) }.getOrNull() ?: return@produceState
        value = withContext(Dispatchers.IO) {
            GalleryImageCache.decode(context, uri)
        }?.also { GalleryImageCache.put(s, it) }
    }
    return state.value
}
