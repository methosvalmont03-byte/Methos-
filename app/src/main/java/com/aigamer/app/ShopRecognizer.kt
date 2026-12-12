package com.aigamer.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Reconnaissance de la boutique (v1.4.0) — observation seulement.
 *
 * Premier pas pour que l'app « comprenne » la partie au lieu de
 * seulement enregistrer des images : pendant l'apprentissage,
 * chaque capture gardée est analysée. Si l'écran montre la
 * boutique de Plants on Fire (bouton orange « Prêt(e) » en bas),
 * les 3 cartes sont découpées et comparées aux miniatures des
 * 9 personnages du deck coché par Yann (DeckStore).
 *
 * Méthode validée hors-ligne le 12 déc. 2026 sur la vidéo d'une
 * partie entière de Yann (392x852, basse résolution) : 10 cartes
 * sur 18 reconnues du premier coup parmi les 79 personnages.
 * Échecs concentrés sur Rosalier (pâle sur fond gris), les cartes
 * gelées et les cartes grisées. Sur le téléphone, la capture est
 * ~3x plus nette et les candidates sont seulement les 9 du deck :
 * la reconnaissance doit être nettement meilleure.
 *
 * Comparaison : corrélation croisée normalisée masquée. Le fond
 * de rareté de la miniature (orange / violet / bleu) est masqué,
 * ainsi que le badge de coût, la flèche d'amélioration et le
 * niveau : il ne reste que le personnage, pondéré par la
 * saturation des couleurs. La boutique a un fond gris clair,
 * donc comparer les fonds ne servirait à rien.
 *
 * Coordonnées relatives calibrées sur la vidéo de Yann
 * (392x852, même format d'écran que son téléphone) : elles sont
 * exprimées en fractions de la largeur / hauteur, donc valables
 * à la résolution réelle de capture.
 *
 * Aucune action automatique : le résultat s'affiche dans le
 * Journal pour que Yann vérifie en direct si l'app voit juste.
 * Le plateau (figurines 3D, différentes des portraits) n'est pas
 * reconnu ici ; il sera suivi plus tard via les achats et les
 * placements.
 */
object ShopRecognizer {

    /** Une carte de boutique reconnue (ou pas : score faible). */
    data class CardMatch(
        val character: GameCharacter?,
        val score: Float
    )

    /** Dernière boutique reconnue (3 cartes), null si aucune. */
    @Volatile
    var lastShop: List<CardMatch>? = null
        private set

    @Volatile
    var lastShopAtMillis: Long = 0L
        private set

    /** Nombre d'analyses de boutique effectuées (diagnostic). */
    @Volatile
    var analyses: Int = 0
        private set

    /** Vrai si le deck n'est pas coché : rien à reconnaître. */
    @Volatile
    var deckMissing: Boolean = false
        private set

    /**
     * Part de pixels orange dans la zone du bouton « Prêt(e) »
     * à la dernière analyse (diagnostic de calibration : si la
     * boutique n'est jamais détectée, ce chiffre le montre).
     */
    @Volatile
    var lastOrangeFraction: Float = 0f
        private set

    // ---- Géométrie de la boutique (fractions d'écran) ----
    // Calibrée sur la vidéo 392x852 : cartes aux x 42 / 140 / 238,
    // portrait découpé à +5 px, 76x72 px, y 694.
    private val CARD_LEFT_FRACTIONS = floatArrayOf(42f / 392f, 140f / 392f, 238f / 392f)
    private const val CROP_X_OFFSET_FRACTION = 5f / 392f
    private const val CROP_W_FRACTION = 76f / 392f
    private const val CROP_Y_FRACTION = 694f / 852f
    private const val CROP_H_FRACTION = 72f / 852f

    // Taille de travail des découpes et des modèles (comme le
    // prototype hors-ligne).
    private const val CROP_W = 76
    private const val CROP_H = 72
    private val TEMPLATE_SIZES = intArrayOf(52, 58, 64)

    /** En dessous, on affiche « ? » : pas assez sûr. */
    const val CONFIDENT_SCORE = 0.45f

    /** Empreinte de la bande boutique, pour ne ré-analyser que
     *  quand la boutique change (achat, renouvellement, gel). */
    private var lastStripFingerprint: IntArray? = null

    @Synchronized
    fun reset() {
        lastShop = null
        lastShopAtMillis = 0L
        analyses = 0
        deckMissing = false
        lastOrangeFraction = 0f
        lastStripFingerprint = null
    }

    /**
     * Analyse une capture gardée. Appelé par LearningRecorder
     * dans saveFrame (fil de capture), seulement quand l'écran
     * a vraiment changé. Ne fait rien si l'écran ne montre pas
     * la boutique ou si elle n'a pas changé depuis la dernière
     * analyse.
     */
    @Synchronized
    fun analyze(context: Context, frame: Bitmap) {
        val deck = DeckStore.deckCharacters(context)
        if (deck.isEmpty()) {
            deckMissing = true
            return
        }
        deckMissing = false

        // 1. La boutique est-elle à l'écran ? Le bouton orange
        // « Prêt(e) » en bas à droite n'existe qu'en phase boutique.
        val orange = orangeFraction(frame)
        lastOrangeFraction = orange
        if (orange < 0.35f) return

        // 2. La boutique a-t-elle changé depuis la dernière analyse ?
        val strip = stripFingerprint(frame)
        val last = lastStripFingerprint
        if (last != null && !stripChanged(last, strip)) return
        lastStripFingerprint = strip

        // 3. Reconnaître les 3 cartes parmi le deck.
        val matches = ArrayList<CardMatch>(3)
        for (slot in 0..2) {
            val cropPixels = cropCardPixels(frame, slot)
            var best: GameCharacter? = null
            var bestScore = -1f
            for (char in deck) {
                val templates = templatesFor(char.id) ?: continue
                var charScore = -1f
                for (template in templates) {
                    val s = matchScore(cropPixels, template)
                    if (s > charScore) charScore = s
                }
                if (charScore > bestScore) {
                    bestScore = charScore
                    best = char
                }
            }
            matches.add(CardMatch(best, bestScore))
        }
        lastShop = matches
        lastShopAtMillis = System.currentTimeMillis()
        analyses++
    }

    /** Part de pixels orange dans la zone du bouton « Prêt(e) ». */
    private fun orangeFraction(frame: Bitmap): Float {
        val x = (frame.width * 0.35f).toInt()
        val y = (frame.height * 0.935f).toInt()
        val w = (frame.width * 0.55f).toInt()
        val h = (frame.height * 0.04f).toInt()
        if (w <= 0 || h <= 0 || x + w > frame.width || y + h > frame.height) return 0f
        val region = Bitmap.createBitmap(frame, x, y, w, h)
        val small = Bitmap.createScaledBitmap(region, 32, 8, true)
        val pixels = IntArray(32 * 8)
        small.getPixels(pixels, 0, 32, 0, 0, 32, 8)
        if (small !== region) small.recycle()
        region.recycle()
        val hsv = FloatArray(3)
        var orange = 0
        for (p in pixels) {
            Color.colorToHSV(p, hsv)
            // Orange du bouton : teinte ~25°, bien saturé et clair.
            if (hsv[0] in 12f..48f && hsv[1] > 0.5f && hsv[2] > 0.5f) orange++
        }
        return orange.toFloat() / pixels.size
    }

    /** Empreinte grise 32x8 de la bande des cartes de boutique. */
    private fun stripFingerprint(frame: Bitmap): IntArray {
        val x = (frame.width * 0.05f).toInt()
        val y = (frame.height * 0.80f).toInt()
        val w = (frame.width * 0.80f).toInt()
        val h = (frame.height * 0.12f).toInt()
        val region = Bitmap.createBitmap(frame, x, y, w, h)
        val small = Bitmap.createScaledBitmap(region, 32, 8, true)
        val pixels = IntArray(32 * 8)
        small.getPixels(pixels, 0, 32, 0, 0, 32, 8)
        if (small !== region) small.recycle()
        region.recycle()
        return IntArray(pixels.size) { i ->
            val p = pixels[i]
            (Color.red(p) + Color.green(p) + Color.blue(p)) / 3
        }
    }

    private fun stripChanged(old: IntArray, new: IntArray): Boolean {
        var changed = 0
        for (i in old.indices) if (abs(old[i] - new[i]) > 16) changed++
        return changed.toDouble() / old.size > 0.02
    }

    /** Découpe le portrait d'une carte, réduit à 76x72. */
    private fun cropCardPixels(frame: Bitmap, slot: Int): IntArray {
        val x = ((CARD_LEFT_FRACTIONS[slot] + CROP_X_OFFSET_FRACTION) * frame.width).toInt()
        val y = (CROP_Y_FRACTION * frame.height).toInt()
        val w = (CROP_W_FRACTION * frame.width).toInt()
        val h = (CROP_H_FRACTION * frame.height).toInt()
        val crop = Bitmap.createBitmap(
            frame,
            x.coerceIn(0, frame.width - 1),
            y.coerceIn(0, frame.height - 1),
            w.coerceIn(1, frame.width - x),
            h.coerceIn(1, frame.height - y)
        )
        val small = Bitmap.createScaledBitmap(crop, CROP_W, CROP_H, true)
        val pixels = IntArray(CROP_W * CROP_H)
        small.getPixels(pixels, 0, CROP_W, 0, 0, CROP_W, CROP_H)
        if (small !== crop) small.recycle()
        crop.recycle()
        return pixels
    }

    // ---- Modèles (miniatures masquées) ----

    /**
     * Modèle d'un personnage à une taille donnée : liste des
     * pixels du personnage (fond masqué), avec leurs poids et
     * leurs valeurs centrées pré-calculées pour la corrélation.
     */
    private class Template(
        val size: Int,
        val xs: IntArray,
        val ys: IntArray,
        val weights: FloatArray,
        val centeredR: FloatArray, // poids * (r - moyenne)
        val centeredG: FloatArray,
        val centeredB: FloatArray,
        val sumWeights: Double,
        val templateVariance: Double
    )

    private val templateCache = mutableMapOf<String, List<Template>>()

    private fun templatesFor(id: String): List<Template>? {
        templateCache[id]?.let { return it }
        val thumb = CharacterThumbs.androidBitmap(id) ?: return null
        // Boucle explicite : mapNotNull n'existe pas sur IntArray
        // dans cette version de Kotlin (erreur de compilation
        // du premier build v1.4.0, 12 déc. 2026).
        val built = ArrayList<Template>()
        for (size in TEMPLATE_SIZES) {
            buildTemplate(thumb, size)?.let { built.add(it) }
        }
        if (built.isEmpty()) return null
        templateCache[id] = built
        return built
    }

    /**
     * Construit un modèle depuis la miniature de collection
     * (160x160) : découpe centrale sur la tête / le buste
     * (x 34..126, y 14..106, comme le prototype), fond de rareté
     * masqué, badge / flèche / niveau masqués, pondération par
     * la saturation.
     */
    private fun buildTemplate(thumb: Bitmap, size: Int): Template? {
        val tw = thumb.width
        val th = thumb.height
        val cropX = (34f / 160f * tw).toInt()
        val cropY = (14f / 160f * th).toInt()
        val cropW = (92f / 160f * tw).toInt()
        val cropH = (92f / 160f * th).toInt()
        val crop = Bitmap.createBitmap(thumb, cropX, cropY, cropW, cropH)

        // Carte des poids à la résolution de la découpe.
        val cropPixels = IntArray(cropW * cropH)
        crop.getPixels(cropPixels, 0, cropW, 0, 0, cropW, cropH)
        val weightPixels = IntArray(cropW * cropH)
        val hsv = FloatArray(3)
        for (cy in 0 until cropH) {
            for (cx in 0 until cropW) {
                val i = cy * cropW + cx
                // Position dans la miniature d'origine (160x160).
                val ox = (cropX + cx) * 160 / tw
                val oy = (cropY + cy) * 160 / th
                val inBadge = ox < 54 && oy < 54
                val inArrow = ox > 106 && oy < 54
                val inLevel = ox < 72 && oy > 122
                if (inBadge || inArrow || inLevel) {
                    weightPixels[i] = Color.BLACK
                    continue
                }
                Color.colorToHSV(cropPixels[i], hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                val value = hsv[2]
                val isBackground = sat > 0.35f && value > 0.35f && (
                    hue in 17f..45f ||      // orange (Légendaire)
                    hue in 249f..304f ||    // violet (Épique)
                    hue in 180f..224f       // bleu (Rare)
                    )
                val w = if (isBackground) 0f else 0.25f + 0.75f * sat
                val grey = (w * 255f).toInt().coerceIn(0, 255)
                weightPixels[i] = Color.rgb(grey, grey, grey)
            }
        }
        val weightBitmap = Bitmap.createBitmap(weightPixels, cropW, cropH, Bitmap.Config.ARGB_8888)

        // Réduction à la taille du modèle.
        val smallCrop = Bitmap.createScaledBitmap(crop, size, size, true)
        val smallWeight = Bitmap.createScaledBitmap(weightBitmap, size, size, true)
        val rgb = IntArray(size * size)
        val wgt = IntArray(size * size)
        smallCrop.getPixels(rgb, 0, size, 0, 0, size, size)
        smallWeight.getPixels(wgt, 0, size, 0, 0, size, size)
        if (smallCrop !== crop) smallCrop.recycle()
        if (smallWeight !== weightBitmap) smallWeight.recycle()
        crop.recycle()
        weightBitmap.recycle()

        // Liste des pixels gardés (poids non négligeable).
        val xs = ArrayList<Int>()
        val ys = ArrayList<Int>()
        val ws = ArrayList<Float>()
        val rs = ArrayList<Float>()
        val gs = ArrayList<Float>()
        val bs = ArrayList<Float>()
        var sumW = 0.0
        var weightedSum = 0.0
        for (y in 0 until size) {
            for (x in 0 until size) {
                val i = y * size + x
                val w = Color.red(wgt[i]) / 255f
                if (w < 0.04f) continue
                val r = Color.red(rgb[i]).toFloat()
                val g = Color.green(rgb[i]).toFloat()
                val b = Color.blue(rgb[i]).toFloat()
                xs.add(x); ys.add(y); ws.add(w)
                rs.add(r); gs.add(g); bs.add(b)
                sumW += w
                weightedSum += w * (r + g + b)
            }
        }
        if (sumW < 100.0) return null
        val mean = weightedSum / (3.0 * sumW)
        val n = xs.size
        val weights = FloatArray(n)
        val centeredR = FloatArray(n)
        val centeredG = FloatArray(n)
        val centeredB = FloatArray(n)
        var variance = 0.0
        for (i in 0 until n) {
            val w = ws[i]
            weights[i] = w
            centeredR[i] = (w * (rs[i] - mean)).toFloat()
            centeredG[i] = (w * (gs[i] - mean)).toFloat()
            centeredB[i] = (w * (bs[i] - mean)).toFloat()
            variance += w * w * (
                (rs[i] - mean) * (rs[i] - mean) +
                    (gs[i] - mean) * (gs[i] - mean) +
                    (bs[i] - mean) * (bs[i] - mean)
                )
        }
        if (variance <= 0.0) return null
        return Template(
            size = size,
            xs = xs.toIntArrayExact(),
            ys = ys.toIntArrayExact(),
            weights = weights,
            centeredR = centeredR,
            centeredG = centeredG,
            centeredB = centeredB,
            sumWeights = sumW,
            templateVariance = variance
        )
    }

    /**
     * Meilleure corrélation masquée du modèle dans la découpe
     * de carte (76x72), en cherchant la position par pas de 2 px
     * puis en raffinant autour du meilleur point.
     */
    private fun matchScore(cropPixels: IntArray, template: Template): Float {
        val maxOx = CROP_W - template.size
        val maxOy = CROP_H - template.size
        if (maxOx < 0 || maxOy < 0) return -1f
        var best = -1f
        var bestOx = 0
        var bestOy = 0
        var oy = 0
        while (oy <= maxOy) {
            var ox = 0
            while (ox <= maxOx) {
                val s = scoreAt(cropPixels, template, ox, oy)
                if (s > best) { best = s; bestOx = ox; bestOy = oy }
                ox += 2
            }
            oy += 2
        }
        // Raffinement au pixel près autour du meilleur point.
        for (dy in -1..1) {
            for (dx in -1..1) {
                val ox = bestOx + dx
                val oy = bestOy + dy
                if (ox in 0..maxOx && oy in 0..maxOy) {
                    val s = scoreAt(cropPixels, template, ox, oy)
                    if (s > best) best = s
                }
            }
        }
        return best
    }

    private fun scoreAt(cropPixels: IntArray, template: Template, ox: Int, oy: Int): Float {
        var num = 0.0
        var s1 = 0.0
        var s2 = 0.0
        val xs = template.xs
        val ys = template.ys
        for (i in xs.indices) {
            val p = cropPixels[(oy + ys[i]) * CROP_W + ox + xs[i]]
            val r = Color.red(p).toDouble()
            val g = Color.green(p).toDouble()
            val b = Color.blue(p).toDouble()
            num += r * template.centeredR[i] + g * template.centeredG[i] + b * template.centeredB[i]
            val w = template.weights[i].toDouble()
            s1 += w * (r + g + b)
            s2 += w * (r * r + g * g + b * b)
        }
        val imageVariance = s2 - s1 * s1 / (3.0 * template.sumWeights)
        if (imageVariance <= 0.0) return -1f
        val denom = sqrt(max(imageVariance, 1e-9) * template.templateVariance)
        return (num / denom).toFloat()
    }

    private fun ArrayList<Int>.toIntArrayExact(): IntArray {
        val out = IntArray(size)
        for (i in indices) out[i] = this[i]
        return out
    }
}
