package com.slidingpuzzle.app.ui.util

fun formatElapsedGameTime(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%d:%02d".format(m, s)
}
