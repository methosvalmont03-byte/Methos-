package com.aigamer.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay

// Thème sombre gaming — les couleurs sont définies ici, pas en XML,
// pour que l'écran reste lisible en un seul coup d'œil.
private val Bg = Color(0xFF0B0F14)
private val CardBg = Color(0xFF151B22)
private val Green = Color(0xFF2EE59D)
private val Cyan = Color(0xFF38BDF8)
private val Red = Color(0xFFE5484D)
private val GreyText = Color(0xFF9AA7B4)
private val Border = Color(0xFF2A3440)

class MainActivity : ComponentActivity() {

    /** Demande de capture d'écran (MediaProjection) pour l'apprentissage. */
    private val captureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            // Capture autorisée : on démarre l'enregistrement en même temps.
            LearningRecorder.start(this)
            CaptureService.start(this, result.resultCode, data)
            Toast.makeText(this, "Apprentissage lancé : joue, je capture.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Capture refusée : apprentissage impossible.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifs.createChannel(this)
        setContent {
            MaterialTheme(
                colorScheme = androidx.compose.material3.darkColorScheme(
                    primary = Green,
                    secondary = Cyan,
                    error = Red,
                    background = Bg,
                    surface = CardBg,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                AiGamerScreen()
            }
        }
    }

    // ------------------------------------------------------------------
    // État du téléphone (relu à chaque retour sur l'écran)
    // ------------------------------------------------------------------

    fun isAccessibilityEnabled(): Boolean {
        val manager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val expected = ComponentName(packageName, GestureService::class.java.name)
        return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC)
            .any {
                // ServiceInfo n'a pas de propriété componentName : on
                // la reconstruit à partir du paquet et du nom de classe.
                val info = it.resolveInfo.serviceInfo
                ComponentName(info.packageName, info.name) == expected
            }
    }

    fun isOverlayGranted(): Boolean = Settings.canDrawOverlays(this)

    fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openOverlaySettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    fun arm() {
        if (!isAccessibilityEnabled() || !isOverlayGranted()) {
            Toast.makeText(this, "Termine d'abord les étapes 1 et 2.", Toast.LENGTH_SHORT).show()
            return
        }
        Safety.arm()
        Notifs.showArmed(this)
        // Le bouton Pause flottant est aussi un service au premier plan :
        // tant qu'il est affiché, le processus reste en avant-plan et
        // le téléphone (Xiaomi/HyperOS) ne peut pas tuer l'app en
        // arrière-plan — sinon le service d'accessibilité « Gestes »
        // tombe en « Ce service ne fonctionne pas » dès qu'on passe
        // sur le jeu, et il faut le désactiver / réactiver pour le
        // relancer. Armer affiche donc le bouton Pause automatiquement.
        OverlayService.show(this)
    }

    /** STOP : désarme, arrête la capture et l'apprentissage. */
    fun disarmAll() {
        Safety.stopAll()
        LearningRecorder.stop(this)
        CaptureService.stop(this)
        Notifs.showStopped(this)
    }

    fun toggleOverlay() {
        if (!isOverlayGranted()) {
            openOverlaySettings()
            return
        }
        OverlayService.toggle(this)
    }

    /**
     * Apprentissage en 1 geste : un seul bouton démarre la capture
     * ET l'enregistrement des actions en même temps. La demande de
     * capture système s'ouvre ; l'enregistrement démarre dès qu'elle
     * est acceptée (voir captureLauncher ci-dessus).
     */
    fun startLearning() {
        if (LearningRecorder.isRecording) return
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        captureLauncher.launch(manager.createScreenCaptureIntent())
    }

    /** Arrêter : résume la session (captures, actions, durée). */
    fun stopLearning(): LearningRecorder.SessionSummary? {
        CaptureService.stop(this)
        LearningRecorder.stop(this)
        return LearningRecorder.lastSummary
    }

    // ------------------------------------------------------------------
    // Écran principal
    // ------------------------------------------------------------------

