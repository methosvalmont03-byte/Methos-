package com.aigamer.app

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Enregistreur de plantages : quand l'app plante, Android ne montre
 * pas toujours le rapport (« Voir le résumé » absent). Ce handler
 * écrit la pile d'erreur complète dans un fichier local avant de
 * laisser le plantage suivre son cours normal, pour qu'on puisse
 * la relire ensuite dans l'écran Journal de l'app.
 */
object CrashReporter {

    private const val DIR = "crash"

    fun install(context: Context) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val dir = File(context.filesDir, DIR).apply { mkdirs() }
                val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.FRANCE).format(Date())
                val text = StringWriter().also { throwable.printStackTrace(PrintWriter(it)) }.toString()
                File(dir, "crash-$stamp.txt").writeText(
                    "Date : $stamp\nThread : ${thread.name}\n$text"
                )
                // On ne garde que les 3 derniers rapports.
                dir.listFiles()?.sortedBy { it.name }?.dropLast(3)?.forEach { it.delete() }
            } catch (_: Exception) {
                // L'enregistrement ne doit jamais masquer le plantage.
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    /** Contenu du dernier rapport de plantage, ou null s'il n'y en a pas. */
    fun lastCrash(context: Context): String? {
        val dir = File(context.filesDir, DIR)
        if (!dir.exists()) return null
        return dir.listFiles()?.maxByOrNull { it.name }?.readText()
    }
}
