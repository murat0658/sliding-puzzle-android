package com.slidingpuzzle.app.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slidingpuzzle.app.presentation.PuzzleViewModel
import com.slidingpuzzle.app.ui.board.PuzzleBoard
import com.slidingpuzzle.app.ui.components.GameHeaderBar
import com.slidingpuzzle.app.ui.components.GameStatsRow
import com.slidingpuzzle.app.ui.components.DifficultySection
import com.slidingpuzzle.app.ui.components.GridSizeSection
import com.slidingpuzzle.app.ui.components.SolvingIndicator
import com.slidingpuzzle.app.ui.components.ThemePickerRow
import com.slidingpuzzle.app.ui.dialogs.SolverMessageDialog
import com.slidingpuzzle.app.ui.dialogs.WinDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PuzzleScreen(viewModel: PuzzleViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) viewModel.setGalleryImage(uri.toString())
    }

    val galleryBitmap: ImageBitmap? = rememberGalleryBitmap(context, state.galleryImageUri)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        GameHeaderBar(
            solveEnabled = !state.gameWon && !state.isAutoSolving,
            showCancel = state.isAutoSolving,
            onSolveClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.startAutoSolve()
            },
            onCancelClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.cancelAutoSolve()
            },
            onPickImageClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                picker.launch("image/*")
            },
            onNewGameClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.newGame(state.gridSize, state.themeIndex)
            },
        )

        SolvingIndicator(
            visible = state.isAutoSolving,
            elapsedMs = state.solveElapsedMs,
            expandedNodes = state.solveExpandedNodes,
        )

        Spacer(modifier = Modifier.height(20.dp))

        GridSizeSection(
            selectedSize = state.gridSize,
            onSelect3 = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.setGridSize(3)
            },
            onSelect4 = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.setGridSize(4)
            },
        )

        Spacer(modifier = Modifier.height(12.dp))

        DifficultySection(
            difficulty = state.difficulty,
            onEasy = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.setDifficulty(0)
            },
            onNormal = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.setDifficulty(1)
            },
            onHard = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.setDifficulty(2)
            },
        )

        Spacer(modifier = Modifier.height(20.dp))

        ThemePickerRow(
            selectedThemeIndex = state.themeIndex,
            onThemeSelected = { i ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.setTheme(i)
            },
        )

        Spacer(modifier = Modifier.height(20.dp))

        GameStatsRow(
            moves = state.moves,
            elapsedSeconds = state.elapsedSeconds,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val side = maxWidth
            PuzzleBoard(
                state = state,
                galleryImage = galleryBitmap,
                onTileClick = { idx ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.onTileClick(idx)
                },
                modifier = Modifier.size(side),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    val solverMsg = state.solverMessage
    if (solverMsg != null) {
        SolverMessageDialog(
            message = solverMsg,
            onDismiss = { viewModel.dismissSolverMessage() },
        )
    }

    if (state.showHardSolveDialog && !state.solveHint.isNullOrBlank()) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissHardSolveDialog() },
            title = { Text("Hard board") },
            text = { Text(state.solveHint!!) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissHardSolveDialog()
                        viewModel.setDifficulty(0)
                    },
                ) { Text("Easy") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            viewModel.dismissHardSolveDialog()
                            viewModel.cancelAutoSolve()
                        },
                    ) { Text("Cancel") }
                    TextButton(onClick = { viewModel.dismissHardSolveDialog() }) { Text("Keep solving") }
                }
            },
        )
    }

    if (state.showWinOverlay && state.lastScore != null && state.lastStars != null) {
        WinDialog(
            score = state.lastScore!!,
            stars = state.lastStars!!,
            moves = state.moves,
            seconds = state.elapsedSeconds,
            gridSize = state.gridSize,
            onDismiss = { viewModel.dismissWin() },
            onReplay = {
                viewModel.dismissWin()
                viewModel.replayLastSolve()
            },
            onPlayAgain = {
                viewModel.dismissWin()
                viewModel.newGame(state.gridSize, state.themeIndex)
            },
        )
    }
}

@Composable
private fun rememberGalleryBitmap(context: android.content.Context, uriString: String?): ImageBitmap? {
    val s = uriString ?: return null
    val state = produceState<ImageBitmap?>(initialValue = GalleryImageCache.get(s), key1 = s) {
        val cached = GalleryImageCache.get(s)
        if (cached != null) {
            value = cached
            return@produceState
        }
        val uri = runCatching { Uri.parse(s) }.getOrNull() ?: return@produceState
        val bmp = withContext(Dispatchers.IO) {
            GalleryImageCache.decode(context, uri)
        }
        GalleryImageCache.put(s, bmp)
        value = bmp
    }
    return state.value
}