    @Composable
    fun AiGamerScreen() {
        var accessibilityOn by remember { mutableStateOf(isAccessibilityEnabled()) }
        var overlayOn by remember { mutableStateOf(isOverlayGranted()) }
        var overlayShowing by remember { mutableStateOf(OverlayService.isShowing) }
        var armed by remember { mutableStateOf(Safety.isArmed()) }
        var learning by remember { mutableStateOf(LearningRecorder.isRecording) }
        var frameCount by remember { mutableIntStateOf(LearningRecorder.currentFrameCount()) }
        var actionCount by remember { mutableIntStateOf(LearningRecorder.actionCount) }
        var durationSec by remember { mutableLongStateOf(LearningRecorder.currentDurationSeconds()) }
        var lastSummary by remember { mutableStateOf<LearningRecorder.SessionSummary?>(null) }
        var readiness by remember { mutableStateOf(AutonomyReadiness.status(this@MainActivity)) }
        var testExpanded by remember { mutableStateOf(false) }
        var showDeck by remember { mutableStateOf(false) }
        var deckCount by remember { mutableIntStateOf(DeckStore.deckIds(this@MainActivity).size) }

        fun refresh() {
            accessibilityOn = isAccessibilityEnabled()
            overlayOn = isOverlayGranted()
            overlayShowing = OverlayService.isShowing
            armed = Safety.isArmed()
            learning = LearningRecorder.isRecording
            frameCount = LearningRecorder.currentFrameCount()
            actionCount = LearningRecorder.actionCount
            durationSec = LearningRecorder.currentDurationSeconds()
            readiness = AutonomyReadiness.status(this@MainActivity)
            deckCount = DeckStore.deckIds(this@MainActivity).size
        }

        // Refresh à chaque retour sur l'écran (après un réglage système).
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) refresh()
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        // Suivre Safety en direct (TestPad…).
        DisposableEffect(Unit) {
            val listener = Safety.Listener { isArmed -> armed = isArmed }
            Safety.addListener(listener)
            onDispose { Safety.removeListener(listener) }
        }

        // Compteur en direct pendant l'apprentissage.
        LaunchedEffect(learning) {
            while (learning) {
                delay(1000L)
                refresh()
            }
        }

        val doneSteps = listOf(accessibilityOn, overlayOn, armed).count { it }
        val missingText = when {
            !accessibilityOn -> "Active le service d'accessibilité pour commencer."
            !overlayOn -> "Autorise l'affichage par-dessus pour le bouton Pause flottant."
            !armed -> "Tout est prêt : appuie sur ARMER."
            else -> "Tout est prêt, les actions sont autorisées."
        }
        val continueLabel = when {
            !accessibilityOn -> "Continuer — Activer l'accessibilité"
            !overlayOn -> "Continuer — Autoriser l'affichage par-dessus"
            !armed -> "Continuer — Armer"
            else -> "Tout est prêt"
        }

        Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
            if (showDeck) {
                DeckScreen(onBack = { showDeck = false; refresh() })
                return@Surface
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // En-tête
                Text("AI Gamer", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "Étape 1 — sans IA, sans jeu  •  v1.5.0",
                    color = GreyText,
                    fontSize = 14.sp
                )

                // ---- Mon deck ----
                OutlinedButton(
                    onClick = { showDeck = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Mon deck ($deckCount/9) — choisir mes cartes")
                }

                // ---- Carte État ----
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (armed) "ARMÉ" else "ARRÊTÉ",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (armed) Green else Red
                                )
                                Text(missingText, color = GreyText)
                            }
                            Switch(
                                checked = armed,
                                onCheckedChange = { on -> if (on) arm() else disarmAll() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = Green,
                                    uncheckedTrackColor = Color(0xFF3A4552)
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill("Accessibilité", accessibilityOn)
                            StatusPill("Affichage", overlayOn)
                            StatusPill("Capture", CaptureService.isCapturing)
                            StatusPill("Apprentissage", learning)
                        }
                        if (armed) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { disarmAll() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Red)
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("STOP — tout arrêter", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // ---- Mise en route guidée (3 étapes) ----
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Mise en route",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text("Étape $doneSteps / 3", color = Green, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = doneSteps / 3f,
                            modifier = Modifier.fillMaxWidth(),
                            color = Green,
                            trackColor = Color(0xFF2A3440)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        StepRow(
                            number = 1,
                            done = accessibilityOn,
                            title = "Activer le service d'accessibilité",
                            subtitle = "Sans lui, l'app ne peut pas toucher à l'écran."
                        )
                        StepRow(
                            number = 2,
                            done = overlayOn,
                            title = "Autoriser l'affichage par-dessus",
                            subtitle = "Pour afficher le bouton Pause flottant."
                        )
                        StepRow(
                            number = 3,
                            done = armed,
                            title = "Armer",
                            subtitle = "Autorise les actions. Le bouton STOP de l'appli coupe tout."
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                when {
                                    !accessibilityOn -> openAccessibilitySettings()
                                    !overlayOn -> openOverlaySettings()
                                    !armed -> arm()
                                }
                            },
                            enabled = doneSteps < 3,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.Black)
                        ) {
                            Text(continueLabel, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { toggleOverlay(); refresh() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Text(
                                if (overlayShowing) "Masquer le bouton Pause flottant"
                                else "Afficher le bouton Pause flottant"
                            )
                        }
                    }
                }

