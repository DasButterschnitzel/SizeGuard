package de.passtinsportal.core

/**
 * Größenangaben. `sizeParts`/`limitParts` sind sprachneutral und werden von der App in der
 * jeweiligen Sprache formatiert; die übrigen Funktionen liefern Deutsch (Berichte, Tests).
 *
 * Gemessene Dateigrößen werden immer ABGERUNDET angezeigt (4.999.999 Bytes → „4,9 MB"),
 * damit die Anzeige nie größer wirkt als die Datei und nie „5,0 MB · unter 5 MB" entsteht.
 * Entscheidungen fallen nie anhand dieser Texte, sondern anhand der Bytes.
 */
object SizeFormat {

    enum class Unit { MB, KB, BYTES }

    /**
     * Größe ohne Sprache: ganze Zahl, Nachkommastellen als Ziffern ("" wenn keine) und Einheit.
     * Die App setzt daraus mit Dezimaltrennzeichen und Einheit der jeweiligen Sprache den Text.
     */
    data class Parts(val whole: Long, val decimals: String, val unit: Unit)

    /** Gemessene Größe, abgerundet: 4.612.345 B → 4 | 6 | MB; 850.000 B → 850 | | KB. */
    fun sizeParts(bytes: Long): Parts {
        require(bytes >= 0)
        return when {
            bytes >= SizeLimit.BYTES_PER_MB -> {
                val tenths = bytes / 100_000
                Parts(tenths / 10, (tenths % 10).toString(), Unit.MB)
            }
            bytes >= 1_000 -> Parts(bytes / 1_000, "", Unit.KB)
            else -> Parts(bytes, "", Unit.BYTES)
        }
    }

    /** Limit: 5 MB → 5 | | MB; 3,5 MB → 3 | 5 | MB; 0,25 MB → 0 | 25 | MB. */
    fun limitParts(limit: SizeLimit): Parts {
        val bytes = limit.limitBytes
        val whole = bytes / SizeLimit.BYTES_PER_MB
        val rest = bytes % SizeLimit.BYTES_PER_MB
        if (rest == 0L) return Parts(whole, "", Unit.MB)
        val hundredths = rest / 10_000
        val decimals = if (hundredths % 10 == 0L) "${hundredths / 10}" else hundredths.toString().padStart(2, '0')
        return Parts(whole, decimals, Unit.MB)
    }

    private fun german(p: Parts): String {
        val number = if (p.decimals.isEmpty()) "${p.whole}" else "${p.whole},${p.decimals}"
        return when (p.unit) {
            Unit.MB -> "$number MB"
            Unit.KB -> "$number KB"
            Unit.BYTES -> "$number Bytes"
        }
    }

    /** „4,6 MB", „850 KB" oder „512 Bytes" – abgerundet, Dezimalkomma. */
    fun size(bytes: Long): String = german(sizeParts(bytes))

    /** Limit-Anzeige: „5 MB", „3,5 MB", „0,25 MB". */
    fun limit(limit: SizeLimit): String = german(limitParts(limit))

    /** „4.612.345 Bytes" mit deutschem Tausenderpunkt. */
    fun exactBytes(bytes: Long): String {
        val digits = bytes.toString()
        val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
        return "$grouped Bytes"
    }

    /** „1 Seite" / „7 Seiten". */
    fun pages(count: Int): String = if (count == 1) "1 Seite" else "$count Seiten"

    /** Ergebniszeile wie im Auftrag: „4,6 MB · unter 5 MB · 7 Seiten". */
    fun resultLine(sizeBytes: Long, limit: SizeLimit, pageCount: Int): String =
        "${size(sizeBytes)} · unter ${limit(limit)} · ${pages(pageCount)}"

    /** Seitenbereich „Seiten 1–6" bzw. „Seite 7". */
    fun pageRange(firstIndex: Int, lastIndex: Int): String =
        if (firstIndex == lastIndex) "Seite ${firstIndex + 1}" else "Seiten ${firstIndex + 1}–${lastIndex + 1}"
}
