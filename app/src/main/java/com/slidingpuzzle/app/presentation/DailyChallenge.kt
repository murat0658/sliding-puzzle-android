package com.slidingpuzzle.app.presentation


import java.time.LocalDate

/**
 * One shared board per local calendar day — theme, difficulty, and shuffle seed
 * are derived from the date so everyone gets the same puzzle.
 */
object DailyChallenge {

    data class Spec(
        val dayKey: String,
        val gridSize: Int,
        val themeIndex: Int,
        val difficulty: Int,
        val seed: Long,
    )

    fun forDate(date: LocalDate = LocalDate.now()): Spec {
        val dayKey = date.toString()
        val themeIndex = ((date.dayOfYear - 1) % PuzzleThemes.COUNT).coerceAtLeast(0)
        val difficulty = when (date.dayOfWeek.value) {
            6, 7 -> 2 // Sat/Sun — Hard
            1, 2 -> 0 // Mon/Tue — Easy
            else -> 1
        }
        val seed = dayKey.hashCode().toLong() xor 0x51DE_DA11L
        return Spec(
            dayKey = dayKey,
            gridSize = 3,
            themeIndex = themeIndex,
            difficulty = difficulty,
            seed = seed,
        )
    }
}