                // ---- Apprentissage : une seule carte, un seul bouton ----
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Apprentissage", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Joue, l'app enregistre ce qui se passe à l'écran et ce que tu fais.",
                            color = GreyText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            InfoStat("$frameCount", "captures")
                            InfoStat("$actionCount", "actions")
                            InfoStat(formatDuration(durationSec), "durée")
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (learning) {
                            Button(
                                onClick = {
                                    lastSummary = stopLearning()
                                    refresh()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Red)
                            ) {
                                Text("Arrêter", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "Enregistrement en cours…",
                                color = Green,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            Button(
                                onClick = { startLearning() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.Black)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Apprendre en jouant", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        lastSummary?.let { summary ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Dernière session : ${summary.framesKept} captures gardées " +
                                    "(${summary.framesSkipped} doublons jetés), " +
                                    "${summary.actionsTotal} actions, " +
                                    "${formatDuration(summary.durationSeconds)}, " +
                                    "${summary.sequenceCount} séquences avant → après.",
                                color = GreyText
                            )
                        }
                    }
                }

                // ---- Jeu automatique (bientôt) + voyant d'autonomie ----
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Jeu automatique",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF3A4552))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Bientôt", color = Color.White, fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        // Voyant d'autonomie : vert = l'IA a assez vu,
                        // rouge = pas encore. Le voyant vert ne lance
                        // rien tout seul : le mode auto reste « Bientôt ».
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (readiness.ready) Green else Red)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (readiness.ready) "IA prête à être autonome"
                                    else "IA pas encore prête à être autonome",
                                    fontWeight = FontWeight.Bold,
                                    color = if (readiness.ready) Green else Red,
                                    fontSize = 16.sp
                                )
                                Text(
                                    "Prête quand les 5 conditions sont remplies — " +
                                        "${readiness.percent} % (${readiness.criteria.count { it.done }} / 5).",
                                    color = GreyText,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = readiness.percent / 100f,
                            modifier = Modifier.fillMaxWidth(),
                            color = if (readiness.ready) Green else Red,
                            trackColor = Color(0xFF2A3440)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (readiness.ready) {
                            Text(
                                "L'IA a assez vu : ${readiness.totalFrames} captures, " +
                                    "${readiness.totalActions} actions, " +
                                    "${readiness.totalSequences} séquences, " +
                                    "${readiness.totalSessions} session(s).",
                                color = GreyText
                            )
                        } else {
                            Text("Il manque encore :", color = GreyText, fontWeight = FontWeight.Bold)
                            readiness.missing.forEach { criterion ->
                                Text("• ${criterion.display}", color = GreyText)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Disponible quand la reconnaissance du jeu et le moteur de décision seront prêts.",
                            color = GreyText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Lancer le mode automatique")
                        }
                    }
                }

                // ---- Test (replié) ----
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { testExpanded = !testExpanded },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Test",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                if (testExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null
                            )
                        }
                        if (testExpanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            TestPadCard()
                        }
                    }
                }

                // ---- Journal ----
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Journal", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        val entries = ActionLog.recent(5)
                        if (entries.isEmpty()) {
                            Text("Aucune action pour l'instant.", color = GreyText)
                        } else {
                            entries.forEach { entry ->
                                Text(
                                    "${entry.action.describe()} — ${if (entry.ok) "OK" else "bloqué (arrêté)"}",
                                    color = GreyText
                                )
                            }
                        }
                        // Diagnostic (v1.2.8) : ce que l'app voit vraiment.
                        // Si « Touches vues » reste à 0 pendant qu'on
                        // joue, le service Gestes ne reçoit rien du tout
                        // — et c'est là qu'il faut chercher, pas dans le
                        // comptage. Les compteurs se remettent à zéro
                        // quand l'app est fermée.
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Diagnostic :", fontWeight = FontWeight.Bold)
                        Text(
                            "Service Gestes en cours : ${if (GestureService.isRunning()) "oui" else "NON"}",
                            color = GreyText
                        )
                        Text("Touches vues : ${GestureService.touchEventsSeen}", color = GreyText)
                        Text("Clics vus : ${GestureService.clickEventsSeen}", color = GreyText)
                        Text("Actions enregistrées : ${LearningRecorder.actionCount}", color = GreyText)
                        // Reconnaissance boutique (v1.4.0, observation
                        // seulement) : les 3 cartes de la boutique
                        // reconnues parmi le deck coché, avec le
                        // score de confiance. « ? » = pas assez sûr
                        // (carte gelée, grisée, ou personnage pâle).
                        // Sert à vérifier en direct si l'app voit
                        // juste, avant tout mode automatique.
                        val shop = ShopRecognizer.lastShop
                        Text(
                            when {
                                ShopRecognizer.deckMissing ->
                                    "Boutique reconnue : coche ton deck (bouton « Mon deck »)"
                                shop == null ->
                                    "Boutique reconnue : — (en attente d'une phase boutique)"
                                else -> "Boutique reconnue : " + shop.joinToString(", ") { match ->
                                    val name = match.character?.name ?: "?"
                                    val pct = (match.score * 100).toInt()
                                    if (match.score < ShopRecognizer.CONFIDENT_SCORE) {
                                        "$name? ($pct %)"
                                    } else {
                                        "$name ($pct %)"
                                    }
                                }
                            },
                            color = GreyText
                        )
                        Text(
                            "Analyses boutique : ${ShopRecognizer.analyses}",
                            color = GreyText
                        )
                        // Actions déduites (v1.5.0) : les appuis ne
                        // parviennent jamais au service Gestes, donc
                        // achats et renouvellements sont déduits des
                        // changements de boutique. Le dernier
                        // événement s'affiche pour vérification.
                        Text(
                            "Actions déduites : ${ShopRecognizer.inferredActions}" +
                                (ShopRecognizer.lastInferredEvent?.let { " (dernier : $it)" } ?: ""),
                            color = GreyText
                        )
                        // Dernier plantage enregistré : l'erreur exacte
                        // s'affiche ici après un redémarrage, pour qu'on
                        // puisse la lire même quand Android ne montre
                        // pas de rapport de plantage.
                        val lastCrash = CrashReporter.lastCrash(this@MainActivity)
                        if (lastCrash != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Dernier plantage :",
                                fontWeight = FontWeight.Bold,
                                color = Red
                            )
                            Text(
                                lastCrash.take(1200),
                                color = GreyText,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val context = LocalContext.current
                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(
                                        ClipData.newPlainText("Rapport de plantage AI Gamer", lastCrash)
                                    )
                                    Toast.makeText(context, "Rapport copié.", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Copier le rapport")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    private fun formatDuration(seconds: Long): String {
        val m = seconds / 60
        val s = seconds % 60
        return if (m > 0) "${m} min ${s} s" else "${s} s"
    }

    @Composable
    private fun StatusPill(label: String, ok: Boolean) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (ok) Color(0xFF123B2C) else Color(0xFF2A3440))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                "$label : ${if (ok) "OK" else "À faire"}",
                color = if (ok) Green else GreyText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    @Composable
    private fun StepRow(number: Int, done: Boolean, title: String, subtitle: String) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (done) Green else Color(0xFF2A3440)),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black)
                } else {
                    Text("$number", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, color = GreyText, fontSize = 13.sp)
            }
            if (!done) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = GreyText)
            }
        }
    }

    @Composable
    private fun InfoStat(value: String, label: String) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(label, color = GreyText, fontSize = 13.sp)
        }
    }
}
