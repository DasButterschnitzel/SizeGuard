package de.passtinsportal.core

/**
 * Eine Qualitätsstufe: längste Bildkante in Pixeln (es wird nie hochskaliert) und JPEG-Qualität.
 */
data class QualityLevel(val maxLongEdgePx: Int, val jpegQuality: Int) {
    init {
        require(maxLongEdgePx in 200..10_000)
        require(jpegQuality in 1..100)
    }

    /** Ungefähre Auflösung, wenn die lange Bildkante die lange A4-Seite (11,69 Zoll) füllt. */
    val approxDpiOnA4: Int get() = Math.round(maxLongEdgePx / 11.69).toInt()
}

/**
 * Reihenfolge, in der die Qualität bei Bedarf gesenkt wird: zuerst nur die Kompression,
 * danach – nur wenn nötig – die Auflösung, jeweils in kontrollierten Schritten.
 * Die letzte Stufe ist die Untergrenze: Darunter wird nicht gegangen, auch wenn die Datei
 * dann nicht unter das Limit passt. Lieber eine ehrliche Fehlermeldung als eine unleserliche PDF.
 *
 * Kalibrierung und Lesbarkeitsprüfung: siehe docs/GROESSENLOGIK.md und docs/TESTBERICHT.md.
 */
class QualityLadder(val levels: List<QualityLevel>) {
    init {
        require(levels.isNotEmpty())
        levels.zipWithNext().forEach { (a, b) ->
            require(b.maxLongEdgePx <= a.maxLongEdgePx) { "Auflösung darf in der Leiter nicht steigen" }
            require(b.maxLongEdgePx < a.maxLongEdgePx || b.jpegQuality < a.jpegQuality) { "Stufe ohne Absenkung" }
        }
    }

    val size: Int get() = levels.size
    val start: QualityLevel get() = levels.first()
    val floor: QualityLevel get() = levels.last()
    operator fun get(index: Int): QualityLevel = levels[index]

    companion object {
        /**
         * Start: 3000 px lange Kante (≈ 257 dpi auf A4) bei Qualität 85 – deutlich mehr, als ein
         * Dokument zum Lesen braucht, aber begrenzt, damit 50-MP-Fotos nicht ausufern.
         * Untergrenze: 2000 px (≈ 171 dpi) bei Qualität 50. Begründung im Testbericht.
         */
        val DEFAULT = QualityLadder(
            listOf(
                QualityLevel(3000, 85),
                QualityLevel(3000, 75),
                QualityLevel(3000, 65),
                QualityLevel(2600, 65),
                QualityLevel(2600, 55),
                QualityLevel(2300, 55),
                QualityLevel(2000, 55),
                QualityLevel(2000, 50),
            )
        )

        /** Ab dieser Stufe weist die App ausdrücklich auf reduzierte Bildqualität hin. */
        const val NOTICE_FROM_LEVEL = 3
    }
}
