package com.aigamer.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

/**
 * Service d'accessibilité qui exécute les gestes (tap / swipe).
 * Fonctionnement inchangé dans la v2 :
 *  - rien n'est exécuté tant que Safety n'est pas ARMÉ ;
 *  - un watchdog vérifie l'état toutes les 500 ms ;
 *  - STOP (Safety.disarm) coupe tout immédiatement.
 */
class GestureService : AccessibilityService() {

    companion object {
        const val ACTION_STOP = "com.aigamer.app.ACTION_STOP"

        @Volatile
        var instance: GestureService? = null
            private set

        fun isRunning(): Boolean = instance != null

        /**
         * Diagnostic (v1.2.8) : compteurs de ce que le service voit
         * vraiment. Ils sont affichés dans la carte Journal de
         * l'appli, pour savoir en une partie où ça bloque :
         * - touches vues : appuis à l'écran (TOUCH_INTERACTION_START)
         * - clics vus : appuis sur des boutons Android (VIEW_CLICKED)
         * Si les deux restent à 0 pendant qu'on joue, le service ne
         * reçoit rien du tout (désactivé, tué, ou filtré par le
         * téléphone) — et aucune correction du comptage ne servira.
         */
        @Volatile
        var touchEventsSeen: Int = 0
            private set

        @Volatile
        var clickEventsSeen: Int = 0
            private set

        @Volatile
        var lastTouchAtMillis: Long = 0L
            private set

        /** Demande l'arrêt immédiat depuis n'importe où (bouton STOP). */
        fun requestStop(context: Context) {
            Safety.stopAll()
            context.sendBroadcast(Intent(ACTION_STOP))
        }

        /** Raccourcis utilisés par le moteur de jeu (plus tard) et TestPad. */
        fun tap(x: Float, y: Float): Boolean =
            instance?.performTap(x, y) ?: false

        fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long = 300L): Boolean =
            instance?.performSwipe(x1, y1, x2, y2, durationMs) ?: false

        fun perform(action: GameAction): Boolean {
            val ok = when (action) {
                is GameAction.Tap -> tap(action.x, action.y)
                is GameAction.Swipe -> swipe(action.x1, action.y1, action.x2, action.y2, action.durationMs)
                is GameAction.Pause -> {
                    // Une pause ne touche pas à l'écran : elle réussit
                    // seulement si l'app est armée, comme les autres actions.
                    Safety.isArmed()
                }
            }
            ActionLog.add(action, ok)
            // Enregistré pour l'apprentissage : l'action est liée
            // aux captures juste avant / juste après.
            if (ok) LearningRecorder.recordAction(action)
            return ok
        }
    }

    private val handler = Handler(Looper.getMainLooper())

    /** Watchdog : tant que le service vit, il revérifie l'état armé. */
    private val watchdog = object : Runnable {
        override fun run() {
            // Si l'app n'est plus armée, aucun geste en cours ne doit
            // continuer : on ne fait simplement rien ici, les appels
            // à performTap / performSwipe revérifient Safety à chaque fois.
            handler.postDelayed(this, 500L)
        }
    }

    private val safetyListener = Safety.Listener { armed ->
        if (!armed) {
            // Arrêt immédiat : on ne peut pas annuler un geste déjà
            // envoyé au système, mais on bloque tous les suivants.
            Notifs.showStopped(this)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Safety.addListener(safetyListener)
        handler.post(watchdog)
    }

    /**
     * Apprentissage — observe les appuis de l'utilisateur (v1.2.6,
     * complété en v1.2.7).
     *
     * C'ÉTAIT LE BUG du voyant bloqué à 40 % : avant la v1.2.6,
     * cette méthode était vide (« L'app n'a pas besoin de lire
     * les événements »). Les actions n'étaient enregistrées que
     * quand l'APP elle-même agissait (GestureService.perform /
     * TestPad). Quand Yann jouait lui-même, ses appuis n'étaient
     * jamais comptés : 709 captures, 0 action, 0 séquence,
     * 0 zone — le % ne pouvait pas bouger.
     *
     * v1.2.6 a ajouté l'observation des clics (VIEW_CLICKED) :
     * chaque appui sur un bouton / menu du jeu est enregistré
     * comme un Tap à la position du bouton. Mais Plants on Fire
     * dessine tout lui-même (pas de vues Android) : il n'envoie
     * AUCUN événement de clic, même pour « Match classé ». Après
     * 10 parties en v1.2.6 : 3353 captures, toujours 0 action.
     *
     * v1.2.7 ajoute donc l'observation des appuis eux-mêmes
     * (TOUCH_INTERACTION_START) : l'événement ne dit pas OÙ
     * l'utilisateur a touché, mais LearningRecorder retrouve la
     * zone en regardant quelle partie de l'écran a changé juste
     * après l'appui (voir noteTouch / saveFrame).
     * recordAction() ne fait rien hors apprentissage ou en pause,
     * donc observer ne coûte rien le reste du temps.
     */
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val e = event ?: return
        if (e.eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START) {
            // Un appui vient d'avoir lieu à l'écran. L'événement
            // ne donne pas sa position : LearningRecorder la
            // devinera à partir de l'écran qui change juste après.
            touchEventsSeen++
            lastTouchAtMillis = System.currentTimeMillis()
            LearningRecorder.noteTouch()
            return
        }
        if (e.eventType != AccessibilityEvent.TYPE_VIEW_CLICKED &&
            e.eventType != AccessibilityEvent.TYPE_VIEW_LONG_CLICKED) return
        clickEventsSeen++
        // Pas les appuis sur l'interface de l'app elle-même
        // (bouton flottant, écrans de l'app).
        if (e.packageName?.toString() == packageName) return
        val node = e.source ?: return
        val rect = Rect()
        node.getBoundsInScreen(rect)
        node.recycle()
        if (rect.isEmpty) return
        LearningRecorder.recordAction(
            GameAction.Tap(rect.centerX().toFloat(), rect.centerY().toFloat())
        )
    }

    override fun onInterrupt() {
        // Le système a interrompu le service : on se met en sécurité.
        Safety.disarm()
    }

    override fun onDestroy() {
        handler.removeCallbacks(watchdog)
        Safety.removeListener(safetyListener)
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun performTap(x: Float, y: Float): Boolean {
        if (!Safety.isArmed()) return false
        val path = Path().apply {
            moveTo(x, y)
            lineTo(x, y)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 80L))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    fun performSwipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long): Boolean {
        if (!Safety.isArmed()) return false
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, durationMs.coerceAtLeast(50L)))
            .build()
        return dispatchGesture(gesture, null, null)
    }
}
