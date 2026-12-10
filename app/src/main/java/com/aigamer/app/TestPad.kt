package com.aigamer.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Zone de test tactile (reprise de la v1, repliée dans la section
 * « Test » de l'écran principal).
 *
 * - Chaque appui dans la zone est compté et enregistré comme une
 *   action (LearningRecorder.recordAction) : si une session
 *   d'apprentissage tourne, l'appui est lié aux captures avant/après.
 * - Compte aussi les « clics lents » (intervalle > 500 ms) : la v1
 *   testait STOP avec 20 clics lents ; on garde ce compteur ici.
 * - Le bouton STOP du service flottant reste le vrai test d'arrêt :
 *   un appui dessus doit désarmer immédiatement.
 */
@Composable
fun TestPadCard(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var tapCount by remember { mutableIntStateOf(0) }
    var slowClicks by remember { mutableIntStateOf(0) }
    var lastTapAt by remember { mutableLongStateOf(0L) }
    var lastPosition by remember { mutableStateOf("—") }

    Column(modifier = modifier) {
        Text(
            text = "Touchez la zone ci-dessous pour tester les appuis.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF9AA7B4)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color(0xFF0B0F14), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2A3440), RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val now = System.currentTimeMillis()
                        if (lastTapAt != 0L && now - lastTapAt > 500L) slowClicks++
                        lastTapAt = now
                        tapCount++
                        lastPosition = "(${offset.x.toInt()}, ${offset.y.toInt()})"
                        val action = GameAction.Tap(offset.x, offset.y)
                        ActionLog.add(action, Safety.isArmed())
                        // Enregistré pour l'apprentissage : lié aux
                        // captures juste avant / juste après.
                        LearningRecorder.recordAction(action)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ZONE DE TEST",
                    fontSize = 20.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Appuis : $tapCount   •   Clics lents : $slowClicks / 20",
                    color = Color(0xFF9AA7B4),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Dernier appui : $lastPosition",
                    color = Color(0xFF9AA7B4),
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    tapCount = 0
                    slowClicks = 0
                    lastTapAt = 0L
                    lastPosition = "—"
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text("Réinitialiser")
            }
            OutlinedButton(
                onClick = {
                    // Test d'arrêt : passe par Safety, comme le bouton STOP.
                    // La notification est envoyée par MainActivity via
                    // son listener Safety (voir MainActivity).
                    Safety.stopAll()
                    Notifs.showStopped(context)
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE5484D))
            ) {
                Text("Tester STOP")
            }
        }
        Text(
            text = "Astuce : le vrai test, c'est le bouton STOP flottant. " +
                "Un appui dessus doit tout arrêter, même en plein jeu.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF9AA7B4)
        )
    }
}
