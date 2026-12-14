package de.passtinsportal.core

/**
 * Farbe der Seiten in der PDF.
 * - [COLOR]: wie das Foto.
 * - [GRAY]: Graustufen. Farbstiche (gelbes Licht, Schatten) verschwinden.
 * - [DOCUMENT]: Graustufen mit gestrecktem Kontrast: Das Papier wird weiß, Schrift dunkel.
 *   Gedacht für Text auf Papier, nicht für Ausweise mit Foto.
 *
 * Ob die Datei dadurch kleiner wird, hängt vom Foto ab. Gemessen wird wie immer die fertige Datei.
 */
enum class ColorMode {
    COLOR, GRAY, DOCUMENT;

    companion object {
        fun parse(name: String?, fallback: ColorMode = COLOR): ColorMode =
            entries.firstOrNull { it.name == name } ?: fallback
    }
}

/**
 * Helligkeitsbereich für [ColorMode.DOCUMENT]: [black] wird zu Schwarz, [white] zu Weiß,
 * dazwischen linear. Aus einem Histogramm der Helligkeit (256 Stufen) bestimmt.
 */
data class DocumentLevels(val black: Int, val white: Int) {
    init {
        require(black in 0..255 && white in 0..255 && white > black)
    }

    /** Faktor der linearen Streckung (≥ 1). */
    val gain: Double get() = 255.0 / (white - black)

    companion object {
        /** Mindestabstand zwischen Schwarz- und Weißpunkt: Auch ein fast leeres Blatt wird nicht zu hart. */
        const val MIN_RANGE = 96

        /**
         * Weißpunkt: 90 % der Pixel sind dunkler. Bei einem Dokument ist der größte Teil Papier, das so
         * reinweiß wird; der hellste Rest (Glanzlichter) wird abgeschnitten.
         * Schwarzpunkt: das dunkelste Prozent, aber höchstens [MAX_BLACK], damit dunkle Fotos nicht kippen.
         */
        fun fromHistogram(histogram: IntArray): DocumentLevels {
            require(histogram.size == 256)
            val total = histogram.sumOf { it.toLong() }
            if (total == 0L) return DocumentLevels(0, 255)
            fun percentile(p: Double): Int {
                val limit = total * p
                var sum = 0L
                for (i in 0..255) {
                    sum += histogram[i]
                    if (sum >= limit) return i
                }
                return 255
            }
            var white = percentile(0.90).coerceAtLeast(MIN_RANGE)
            var black = percentile(0.01).coerceAtMost(MAX_BLACK)
            if (white - black < MIN_RANGE) {
                black = (white - MIN_RANGE).coerceAtLeast(0)
                white = black + MIN_RANGE
            }
            return DocumentLevels(black, white.coerceAtMost(255))
        }

        const val MAX_BLACK = 80
    }
}
