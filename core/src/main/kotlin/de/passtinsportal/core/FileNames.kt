package de.passtinsportal.core

/** Dateinamen für die erzeugte PDF. */
object FileNames {
    const val DEFAULT_BASE = "Unterlagen"
    private const val MAX_BASE_LENGTH = 80
    private val FORBIDDEN = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

    /** Richtungs-Steuerzeichen (z. B. U+202E), mit denen sich ein Dateiname optisch verdrehen ließe. */
    private val BIDI_CONTROLS = Regex("[\\u202A-\\u202E\\u2066-\\u2069]")

    /**
     * Macht aus einer Eingabe einen gültigen Dateinamen mit „.pdf":
     * verbotene Zeichen → „-", Leerraum zusammenfassen, führende Punkte entfernen,
     * Länge begrenzen, leere Eingabe → „<defaultBase>.pdf" (Standard „Unterlagen", in der App
     * der übersetzte Standardname). Umlaute und andere Schriftzeichen bleiben erhalten.
     */
    fun sanitize(input: String, defaultBase: String = DEFAULT_BASE): String {
        var base = input.trim()
        if (base.endsWith(".pdf", ignoreCase = true)) base = base.dropLast(4)
        base = base.replace(BIDI_CONTROLS, "")
            .replace(Regex("\\s+"), " ")
            .replace(FORBIDDEN, "-")
            .trim()
            .trimStart('.')
            .trimEnd('.', ' ')
        if (base.length > MAX_BASE_LENGTH) {
            base = base.take(MAX_BASE_LENGTH)
            // Kein halbes Zeichen (z. B. Emoji aus zwei UTF-16-Einheiten) am Ende stehen lassen.
            if (base.last().isHighSurrogate()) base = base.dropLast(1)
            base = base.trimEnd('.', ' ')
        }
        if (base.isEmpty() || base.all { it == '-' }) base = defaultBase
        return "$base.pdf"
    }

    /**
     * Ein Vorgabename aus irgendeiner App-Sprache (z. B. „Unterlagen", wenn die App danach auf Englisch
     * umgestellt wurde) wird zur Vorgabe der aktuellen Sprache. Jeder andere Name ist selbst gewählt und
     * bleibt, wie er ist.
     */
    fun followLanguage(base: String, knownDefaults: Set<String>, currentDefault: String): String =
        if (base.trim() in knownDefaults) currentDefault else base

    /** Name ohne „.pdf" für das Eingabefeld. */
    fun baseName(fileName: String): String =
        if (fileName.endsWith(".pdf", ignoreCase = true)) fileName.dropLast(4) else fileName
}
