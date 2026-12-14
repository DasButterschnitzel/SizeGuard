package de.passtinsportal.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SizeLimitTest {

    @Test
    fun `5 MB bedeutet 5_000_000 Bytes mit Ziel 4_900_000`() {
        val limit = SizeLimit.megabytes(5)
        assertEquals(5_000_000L, limit.limitBytes)
        assertEquals(100_000L, limit.bufferBytes)
        assertEquals(4_900_000L, limit.targetBytes)
    }

    @Test
    fun `Puffer skaliert mit dem Limit und hat eine Untergrenze`() {
        assertEquals(1_960_000L, SizeLimit.megabytes(2).targetBytes)
        assertEquals(9_800_000L, SizeLimit.megabytes(10).targetBytes)
        // 0,1 MB: 2 % wären 2.000 Bytes – die Untergrenze von 4.096 Bytes greift.
        val tiny = SizeLimit(100_000)
        assertEquals(4_096L, tiny.bufferBytes)
        assertEquals(95_904L, tiny.targetBytes)
    }

    @Test
    fun `Entscheidung faellt an echten Bytes, nicht an der Anzeige`() {
        val limit = SizeLimit.megabytes(5)
        assertTrue(limit.accepts(4_900_000))
        assertFalse(limit.accepts(4_900_001))          // würde als „4,9 MB" angezeigt – trotzdem kein Erfolg
        assertFalse(limit.accepts(4_999_999))
        assertFalse(limit.accepts(5_000_000))
        assertFalse(limit.accepts(0))                   // leere Datei ist nie ein Erfolg
    }

    @Test
    fun `dezimales MB ist strenger als MiB`() {
        val limit = SizeLimit.megabytes(5)
        assertTrue(limit.targetBytes < 5L * 1024 * 1024)
    }

    @Test
    fun `eigenes Limit wird deutsch und eindeutig gelesen`() {
        assertEquals(3_500_000L, SizeLimit.parseMegabytes("3,5")!!.limitBytes)
        assertEquals(3_500_000L, SizeLimit.parseMegabytes("3.5")!!.limitBytes)
        assertEquals(3_500_000L, SizeLimit.parseMegabytes(" 3,5 MB ")!!.limitBytes)
        assertEquals(12_000_000L, SizeLimit.parseMegabytes("12")!!.limitBytes)
        assertEquals(250_000L, SizeLimit.parseMegabytes("0,25")!!.limitBytes)
        assertEquals(100_000L, SizeLimit.parseMegabytes("0,1")!!.limitBytes)
        assertNull(SizeLimit.parseMegabytes(""))
        assertNull(SizeLimit.parseMegabytes("abc"))
        assertNull(SizeLimit.parseMegabytes("0,05"))      // unter 0,1 MB
        assertNull(SizeLimit.parseMegabytes("101"))       // über 100 MB
        assertNull(SizeLimit.parseMegabytes("1.000"))     // mehrdeutig (Tausenderpunkt?)
        assertNull(SizeLimit.parseMegabytes("1,2,3"))
        assertNull(SizeLimit.parseMegabytes("-5"))
        assertNull(SizeLimit.parseMegabytes(","))
    }
}

class SizeFormatTest {

    @Test
    fun `Groessen werden abgerundet und mit Komma angezeigt`() {
        assertEquals("4,6 MB", SizeFormat.size(4_612_345))
        assertEquals("4,9 MB", SizeFormat.size(4_999_999))
        assertEquals("5,0 MB", SizeFormat.size(5_000_000))
        assertEquals("1,0 MB", SizeFormat.size(1_000_000))
        assertEquals("999 KB", SizeFormat.size(999_999))
        assertEquals("1 KB", SizeFormat.size(1_000))
        assertEquals("999 Bytes", SizeFormat.size(999))
    }

    @Test
    fun `Ergebniszeile wie im Auftrag`() {
        assertEquals("4,6 MB · unter 5 MB · 7 Seiten", SizeFormat.resultLine(4_612_345, SizeLimit.megabytes(5), 7))
        assertEquals("812 KB · unter 2 MB · 1 Seite", SizeFormat.resultLine(812_000, SizeLimit.megabytes(2), 1))
    }

    @Test
    fun `groesstmoegliche Erfolgsgroesse zeigt nie den Limitwert`() {
        listOf(2, 5, 10).forEach { mb ->
            val limit = SizeLimit.megabytes(mb)
            val shown = SizeFormat.size(limit.targetBytes)
            assertFalse("$shown bei $mb MB", shown == SizeFormat.limit(limit).replace(" MB", ",0 MB"))
        }
    }

