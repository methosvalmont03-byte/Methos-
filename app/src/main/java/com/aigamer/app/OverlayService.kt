package com.aigamer.app

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Bouton flottant Pause / Marche — v1.2.6.
 *
 * Un seul bouton, par-dessus les autres apps, qui remplace le
 * STOP (retiré à la demande de Yann) :
 * - « Pause » (orange) pendant l'apprentissage : un appui met
 *   l'enregistrement en pause sans tout arrêter — la capture
 *   continue de tourner mais rien n'est enregistré, et la
 *   reprise est instantanée.
 * - « Marche » (vert) quand c'est en pause : un appui reprend
 *   l'apprentissage là où il s'était arrêté.
 *
 * Pour arrêter complètement la session, c'est le bouton
 * « Arrêter » (ou « STOP — tout arrêter ») dans l'appli.
 *
 * Le bouton est aussi un service au premier plan : tant qu'il
 * est affiché, le processus reste en avant-plan et le téléphone
 * (Xiaomi/HyperOS) ne peut pas tuer l'app en arrière-plan.
 *
 * v1.2.6 (à la demande de Yann) :
 * - bouton ARRONDI (forme pilule) au lieu de rectangulaire —
 *   le rectangle « faisait froid ». Même taille qu'avant
 *   (même texte 22sp, même padding), juste les coins arrondis.
 * - petit pourcentage d'autonomie affiché EN DESSOUS du bouton
 *   (« 40 % », texte 12sp sur une petite pastille sombre),
 *   rafraîchi toutes les secondes en direct.
 */
class OverlayService : Service() {

    companion object {
        const val ACTION_SHOW = "com.aigamer.app.OVERLAY_SHOW"
        const val ACTION_HIDE = "com.aigamer.app.OVERLAY_HIDE"
        const val ACTION_TOGGLE = "com.aigamer.app.OVERLAY_TOGGLE"

        @Volatile
        var isShowing: Boolean = false
            private set

        fun show(context: Context) {
            startWithAction(context, ACTION_SHOW)
        }

        fun hide(context: Context) {
            startWithAction(context, ACTION_HIDE)
        }

        fun toggle(context: Context) {
            startWithAction(context, ACTION_TOGGLE)
        }

        private fun startWithAction(context: Context, action: String) {
            val intent = Intent(context, OverlayService::class.java).apply { this.action = action }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    private var windowManager: WindowManager? = null
    private var overlayView: LinearLayout? = null
    private var pauseButton: Button? = null
    private var percentView: TextView? = null

    private val handler = Handler(Looper.getMainLooper())

    /** Rafraîchit le petit % sous le bouton, toutes les secondes. */
    private val percentRefresh = object : Runnable {
        override fun run() {
            updatePercent()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Notification obligatoire pour un service au premier plan.
        // Type explicite : la version à 2 arguments de
        // startForeground n'applique pas le type déclaré dans le
        // manifeste sur Android 14. La permission
        // FOREGROUND_SERVICE_SPECIAL_USE est déclarée dans le
        // manifeste, comme le sous-type specialUse.
        val notif = Notifs.notification(this, "AI Gamer — Pause flottante", "Touchez Pause pour mettre l'apprentissage en pause.")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                Notifs.NOTIF_ID,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(Notifs.NOTIF_ID, notif)
        }
        when (intent?.action) {
            ACTION_HIDE -> removeButton()
            ACTION_TOGGLE -> if (isShowing) removeButton() else addButton()
            else -> addButton() // ACTION_SHOW ou action vide
        }
        return START_STICKY
    }

    private fun dp(value: Float): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            resources.displayMetrics
        ).toInt()

    /** Fond arrondi (pilule) de la couleur donnée. Le rayon est
     *  volontairement très grand : il est limité à la moitié de
     *  la hauteur, donc le bouton est toujours bien arrondi,
     *  quelle que soit sa taille. */
    private fun roundedBackground(color: String): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 200f
            setColor(Color.parseColor(color))
        }

    private fun addButton() {
        if (isShowing) return
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm

        // Même taille qu'avant : même texte 22sp, même padding.
        // Seule la forme change (arrondie au lieu de rectangulaire).
        val button = Button(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            setPadding(48, 28, 48, 28)
            setOnClickListener {
                LearningRecorder.setPaused(!LearningRecorder.isPaused)
                updatePauseButton()
            }
        }
        pauseButton = button
        updatePauseButton()

        // Petit % d'autonomie sous le bouton : texte 12sp, blanc,
        // sur une petite pastille sombre semi-transparente, pour
        // rester lisible par-dessus le jeu.
        val percent = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(10f), dp(3f), dp(10f), dp(3f))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 200f
                setColor(Color.parseColor("#B3000000"))
            }
            text = "— %"
        }
        percentView = percent

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            addView(button, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
            val percentParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6f) }
            addView(percent, percentParams)
        }
        overlayView = container

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 120
        }
        wm.addView(container, params)
        isShowing = true
        updatePercent()
        handler.postDelayed(percentRefresh, 1000L)
    }

    /** Met à jour le bouton pause : « Pause » orange pendant
     *  l'apprentissage, « Marche » vert quand c'est en pause. */
    private fun updatePauseButton() {
        val button = pauseButton ?: return
        if (LearningRecorder.isPaused) {
            button.text = "▶ Marche"
            button.setTextColor(Color.WHITE)
            button.background = roundedBackground("#22C55E")
        } else {
            button.text = "⏸ Pause"
            button.setTextColor(Color.WHITE)
            button.background = roundedBackground("#F59E0B")
        }
    }

    /** Met à jour le petit % sous le bouton (en direct, comme
     *  le voyant dans l'appli). Une erreur de lecture ne doit
     *  jamais faire planter le service flottant. */
    private fun updatePercent() {
        val view = percentView ?: return
        val percent = try {
            AutonomyReadiness.status(this).percent
        } catch (e: Exception) {
            return
        }
        view.text = "$percent %"
    }

    private fun removeButton() {
        handler.removeCallbacks(percentRefresh)
        overlayView?.let { windowManager?.removeView(it) }
        overlayView = null
        pauseButton = null
        percentView = null
        isShowing = false
    }

    override fun onDestroy() {
        removeButton()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
