package com.aigamer.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

/**
 * Notifications simples : état ARMÉ / ARRÊTÉ et apprentissage.
 * Un seul canal, créé à la demande (sans effet si déjà créé).
 */
object Notifs {

    const val CHANNEL_ID = "aigamer"
    const val NOTIF_ID = 1

    /**
     * Notification du service de capture : un ID différent de
     * NOTIF_ID. Deux services au premier plan ne doivent pas
     * partager le même ID, sinon le second écrase la notification
     * du premier et le système peut tuer le service restant.
     */
    const val CAPTURE_NOTIF_ID = 2

    private const val CHANNEL_NAME = "AI Gamer"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "État d'AI Gamer (armé / arrêté, apprentissage)"
        }
        manager.createNotificationChannel(channel)
    }

    fun notification(context: Context, title: String, text: String): Notification {
        createChannel(context)
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun showArmed(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIF_ID, notification(context, "AI Gamer — ARMÉ", "Les actions sont autorisées. STOP pour tout arrêter."))
    }

    fun showStopped(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIF_ID, notification(context, "AI Gamer — ARRÊTÉ", "Aucune action possible."))
    }

    fun showRecording(context: Context, frames: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(
            NOTIF_ID,
            notification(context, "AI Gamer — Apprentissage", "$frames capture(s) enregistrée(s).")
        )
    }

    fun cancel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIF_ID)
    }
}
