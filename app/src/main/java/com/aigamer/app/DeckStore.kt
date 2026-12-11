package com.aigamer.app

import android.content.Context

/**
 * Deck de Yann (v1.2.9) : ce qu'il joue en ce moment.
 *
 * Le deck change souvent, donc il se choisit dans l'app (écran
 * « Mon deck »), pas dans le code : plus besoin de demander une
 * nouvelle version à chaque fois que le deck change.
 *
 * Règles du jeu (voir game-rules-plants-on-fire.md) : un deck fait
 * exactement 9 cartes — 3 de coût 3, 3 de coût 5, 3 de coût 8.
 * Ces limites sont appliquées ici, avec un message quand on essaie
 * de les dépasser.
 *
 * Sauvegarde : SharedPreferences, donc le deck survit aux
 * redémarrages de l'app. Attention : comme l'apprentissage, il est
 * effacé si l'app est désinstallée (réinstallation d'une nouvelle
 * version) — il faudra alors recocher les 9 cartes, ça prend une
 * minute. C'est le futur moteur automatique qui lira ce deck pour
 * savoir ce que Yann joue.
 */
object DeckStore {

    private const val PREFS = "ai_gamer_deck"
    private const val KEY_DECK = "deck_ids"
    private const val KEY_OBTAINED = "obtained_extra_ids"

    const val MAX_DECK = 9
    const val MAX_PER_COST = 3

    fun deckIds(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_DECK, emptySet()) ?: emptySet()

    /** Personnages non possédés au départ, que Yann a marqués
     *  « obtenu » dans l'app quand il les a débloqués. */
    fun obtainedExtraIds(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_OBTAINED, emptySet()) ?: emptySet()

    fun isOwned(context: Context, char: GameCharacter): Boolean =
        char.owned || obtainedExtraIds(context).contains(char.id)

    fun isInDeck(context: Context, char: GameCharacter): Boolean =
        deckIds(context).contains(char.id)

    fun countByCost(context: Context): Map<Int, Int> {
        val deck = deckIds(context)
        return CharacterRoster.all
            .filter { deck.contains(it.id) }
            .groupingBy { it.cost }
            .eachCount()
    }

    fun deckCharacters(context: Context): List<GameCharacter> =
        deckIds(context).mapNotNull { CharacterRoster.byId(it) }

    /**
     * Coche / décoche un personnage dans le deck.
     * Renvoie un message d'erreur à afficher (Toast), ou null si
     * l'action a réussi.
     */
    fun toggleDeck(context: Context, char: GameCharacter): String? {
        if (!isOwned(context, char)) return "Ce personnage n'est pas encore obtenu."
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val deck = deckIds(context).toMutableSet()
        if (deck.contains(char.id)) {
            deck.remove(char.id)
            prefs.edit().putStringSet(KEY_DECK, deck).apply()
            return null
        }
        if (deck.size >= MAX_DECK) return "Deck complet : 9 cartes maximum."
        val costCount = deck.count { CharacterRoster.byId(it)?.cost == char.cost }
        if (costCount >= MAX_PER_COST) {
            return "3 cartes de coût ${char.cost} maximum dans un deck."
        }
        deck.add(char.id)
        prefs.edit().putStringSet(KEY_DECK, deck).apply()
        return null
    }

    /** Marque un personnage non possédé comme obtenu (débloqué). */
    fun markObtained(context: Context, char: GameCharacter) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val obtained = obtainedExtraIds(context).toMutableSet()
        obtained.add(char.id)
        prefs.edit().putStringSet(KEY_OBTAINED, obtained).apply()
    }
}
