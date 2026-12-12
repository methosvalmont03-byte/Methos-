package com.aigamer.app

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Apprentissage local, v2 — plus rapide à apprendre la dynamique du jeu.
 *
 * Tout reste sur le téléphone, aucun serveur, aucun modèle externe.
 *
 * 1. Chaque capture est horodatée et liée à l'action qui vient juste
 *    avant / juste après (tap / swipe et sa position).
 * 2. On ne garde que les images qui changent vraiment : chaque capture
 *    est comparée à la dernière gardée (empreinte lumineuse 16 x 9) ;
 *    les doublons (écran identique) sont jetés, pas sauvegardés.
 * 3. Les captures sont regroupées en séquences « avant action →
 *    après action » : l'entraînement voit la cause et l'effet.
 * 4. À l'arrêt, un fichier session_summary.json résume la session
 *    (actions les plus fréquentes, zones les plus touchées, séquences)
 *    pour que l'IA locale puisse s'entraîner plus vite dessus.
 */
object LearningRecorder {

    /** Une capture gardée, avec son contexte d'action. */
    data class FrameRecord(
        val fileName: String,
        val timestampMillis: Long,
        var actionBefore: GameAction? = null,
        var actionAfter: GameAction? = null
    )

    /** Résumé d'une session, écrit dans session_summary.json. */
    data class SessionSummary(
        val sessionId: String,
        val durationSeconds: Long,
        val framesKept: Int,
        val framesSkipped: Int,
        val actionsTotal: Int,
        val mostFrequentActions: List<Pair<String, Int>>,
        val mostTouchedZones: List<Pair<String, Int>>,
        val sequenceCount: Int
    )

    @Volatile
    var isRecording: Boolean = false
        private set

    /**
     * Apprentissage en pause (bouton flottant « Pause ») : la
     * capture continue de tourner, mais rien n'est enregistré
     * (ni captures, ni actions) tant que c'est en pause. L'app
     * reste armée et la reprise est instantanée.
     */
    @Volatile
    var isPaused: Boolean = false
        private set

    @Synchronized
    fun setPaused(paused: Boolean) {
        if (isRecording) isPaused = paused
    }

    @Volatile
    var sessionFrameCount: Int = 0
        private set

    @Volatile
    var actionCount: Int = 0
        private set

    @Volatile
    var framesSkipped: Int = 0
        private set

    /**
     * Séquences « avant action → après action » de la session,
     * comptées au fur et à mesure (v1.3.1). Avant, sequenceCount()
     * parcourait la liste des captures depuis l'écran principal
     * pendant que le fil de capture y ajoutait des images :
     * ConcurrentModificationException, app plantée en pleine
     * partie. Un compteur lu/écrit atomiquement ne peut pas
     * planter, et il est exact : actionBefore est fixé à la
     * création de chaque capture.
     */
    @Volatile
    private var liveSequences: Int = 0

    @Volatile
    var sessionId: String? = null
        private set

    @Volatile
    var lastSummary: SessionSummary? = null
        private set

    private var sessionDir: File? = null

    @Volatile
    private var sessionStartMillis: Long = 0L
    private var lastSavedAtMillis: Long = 0L

    /** Action en attente : elle sera « avant » de la prochaine capture. */
    private var pendingAction: GameAction? = null

    /**
     * Appui repéré (TOUCH_INTERACTION_START) en attente d'une
     * capture (v1.2.7) : le jeu n'envoie pas d'événement de clic,
     * donc la zone touchée sera devinée dans saveFrame, à partir
     * des cases de l'écran qui ont changé juste après l'appui.
     * actionCountAtTouch sert à ne pas compter deux fois un appui
     * déjà enregistré via un clic (VIEW_CLICKED).
     */
    private var pendingTouchAtMillis: Long = 0L
    private var actionCountAtTouch: Int = 0

