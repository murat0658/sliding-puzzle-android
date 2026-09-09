package com.slidingpuzzle.app.presentation

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slidingpuzzle.app.game.PuzzleGame
import com.slidingpuzzle.app.game.PuzzleSolver
import com.slidingpuzzle.app.game.ScoreCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

class PuzzleViewModel : ViewModel() {

    private val game = PuzzleGame()
    private val _uiState = MutableStateFlow(PuzzleUiState())
    val uiState: StateFlow<PuzzleUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var solveJob: Job? = null
    private var solveStatsJob: Job? = null
    private var hintJob: Job? = null
    private var hintEpoch: Int = 0

    private var gameStartState: IntArray = intArrayOf()
    private val moveHistory: MutableList<Int> = ArrayList(512)

    init {
        newGame(gridSize = 3, themeIndex = 0)
    }

    fun newGame(gridSize: Int, themeIndex: Int) {
        timerJob?.cancel()
        solveJob?.cancel()
        solveStatsJob?.cancel()
        hintJob?.cancel()
        hintEpoch++
        val previous = _uiState.value
        val diff = previous.difficulty
        game.reset(gridSize = gridSize, difficulty = diff)
        gameStartState = game.copyState()
        moveHistory.clear()
        _uiState.value = PuzzleUiState(
            gridSize = gridSize,
            themeIndex = themeIndex,
            galleryImageUri = previous.galleryImageUri,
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
            isReplaying = false,
            solvedByAutoSolve = false,
            showTileNumbers = previous.showTileNumbers,
            showMoveHints = previous.showMoveHints,
            hintMoveIndex = null,
            solveElapsedMs = 0,
            solveExpandedNodes = 0,
            solveHint = null,
            showHardSolveDialog = false,
            hardSolveDialogSeen = false,
            solverMessage = null,
        )
        refreshHint()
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
        if (clamped != _uiState.value.themeIndex || _uiState.value.galleryImageUri != null) {
            _uiState.update { it.copy(themeIndex = clamped, galleryImageUri = null) }
        }
    }

    fun setGalleryImage(uriString: String?) {
        if (uriString == null) return
        _uiState.update { it.copy(galleryImageUri = uriString) }
    }

    fun setShowTileNumbers(show: Boolean) {
        _uiState.update { it.copy(showTileNumbers = show) }
    }

    fun setShowMoveHints(show: Boolean) {
        _uiState.update { it.copy(showMoveHints = show) }
        if (show) refreshHint() else clearHint()
    }

    fun dismissWin() {
        _uiState.update { it.copy(showWinOverlay = false) }
    }

    fun dismissSolverMessage() {
        _uiState.update { it.copy(solverMessage = null) }
    }

