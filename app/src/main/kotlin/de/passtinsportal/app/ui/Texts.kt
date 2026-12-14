package de.passtinsportal.app.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.icu.text.ListFormatter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import de.passtinsportal.app.R
import de.passtinsportal.core.FileNames
import de.passtinsportal.core.SizeFormat
import de.passtinsportal.core.SizeLimit
import java.text.DateFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

/**
 * Zahlen, Größen, Seitenangaben, Aufzählungen und Datum in der Sprache des Geräts.
 *
 * Die Werte selbst kommen sprachneutral aus core (z. B. [SizeFormat.sizeParts], abgerundet);
 * hier werden nur Dezimal- und Tausendertrennzeichen, Einheiten und Satzbau der jeweiligen
 * Sprache angewandt. Zahl und Einheit sind in den Ressourcen mit geschütztem Leerzeichen
 * verbunden, damit ein Zeilenumbruch nie „7 | Seiten" trennt.
 */
class Texts(private val res: Resources, val locale: Locale) {

    private val decimalSeparator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
    private val integers: NumberFormat = NumberFormat.getIntegerInstance(locale)

    private fun group(value: Long): String = synchronized(integers) { integers.format(value) }

    /** Nur die Zahl, z. B. „3,5" (de) oder „3.5" (en). */
    fun number(parts: SizeFormat.Parts): String =
        if (parts.decimals.isEmpty()) group(parts.whole) else "${group(parts.whole)}$decimalSeparator${parts.decimals}"

    private fun withUnit(parts: SizeFormat.Parts): String = when (parts.unit) {
        SizeFormat.Unit.MB -> res.getString(R.string.unit_mb, number(parts))
        SizeFormat.Unit.KB -> res.getString(R.string.unit_kb, number(parts))
        SizeFormat.Unit.BYTES -> res.getQuantityString(R.plurals.unit_bytes, quantity(parts.whole), number(parts))
    }

    private fun quantity(value: Long): Int = value.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    /** Gemessene Größe, abgerundet: „4,6 MB". */
    fun size(bytes: Long): String = withUnit(SizeFormat.sizeParts(bytes))

    /** Limit: „5 MB", „3,5 MB". */
    fun limit(limit: SizeLimit): String = withUnit(SizeFormat.limitParts(limit))

    /** Limit als Zahl ohne Einheit, für das Eingabefeld „eigenes Limit". */
    fun limitNumber(limit: SizeLimit): String = number(SizeFormat.limitParts(limit))

    /** Fehlertext beim eigenen Limit, Beispielzahlen mit dem Dezimalzeichen der Sprache („3,5" / „3.5"). */
    fun customLimitError(): String =
        res.getString(R.string.limit_custom_error, "0${decimalSeparator}1", group(100), "3${decimalSeparator}5")

    /** Genaue Bytezahl mit Tausendertrennzeichen: „4.612.345 Bytes". */
    fun exactBytes(bytes: Long): String =
        res.getQuantityString(R.plurals.unit_bytes, quantity(bytes), group(bytes))

    /** „1 Seite" / „7 Seiten". */
    fun pages(count: Int): String = res.getQuantityString(R.plurals.pages_count, count, count)

    /** „4,6 MB · unter 5 MB · 7 Seiten". */
    fun resultLine(sizeBytes: Long, limit: SizeLimit, pageCount: Int): String =
        res.getString(R.string.result_line, size(sizeBytes), limit(limit), pages(pageCount))

    /** „Seite 7" bzw. „Seiten 1–6" (Indizes ab 0). */
    fun pageRange(firstIndex: Int, lastIndex: Int): String =
        if (firstIndex == lastIndex) res.getString(R.string.page_single, firstIndex + 1)
        else res.getString(R.string.page_range, firstIndex + 1, lastIndex + 1)

    /** „A und B", „A, B und C" – mit den Regeln der Sprache. */
    fun list(items: List<String>): String = ListFormatter.getInstance(locale).format(items)

    /** Datum und Uhrzeit im üblichen Format der Sprache. */
    fun dateTime(millis: Long): String =
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale).format(Date(millis))

    /** Standard-Dateiname ohne Endung („Unterlagen"). */
    val defaultFileBase: String get() = res.getString(R.string.default_file_name)
}

/** Sprachen der App, wie in res/xml/locales_config.xml (ein Test prüft, dass beide Listen gleich sind). */
val APP_LANGUAGE_TAGS = listOf("en", "de", "es", "fr", "it", "nl", "pl", "pt-BR", "tr", "id")

/**
 * Vorgabe-Dateinamen aller App-Sprachen („Unterlagen", „Documents", „Documentos" …). Ein Entwurf mit
 * einem dieser Namen hat keinen selbst gewählten Namen und folgt deshalb der aktuellen Sprache.
 */
fun defaultFileBasesOfAllLanguages(context: Context): Set<String> =
    APP_LANGUAGE_TAGS.mapTo(mutableSetOf(FileNames.DEFAULT_BASE)) { tag ->
        val config = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
        context.createConfigurationContext(config).resources.getString(R.string.default_file_name)
    }

/** [Texts] für die aktuelle Sprache; ändert sich mit der Konfiguration. */
@Composable
fun rememberTexts(): Texts {
    val res = LocalResources.current
    val locale = LocalConfiguration.current.locales[0]
    return remember(res, locale) { Texts(res, locale) }
}