    @Test
    fun `Limits und genaue Bytes`() {
        assertEquals("5 MB", SizeFormat.limit(SizeLimit.megabytes(5)))
        assertEquals("3,5 MB", SizeFormat.limit(SizeLimit(3_500_000)))
        assertEquals("0,25 MB", SizeFormat.limit(SizeLimit(250_000)))
        assertEquals("4.612.345 Bytes", SizeFormat.exactBytes(4_612_345))
        assertEquals("999 Bytes", SizeFormat.exactBytes(999))
        assertEquals("Seiten 1–6", SizeFormat.pageRange(0, 5))
        assertEquals("Seite 7", SizeFormat.pageRange(6, 6))
    }

    @Test
    fun `sprachneutrale Teile fuer andere Sprachen`() {
        assertEquals(SizeFormat.Parts(4, "6", SizeFormat.Unit.MB), SizeFormat.sizeParts(4_612_345))
        assertEquals(SizeFormat.Parts(4, "9", SizeFormat.Unit.MB), SizeFormat.sizeParts(4_999_999))
        assertEquals(SizeFormat.Parts(850, "", SizeFormat.Unit.KB), SizeFormat.sizeParts(850_000))
        assertEquals(SizeFormat.Parts(512, "", SizeFormat.Unit.BYTES), SizeFormat.sizeParts(512))
        assertEquals(SizeFormat.Parts(5, "", SizeFormat.Unit.MB), SizeFormat.limitParts(SizeLimit.megabytes(5)))
        assertEquals(SizeFormat.Parts(3, "5", SizeFormat.Unit.MB), SizeFormat.limitParts(SizeLimit(3_500_000)))
        assertEquals(SizeFormat.Parts(0, "25", SizeFormat.Unit.MB), SizeFormat.limitParts(SizeLimit(250_000)))
    }
}

class FileNamesTest {
    @Test
    fun `Dateinamen werden bereinigt`() {
        assertEquals("Unterlagen.pdf", FileNames.sanitize(""))
        assertEquals("Unterlagen.pdf", FileNames.sanitize("   "))
        assertEquals("Unterlagen.pdf", FileNames.sanitize(".pdf"))
        assertEquals("Lohn-Gehalt März.pdf", FileNames.sanitize("Lohn/Gehalt März"))
        assertEquals("Anlage 1.pdf", FileNames.sanitize("Anlage 1.PDF"))
        assertEquals("a-b-c-d.pdf", FileNames.sanitize("a:b*c?d"))
        assertEquals("versteckt.pdf", FileNames.sanitize("..versteckt"))
        assertEquals("Unterlagen.pdf", FileNames.sanitize("///"))
        assertEquals(84, FileNames.sanitize("x".repeat(200)).length)
        assertEquals("Mietvertrag Seite 1.pdf", FileNames.sanitize("Mietvertrag   Seite\t1"))
    }

    @Test
    fun `Vorgabename folgt der Sprache, eigene Namen bleiben`() {
        val known = setOf("Unterlagen", "Documents", "Documentos", "Dokumenty", "Belgeler")
        assertEquals("Documents", FileNames.followLanguage("Unterlagen", known, "Documents"))
        assertEquals("Unterlagen", FileNames.followLanguage("Documents", known, "Unterlagen"))
        assertEquals("Belgeler", FileNames.followLanguage(" Dokumenty ", known, "Belgeler"))
        // Selbst gewählt: bleibt, auch wenn ein Vorgabename darin vorkommt.
        assertEquals("Unterlagen Mietvertrag", FileNames.followLanguage("Unterlagen Mietvertrag", known, "Documents"))
        assertEquals("Bewerbung Müller", FileNames.followLanguage("Bewerbung Müller", known, "Documents"))
        assertEquals("unterlagen", FileNames.followLanguage("unterlagen", known, "Documents"))
        assertEquals("", FileNames.followLanguage("", known, "Documents"))
    }

    @Test
    fun `Standardname und Schriftzeichen anderer Sprachen`() {
        assertEquals("Documents.pdf", FileNames.sanitize("", defaultBase = "Documents"))
        assertEquals("Documents.pdf", FileNames.sanitize("///", defaultBase = "Documents"))
        assertEquals("Документы 2026.pdf", FileNames.sanitize("Документы 2026"))
        assertEquals("履歴書.pdf", FileNames.sanitize("履歴書"))
        assertEquals("مستندات.pdf", FileNames.sanitize("مستندات"))
        assertEquals("Belgeler-Kira.pdf", FileNames.sanitize("Belgeler/Kira"))
        // Richtungs-Steuerzeichen werden entfernt, damit der Name nicht verdreht angezeigt wird.
        assertEquals("Rechnungfdp.exe.pdf", FileNames.sanitize("Rechnung\u202Efdp.exe"))
        // Kürzen schneidet kein Emoji (zwei UTF-16-Einheiten) in der Mitte durch.
        val cut = FileNames.sanitize("x".repeat(79) + "\uD83D\uDCC4" + "y")
        assertEquals("x".repeat(79) + ".pdf", cut)
    }
}
