package com.slidingpuzzle.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slidingpuzzle.app.presentation.PuzzleViewModel

private enum class AppDestination {
    Home,
    Play,
}

/**
 * Root navigation: home/start screen ↔ puzzle play.
 * Kept lightweight (no Navigation Compose) since there are only two destinations.
 */
@Composable
fun SlidingPuzzleApp(viewModel: PuzzleViewModel) {
    var destination by rememberSaveable { mutableStateOf(AppDestination.Home) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (destination) {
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
}
