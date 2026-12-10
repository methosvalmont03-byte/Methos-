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
 * Bouton STOP flottant — fonction inchangée dans la v2 :
 * gros, rouge, toujours visible par-dessus les autres apps,
 * un appui = arrêt immédiat (Safety.disarm + arrêt capture
 * et apprentissage). Le bouton reste affiché après l'appui.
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
    private var stopButton: Button? = null

    private val safetyListener = Safety.Listener {
        // Le bouton reste rouge et visible dans les deux états :
        // c'est l'interrupteur d'urgence, son texte ne change pas.
        stopButton?.text = "STOP"
    }

    override fun onCreate() {
        super.onCreate()
        Safety.addListener(safetyListener)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Notification obligatoire pour un service au premier plan.
        // Type explicite : la version à 2 arguments de
        // startForeground n'applique pas le type déclaré dans le
        // manifeste sur Android 14 (c'est ce qui faisait planter la
        // capture : getMediaProjection exige un service de type
        // mediaProjection déjà en cours). La permission
        // FOREGROUND_SERVICE_SPECIAL_USE est déclarée dans le
        // manifeste, comme le sous-type specialUse.
        val notif = Notifs.notification(this, "AI Gamer — STOP flottant", "Touchez STOP pour tout arrêter.")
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
            text = "STOP"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#E5484D"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            setPadding(48, 32, 48, 32)
            setOnClickListener {
                // Arrêt immédiat : désarme, arrête la capture et
                // l'apprentissage. Le bouton reste visible.
                Safety.stopAll()
                LearningRecorder.stop(this@OverlayService)
                CaptureService.stop(this@OverlayService)
                Notifs.showStopped(this@OverlayService)
            }
        }
        stopButton = button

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

    private fun removeButton() {
        stopButton?.let { windowManager?.removeView(it) }
        stopButton = null
        isShowing = false
    }

    override fun onDestroy() {
        removeButton()
        Safety.removeListener(safetyListener)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
