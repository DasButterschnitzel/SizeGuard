package de.passtinsportal.core

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Dateilimit eines Upload-Portals.
 *
 * Festlegungen (siehe docs/GROESSENLOGIK.md):
 * - 1 MB = 1.000.000 Bytes (dezimal). Das ist strenger als 1 MiB = 1.048.576 Bytes;
 *   eine Datei unter „5 MB" dezimal liegt also auch unter „5 MiB".
 * - Wir zielen nicht auf das Limit selbst, sondern auf [targetBytes] = Limit minus Puffer.
 *   Der Puffer beträgt 2 % des Limits, mindestens [MIN_BUFFER_BYTES]. Bei 5 MB: 4.900.000 Bytes.
 * - Entschieden wird ausschließlich anhand der gemessenen Bytezahl der fertigen Datei,
 *   nie anhand einer gerundeten Anzeige.
 */
data class SizeLimit(val limitBytes: Long) {

    init {
        require(limitBytes in MIN_LIMIT_BYTES..MAX_LIMIT_BYTES) {
            "Limit $limitBytes außerhalb von $MIN_LIMIT_BYTES..$MAX_LIMIT_BYTES"
        }
    }

    /** Sicherheitsabstand zum Limit. */
    val bufferBytes: Long get() = maxOf(limitBytes / 50, MIN_BUFFER_BYTES)

    /** Größte Dateigröße, die wir als Erfolg werten (immer strikt kleiner als das Limit). */
    val targetBytes: Long get() = limitBytes - bufferBytes

    /** true, wenn eine gemessene Dateigröße innerhalb unseres Ziels liegt. */
    fun accepts(measuredBytes: Long): Boolean = measuredBytes in 1..targetBytes

    companion object {
        const val BYTES_PER_MB = 1_000_000L
        const val MIN_LIMIT_BYTES = 100_000L        // 0,1 MB
        const val MAX_LIMIT_BYTES = 100_000_000L    // 100 MB
        const val MIN_BUFFER_BYTES = 4_096L

        val PRESETS_MB = listOf(2, 5, 10)
        const val DEFAULT_MB = 5

        fun megabytes(mb: Int): SizeLimit = SizeLimit(mb * BYTES_PER_MB)

        val DEFAULT: SizeLimit = megabytes(DEFAULT_MB)

        /**
         * Liest eine Eingabe wie „3,5", „3.5", „3,5 MB" oder „12" (immer in MB).
         * Höchstens zwei Nachkommastellen, erlaubt sind 0,1 bis 100 MB.
         * Gibt null zurück, wenn die Eingabe nicht eindeutig ist.
         */
        fun parseMegabytes(input: String): SizeLimit? {
            val cleaned = input.trim()
                .removeSuffix("MB").removeSuffix("mb").removeSuffix("Mb")
                .trim()
                .replace(',', '.')
            if (cleaned.isEmpty() || cleaned.count { it == '.' } > 1) return null
            if (!cleaned.all { it.isDigit() || it == '.' }) return null
            if (cleaned.startsWith('.') || cleaned.endsWith('.')) return null
            val decimals = cleaned.substringAfter('.', "").length
            if (decimals > 2) return null
            val mb = cleaned.toBigDecimalOrNull() ?: return null
            val bytes = mb.multiply(BigDecimal(BYTES_PER_MB)).setScale(0, RoundingMode.UNNECESSARY).toLong()
            if (bytes !in MIN_LIMIT_BYTES..MAX_LIMIT_BYTES) return null
            return SizeLimit(bytes)
        }
    }
}
