package de.passtinsportal.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/** Formatprüfung für WebP und HEIF, Kontrast für „Dokument" und zwei Fotos auf einem Blatt. */
class NeueFunktionenKernTest {

    private fun webp(payload: Int): ByteArray {
        val out = ByteArrayOutputStream()
        out.write("RIFF".toByteArray())
        val size = 4 + payload
        out.write(byteArrayOf(size.toByte(), (size shr 8).toByte(), (size shr 16).toByte(), (size shr 24).toByte()))
        out.write("WEBP".toByteArray())
        out.write(ByteArray(payload) { 7 })
        return out.toByteArray()
    }

    private fun box(type: String, payload: Int, declared: Int = 8 + payload): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf((declared shr 24).toByte(), (declared shr 16).toByte(), (declared shr 8).toByte(), declared.toByte()))
        out.write(type.toByteArray())
        out.write(ByteArray(payload) { 1 })
        return out.toByteArray()
    }

    private fun check(format: ImageFormat, bytes: ByteArray) = IntegrityCheck.check(format, ByteArrayInputStream(bytes))

    @Test
    fun `WebP wird erkannt und auf Vollstaendigkeit geprueft`() {
        val full = webp(40)
        assertEquals(ImageFormat.WEBP, ImageFormat.sniff(full.copyOf(32)))
        assertEquals(FileIntegrity.COMPLETE, check(ImageFormat.WEBP, full))
        assertEquals(FileIntegrity.TRUNCATED, check(ImageFormat.WEBP, full.copyOf(full.size - 3)))
        val broken = full.copyOf().also { it[8] = 'X'.code.toByte() }
        assertEquals(FileIntegrity.MALFORMED, check(ImageFormat.WEBP, broken))
        assertTrue(ImageFormat.WEBP.officiallySupported)
    }

    @Test
    fun `HEIF wird ueber seine Boxen auf Vollstaendigkeit geprueft`() {
        val ftyp = box("ftyp", 8).also { "heic".toByteArray().copyInto(it, 8) }
        val full = ftyp + box("meta", 30) + box("mdat", 200)
        assertEquals(ImageFormat.HEIF, ImageFormat.sniff(full.copyOf(32)))
        assertEquals(FileIntegrity.COMPLETE, check(ImageFormat.HEIF, full))
        assertEquals(FileIntegrity.TRUNCATED, check(ImageFormat.HEIF, full.copyOf(full.size - 1)))
        // Ohne meta-Box fehlt der Bildaufbau.
        assertEquals(FileIntegrity.TRUNCATED, check(ImageFormat.HEIF, ftyp + box("mdat", 20)))
        // Erste Box muss ftyp sein.
        assertEquals(FileIntegrity.MALFORMED, check(ImageFormat.HEIF, box("meta", 30) + ftyp))
        // Länge 0: Die letzte Box reicht bis zum Dateiende.
        assertEquals(FileIntegrity.COMPLETE, check(ImageFormat.HEIF, ftyp + box("meta", 30) + box("mdat", 50, declared = 0)))
        assertTrue(ImageFormat.HEIF.officiallySupported)
    }

    @Test
    fun `Dokument-Kontrast macht das Papier weiss und laesst Schrift dunkel`() {
        val h = IntArray(256)
        h[200] = 80 // Papier
        h[60] = 15  // Schrift
        h[250] = 5  // Glanzlicht
        val levels = DocumentLevels.fromHistogram(h)
        assertEquals(60, levels.black)
        assertEquals(200, levels.white)
        assertTrue(levels.gain > 1.0)
    }

    @Test
    fun `Dokument-Kontrast bleibt bei leerem oder einfarbigem Blatt massvoll`() {
        assertEquals(DocumentLevels(0, 255), DocumentLevels.fromHistogram(IntArray(256)))
        val plain = IntArray(256).also { it[220] = 100 }
        val levels = DocumentLevels.fromHistogram(plain)
        assertEquals(220, levels.white)
        assertEquals(DocumentLevels.MAX_BLACK, levels.black)
        assertTrue(levels.white - levels.black >= DocumentLevels.MIN_RANGE)
        // Ein sehr dunkles Foto: Schwarzpunkt höchstens MAX_BLACK.
        val dark = IntArray(256).also { it[120] = 50; it[150] = 50 }
        assertTrue(DocumentLevels.fromHistogram(dark).black <= DocumentLevels.MAX_BLACK)
    }

    @Test
    fun `Farbmodus wird gelesen, Unbekanntes faellt auf Farbe zurueck`() {
        assertEquals(ColorMode.GRAY, ColorMode.parse("GRAY"))
        assertEquals(ColorMode.COLOR, ColorMode.parse("UNSINN"))
        assertEquals(ColorMode.COLOR, ColorMode.parse(null))
    }

    @Test
    fun `Zwei Ausweisseiten liegen uebereinander, gleich breit`() {
        val s = SheetLayout.combine(1000, 630, 1200, 760, 2000)
        assertEquals(2200, s.width)
        assertEquals(SheetLayout.Placement(100, 100, 2000, 1260), s.first)
        assertEquals(2000, s.second.width)
        assertEquals(100 + 1260 + 120, s.second.top)
        assertEquals(s.second.top + s.second.height + 100, s.height)
    }

    @Test
    fun `Hochformatige Teile liegen nebeneinander, gleich hoch`() {
        val s = SheetLayout.combine(600, 1000, 500, 1000, 1000)
        assertEquals(1100, s.height)
        assertEquals(SheetLayout.Placement(50, 50, 600, 1000), s.first)
        assertEquals(SheetLayout.Placement(50 + 600 + 60, 50, 500, 1000), s.second)
        assertEquals(50 + 600 + 60 + 500 + 50, s.width)
    }
}
