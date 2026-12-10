package com.aigamer.app

/**
 * Actions que l'app peut simuler à l'écran, une fois ARMÉE.
 * Aucune action n'est exécutée sans passer par GestureService,
 * qui vérifie Safety.isArmed() avant chaque geste.
 */
sealed class GameAction {

    /** Un appui simple aux coordonnées [x], [y] (en pixels écran). */
    data class Tap(val x: Float, val y: Float) : GameAction()

    /** Un glissement de ([x1], [y1]) vers ([x2], [y2]). */
    data class Swipe(
        val x1: Float,
        val y1: Float,
        val x2: Float,
        val y2: Float,
        val durationMs: Long = 300L
    ) : GameAction()

    /** Une pause, sans toucher à l'écran. */
    data class Pause(val durationMs: Long = 500L) : GameAction()

    /** Texte lisible, utilisé dans le journal et dans TestPad. */
    fun describe(): String = when (this) {
        is Tap -> "Appui (${x.toInt()}, ${y.toInt()})"
        is Swipe -> "Glissement (${x1.toInt()}, ${y1.toInt()}) → (${x2.toInt()}, ${y2.toInt()})"
        is Pause -> "Pause ${durationMs} ms"
    }
}
