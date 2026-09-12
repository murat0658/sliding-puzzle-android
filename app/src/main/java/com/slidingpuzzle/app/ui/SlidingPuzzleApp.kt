package com.slidingpuzzle.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slidingpuzzle.app.presentation.PuzzleViewModel
import com.slidingpuzzle.app.ui.components.GameSettingsSheet
import com.slidingpuzzle.app.ui.dialogs.ConfirmNewGameDialog
import com.slidingpuzzle.app.ui.dialogs.IntroDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class AppDestination {
    Home,
    Play,
}

/**
 * Root navigation: home/start screen ↔ puzzle play.
 */
@Composable
fun SlidingPuzzleApp(viewModel: PuzzleViewModel) {
    var destination by rememberSaveable { mutableStateOf(AppDestination.Home) }
    var showHomeSettings by rememberSaveable { mutableStateOf(false) }
    var pendingHomeReset by remember { mutableStateOf<(() -> Unit)?>(null) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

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

    val galleryBitmap = rememberAppGalleryBitmap(
        context = context,
        uriString = state.galleryImageUri,
        onInvalid = { viewModel.clearGalleryImage() },
    )

    fun requestHomeNewGame(action: () -> Unit) {
        if (state.isInProgress) {
            pendingHomeReset = action
        } else {
            action()
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        color = MaterialTheme.colorScheme.background,
    ) {
        AnimatedContent(
            targetState = destination,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "app-destination",
        ) { dest ->
            when (dest) {
                AppDestination.Home -> {
                    HomeScreen(
                        state = state,
                        onContinue = {
                            if (state.showIntro) viewModel.dismissIntro()
                            destination = AppDestination.Play
                        },
                        onNewPuzzle = {
                            if (state.showIntro) viewModel.dismissIntro()
                            viewModel.newGame(state.gridSize, state.themeIndex)
                            destination = AppDestination.Play
                        },
                        onPlay = {
                            if (state.showIntro) viewModel.dismissIntro()
                            if (state.tiles.isEmpty()) {
                                viewModel.newGame(state.gridSize, state.themeIndex)
                            }
                            destination = AppDestination.Play
                        },
                        onDaily = {
                            if (state.showIntro) viewModel.dismissIntro()
                            requestHomeNewGame {
                                viewModel.startDailyChallenge()
                                destination = AppDestination.Play
                            }
                        },
                        onOpenSettings = { showHomeSettings = true },
                        onPickPhoto = { picker.launch(arrayOf("image/*")) },
                        onClearPhoto = { viewModel.clearGalleryImage() },
                        onSelectGrid3 = {
                            requestHomeNewGame { viewModel.setGridSize(3) }
                        },
                        onSelectGrid4 = {
                            requestHomeNewGame { viewModel.setGridSize(4) }
                        },
                        onEasy = {
                            requestHomeNewGame { viewModel.setDifficulty(0) }
                        },
                        onNormal = {
                            requestHomeNewGame { viewModel.setDifficulty(1) }
                        },
                        onHard = {
                            requestHomeNewGame { viewModel.setDifficulty(2) }
                        },
                    )
                }
                AppDestination.Play -> {
                    BackHandler { destination = AppDestination.Home }
                    PuzzleScreen(
                        viewModel = viewModel,
                        onNavigateHome = { destination = AppDestination.Home },
                    )
                }
            }
        }

        if (showHomeSettings) {
            GameSettingsSheet(
                gridSize = state.gridSize,
                difficulty = state.difficulty,
                themeIndex = state.themeIndex,
                gallerySelected = state.galleryImageUri != null,
                galleryImage = galleryBitmap,
                showTileNumbers = state.showTileNumbers,
                showMoveHints = state.showMoveHints,
                soundEnabled = state.soundEnabled,
                onDismiss = { showHomeSettings = false },
                onSelect3 = {
                    if (state.gridSize != 3) {
                        requestHomeNewGame {
                            showHomeSettings = false
                            viewModel.setGridSize(3)
                        }
                    }
                },
                onSelect4 = {
                    if (state.gridSize != 4) {
                        requestHomeNewGame {
                            showHomeSettings = false
                            viewModel.setGridSize(4)
                        }
                    }
                },
                onEasy = {
                    if (state.difficulty != 0) {
                        requestHomeNewGame {
                            showHomeSettings = false
                            viewModel.setDifficulty(0)
                        }
                    }
                },
                onNormal = {
                    if (state.difficulty != 1) {
                        requestHomeNewGame {
                            showHomeSettings = false
                            viewModel.setDifficulty(1)
                        }
                    }
                },
                onHard = {
                    if (state.difficulty != 2) {
                        requestHomeNewGame {
                            showHomeSettings = false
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

        pendingHomeReset?.let { action ->
            ConfirmNewGameDialog(
                onConfirm = {
                    pendingHomeReset = null
                    action()
                },
                onDismiss = { pendingHomeReset = null },
            )
        }

        if (destination == AppDestination.Home && state.showIntro) {
            IntroDialog(onDismiss = { viewModel.dismissIntro() })
        }
    }
}

@Composable
private fun rememberAppGalleryBitmap(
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
