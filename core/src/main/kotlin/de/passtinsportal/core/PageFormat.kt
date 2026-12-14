package de.passtinsportal.core

/**
 * Seitenformat der PDF.
 * - [A4] und [LETTER]: Jedes Foto wird vollständig und unverzerrt eingepasst (weißer Rand, nichts abgeschnitten).
 *   Querformatige Bilder bekommen eine quer liegende Seite.
 * - [FIT]: Die Seite hat genau das Seitenverhältnis des Fotos, ohne Rand. Die lange Seite ist so lang wie
 *   die lange A4-Seite, damit die Druckgröße vertraut bleibt.
 */
enum class PageFormat(val shortPt: Double, val longPt: Double) {
    A4(595.28, 841.89),
    LETTER(612.0, 792.0),
    FIT(595.28, 841.89);

    companion object {
        /**
         * Länder, in denen US Letter das übliche Papierformat ist (ISO-3166-Codes).
         * Überall sonst ist A4 Standard.
         */
        private val LETTER_REGIONS = setOf(
            "US", "CA", "MX", "PH", "CL", "CO", "VE", "PR", "GT", "CR", "PA", "SV", "DO", "HN", "NI",
        )

        /** Vorgabe nach Region des Geräts, z. B. „US" → [LETTER], „DE" → [A4]. */
        fun defaultFor(regionCode: String?): PageFormat =
            if (regionCode != null && regionCode.uppercase() in LETTER_REGIONS) LETTER else A4

        fun parse(name: String?, fallback: PageFormat): PageFormat =
            entries.firstOrNull { it.name == name } ?: fallback
    }
}