    /** Captures gardées, dans l'ordre, avec leurs actions liées. */
    private val frames = mutableListOf<FrameRecord>()

    /** Toutes les actions enregistrées pendant la session. */
    private val actions = mutableListOf<GameAction>()

    /** Empreinte de la dernière capture gardée (16 x 9 niveaux de gris). */
    private var lastKeptFingerprint: IntArray? = null

    /** Une image toutes les 500 ms maximum, pour ne pas remplir le téléphone. */
    private const val MIN_INTERVAL_MS = 500L

    /**
     * Deux images sont considérées comme identiques si moins de 5 %
     * des 144 points de l'empreinte diffèrent de plus de 16 niveaux.
     */
    private const val CHANGE_THRESHOLD = 0.05

    @Synchronized
    fun start(context: Context): Boolean {
        if (isRecording) return false
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.FRANCE).format(Date())
        sessionId = "session-$stamp"
        sessionDir = File(context.filesDir, "learning/$sessionId").apply { mkdirs() }
        sessionFrameCount = 0
        actionCount = 0
        framesSkipped = 0
        liveSequences = 0
        lastSummary = null
        frames.clear()
        actions.clear()
        pendingAction = null
        pendingTouchAtMillis = 0L
        actionCountAtTouch = 0
        lastKeptFingerprint = null
        sessionStartMillis = System.currentTimeMillis()
        lastSavedAtMillis = 0L
        isPaused = false
        // Reconnaissance boutique (v1.4.0) : repart de zéro.
        ShopRecognizer.reset()
        isRecording = true
        return true
    }

    /**
     * Signale qu'un appui vient d'avoir lieu à l'écran (v1.2.7).
     * La position sera devinée dans saveFrame, en regardant
     * quelle partie de l'écran a changé juste après l'appui.
     * Ne fait rien hors apprentissage ou en pause.
     */
    @Synchronized
    fun noteTouch() {
        if (!isRecording || isPaused) return
        pendingTouchAtMillis = System.currentTimeMillis()
        actionCountAtTouch = actionCount
    }

    /**
     * Enregistre une action (tap / swipe). Appelé par GestureService
     * quand l'app agit, et par TestPad quand l'utilisateur touche
     * la zone de test. L'action devient « après » de la dernière
     * capture gardée et « avant » de la prochaine.
     */
    @Synchronized
    fun recordAction(action: GameAction) {
        if (!isRecording || isPaused) return
        actions.add(action)
        actionCount = actions.size
        frames.lastOrNull()?.actionAfter = action
        pendingAction = action
    }

    /**
     * Sauvegarde une image de la session en cours, seulement si
     * l'écran a vraiment changé depuis la dernière image gardée.
     * Ne fait rien (et retourne false) si aucune session ne tourne.
     */
    @Synchronized
    fun saveFrame(context: Context, bitmap: Bitmap): Boolean {
        if (!isRecording || isPaused) return false
        val now = System.currentTimeMillis()
        if (now - lastSavedAtMillis < MIN_INTERVAL_MS) return false
        val fingerprint = fingerprint(bitmap)
        val last = lastKeptFingerprint
        if (last != null && !hasReallyChanged(last, fingerprint)) {
            // Doublon : écran identique, on ne le garde pas.
            framesSkipped++
            return false
        }
        // Appui en attente (v1.2.7) : devine où l'utilisateur a
        // touché, en regardant quelles cases de l'écran ont changé
        // juste après l'appui. Le jeu n'envoie pas d'événement de
        // clic, c'est le seul moyen de situer l'appui. On ne
        // compte pas deux fois : si un clic a déjà été enregistré
        // pour cet appui (bouton Android), actionCount a bougé.
        // L'action est enregistrée AVANT de créer la capture, pour
        // qu'elle devienne le « avant » de cette capture (et le
        // « après » de la précédente) : la séquence est créée.
        if (pendingTouchAtMillis != 0L &&
            now - pendingTouchAtMillis < 3000L &&
            actionCount == actionCountAtTouch && last != null) {
            val (tx, ty) = changedCentroid(last, fingerprint, bitmap.width, bitmap.height)
            if (tx >= 0f) {
                recordAction(GameAction.Tap(tx, ty))
            }
        }
        pendingTouchAtMillis = 0L
        lastSavedAtMillis = now
        val dir = sessionDir ?: return false
        return try {
            sessionFrameCount++
            val fileName = "frame-%05d.jpg".format(sessionFrameCount)
            FileOutputStream(File(dir, fileName)).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            lastKeptFingerprint = fingerprint
            val record = FrameRecord(
                fileName = fileName,
                timestampMillis = now,
                actionBefore = pendingAction
            )
            frames.add(record)
            if (record.actionBefore != null) liveSequences++
            pendingAction = null
            // Reconnaissance boutique (v1.4.0, observation
            // seulement) : si l'écran montre la boutique et
            // qu'elle a changé, les 3 cartes sont reconnues
            // parmi le deck et affichées dans le Journal.
            // Protégé : une erreur ici ne doit jamais casser
            // l'enregistrement.
            try {
                ShopRecognizer.analyze(context, bitmap)
            } catch (e: Exception) {
                // Ignoré volontairement.
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Empreinte 16 x 9 : niveau de gris moyen de chaque case. */
    private fun fingerprint(bitmap: Bitmap): IntArray {
        val cols = 16
        val rows = 9
        val small = Bitmap.createScaledBitmap(bitmap, cols, rows, true)
        val out = IntArray(cols * rows)
        val pixels = IntArray(cols * rows)
        small.getPixels(pixels, 0, cols, 0, 0, cols, rows)
        for (i in pixels.indices) {
            val p = pixels[i]
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF
            out[i] = (r + g + b) / 3
        }
        if (small !== bitmap) small.recycle()
        return out
    }

    private fun hasReallyChanged(old: IntArray, new: IntArray): Boolean {
        var changed = 0
        for (i in old.indices) {
            if (kotlin.math.abs(old[i] - new[i]) > 16) changed++
        }
        return changed.toDouble() / old.size > CHANGE_THRESHOLD
    }

    /**
     * Centre (en pixels) des cases qui ont changé entre deux
     * empreintes, ou (-1, -1) si rien n'a changé. Sert à deviner
     * où l'utilisateur a touché juste avant cette capture : un
     * appui change l'écran autour de l'endroit touché (bouton
     * qui s'illumine, nouvel écran qui s'ouvre). Si tout l'écran
     * change d'un coup (nouvel écran), le centre est au milieu —
     * c'est une approximation, mais elle situe l'action dans la
     * bonne zone la plupart du temps.
     */
    private fun changedCentroid(old: IntArray, new: IntArray, width: Int, height: Int): Pair<Float, Float> {
        var sumCol = 0.0
        var sumRow = 0.0
        var count = 0
        for (i in old.indices) {
            if (kotlin.math.abs(old[i] - new[i]) > 16) {
                sumCol += (i % 16)
                sumRow += (i / 16)
                count++
            }
        }
        if (count == 0) return Pair(-1f, -1f)
        val x = ((sumCol / count) + 0.5).toFloat() / 16f * width
        val y = ((sumRow / count) + 0.5).toFloat() / 9f * height
        return Pair(x, y)
    }

    /** Durée de la session en cours, en secondes. */
    fun currentDurationSeconds(): Long =
        if (sessionStartMillis == 0L) 0L
        else (System.currentTimeMillis() - sessionStartMillis) / 1000L

    fun currentFrameCount(): Int = sessionFrameCount

    /** Nombre de séquences « avant action → après action » de la session. */
    fun sequenceCount(): Int = liveSequences

    /**
     * Zones distinctes touchées pendant la session en cours
     * (cases de 200 px, même découpage que le résumé) : sert à
     * faire bouger le voyant en direct, sans attendre l'arrêt.
     */
    @Synchronized
    fun liveZones(): Set<String> = actions.mapNotNull { action ->
        when (action) {
            is GameAction.Tap -> "x≈${(action.x / 200).toInt() * 200}, y≈${(action.y / 200).toInt() * 200}"
            is GameAction.Swipe -> "x≈${(action.x1 / 200).toInt() * 200}, y≈${(action.y1 / 200).toInt() * 200}"
            is GameAction.Pause -> null
        }
    }.toSet()

    /**
     * Arrête la session, écrit session_summary.json dans le dossier
     * de la session et retourne ce dossier (null si aucune session).
     */
    @Synchronized
    fun stop(context: Context? = null): File? {
        if (!isRecording) return null
        isRecording = false
        isPaused = false
        val dir = sessionDir
        val durationSeconds = currentDurationSeconds()
        val summary = buildSummary(durationSeconds)
        lastSummary = summary
        if (dir != null) writeSummaryJson(dir, summary)
        // Alimente le voyant d'autonomie (totaux cumulés).
        if (context != null) AutonomyReadiness.recordSession(context, summary)
        sessionDir = null
        return dir
    }

    private fun buildSummary(durationSeconds: Long): SessionSummary {
        // Actions les plus fréquentes, par type (Tap / Swipe / Pause).
        val byType = actions
            .groupingBy { it::class.simpleName ?: "?" }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
        // Zones les plus touchées : cases de 200 px (x, y) des appuis
        // et des débuts de glissement.
        val byZone = actions
            .mapNotNull { action ->
                when (action) {
                    is GameAction.Tap -> "x≈${(action.x / 200).toInt() * 200}, y≈${(action.y / 200).toInt() * 200}"
                    is GameAction.Swipe -> "x≈${(action.x1 / 200).toInt() * 200}, y≈${(action.y1 / 200).toInt() * 200}"
                    is GameAction.Pause -> null
                }
            }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }
        return SessionSummary(
            sessionId = sessionId ?: "inconnue",
            durationSeconds = durationSeconds,
            framesKept = sessionFrameCount,
            framesSkipped = framesSkipped,
            actionsTotal = actions.size,
            mostFrequentActions = byType,
            mostTouchedZones = byZone,
            sequenceCount = sequenceCount()
        )
    }

    /** Écrit le résumé en JSON simple (sans bibliothèque externe). */
    private fun writeSummaryJson(dir: File, summary: SessionSummary) {
        try {
            val actionsJson = summary.mostFrequentActions.joinToString(",") {
                """{"type":"${it.first}","count":${it.second}}"""
            }
            val zonesJson = summary.mostTouchedZones.joinToString(",") {
                """{"zone":"${it.first}","count":${it.second}}"""
            }
            val sequencesJson = frames
                .filter { it.actionBefore != null }
                .joinToString(",") { record ->
                    val before = frames.getOrNull(frames.indexOf(record) - 1)?.fileName ?: record.fileName
                    """{"action":"${record.actionBefore!!.describe()}","before":"$before","after":"${record.fileName}"}"""
                }
            val json = """
                {
                  "sessionId": "${summary.sessionId}",
                  "durationSeconds": ${summary.durationSeconds},
                  "framesKept": ${summary.framesKept},
                  "framesSkipped": ${summary.framesSkipped},
                  "actionsTotal": ${summary.actionsTotal},
                  "sequences": ${summary.sequenceCount},
                  "mostFrequentActions": [$actionsJson],
                  "mostTouchedZones": [$zonesJson],
                  "actionSequences": [$sequencesJson]
                }
            """.trimIndent()
            File(dir, "session_summary.json").writeText(json)
        } catch (e: Exception) {
            // Le résumé est un bonus : une erreur d'écriture ne doit
            // jamais faire échouer l'arrêt de la session.
        }
    }
}