    fun onTileClick(index: Int) {
        val s = _uiState.value
        if (s.inputLocked) return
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
                hintMoveIndex = if (won) null else it.hintMoveIndex,
            )
        }

        if (wasIdle && !won) startTimer()
        if (won) {
            clearHint()
            onSolved(s.gridSize, newMoves, fromAutoSolve = false)
        } else {
            refreshHint()
        }
    }

    fun startAutoSolve() {
        val s = _uiState.value
        if (s.gameWon || s.isAutoSolving || s.isReplaying) return

        solveJob?.cancel()
        solveStatsJob?.cancel()
        timerJob?.cancel()
        clearHint()
        solveJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAutoSolving = true,
                    isReplaying = false,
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
                                "This shuffle is taking a while. You can keep waiting, try an easier puzzle, or stop."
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
                _uiState.update { it.copy(isAutoSolving = false) }
                solveStatsJob?.cancel()
                resumeTimerIfNeeded()
                return@launch
            }
            if (path.isEmpty()) {
                _uiState.update { it.copy(isAutoSolving = false) }
                solveStatsJob?.cancel()
                resumeTimerIfNeeded()
                return@launch
            }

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
                if (won) {
                    onSolved(_uiState.value.gridSize, newMoves, fromAutoSolve = true)
                    break
                }
            }
            _uiState.update { it.copy(isAutoSolving = false) }
            solveStatsJob?.cancel()
        }
    }

    fun cancelAutoSolve() {
        val shouldResume = !_uiState.value.isReplaying &&
            _uiState.value.gameStarted &&
            !_uiState.value.gameWon
        solveJob?.cancel()
        solveStatsJob?.cancel()
        _uiState.update {
            it.copy(
                isAutoSolving = false,
                isReplaying = false,
                solveHint = null,
                showHardSolveDialog = false,
                hardSolveDialogSeen = false,
            )
        }
        if (shouldResume) startTimer()
        refreshHint()
    }

    fun replayLastSolve() {
        val history = moveHistory.toList()
        if (history.isEmpty() || gameStartState.isEmpty()) return

        timerJob?.cancel()
        solveJob?.cancel()
        solveStatsJob?.cancel()
        clearHint()

        game.loadState(gameStartState.copyOf())
        _uiState.update {
            it.copy(
                tiles = game.tilesSnapshot(),
                moves = 0,
                elapsedSeconds = 0,
                gameStarted = false,
                gameWon = false,
                showWinOverlay = false,
                isReplaying = true,
                isAutoSolving = false,
            )
        }

        solveJob = viewModelScope.launch {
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
            _uiState.update {
                it.copy(
                    isReplaying = false,
                    isAutoSolving = false,
                    gameWon = game.isSolved(),
                )
            }
        }
    }

    fun dismissHardSolveDialog() {
        _uiState.update { it.copy(showHardSolveDialog = false, hardSolveDialogSeen = true) }
    }

    private fun clearHint() {
        hintJob?.cancel()
        hintEpoch++
        _uiState.update { it.copy(hintMoveIndex = null) }
    }

    private fun refreshHint() {
        val s = _uiState.value
        if (!s.showMoveHints || s.gameWon || s.isAutoSolving || s.isReplaying) {
            clearHint()
            return
        }
        hintJob?.cancel()
        val epoch = ++hintEpoch
        val snapshot = game.copyState()
        val gs = game.gridSize
        val previousClick = moveHistory.lastOrNull()
        hintJob = viewModelScope.launch {
            val move = withContext(Dispatchers.Default) {
                val ctx = currentCoroutineContext()
                PuzzleSolver.hintMove(
                    initial = snapshot,
                    gridSize = gs,
                    previousClick = previousClick,
                    shouldAbort = { !ctx.isActive },
                )
            }
            if (!isActive || epoch != hintEpoch) return@launch
            _uiState.update { it.copy(hintMoveIndex = move) }
        }
    }

    private fun onSolved(gridSize: Int, totalMoves: Int, fromAutoSolve: Boolean) {
        timerJob?.cancel()
        val secs = _uiState.value.elapsedSeconds
        val score = ScoreCalculator.compute(gridSize, totalMoves, secs)
        val stars = ScoreCalculator.stars(gridSize, totalMoves, secs)
        _uiState.update {
            it.copy(
                showWinOverlay = true,
                lastScore = score,
                lastStars = stars,
                solvedByAutoSolve = fromAutoSolve,
                isAutoSolving = false,
            )
        }
    }

    private fun resumeTimerIfNeeded() {
        val st = _uiState.value
        if (st.gameStarted && !st.gameWon && !st.isAutoSolving && !st.isReplaying) {
            startTimer()
        }
    }

    private fun startTimer() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                val st = _uiState.value
                if (!st.gameStarted || st.gameWon || st.isAutoSolving || st.isReplaying) break
                _uiState.update { cur ->
                    if (!cur.gameStarted || cur.gameWon || cur.isAutoSolving || cur.isReplaying) cur
                    else cur.copy(elapsedSeconds = cur.elapsedSeconds + 1)
                }
            }
        }
    }
}
