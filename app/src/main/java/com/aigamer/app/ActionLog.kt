package com.aigamer.app

/**
 * Journal des actions tentées / exécutées (les plus récentes d'abord).
 * Sert au débogage et à la section « Journal » de l'écran principal.
 * Ne contient que des coordonnées et des résultats, aucune donnée perso.
 */
object ActionLog {

    data class Entry(
        val timeMillis: Long,
        val action: GameAction,
        val ok: Boolean
    )

    private const val MAX_ENTRIES = 100

    private val entries = mutableListOf<Entry>()

    @Synchronized
    fun add(action: GameAction, ok: Boolean) {
        entries.add(0, Entry(System.currentTimeMillis(), action, ok))
        while (entries.size > MAX_ENTRIES) entries.removeAt(entries.lastIndex)
    }

    @Synchronized
    fun recent(limit: Int = 20): List<Entry> = entries.take(limit)

    @Synchronized
    fun count(): Int = entries.size

    @Synchronized
    fun clear() {
        entries.clear()
    }
}
