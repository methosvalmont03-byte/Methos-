package com.aigamer.app

import android.content.Context
import java.io.File

/**
 * Voyant d'autonomie — rouge / vert.
 *
 * Dit si l'IA locale a « assez vu » pour être autonome, ou pas encore.
 * C'est un indicateur, pas une autorisation : le voyant vert ne lance
 * pas le jeu automatique tout seul, le mode automatique reste « Bientôt ».
 *
 * L'IA est jugée prête quand TOUTES les conditions sont remplies
 * (totaux cumulés sur toutes les sessions d'apprentissage, pas
 * seulement la dernière) :
 *  - au moins 200 captures gardées (écrans qui ont vraiment changé)
 *  - au moins 100 actions enregistrées (tap / swipe)
 *  - au moins 50 séquences « avant action → après action »
 *  - au moins 10 minutes d'apprentissage au total
 *  - au moins 5 zones différentes touchées à l'écran
 *
 * Le voyant compte la session en cours EN DIRECT : avant, les
 * chiffres d'une session n'étaient ajoutés aux totaux qu'au
 * moment où on appuyait sur « Arrêter », donc le pourcentage
 * restait figé pendant qu'on jouait.
 *
 * Tant qu'une condition manque, le voyant est rouge et l'écran dit
 * exactement ce qu'il manque, en français simple.
 */
object AutonomyReadiness {

    data class Criterion(
        val label: String,
        val current: Int,
        val target: Int
    ) {
        val done: Boolean get() = current >= target
        val display: String get() = "$current / $target $label"
    }

    data class Status(
        val ready: Boolean,
        val percent: Int,
        val criteria: List<Criterion>,
        val totalFrames: Int,
        val totalActions: Int,
        val totalSequences: Int,
        val totalDurationSeconds: Long,
        val totalZones: Int,
        val totalSessions: Int
    ) {
        val missing: List<Criterion> get() = criteria.filter { !it.done }
    }

    const val TARGET_FRAMES = 200
    const val TARGET_ACTIONS = 100
    const val TARGET_SEQUENCES = 50
    const val TARGET_DURATION_SECONDS = 600L // 10 minutes
    const val TARGET_ZONES = 5

    private const val TOTALS_FILE = "learning/totals.json"

    /** Totaux cumulés, lus depuis totals.json (0 partout si aucun). */
    data class Totals(
        val frames: Int = 0,
        val actions: Int = 0,
        val sequences: Int = 0,
        val durationSeconds: Long = 0L,
        val sessions: Int = 0,
        val zones: Set<String> = emptySet()
    )

    fun loadTotals(context: Context): Totals {
        return try {
            val file = File(context.filesDir, TOTALS_FILE)
            if (!file.exists()) return Totals()
            val text = file.readText()
            fun intAfter(key: String): Int =
                Regex("\"$key\"\\s*:\\s*(\\d+)").find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            fun longAfter(key: String): Long =
                Regex("\"$key\"\\s*:\\s*(\\d+)").find(text)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
            val zones = Regex("\"zones\"\\s*:\\s*\\[(.*?)\\]")
                .find(text)?.groupValues?.get(1).orEmpty()
                .split(",").map { it.trim().trim('"') }.filter { it.isNotEmpty() }.toSet()
            Totals(
                frames = intAfter("frames"),
                actions = intAfter("actions"),
                sequences = intAfter("sequences"),
                durationSeconds = longAfter("durationSeconds"),
                sessions = intAfter("sessions"),
                zones = zones
            )
        } catch (e: Exception) {
            Totals()
        }
    }

    /** Ajoute une session terminée aux totaux cumulés et les sauvegarde. */
    fun recordSession(context: Context, summary: LearningRecorder.SessionSummary) {
        try {
            val old = loadTotals(context)
            val zones = (old.zones + summary.mostTouchedZones.map { it.first }).toSet()
            val total = Totals(
                frames = old.frames + summary.framesKept,
                actions = old.actions + summary.actionsTotal,
                sequences = old.sequences + summary.sequenceCount,
                durationSeconds = old.durationSeconds + summary.durationSeconds,
                sessions = old.sessions + 1,
                zones = zones
            )
            val file = File(context.filesDir, TOTALS_FILE)
            file.parentFile?.mkdirs()
            val zonesJson = total.zones.joinToString(",") { "\"$it\"" }
            file.writeText(
                """{"frames":${total.frames},"actions":${total.actions},"sequences":${total.sequences},"durationSeconds":${total.durationSeconds},"sessions":${total.sessions},"zones":[$zonesJson]}"""
            )
        } catch (e: Exception) {
            // Le voyant est un bonus : une erreur de sauvegarde ne doit
            // jamais faire échouer l'arrêt de la session.
        }
    }

    /**
     * Calcule le statut du voyant à partir des totaux cumulés,
     * PLUS la session en cours en direct (quand on est en train
     * d'apprendre). Sans ça, le pourcentage ne bougeait qu'au
     * moment où on appuyait sur « Arrêter ».
     * Pas de double comptage : dès que la session s'arrête, ses
     * chiffres passent dans totals.json et la part « en direct »
     * retombe à zéro (isRecording = false).
     */
    fun status(context: Context): Status {
        val t = loadTotals(context)
        val liveFrames = if (LearningRecorder.isRecording) LearningRecorder.sessionFrameCount else 0
        val liveActions = if (LearningRecorder.isRecording) LearningRecorder.actionCount else 0
        val liveSequences = if (LearningRecorder.isRecording) LearningRecorder.sequenceCount() else 0
        val liveDuration = if (LearningRecorder.isRecording) LearningRecorder.currentDurationSeconds() else 0L
        val liveZones = if (LearningRecorder.isRecording) LearningRecorder.liveZones() else emptySet()
        val frames = t.frames + liveFrames
        val actions = t.actions + liveActions
        val sequences = t.sequences + liveSequences
        val durationSeconds = t.durationSeconds + liveDuration
        val zones = (t.zones + liveZones).size
        val criteria = listOf(
            Criterion("captures gardées", frames, TARGET_FRAMES),
            Criterion("actions", actions, TARGET_ACTIONS),
            Criterion("séquences avant → après", sequences, TARGET_SEQUENCES),
            Criterion(
                "minutes d'apprentissage",
                (durationSeconds / 60).toInt(),
                (TARGET_DURATION_SECONDS / 60).toInt()
            ),
            Criterion("zones différentes touchées", zones, TARGET_ZONES)
        )
        val done = criteria.count { it.done }
        return Status(
            ready = done == criteria.size,
            percent = done * 100 / criteria.size,
            criteria = criteria,
            totalFrames = frames,
            totalActions = actions,
            totalSequences = sequences,
            totalDurationSeconds = durationSeconds,
            totalSessions = t.sessions,
            totalZones = zones
        )
    }
}
