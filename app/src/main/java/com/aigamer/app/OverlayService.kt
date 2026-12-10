package com.aigamer.app

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button

/**
 * Bouton flottant Pause / Marche — v1.2.4.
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
    private var pauseButton: Button? = null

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

    private fun addButton() {
        if (isShowing) return
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm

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
        wm.addView(button, params)
        isShowing = true
    }

    /** Met à jour le bouton pause : « Pause » orange pendant
     *  l'apprentissage, « Marche » vert quand c'est en pause. */
    private fun updatePauseButton() {
        val button = pauseButton ?: return
        if (LearningRecorder.isPaused) {
            button.text = "▶ Marche"
            button.setTextColor(Color.WHITE)
            button.setBackgroundColor(Color.parseColor("#22C55E"))
        } else {
            button.text = "⏸ Pause"
            button.setTextColor(Color.WHITE)
            button.setBackgroundColor(Color.parseColor("#F59E0B"))
        }
    }

    private fun removeButton() {
        pauseButton?.let { windowManager?.removeView(it) }
        pauseButton = null
        isShowing = false
    }

    override fun onDestroy() {
        removeButton()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
