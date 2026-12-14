package de.passtinsportal.app

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.Texts
import de.passtinsportal.core.SizeLimit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * Die App ist in 10 Sprachen übersetzt (Englisch = Standard in values/). Hier wird geprüft, dass
 * jede Sprache ihre eigenen Texte lädt und Zahlen, Einheiten und Mehrzahl nach ihren Regeln setzt.
 * Die Messwerte sind die echten aus dem Exporttest (4.731.531 Bytes, 7 Seiten, Limit 5 MB).
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApp::class)
class LocalizationTest {

    private val app: Context = ApplicationProvider.getApplicationContext()

    private fun texts(locale: Locale): Texts {
        val config = Configuration(app.resources.configuration).apply { setLocale(locale) }
        return Texts(app.createConfigurationContext(config).resources, locale)
    }

    private fun string(locale: Locale, id: Int): String {
        val config = Configuration(app.resources.configuration).apply { setLocale(locale) }
        return app.createConfigurationContext(config).resources.getString(id)
    }

    private val five = SizeLimit.megabytes(5)

    @Test
    fun `Englisch als Standard`() {
        val en = texts(Locale.US)
        assertEquals("4.7 MB · under 5 MB · 7 pages", en.resultLine(4_731_531, five, 7))
        assertEquals("4,731,531 bytes", en.exactBytes(4_731_531))
        assertEquals("1 page", en.pages(1))
        assertEquals("Documents", en.defaultFileBase)
        assertEquals("page 1 and pages 2–3", en.list(listOf(en.pageRange(0, 0), en.pageRange(1, 2))))
        // Eine Sprache ohne Übersetzung (hier Russisch) fällt auf Englisch zurück, nicht auf Deutsch.
        assertEquals("Documents", texts(Locale.forLanguageTag("ru-RU")).defaultFileBase)
    }

    @Test
    fun `Deutsch bleibt wie bisher`() {
        val de = texts(Locale.GERMANY)
        assertEquals("4,7 MB · unter 5 MB · 7 Seiten", de.resultLine(4_731_531, five, 7))
        assertEquals("4.731.531 Bytes", de.exactBytes(4_731_531))
        assertEquals("Unterlagen", de.defaultFileBase)
    }

    @Test
    fun `Französisch mit Komma und eigenen Einheiten`() {
        val fr = texts(Locale.FRANCE)
        assertEquals("4,7 Mo · moins de 5 Mo · 7 pages", fr.resultLine(4_731_531, five, 7))
        val bytes = fr.exactBytes(4_731_531)
        assertTrue(bytes, bytes.endsWith(" octets"))
        assertEquals("4731531", bytes.substringBefore(" octets").filter(Char::isDigit))
    }

    @Test
    fun `Polnisch mit vier Mehrzahlformen`() {
        val pl = texts(Locale.forLanguageTag("pl-PL"))
        assertEquals("1 strona", pl.pages(1))
        assertEquals("2 strony", pl.pages(2))
        assertEquals("5 stron", pl.pages(5))
        assertEquals("22 strony", pl.pages(22))
    }

    @Test
    fun `Indonesisch über den Sprachcode id, Ordner values-in`() {
        // Android führt Indonesisch intern noch unter dem alten Code "in". Das Gerät meldet "id".
        val id = texts(Locale.forLanguageTag("id-ID"))
        assertEquals("Dokumen", id.defaultFileBase)
        assertEquals("4,7\u00A0MB · di bawah 5\u00A0MB · 7\u00A0halaman", id.resultLine(4_731_531, five, 7))
        assertEquals("4.731.531\u00A0byte", id.exactBytes(4_731_531))
        // Indonesisch kennt keine Mehrzahlformen: 1 und 7 Seiten haben dieselbe Form.
        assertEquals("1\u00A0halaman", id.pages(1))
        assertEquals("7\u00A0halaman", id.pages(7))
    }

    @Test
    fun `Beispielzahlen im Fehlertext folgen dem Dezimalzeichen der Region`() {
        assertEquals(
            "Please enter a number between 0.1 and 100, for example 3.5.",
            texts(Locale.US).customLimitError(),
        )
        assertEquals(
            "Bitte eine Zahl zwischen 0,1 und 100 eingeben, zum Beispiel 3,5.",
            texts(Locale.GERMANY).customLimitError(),
        )
        // Spanien schreibt 3,5, Mexiko 3.5 – beide aus demselben Ordner values-es.
        assertEquals("Escribe un número entre 0,1 y 100 (por ejemplo, 3,5).", texts(Locale.forLanguageTag("es-ES")).customLimitError())
        assertEquals("Escribe un número entre 0.1 y 100 (por ejemplo, 3.5).", texts(Locale.forLanguageTag("es-MX")).customLimitError())
    }

    @Test
    fun `jede Sprache lädt ihre eigenen Texte`() {
        val tags = listOf("en-US", "de-DE", "es-ES", "fr-FR", "id-ID", "it-IT", "nl-NL", "pl-PL", "pt-BR", "tr-TR")
        val loaded = tags.associateWith { string(Locale.forLanguageTag(it), R.string.default_file_name) }
        val german = loaded.getValue("de-DE")
        for ((tag, value) in loaded) {
            assertTrue(tag, value.isNotBlank())
            if (tag != "de-DE") assertFalse("$tag zeigt Deutsch: $value", value == german)
        }
        // Die Ergebniszeile hat in jeder Sprache alle drei Angaben.
        for (tag in tags) {
            val line = texts(Locale.forLanguageTag(tag)).resultLine(4_731_531, five, 7)
            assertTrue("$tag: $line", line.contains("4") && line.contains("5") && line.contains("7"))
        }
    }
}
