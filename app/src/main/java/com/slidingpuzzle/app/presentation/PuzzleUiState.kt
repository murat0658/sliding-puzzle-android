package com.slidingpuzzle.app.presentation

data class PuzzleUiState(
    val gridSize: Int = 3,
    val themeIndex: Int = 0,
    val galleryImageUri: String? = null,
    val difficulty: Int = 1, // 0 easy, 1 normal, 2 hard
    val tiles: List<Int> = emptyList(),
    val moves: Int = 0,
    val elapsedSeconds: Long = 0,
    val gameStarted: Boolean = false,
    val gameWon: Boolean = false,
    val showWinOverlay: Boolean = false,
    val lastScore: Int? = null,
    val lastStars: Int? = null,
    val lastWasPersonalBest: Boolean = false,
    val isAutoSolving: Boolean = false,
    /** True while animating an auto-solve path (after search finishes). */
    val isPlayingSolution: Boolean = false,
    val solveStep: Int = 0,
    val solveTotalSteps: Int = 0,
    val isReplaying: Boolean = false,
    val solvedByAutoSolve: Boolean = false,
    val showTileNumbers: Boolean = true,
    val showMoveHints: Boolean = true,
    val soundEnabled: Boolean = true,
    val hintMoveIndex: Int? = null,
    val canUndo: Boolean = false,
    val canReplay: Boolean = false,
    val showIntro: Boolean = false,
    val solveElapsedMs: Long = 0,
    val solveExpandedNodes: Long = 0,
    val solveHint: String? = null,
    val showHardSolveDialog: Boolean = false,
    val hardSolveDialogSeen: Boolean = false,
    val solverMessage: String? = null,
    val praiseEvent: PraiseEvent? = null,
    val nearComplete: Boolean = false,
    val careerClears: Int = 0,
    val careerBestScore: Int? = null,
    val careerBestStars: Int? = null,
    val careerBestMoves: Int? = null,
    val careerBestTimeSeconds: Long? = null,
    val dailyStreak: Int = 0,
    val dailyClearedToday: Boolean = false,
    val isDailyChallenge: Boolean = false,
    val dailyDayKey: String? = null,
) {
    val inputLocked: Boolean get() = gameWon || isAutoSolving || isReplaying

    val isInProgress: Boolean get() = gameStarted && !gameWon && moves > 0

    val isSearchingSolution: Boolean get() = isAutoSolving && !isPlayingSolution

    /** Soft-gate so Solve doesn't overshadow a real clear for new players. */
    val solveAssistUnlocked: Boolean
        get() {
            val minMoves = if (gridSize >= 4) 8 else 5
            return moves >= minMoves
        }
}
