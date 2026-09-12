package com.slidingpuzzle.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slidingpuzzle.app.presentation.PuzzleViewModel
import com.slidingpuzzle.app.ui.artwork.PuzzleCompleteImage
import com.slidingpuzzle.app.ui.board.PuzzleBoard
import com.slidingpuzzle.app.ui.components.GameActionBar
import com.slidingpuzzle.app.ui.components.GameHeaderBar
import com.slidingpuzzle.app.ui.components.GameSettingsSheet
import com.slidingpuzzle.app.ui.components.GameStatsRow
import com.slidingpuzzle.app.ui.components.PostWinPanel
import com.slidingpuzzle.app.ui.components.PraiseBurstOverlay
import com.slidingpuzzle.app.ui.components.SolveStatusMode
import com.slidingpuzzle.app.ui.components.SolvingIndicator
import com.slidingpuzzle.app.ui.dialogs.ConfirmNewGameDialog
import com.slidingpuzzle.app.ui.dialogs.ConfirmSolveDialog
import com.slidingpuzzle.app.ui.dialogs.IntroDialog
import com.slidingpuzzle.app.ui.dialogs.SolverMessageDialog
import com.slidingpuzzle.app.ui.dialogs.WinDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PuzzleScreen(viewModel: PuzzleViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    var showSettings by remember { mutableStateOf(false) }
    var showPeek by remember { mutableStateOf(false) }
    var pendingReset by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingSolve by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        viewModel.setGalleryImage(uri.toString())
    }

    val galleryBitmap: ImageBitmap? = rememberGalleryBitmap(
        context = context,
        uriString = state.galleryImageUri,
        onInvalid = { viewModel.clearGalleryImage() },
    )

    fun requestNewGame(action: () -> Unit) {
        if (state.isInProgress) {
            pendingReset = action
        } else {
            action()
        }
    }

    val showPostWin = state.gameWon && !state.showWinOverlay
    val showPlayActions = !showPostWin

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        val landscape = maxWidth > maxHeight + 24.dp
        val landscapeBoard = minOf(maxHeight, maxWidth * 0.52f)

        val header: @Composable () -> Unit = {
            GameHeaderBar(
                undoEnabled = state.canUndo,
                onUndoClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.undo()
                },
                onSettingsClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showSettings = true
                },
                onPeekClick = { showPeek = true },
                referencePreview = {
                    PuzzleCompleteImage(
                        themeIndex = state.themeIndex,
                        galleryImage = galleryBitmap,
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 10.dp,
                        contentDescription = "Goal picture preview",
                    )
                },
            )
        }

        val stats: @Composable () -> Unit = {
            when {
                state.isReplaying -> SolvingIndicator(
                    mode = SolveStatusMode.Replaying,
                    elapsedMs = 0,
                    step = state.solveStep,
                    totalSteps = state.solveTotalSteps,
                )
                state.isPlayingSolution -> SolvingIndicator(
                    mode = SolveStatusMode.PlayingSolution,
                    elapsedMs = state.solveElapsedMs,
                    step = state.solveStep,
                    totalSteps = state.solveTotalSteps,
                )
                state.isSearchingSolution -> SolvingIndicator(
                    mode = SolveStatusMode.Searching,
                    elapsedMs = state.solveElapsedMs,
                )
                else -> GameStatsRow(moves = state.moves, elapsedSeconds = state.elapsedSeconds)
            }
        }

        val actionBar: @Composable () -> Unit = {
            if (showPlayActions) {
                GameActionBar(
                    solveEnabled = !state.gameWon && !state.isAutoSolving && !state.isReplaying,
                    showStop = state.isAutoSolving || state.isReplaying,
                    stopIsSkip = state.isReplaying,
                    onSolveClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (state.isInProgress) {
                            pendingSolve = true
                        } else {
                            viewModel.startAutoSolve()
                        }
                    },
                    onStopClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.cancelAutoSolve()
                    },
                    onNewGameClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        requestNewGame {
                            viewModel.newGame(state.gridSize, state.themeIndex)
                        }
                    },
                )
            }
        }

        val postWin: @Composable () -> Unit = {
            if (showPostWin) {
                PostWinPanel(
                    score = state.lastScore,
                    stars = state.lastStars,
                    moves = state.moves,
                    seconds = state.elapsedSeconds,
                    solvedByAutoSolve = state.solvedByAutoSolve,
                    canReplay = state.canReplay,
                    onPlayAgain = {
                        viewModel.newGame(state.gridSize, state.themeIndex)
                    },
                    onReplay = { viewModel.replayLastSolve() },
                )
            }
        }

        if (landscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(end = 12.dp),
                ) {
                    header()
                    Spacer(modifier = Modifier.height(10.dp))
                    stats()
                    Spacer(modifier = Modifier.weight(1f))
                    postWin()
                    if (showPlayActions) {
                        Spacer(modifier = Modifier.height(12.dp))
                        actionBar()
                    }
                }
                PuzzleBoard(
                    state = state,
                    galleryImage = galleryBitmap,
                    onTileClick = { idx -> viewModel.onTileClick(idx) },
                    modifier = Modifier.size(landscapeBoard),
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                header()
                Spacer(modifier = Modifier.height(10.dp))
                stats()
                Spacer(modifier = Modifier.height(10.dp))
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    // Vertically center the board group on tall screens so empty
                    // space frames the puzzle instead of dumping everything to the top.
                    val reserveForExtras = if (showPostWin) 168.dp else 56.dp
                    val side = minOf(maxWidth, (maxHeight - reserveForExtras).coerceAtLeast(maxWidth * 0.72f))
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PuzzleBoard(
                            state = state,
                            galleryImage = galleryBitmap,
                            onTileClick = { idx -> viewModel.onTileClick(idx) },
                            modifier = Modifier.size(side),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        if (showPostWin) {
                            postWin()
                        } else {
                            GoalCue(
                                themeIndex = state.themeIndex,
                                galleryImage = galleryBitmap,
                                onClick = { showPeek = true },
                            )
                        }
                    }
                }
                if (showPlayActions) {
                    Spacer(modifier = Modifier.height(10.dp))
                    actionBar()
                }
            }
        }

        PraiseBurstOverlay(
            event = state.praiseEvent,
            onFinished = { viewModel.clearPraise() },
            modifier = Modifier.fillMaxSize(),
        )
    }

    if (showSettings) {
        GameSettingsSheet(
            gridSize = state.gridSize,
            difficulty = state.difficulty,
            themeIndex = state.themeIndex,
            gallerySelected = state.galleryImageUri != null,
            galleryImage = galleryBitmap,
            showTileNumbers = state.showTileNumbers,
            showMoveHints = state.showMoveHints,
            soundEnabled = state.soundEnabled,
            onDismiss = { showSettings = false },
            onSelect3 = {
                if (state.gridSize != 3) {
                    requestNewGame {
                        showSettings = false
                        viewModel.setGridSize(3)
                    }
                }
            },
            onSelect4 = {
                if (state.gridSize != 4) {
                    requestNewGame {
                        showSettings = false
                        viewModel.setGridSize(4)
                    }
                }
            },
            onEasy = {
                if (state.difficulty != 0) {
                    requestNewGame {
                        showSettings = false
                        viewModel.setDifficulty(0)
                    }
                }
            },
            onNormal = {
                if (state.difficulty != 1) {
                    requestNewGame {
                        showSettings = false
                        viewModel.setDifficulty(1)
                    }
                }
            },
            onHard = {
                if (state.difficulty != 2) {
                    requestNewGame {
                        showSettings = false
                        viewModel.setDifficulty(2)
                    }
                }
            },
            onThemeSelected = { i ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.setTheme(i)
            },
            onPickImageClick = { picker.launch(arrayOf("image/*")) },
            onClearGalleryClick = { viewModel.clearGalleryImage() },
            onShowNumbersChange = { viewModel.setShowTileNumbers(it) },
            onShowMoveHintsChange = { viewModel.setShowMoveHints(it) },
            onSoundEnabledChange = { viewModel.setSoundEnabled(it) },
        )
    }

    if (showPeek) {
        Dialog(onDismissRequest = { showPeek = false }) {
            Surface(shape = RoundedCornerShape(20.dp), tonalElevation = 4.dp) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .padding(16.dp),
                ) {
                    Text("Goal", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(12.dp))
                    PuzzleCompleteImage(
                        themeIndex = state.themeIndex,
                        galleryImage = galleryBitmap,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        cornerRadius = 12.dp,
                        contentDescription = "Completed puzzle picture",
                    )
                    TextButton(
                        onClick = { showPeek = false },
                        modifier = Modifier.align(Alignment.End),
                    ) { Text("Close") }
                }
            }
        }
    }

    pendingReset?.let { action ->
        ConfirmNewGameDialog(
            onConfirm = {
                pendingReset = null
                action()
            },
            onDismiss = { pendingReset = null },
        )
    }

    if (pendingSolve) {
        ConfirmSolveDialog(
            onConfirm = {
                pendingSolve = false
                viewModel.startAutoSolve()
            },
            onDismiss = { pendingSolve = false },
        )
    }

    if (state.showIntro) {
        IntroDialog(onDismiss = { viewModel.dismissIntro() })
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
            title = { Text("Still searching") },
            text = { Text(state.solveHint!!) },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissHardSolveDialog() }) {
                    Text("Keep waiting")
                }
            },
            dismissButton = {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(
                        onClick = {
                            viewModel.dismissHardSolveDialog()
                            viewModel.cancelAutoSolve()
                        },
                    ) { Text("Stop") }
                    TextButton(
                        onClick = {
                            viewModel.dismissHardSolveDialog()
                            viewModel.setDifficulty(0)
                        },
                    ) { Text("Easier puzzle") }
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
            solvedByAutoSolve = state.solvedByAutoSolve,
            onDismiss = { viewModel.dismissWin() },
            onPlayAgain = {
                viewModel.dismissWin()
                viewModel.newGame(state.gridSize, state.themeIndex)
            },
        )
    }
}

@Composable
private fun GoalCue(
    themeIndex: Int,
    galleryImage: ImageBitmap?,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 1.dp,
            ) {
                PuzzleCompleteImage(
                    themeIndex = themeIndex,
                    galleryImage = galleryImage,
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 10.dp,
                    contentDescription = null,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Your goal picture",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "Tap to peek anytime",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                )
            }
        }
    }
}

@Composable
private fun rememberGalleryBitmap(
    context: android.content.Context,
    uriString: String?,
    onInvalid: () -> Unit,
): ImageBitmap? {
    val s = uriString ?: return null
    val state = produceState<ImageBitmap?>(initialValue = GalleryImageCache.get(s), key1 = s) {
        val cached = GalleryImageCache.get(s)
        if (cached != null) {
            value = cached
            return@produceState
        }
        val uri = runCatching { Uri.parse(s) }.getOrNull()
        if (uri == null) {
            onInvalid()
            return@produceState
        }
        val bmp = withContext(Dispatchers.IO) {
            GalleryImageCache.decode(context, uri)
        }
        if (bmp == null) {
            onInvalid()
            return@produceState
        }
        GalleryImageCache.put(s, bmp)
        value = bmp
    }
    return state.value
}
