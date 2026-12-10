package com.aigamer.app

/**
 * Verrou de sécurité central — inchangé dans la v2.
 *
 * Règle : AUCUNE action (tap / swipe) n'est possible tant que l'app
 * n'est pas ARMÉE. STOP coupe tout immédiatement.
 *
 * GestureService, OverlayService, CaptureService et MainActivity
 * passent tous par cet objet : un seul endroit à vérifier.
 */
object Safety {

    /** Listener appelé à chaque changement d'état (UI, services). */
    fun interface Listener {
        fun onStateChanged(armed: Boolean)
    }

    private val listeners = mutableListOf<Listener>()

    @Volatile
    var armed: Boolean = false
        private set

    fun isArmed(): Boolean = armed

    fun addListener(listener: Listener) {
        if (!listeners.contains(listener)) listeners.add(listener)
    }

    fun removeListener(listener: Listener) {
        listeners.remove(listener)
    }

    private fun notifyListeners() {
        // Copie pour éviter ConcurrentModificationException si un
        // listener se désinscrit pendant la notification.
        listeners.toList().forEach { it.onStateChanged(armed) }
    }

    /** Autorise les actions. Appelé uniquement depuis le bouton ARMER. */
    fun arm() {
        if (!armed) {
            armed = true
            notifyListeners()
        }
    }

    /**
     * Arrêt immédiat : désarme, et chaque service qui écoute
     * Safety doit arrêter ce qu'il fait (gestes, capture,
     * apprentissage). C'est ce qu'appelle le bouton STOP.
     */
    fun disarm() {
        if (armed) {
            armed = false
            notifyListeners()
        }
    }

    /** Alias lisible pour le bouton STOP. */
    fun stopAll() = disarm()
}
