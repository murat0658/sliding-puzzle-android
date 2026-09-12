package com.slidingpuzzle.app.presentation

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.slidingpuzzle.app.audio.PraiseSpeaker
import com.slidingpuzzle.app.audio.PraiseSfx
import com.slidingpuzzle.app.data.PuzzlePreferences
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
import kotlin.math.ceil

class PuzzleViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PuzzlePreferences(application)
    private val game = PuzzleGame()
    private val praiseSpeaker = PraiseSpeaker(application)
    private val praiseSfx = PraiseSfx()
    private val _uiState = MutableStateFlow(PuzzleUiState())
    val uiState: StateFlow<PuzzleUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var solveJob: Job? = null
    private var solveStatsJob: Job? = null
    private var hintJob: Job? = null
    private var praiseClearJob: Job? = null
    private var persistJob: Job? = null
    private var hintEpoch: Int = 0
    private var appForeground: Boolean = true

    private var gameStartState: IntArray = intArrayOf()
    private val moveHistory: MutableList<Int> = ArrayList(512)
    private val undoStack: MutableList<Int> = ArrayList(512)
    private val praisedKinds: MutableSet<PraiseKind> = linkedSetOf()

    private var preSolveTiles: IntArray? = null
    private var preSolveMoves: Int = 0
    private var preSolveElapsed: Long = 0
    private var preSolveStarted: Boolean = false
    private var preSolveHistory: List<Int> = emptyList()
    private var preSolveUndo: List<Int> = emptyList()

    init {
        praiseSpeaker.setEnabled(prefs.soundEnabled())
        praiseSfx.setEnabled(prefs.soundEnabled())
        if (!restoreIfPossible()) {
            newGame(
                gridSize = prefs.gridSize(),
                themeIndex = prefs.themeIndex(),
            )
        }
    }

    override fun onCleared() {
        praiseSpeaker.release()
        praiseSfx.release()
        super.onCleared()
    }

    fun setForeground(inForeground: Boolean) {
        appForeground = inForeground
        if (inForeground) {
            resumeTimerIfNeeded()
        } else {
            timerJob?.cancel()
            persist()
        }
    }

    fun dismissIntro() {
        prefs.setSeenIntro()
        _uiState.update { it.copy(showIntro = false) }
    }

    fun newGame(gridSize: Int, themeIndex: Int) {
        beginGame(
            gridSize = gridSize,
            themeIndex = themeIndex,
            difficulty = null,
            galleryUri = null,
            keepGallery = true,
            seed = null,
            isDaily = false,
            dailyDayKey = null,
        )
    }

    /** Shared 3×3 board for today — same seed/theme for every player. */
    fun startDailyChallenge() {
        val spec = DailyChallenge.forDate()
        beginGame(
            gridSize = spec.gridSize,
            themeIndex = spec.themeIndex,
            difficulty = spec.difficulty,
            galleryUri = null,
            keepGallery = false,
            seed = spec.seed,
            isDaily = true,
            dailyDayKey = spec.dayKey,
        )
    }

    private fun beginGame(
        gridSize: Int,
        themeIndex: Int,
        difficulty: Int?,
        galleryUri: String?,
        keepGallery: Boolean,
        seed: Long?,
        isDaily: Boolean,
        dailyDayKey: String?,
    ) {
        timerJob?.cancel()
        solveJob?.cancel()
        solveStatsJob?.cancel()
        hintJob?.cancel()
        hintEpoch++
        clearPreSolve()
        val previous = _uiState.value
        val seeded = previous.tiles.isEmpty()
        val resolvedDifficulty = difficulty
            ?: if (seeded) prefs.difficulty() else previous.difficulty
        val numbers = if (seeded) prefs.showTileNumbers() else previous.showTileNumbers
        val hints = if (seeded) prefs.showMoveHints() else previous.showMoveHints
        val gallery = when {
            !keepGallery -> galleryUri
            seeded -> prefs.galleryUri()
            else -> previous.galleryImageUri
        }
        game.reset(gridSize = gridSize, difficulty = resolvedDifficulty, seed = seed)
        gameStartState = game.copyState()
        moveHistory.clear()
        undoStack.clear()
        praisedKinds.clear()
        praiseClearJob?.cancel()
        val sound = if (seeded) prefs.soundEnabled() else previous.soundEnabled
        praiseSpeaker.setEnabled(sound)
        praiseSfx.setEnabled(sound)
        _uiState.value = PuzzleUiState(
            gridSize = gridSize,
            themeIndex = themeIndex,
            galleryImageUri = gallery,
            difficulty = resolvedDifficulty,
            tiles = game.tilesSnapshot(),
            moves = 0,
            elapsedSeconds = 0,
            gameStarted = false,
            gameWon = false,
            showWinOverlay = false,
            lastScore = null,
            lastStars = null,
            lastWasPersonalBest = false,
            isAutoSolving = false,
            isPlayingSolution = false,
            solveStep = 0,
            solveTotalSteps = 0,
            isReplaying = false,
            solvedByAutoSolve = false,
            showTileNumbers = numbers,
            showMoveHints = hints,
            soundEnabled = sound,
            hintMoveIndex = null,
            canUndo = false,
            canReplay = false,
            showIntro = !prefs.seenIntro(),
            solveElapsedMs = 0,
            solveExpandedNodes = 0,
            solveHint = null,
            showHardSolveDialog = false,
            hardSolveDialogSeen = false,
            solverMessage = null,
            praiseEvent = null,
            nearComplete = false,
            isDailyChallenge = isDaily,
            dailyDayKey = dailyDayKey,
        ).withCareer()
        persist()
        refreshHint()
    }

    /** Fresh shuffle; advances built-in pictures so the next open feels different. */
    fun nextPuzzle() {
        val s = _uiState.value
        val nextTheme = if (s.galleryImageUri != null && !s.isDailyChallenge) {
            s.themeIndex
        } else {
            (s.themeIndex + 1) % PuzzleThemes.COUNT
        }
        newGame(s.gridSize.coerceAtLeast(3), nextTheme)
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
            persist()
        }
    }

    fun setGalleryImage(uriString: String?) {
        if (uriString == null) return
        _uiState.update { it.copy(galleryImageUri = uriString) }
        persist()
    }

    fun clearGalleryImage() {
        _uiState.update { it.copy(galleryImageUri = null) }
        persist()
    }

    fun setShowTileNumbers(show: Boolean) {
        _uiState.update { it.copy(showTileNumbers = show) }
        persist()
    }

    fun setShowMoveHints(show: Boolean) {
        _uiState.update { it.copy(showMoveHints = show) }
        persist()
        if (show) refreshHint() else clearHint()
    }

    fun setSoundEnabled(enabled: Boolean) {
        praiseSpeaker.setEnabled(enabled)
        praiseSfx.setEnabled(enabled)
        _uiState.update { it.copy(soundEnabled = enabled) }
        persist()
    }

    fun clearPraise() {
        praiseClearJob?.cancel()
        _uiState.update { it.copy(praiseEvent = null) }
    }

    fun dismissWin() {
        _uiState.update { it.copy(showWinOverlay = false, canReplay = moveHistory.isNotEmpty()) }
        persist()
    }

    fun dismissSolverMessage() {
        _uiState.update { it.copy(solverMessage = null) }
    }

    fun undo() {
        val s = _uiState.value
        if (s.inputLocked || s.gameWon || undoStack.isEmpty()) return
        val target = undoStack.removeAt(undoStack.lastIndex)
        if (!game.tryMove(target)) {
            undoStack.add(target)
            return
        }
        if (moveHistory.isNotEmpty()) moveHistory.removeAt(moveHistory.lastIndex)
        val newMoves = (s.moves - 1).coerceAtLeast(0)
        val correct = game.correctlyPlacedCount()
        val totalTiles = s.gridSize * s.gridSize - 1
        val near = correct >= (totalTiles - 1).coerceAtLeast(1)
        _uiState.update {
            it.copy(
                tiles = game.tilesSnapshot(),
                moves = newMoves,
                canUndo = undoStack.isNotEmpty(),
                canReplay = false,
                nearComplete = near,
            )
        }
        persist()
        refreshHint()
    }

    fun onTileClick(index: Int) {
        val s = _uiState.value
        if (s.inputLocked) return
        val emptyBefore = game.emptyIndex()
        if (!game.tryMove(index)) return
        moveHistory.add(index)
        undoStack.add(emptyBefore)

        val wasIdle = !s.gameStarted
        val newMoves = s.moves + 1
        val won = game.isSolved()
        val correct = game.correctlyPlacedCount()
        val totalTiles = s.gridSize * s.gridSize - 1
        val near = !won && correct >= (totalTiles - 1).coerceAtLeast(1)
        val praise = if (won) null else nextPraiseForProgress(correct, totalTiles)

        _uiState.update {
            it.copy(
                tiles = game.tilesSnapshot(),
                moves = newMoves,
                gameStarted = true,
                gameWon = won,
                hintMoveIndex = if (won) null else it.hintMoveIndex,
                canUndo = !won && undoStack.isNotEmpty(),
                canReplay = won && moveHistory.isNotEmpty(),
                nearComplete = near,
            )
        }
        if (praise != null) emitPraise(praise)

        if (wasIdle && !won) startTimer()
        if (won) {
            clearHint()
            onSolved(s.gridSize, newMoves, fromAutoSolve = false)
        } else {
            schedulePersist()
            refreshHint()
        }
    }

    fun startAutoSolve() {
        val s = _uiState.value
        if (s.gameWon || s.isAutoSolving || s.isReplaying) return

        snapshotPreSolve()
        solveJob?.cancel()
        solveStatsJob?.cancel()
        timerJob?.cancel()
        clearHint()
        solveJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAutoSolving = true,
                    isPlayingSolution = false,
                    solveStep = 0,
                    solveTotalSteps = 0,
                    isReplaying = false,
                    canUndo = false,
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
                while (isActive && _uiState.value.isSearchingSolution) {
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
                if (!isActive) return@launch
                solveStatsJob?.cancel()
                _uiState.update {
                    it.copy(
                        isAutoSolving = false,
                        isPlayingSolution = false,
                        solveStep = 0,
                        solveTotalSteps = 0,
                        solverMessage = "Couldn't find a solution for this shuffle. Try an easier puzzle.",
                        canUndo = undoStack.isNotEmpty() && !it.gameWon,
                    )
                }
                resumeTimerIfNeeded()
                refreshHint()
                persist()
                return@launch
            }
            if (path.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isAutoSolving = false,
                        isPlayingSolution = false,
                        solveStep = 0,
                        solveTotalSteps = 0,
                    )
                }
                solveStatsJob?.cancel()
                resumeTimerIfNeeded()
                refreshHint()
                persist()
                return@launch
            }

            solveStatsJob?.cancel()
            _uiState.update {
                it.copy(
                    isPlayingSolution = true,
                    solveStep = 0,
                    solveTotalSteps = path.size,
                    showHardSolveDialog = false,
                    solveHint = null,
                )
            }

            for ((i, idx) in path.withIndex()) {
                if (!isActive) return@launch
                delay(120L)
                if (!isActive) return@launch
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
                        solveStep = i + 1,
                    )
                }
                if (won) {
                    onSolved(_uiState.value.gridSize, newMoves, fromAutoSolve = true)
                    break
                }
            }
            _uiState.update {
                it.copy(
                    isAutoSolving = false,
                    isPlayingSolution = false,
                )
            }
        }
    }

    fun cancelAutoSolve() {
        val wasReplay = _uiState.value.isReplaying
        solveJob?.cancel()
        solveStatsJob?.cancel()
        if (wasReplay) {
            finishReplayImmediately()
        } else {
            restorePreSolve()
        }
        _uiState.update {
            it.copy(
                isAutoSolving = false,
                isPlayingSolution = false,
                solveStep = 0,
                solveTotalSteps = 0,
                isReplaying = false,
                solveHint = null,
                showHardSolveDialog = false,
                hardSolveDialogSeen = false,
                canUndo = undoStack.isNotEmpty() && !it.gameWon,
            )
        }
        if (!wasReplay) resumeTimerIfNeeded()
        persist()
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
                isPlayingSolution = false,
                solveStep = 0,
                solveTotalSteps = history.size,
                canUndo = false,
                canReplay = false,
            )
        }

        solveJob = viewModelScope.launch {
            for ((i, idx) in history.withIndex()) {
                if (!isActive) break
                delay(140L)
                game.tryMove(idx)
                _uiState.update { st ->
                    val nm = st.moves + 1
                    val won = game.isSolved()
                    st.copy(
                        tiles = game.tilesSnapshot(),
                        moves = nm,
                        gameStarted = true,
                        gameWon = won,
                        solveStep = i + 1,
                    )
                }
            }
            _uiState.update {
                it.copy(
                    isReplaying = false,
                    isAutoSolving = false,
                    isPlayingSolution = false,
                    gameWon = game.isSolved(),
                    canReplay = moveHistory.isNotEmpty() && game.isSolved(),
                    canUndo = false,
                )
            }
            persist()
        }
    }

    fun dismissHardSolveDialog() {
        _uiState.update { it.copy(showHardSolveDialog = false, hardSolveDialogSeen = true) }
    }

    private fun finishReplayImmediately() {
        if (gameStartState.isEmpty() || moveHistory.isEmpty()) return
        game.loadState(gameStartState.copyOf())
        for (idx in moveHistory) {
            game.tryMove(idx)
        }
        val won = game.isSolved()
        _uiState.update {
            it.copy(
                tiles = game.tilesSnapshot(),
                moves = moveHistory.size,
                gameStarted = true,
                gameWon = won,
                canReplay = won && moveHistory.isNotEmpty(),
                canUndo = false,
            )
        }
    }

    private fun restoreIfPossible(): Boolean {
        val grid = prefs.gridSize()
        val tiles = prefs.loadGameTiles() ?: return false
        if (tiles.size != grid * grid) return false
        val start = prefs.loadStartState()
        if (start == null || start.size != tiles.size) return false

        game.restore(grid, tiles)
        gameStartState = start.copyOf()
        moveHistory.clear()
        moveHistory.addAll(prefs.loadHistory())
        undoStack.clear()
        undoStack.addAll(prefs.loadUndo())
        val won = prefs.loadWon() || game.isSolved()
        val correct = game.correctlyPlacedCount()
        val totalTiles = grid * grid - 1
        praisedKinds.clear()
        // Avoid replaying mid-game praise after restore.
        if (correct >= ceil(totalTiles * 0.4).toInt()) praisedKinds += PraiseKind.Awesome
        if (correct >= ceil(totalTiles * 0.7).toInt()) praisedKinds += PraiseKind.Excellent
        if (correct >= (totalTiles - 1).coerceAtLeast(1)) praisedKinds += PraiseKind.Brilliant
        if (won) praisedKinds += PraiseKind.Win
        val sound = prefs.soundEnabled()
        praiseSpeaker.setEnabled(sound)
        praiseSfx.setEnabled(sound)
        _uiState.value = PuzzleUiState(
            gridSize = grid,
            themeIndex = prefs.themeIndex().coerceIn(0, PuzzleThemes.COUNT - 1),
            galleryImageUri = prefs.galleryUri(),
            difficulty = prefs.difficulty(),
            tiles = game.tilesSnapshot(),
            moves = prefs.loadMoves(),
            elapsedSeconds = prefs.loadElapsed(),
            gameStarted = prefs.loadStarted(),
            gameWon = won,
            showWinOverlay = false,
            lastScore = prefs.loadScore(),
            lastStars = prefs.loadStars(),
            isAutoSolving = false,
            isPlayingSolution = false,
            solveStep = 0,
            solveTotalSteps = 0,
            isReplaying = false,
            solvedByAutoSolve = prefs.loadAuto(),
            showTileNumbers = prefs.showTileNumbers(),
            showMoveHints = prefs.showMoveHints(),
            soundEnabled = sound,
            hintMoveIndex = null,
            canUndo = !won && undoStack.isNotEmpty(),
            canReplay = won && moveHistory.isNotEmpty(),
            showIntro = !prefs.seenIntro(),
            nearComplete = !won && correct >= (totalTiles - 1).coerceAtLeast(1),
            isDailyChallenge = prefs.loadIsDaily(),
            dailyDayKey = prefs.loadDailyDayKey(),
        ).withCareer()
        if (!won) {
            refreshHint()
            resumeTimerIfNeeded()
        }
        return true
    }

    private fun snapshotPreSolve() {
        preSolveTiles = game.copyState()
        preSolveMoves = _uiState.value.moves
        preSolveElapsed = _uiState.value.elapsedSeconds
        preSolveStarted = _uiState.value.gameStarted
        preSolveHistory = moveHistory.toList()
        preSolveUndo = undoStack.toList()
    }

    private fun restorePreSolve() {
        val tiles = preSolveTiles ?: return
        game.loadState(tiles)
        moveHistory.clear()
        moveHistory.addAll(preSolveHistory)
        undoStack.clear()
        undoStack.addAll(preSolveUndo)
        _uiState.update {
            it.copy(
                tiles = game.tilesSnapshot(),
                moves = preSolveMoves,
                elapsedSeconds = preSolveElapsed,
                gameStarted = preSolveStarted,
                gameWon = false,
                canUndo = undoStack.isNotEmpty(),
            )
        }
        clearPreSolve()
    }

    private fun clearPreSolve() {
        preSolveTiles = null
        preSolveHistory = emptyList()
        preSolveUndo = emptyList()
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
        clearPreSolve()
        val secs = _uiState.value.elapsedSeconds
        val difficulty = _uiState.value.difficulty
        val score = ScoreCalculator.compute(gridSize, totalMoves, secs, difficulty)
        val stars = ScoreCalculator.stars(gridSize, totalMoves, secs, difficulty)
        val previousBest = prefs.loadCareer().bestScore
        val personalBest = !fromAutoSolve && (previousBest == null || score > previousBest)
        _uiState.update {
            it.copy(
                showWinOverlay = true,
                lastScore = score,
                lastStars = stars,
                lastWasPersonalBest = personalBest,
                solvedByAutoSolve = fromAutoSolve,
                isAutoSolving = false,
                canUndo = false,
                canReplay = moveHistory.isNotEmpty(),
                nearComplete = false,
                isPlayingSolution = false,
            )
        }
        if (!fromAutoSolve) {
            prefs.recordManualClear(score, stars, totalMoves, secs)
            val dailyKey = _uiState.value.dailyDayKey
            if (_uiState.value.isDailyChallenge && dailyKey != null) {
                prefs.recordDailyClear(dailyKey)
            }
            _uiState.update { it.withCareer() }
            emitPraise(PraiseEvent(PraiseKind.Win))
        }
        persist()
    }

    private fun nextPraiseForProgress(correct: Int, totalTiles: Int): PraiseEvent? {
        if (totalTiles <= 0) return null
        val awesomeAt = ceil(totalTiles * 0.4).toInt().coerceAtLeast(1)
        val excellentAt = ceil(totalTiles * 0.7).toInt().coerceAtLeast(awesomeAt + 1)
        val brilliantAt = (totalTiles - 1).coerceAtLeast(excellentAt)

        val strongest = when {
            correct >= brilliantAt && PraiseKind.Brilliant !in praisedKinds -> PraiseKind.Brilliant
            correct >= excellentAt && PraiseKind.Excellent !in praisedKinds -> PraiseKind.Excellent
            correct >= awesomeAt && PraiseKind.Awesome !in praisedKinds -> PraiseKind.Awesome
            else -> return null
        }
        when (strongest) {
            PraiseKind.Brilliant -> {
                praisedKinds += PraiseKind.Awesome
                praisedKinds += PraiseKind.Excellent
                praisedKinds += PraiseKind.Brilliant
            }
            PraiseKind.Excellent -> {
                praisedKinds += PraiseKind.Awesome
                praisedKinds += PraiseKind.Excellent
            }
            PraiseKind.Awesome -> praisedKinds += PraiseKind.Awesome
            PraiseKind.Win -> Unit
        }
        return PraiseEvent(strongest)
    }

    private fun emitPraise(event: PraiseEvent) {
        praisedKinds += event.kind
        praiseSfx.play(event.kind)
        // Chirps cover mid-game; keep spoken praise for the clear only.
        if (event.kind == PraiseKind.Win) {
            praiseSpeaker.speak(event.kind)
        }
        praiseClearJob?.cancel()
        _uiState.update { it.copy(praiseEvent = event) }
        praiseClearJob = viewModelScope.launch {
            delay(1_350)
            _uiState.update { cur ->
                if (cur.praiseEvent?.id == event.id) cur.copy(praiseEvent = null) else cur
            }
        }
    }

    private fun resumeTimerIfNeeded() {
        val st = _uiState.value
        if (appForeground && st.gameStarted && !st.gameWon && !st.isAutoSolving && !st.isReplaying) {
            startTimer()
        }
    }

    private fun startTimer() {
        if (!appForeground) return
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                val st = _uiState.value
                if (!appForeground || !st.gameStarted || st.gameWon || st.isAutoSolving || st.isReplaying) break
                _uiState.update { cur ->
                    if (!cur.gameStarted || cur.gameWon || cur.isAutoSolving || cur.isReplaying) cur
                    else cur.copy(elapsedSeconds = cur.elapsedSeconds + 1)
                }
                if (_uiState.value.elapsedSeconds % 5L == 0L) persistNow()
            }
        }
    }

    private fun schedulePersist() {
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(700)
            persistNow()
        }
    }

    private fun persist() {
        persistJob?.cancel()
        persistNow()
    }

    private fun persistNow() {
        val s = _uiState.value
        prefs.saveSettings(
            gridSize = s.gridSize,
            difficulty = s.difficulty,
            themeIndex = s.themeIndex,
            showTileNumbers = s.showTileNumbers,
            showMoveHints = s.showMoveHints,
            soundEnabled = s.soundEnabled,
            galleryUri = s.galleryImageUri,
        )
        if (gameStartState.isEmpty() || s.tiles.isEmpty()) return
        prefs.saveGame(
            tiles = game.copyState(),
            startState = gameStartState,
            moves = s.moves,
            elapsedSeconds = s.elapsedSeconds,
            gameStarted = s.gameStarted,
            gameWon = s.gameWon,
            lastScore = s.lastScore,
            lastStars = s.lastStars,
            solvedByAutoSolve = s.solvedByAutoSolve,
            history = moveHistory,
            undoStack = undoStack,
            isDailyChallenge = s.isDailyChallenge,
            dailyDayKey = s.dailyDayKey,
        )
    }

    private fun PuzzleUiState.withCareer(): PuzzleUiState {
        val career = prefs.loadCareer()
        val today = DailyChallenge.forDate().dayKey
        val yesterday = runCatching {
            java.time.LocalDate.parse(today).minusDays(1).toString()
        }.getOrNull()
        val streakAlive = career.dailyClearedDay == today || career.dailyClearedDay == yesterday
        val shownStreak = if (streakAlive) career.streak else 0
        return copy(
            careerClears = career.clears,
            careerBestScore = career.bestScore,
            careerBestStars = career.bestStars,
            careerBestMoves = career.bestMoves,
            careerBestTimeSeconds = career.bestTimeSeconds,
            dailyStreak = shownStreak,
            dailyClearedToday = career.isDailyCleared(today),
        )
    }
}
