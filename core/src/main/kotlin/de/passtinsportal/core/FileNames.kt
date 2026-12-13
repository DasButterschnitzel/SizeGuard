package de.passtinsportal.core

/** Dateinamen für die erzeugte PDF. */
object FileNames {
    const val DEFAULT_BASE = "Unterlagen"
    private const val MAX_BASE_LENGTH = 80
    private val FORBIDDEN = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

    /**
     * Macht aus einer Eingabe einen gültigen Dateinamen mit „.pdf":
     * verbotene Zeichen → „-", Leerraum zusammenfassen, führende Punkte entfernen,
     * Länge begrenzen, leere Eingabe → „Unterlagen.pdf". Umlaute bleiben erhalten.
     */
    fun sanitize(input: String): String {
        var base = input.trim()
        if (base.endsWith(".pdf", ignoreCase = true)) base = base.dropLast(4)
        base = base.replace(Regex("\\s+"), " ")
            .replace(FORBIDDEN, "-")
            .trim()
            .trimStart('.')
            .trimEnd('.', ' ')
        if (base.length > MAX_BASE_LENGTH) base = base.take(MAX_BASE_LENGTH).trimEnd('.', ' ')
        if (base.isEmpty() || base.all { it == '-' }) base = DEFAULT_BASE
        return "$base.pdf"
    }

    /** Name ohne „.pdf" für das Eingabefeld. */
    fun baseName(fileName: String): String =
        if (fileName.endsWith(".pdf", ignoreCase = true)) fileName.dropLast(4) else fileName
}
