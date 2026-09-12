package com.slidingpuzzle.app.data

import android.content.Context

class PuzzlePreferences(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun gridSize(): Int = prefs.getInt(KEY_GRID, 3).coerceIn(3, 4)
    fun difficulty(): Int = prefs.getInt(KEY_DIFFICULTY, 1).coerceIn(0, 2)
    fun themeIndex(): Int = prefs.getInt(KEY_THEME, 0)
    fun showTileNumbers(): Boolean = prefs.getBoolean(KEY_NUMBERS, true)
    fun showMoveHints(): Boolean = prefs.getBoolean(KEY_HINTS, true)
    fun soundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND, true)
    fun galleryUri(): String? = prefs.getString(KEY_GALLERY, null)?.takeIf { it.isNotBlank() }
    fun seenIntro(): Boolean = prefs.getBoolean(KEY_INTRO, false)

    fun saveSettings(
        gridSize: Int,
        difficulty: Int,
        themeIndex: Int,
        showTileNumbers: Boolean,
        showMoveHints: Boolean,
        soundEnabled: Boolean,
        galleryUri: String?,
    ) {
        prefs.edit()
            .putInt(KEY_GRID, gridSize)
            .putInt(KEY_DIFFICULTY, difficulty)
            .putInt(KEY_THEME, themeIndex)
            .putBoolean(KEY_NUMBERS, showTileNumbers)
            .putBoolean(KEY_HINTS, showMoveHints)
            .putBoolean(KEY_SOUND, soundEnabled)
            .putString(KEY_GALLERY, galleryUri)
            .apply()
    }

    fun setSeenIntro() {
        prefs.edit().putBoolean(KEY_INTRO, true).apply()
    }

    fun loadCareer(): CareerStats = CareerStats(
        clears = prefs.getInt(KEY_CLEARS, 0).coerceAtLeast(0),
        bestScore = prefs.getInt(KEY_BEST_SCORE, -1).takeIf { it >= 0 },
        bestStars = prefs.getInt(KEY_BEST_STARS, -1).takeIf { it in 1..3 },
        bestMoves = prefs.getInt(KEY_BEST_MOVES, -1).takeIf { it > 0 },
        bestTimeSeconds = prefs.getLong(KEY_BEST_TIME, -1L).takeIf { it >= 0L },
    )

    fun recordManualClear(score: Int, stars: Int, moves: Int, elapsedSeconds: Long) {
        val current = loadCareer()
        val nextClears = current.clears + 1
        val nextScore = maxOf(score, current.bestScore ?: -1)
        val nextStars = maxOf(stars, current.bestStars ?: 0)
        val nextMoves = minOf(moves, current.bestMoves ?: Int.MAX_VALUE)
        val nextTime = minOf(elapsedSeconds, current.bestTimeSeconds ?: Long.MAX_VALUE)
        prefs.edit()
            .putInt(KEY_CLEARS, nextClears)
            .putInt(KEY_BEST_SCORE, nextScore)
            .putInt(KEY_BEST_STARS, nextStars.coerceIn(1, 3))
            .putInt(KEY_BEST_MOVES, nextMoves)
            .putLong(KEY_BEST_TIME, nextTime)
            .apply()
    }

    fun saveGame(
        tiles: IntArray,
        startState: IntArray,
        moves: Int,
        elapsedSeconds: Long,
        gameStarted: Boolean,
        gameWon: Boolean,
        lastScore: Int?,
        lastStars: Int?,
        solvedByAutoSolve: Boolean,
        history: List<Int>,
        undoStack: List<Int>,
    ) {
        prefs.edit()
            .putString(KEY_TILES, tiles.joinToString(","))
            .putString(KEY_START, startState.joinToString(","))
            .putInt(KEY_MOVES, moves)
            .putLong(KEY_ELAPSED, elapsedSeconds)
            .putBoolean(KEY_STARTED, gameStarted)
            .putBoolean(KEY_WON, gameWon)
            .putInt(KEY_SCORE, lastScore ?: -1)
            .putInt(KEY_STARS, lastStars ?: -1)
            .putBoolean(KEY_AUTO, solvedByAutoSolve)
            .putString(KEY_HISTORY, history.joinToString(","))
            .putString(KEY_UNDO, undoStack.joinToString(","))
            .apply()
    }

    fun loadGameTiles(): IntArray? = parseInts(prefs.getString(KEY_TILES, null))
    fun loadStartState(): IntArray? = parseInts(prefs.getString(KEY_START, null))
    fun loadMoves(): Int = prefs.getInt(KEY_MOVES, 0)
    fun loadElapsed(): Long = prefs.getLong(KEY_ELAPSED, 0L)
    fun loadStarted(): Boolean = prefs.getBoolean(KEY_STARTED, false)
    fun loadWon(): Boolean = prefs.getBoolean(KEY_WON, false)
    fun loadScore(): Int? = prefs.getInt(KEY_SCORE, -1).takeIf { it >= 0 }
    fun loadStars(): Int? = prefs.getInt(KEY_STARS, -1).takeIf { it in 1..3 }
    fun loadAuto(): Boolean = prefs.getBoolean(KEY_AUTO, false)
    fun loadHistory(): List<Int> = parseInts(prefs.getString(KEY_HISTORY, null))?.toList().orEmpty()
    fun loadUndo(): List<Int> = parseInts(prefs.getString(KEY_UNDO, null))?.toList().orEmpty()

    private fun parseInts(raw: String?): IntArray? {
        if (raw.isNullOrBlank()) return null
        val parts = raw.split(',')
        val out = IntArray(parts.size)
        for (i in parts.indices) {
            out[i] = parts[i].toIntOrNull() ?: return null
        }
        return out
    }

    private companion object {
        const val PREFS = "slide_prefs"
        const val KEY_GRID = "grid"
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_THEME = "theme"
        const val KEY_NUMBERS = "numbers"
        const val KEY_HINTS = "hints"
        const val KEY_SOUND = "sound"
        const val KEY_GALLERY = "gallery"
        const val KEY_INTRO = "intro"
        const val KEY_TILES = "tiles"
        const val KEY_START = "start"
        const val KEY_MOVES = "moves"
        const val KEY_ELAPSED = "elapsed"
        const val KEY_STARTED = "started"
        const val KEY_WON = "won"
        const val KEY_SCORE = "score"
        const val KEY_STARS = "stars"
        const val KEY_AUTO = "auto"
        const val KEY_HISTORY = "history"
        const val KEY_UNDO = "undo"
        const val KEY_CLEARS = "clears"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_STARS = "best_stars"
        const val KEY_BEST_MOVES = "best_moves"
        const val KEY_BEST_TIME = "best_time"
    }
}

data class CareerStats(
    val clears: Int = 0,
    val bestScore: Int? = null,
    val bestStars: Int? = null,
    val bestMoves: Int? = null,
    val bestTimeSeconds: Long? = null,
) {
    val hasClears: Boolean get() = clears > 0
}
