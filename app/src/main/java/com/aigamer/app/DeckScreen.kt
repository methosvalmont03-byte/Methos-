package com.aigamer.app

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Écran « Mon deck » (v1.2.9).
 *
 * Tous les personnages sont listés par coût (3, 5, 8), avec leur
 * miniature (découpée des captures de la collection de Yann,
 * voir CharacterThumbs.kt) et leur capacité. Yann coche les 9 cartes de son deck : 3 de coût 3,
 * 3 de coût 5, 3 de coût 8 (règle du jeu, appliquée ici).
 * Le choix est sauvé tout de suite sur le téléphone (DeckStore) :
 * quand il change de deck, il recoche, sans nouvelle version de
 * l'app. C'est comme ça que l'app saura ce qu'il joue — le futur
 * mode automatique lira ce deck.
 *
 * Les personnages non obtenus sont grisés, avec un bouton
 * « Je l'ai obtenu » pour les débloquer quand Yann les obtient.
 */
@Composable
fun DeckScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    // Compteur bidon, juste pour forcer la recomposition après
    // chaque coche (le deck est lu dans les préférences).
    var refreshTick by remember { mutableIntStateOf(0) }
    @Suppress("UNUSED_VARIABLE")
    val tick = refreshTick

    val deck = DeckStore.deckIds(context)
    val counts = DeckStore.countByCost(context)

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0B0F14)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text("← Retour")
            }
            Text("Mon deck", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
                "Coche les 9 cartes de ton deck. C'est comme ça que l'app saura ce que tu joues — plus besoin de me demander de changer l'app quand ton deck change.",
                color = Color(0xFF9AA7B4),
                fontSize = 14.sp
            )
            Text(
                "Deck : ${deck.size} / 9",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            for (cost in listOf(3, 5, 8)) {
                val chars = CharacterRoster.byCost(cost)
                val inDeck = counts[cost] ?: 0
                Text(
                    "Coût $cost — $inDeck / 3",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151B22)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        for (char in chars) {
                            val owned = DeckStore.isOwned(context, char)
                            val inDeckChar = deck.contains(char.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val thumb = CharacterThumbs.bitmap(char.id)
                                if (thumb != null) {
                                    Image(
                                        bitmap = thumb,
                                        contentDescription = char.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .alpha(if (owned) 1f else 0.45f)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${char.name} — ${char.rarity}",
                                        color = if (owned) Color.White else Color(0xFF9AA7B4),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(char.ability, color = Color(0xFF9AA7B4), fontSize = 12.sp)
                                    if (!owned) {
                                        Text("Non obtenu", color = Color(0xFFE5484D), fontSize = 12.sp)
                                    }
                                }
                                Checkbox(
                                    checked = inDeckChar,
                                    enabled = owned,
                                    onCheckedChange = {
                                        val err = DeckStore.toggleDeck(context, char)
                                        if (err != null) {
                                            Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                        }
                                        refreshTick++
                                    }
                                )
                            }
                            if (!owned) {
                                OutlinedButton(
                                    onClick = {
                                        DeckStore.markObtained(context, char)
                                        refreshTick++
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 66.dp, bottom = 8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Text("Je l'ai obtenu")
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
