package com.slidingpuzzle.app.presentation

object PuzzleThemes {
    /** First N themes are JPEG drawables; the rest are procedural fills. */
    const val BITMAP_COUNT: Int = 3

    val names = listOf(
        "Cappadocia",
        "Machu Picchu",
        "Einstein",
        "Aurora",
        "Sunset",
        "Forest",
        "Ocean",
        "Ember",
        "Lilac",
        "Meadow",
        "Coral",
        "Mist",
        "Canyon",
        "Midnight",
    )

    val COUNT: Int = names.size

    fun proceduralIndex(themeIndex: Int): Int = themeIndex - BITMAP_COUNT

    fun isBitmapTheme(themeIndex: Int): Boolean = themeIndex in 0 until BITMAP_COUNT
}
