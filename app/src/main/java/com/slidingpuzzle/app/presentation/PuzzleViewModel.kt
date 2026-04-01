package com.slidingpuzzle.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slidingpuzzle.app.game.PuzzleGame
import com.slidingpuzzle.app.game.PuzzleSolver
import com.slidingpuzzle.app.game.ScoreCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withContext
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicLong

class PuzzleViewModel : ViewModel() {

    private val game = PuzzleGame()
    private val _uiState = MutableStateFlow(PuzzleUiState())
    val uiState: StateFlow<PuzzleUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var solveJob: Job? = null
    private var solveStatsJob: Job? = null

    private var gameStartState: IntArray = intArrayOf()
    private val moveHistory: MutableList<Int> = ArrayList(512)

    init {
        newGame(gridSize = 3, themeIndex = 0)
    }

    fun newGame(gridSize: Int, themeIndex: Int) {
        timerJob?.cancel()
        solveJob?.cancel()
        solveStatsJob?.cancel()
        val diff = _uiState.value.difficulty
        game.reset(gridSize = gridSize, difficulty = diff)
        gameStartState = game.copyState()
        moveHistory.clear()
        val keepGallery = _uiState.value.galleryImageUri
        _uiState.value = PuzzleUiState(
            gridSize = gridSize,
            themeIndex = themeIndex,
            galleryImageUri = keepGallery,
            difficulty = diff,
            tiles = game.tilesSnapshot(),
            moves = 0,
            elapsedSeconds = 0,
            gameStarted = false,
            gameWon = false,
            showWinOverlay = false,
            lastScore = null,
            lastStars = null,
            isAutoSolving = false,
            solveElapsedMs = 0,
            solveExpandedNodes = 0,
            solveHint = null,
            showHardSolveDialog = false,
            hardSolveDialogSeen = false,
            solverMessage = null,
        )
    }

    fun setGridSize(size: Int) {
        if (size != _uiState.value.gridSize) {
            newGame(gridSize = size, themeIndex = _uiState.value.themeIndex)
        }
    }

    fun setDifficulty(level: Int) {
        val clamped = level.coerceIn(0, 2)
        if (clamped != _uiState.value.difficulty) {
            _uiState.update { it.copy(difficulty = clamped) }
            newGame(gridSize = _uiState.value.gridSize, themeIndex = _uiState.value.themeIndex)
        }
    }

    fun setTheme(index: Int) {
        val clamped = index.coerceIn(0, PuzzleThemes.COUNT - 1)
        if (clamped != _uiState.value.themeIndex) {
            _uiState.update { it.copy(galleryImageUri = null) }
            newGame(gridSize = _uiState.value.gridSize, themeIndex = clamped)
        }
    }

    fun setGalleryImage(uriString: String?) {
        if (uriString == null) return
        _uiState.update { it.copy(galleryImageUri = uriString) }
    }

    fun clearGalleryImage() {
        _uiState.update { it.copy(galleryImageUri = null) }
    }

    fun dismissWin() {
        _uiState.update { it.copy(showWinOverlay = false) }
    }

    fun dismissSolverMessage() {
        _uiState.update { it.copy(solverMessage = null) }
    }

    fun onTileClick(index: Int) {
        val s = _uiState.value
        if (s.gameWon || s.isAutoSolving) return
        if (!game.tryMove(index)) return
        moveHistory.add(index)

        val wasIdle = !s.gameStarted
        val newMoves = s.moves + 1
        val won = game.isSolved()

        _uiState.update {
            it.copy(
                tiles = game.tilesSnapshot(),
                moves = newMoves,
                gameStarted = true,
                gameWon = won,
            )
        }

        if (wasIdle && !won) startTimer()
        if (won) onSolved(s.gridSize, newMoves)
    }

