package com.slidingpuzzle.app.presentation

import androidx.annotation.DrawableRes
import com.slidingpuzzle.app.R

object PuzzleThemes {

    data class PhotoTheme(
        val name: String,
        @DrawableRes val resId: Int,
    )

    /** Real photo pack (JPEG drawables). Procedural fills follow after these. */
    val photos: List<PhotoTheme> = listOf(
        PhotoTheme("Cappadocia", R.drawable.puzzle_cappadocia),
        PhotoTheme("Machu Picchu", R.drawable.puzzle_machu_picchu),
        PhotoTheme("Einstein", R.drawable.puzzle_einstein),
        PhotoTheme("Lake", R.drawable.puzzle_lake),
        PhotoTheme("Ridge", R.drawable.puzzle_ridge),
        PhotoTheme("Bridge", R.drawable.puzzle_bridge),
        PhotoTheme("Pup", R.drawable.puzzle_pup),
        PhotoTheme("Coast", R.drawable.puzzle_coast),
        PhotoTheme("Falls", R.drawable.puzzle_falls),
        PhotoTheme("Trail", R.drawable.puzzle_trail),
        PhotoTheme("Bloom", R.drawable.puzzle_bloom),
        PhotoTheme("Harbor", R.drawable.puzzle_harbor),
        PhotoTheme("City dusk", R.drawable.puzzle_city_dusk),
        PhotoTheme("Lion", R.drawable.puzzle_lion),
        PhotoTheme("Skyline", R.drawable.puzzle_skyline),
        PhotoTheme("Zebra", R.drawable.puzzle_zebra),
        PhotoTheme("Rocks", R.drawable.puzzle_rocks),
        PhotoTheme("Cafe", R.drawable.puzzle_cafe),
    )

    private val proceduralNames: List<String> = listOf(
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

    val names: List<String> = photos.map { it.name } + proceduralNames

    val BITMAP_COUNT: Int = photos.size

    val COUNT: Int = names.size

    @DrawableRes
    fun drawableRes(themeIndex: Int): Int? = photos.getOrNull(themeIndex)?.resId

    fun proceduralIndex(themeIndex: Int): Int = themeIndex - BITMAP_COUNT

    fun isBitmapTheme(themeIndex: Int): Boolean = themeIndex in photos.indices
}
