package com.slidingpuzzle.app.presentation

enum class PraiseKind {
    Awesome,
    Excellent,
    Brilliant,
    Win,
}

data class PraiseEvent(
    val kind: PraiseKind,
    val id: Long = System.nanoTime(),
) {
    val label: String
        get() = when (kind) {
            PraiseKind.Awesome -> "Awesome!"
            PraiseKind.Excellent -> "Excellent!"
            PraiseKind.Brilliant -> "Brilliant!"
            PraiseKind.Win -> "You did it!"
        }
}