    fun startAutoSolve() {
        val s = _uiState.value
        if (s.gameWon || s.isAutoSolving) return

        solveJob?.cancel()
        solveStatsJob?.cancel()
        solveJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAutoSolving = true,
                    solverMessage = null,
                    solveElapsedMs = 0,
                    solveExpandedNodes = 0,
                    solveHint = null,
                    showHardSolveDialog = false,
                    hardSolveDialogSeen = false,
                )
            }

            val expanded = AtomicLong(0L)
            val startMs = SystemClock.elapsedRealtime()
            solveStatsJob = viewModelScope.launch {
                var lastT = startMs
                var lastN = 0L
                while (isActive && _uiState.value.isAutoSolving) {
                    delay(250L)
                    val now = SystemClock.elapsedRealtime()
                    val n = expanded.get()
                    val dt = (now - lastT).coerceAtLeast(1L)
                    val dn = (n - lastN).coerceAtLeast(0L)
                    val nodesPerSec = dn * 1000.0 / dt
                    lastT = now
                    lastN = n

                    val elapsed = now - startMs
                    val hint = if (_uiState.value.gridSize >= 4) {
                        when {
                            elapsed >= 10_000 && (n >= 2_000_000L || nodesPerSec < 20_000.0) ->
                                "Hard board. Consider Easy or Cancel."
                            else -> null
                        }
                    } else null
                    _uiState.update {
                        val shouldShow = hint != null && !it.hardSolveDialogSeen
                        it.copy(
                            solveElapsedMs = elapsed,
                            solveExpandedNodes = n,
                            solveHint = hint,
                            showHardSolveDialog = it.showHardSolveDialog || shouldShow,
                            hardSolveDialogSeen = it.hardSolveDialogSeen || shouldShow,
                        )
                    }
                }
            }

            val path = withContext(Dispatchers.Default) {
                val ctx = currentCoroutineContext()
                PuzzleSolver.solve(
                    initial = game.copyState(),
                    gridSize = game.gridSize,
                    shouldAbort = { !ctx.isActive },
                    onExpanded = { expanded.addAndGet(it) },
                )
            }

            if (path == null) {
                // Cancelled by user (or job cancelled). Don't show a message.
                _uiState.update { it.copy(isAutoSolving = false) }
                solveStatsJob?.cancel()
                return@launch
            }
            if (path.isEmpty()) {
                _uiState.update { it.copy(isAutoSolving = false) }
                solveStatsJob?.cancel()
                return@launch
            }

            var started = _uiState.value.gameStarted
            for (idx in path) {
                if (!isActive) break
                delay(220L)
                if (!game.tryMove(idx)) break
                moveHistory.add(idx)
                val won = game.isSolved()
                val newMoves = _uiState.value.moves + 1
                _uiState.update {
                    it.copy(
                        tiles = game.tilesSnapshot(),
                        moves = newMoves,
                        gameStarted = true,
                        gameWon = won,
                    )
                }
                if (!started && !won) {
                    startTimer()
                    started = true
                }
                if (won) {
                    onSolved(_uiState.value.gridSize, newMoves)
                    break
                }
            }
            _uiState.update { it.copy(isAutoSolving = false) }
            solveStatsJob?.cancel()
        }
    }

    fun cancelAutoSolve() {
        solveJob?.cancel()
        solveStatsJob?.cancel()
        _uiState.update {
            it.copy(
                isAutoSolving = false,
                solveHint = null,
                showHardSolveDialog = false,
                hardSolveDialogSeen = false,
            )
        }
    }

    fun replayLastSolve() {
        val history = moveHistory.toList()
        if (history.isEmpty() || gameStartState.isEmpty()) return

        timerJob?.cancel()
        solveJob?.cancel()
        solveStatsJob?.cancel()

        // Reset board to the game start, then replay moves slowly.
        game.loadState(gameStartState.copyOf())
        _uiState.update {
            it.copy(
                tiles = game.tilesSnapshot(),
                moves = 0,
                elapsedSeconds = 0,
                gameStarted = false,
                gameWon = false,
                showWinOverlay = false,
            )
        }

        solveJob = viewModelScope.launch {
            // Use isAutoSolving flag to disable input during replay.
            _uiState.update { it.copy(isAutoSolving = true) }
            for (idx in history) {
                if (!isActive) break
                delay(260L)
                game.tryMove(idx)
                _uiState.update { st ->
                    val nm = st.moves + 1
                    val won = game.isSolved()
                    st.copy(
                        tiles = game.tilesSnapshot(),
                        moves = nm,
                        gameStarted = true,
                        gameWon = won,
                    )
                }
            }
            _uiState.update { it.copy(isAutoSolving = false) }
            if (game.isSolved()) {
                onSolved(_uiState.value.gridSize, _uiState.value.moves)
            }
        }
    }

    fun dismissHardSolveDialog() {
        _uiState.update { it.copy(showHardSolveDialog = false, hardSolveDialogSeen = true) }
    }

    private fun onSolved(gridSize: Int, totalMoves: Int) {
        timerJob?.cancel()
        val secs = _uiState.value.elapsedSeconds
        val score = ScoreCalculator.compute(gridSize, totalMoves, secs)
        val stars = ScoreCalculator.stars(gridSize, totalMoves, secs)
        _uiState.update {
            it.copy(
                showWinOverlay = true,
                lastScore = score,
                lastStars = stars,
            )
        }
    }

    private fun startTimer() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                val st = _uiState.value
                // Never count time unless the game is running and not solved.
                if (!st.gameStarted || st.gameWon) break
                _uiState.update { cur ->
                    if (!cur.gameStarted || cur.gameWon) cur
                    else cur.copy(elapsedSeconds = cur.elapsedSeconds + 1)
                }
            }
        }
    }
}
