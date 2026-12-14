package de.passtinsportal.core

import de.passtinsportal.testdata.PdfInspect
import de.passtinsportal.testdata.SyntheticDocuments
import de.passtinsportal.testdata.TestJpeg
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.Locale
import javax.imageio.ImageIO

class PdfWriterTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun jpeg(w: Int, h: Int, q: Int = 80): ByteArray {
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.color = java.awt.Color(200, 40, 40); g.fillRect(0, 0, w / 3, h / 3)
        g.color = java.awt.Color.WHITE; g.fillRect(w / 3, 0, w, h)
        g.dispose()
        return TestJpeg.encodeJpeg(img, q)
    }

    @Test
    fun `vorhergesagte Groesse entspricht exakt der geschriebenen Datei`() {
        val images = listOf(jpeg(1200, 1600), jpeg(1600, 1200), jpeg(333, 777, 50)).map { JpegBytes(it) }
        val file = tmp.newFile("a.pdf")
        val written = file.outputStream().use { PdfWriter.write(images, it) }
        assertEquals(file.length(), written)
        val predicted = PdfWriter.predictSize(images.map { PdfWriter.ImageSpec(it.width, it.height, it.components, it.length) })
        assertEquals(written, predicted)
        // Overhead der PDF-Struktur ist klein und bekannt
        val overhead = written - images.sumOf { it.length }
        assertTrue("Overhead $overhead", overhead in 500..3_000)
    }

    @Test
    fun `PDF laesst sich unabhaengig oeffnen, Bilder sind unveraendert eingebettet`() {
        val bytes = listOf(jpeg(1200, 1600), jpeg(1600, 1200))
        val file = tmp.newFile("b.pdf")
        file.outputStream().use { PdfWriter.write(bytes.map { JpegBytes(it) }, it) }
        assertEquals(2, PdfInspect.verifier.countPages(file))
        val imgs = PdfInspect.images(file)
        assertEquals(listOf(1200 to 1600, 1600 to 1200), imgs.map { it.width to it.height })
        assertTrue(imgs.all { it.filters == listOf("DCTDecode") })
        assertEquals(bytes.map { it.size }, imgs.map { it.encodedLength })
        // Byte-genau: das JPEG steht 1:1 in der Datei (kein Neukodieren)
        val pdf = file.readBytes()
        bytes.forEach { assertTrue(indexOf(pdf, it) >= 0) }
    }

    @Test
    fun `Hochformat auf A4 hoch, Querformat auf A4 quer, nichts abgeschnitten`() {
        val file = tmp.newFile("c.pdf")
        file.outputStream().use { PdfWriter.write(listOf(JpegBytes(jpeg(1000, 1414)), JpegBytes(jpeg(1600, 900))), it) }
        val sizes = PdfInspect.pageSizes(file)
        assertEquals(595.28f, sizes[0].first, 0.01f); assertEquals(841.89f, sizes[0].second, 0.01f)
        assertEquals(841.89f, sizes[1].first, 0.01f); assertEquals(595.28f, sizes[1].second, 0.01f)

        val p = PagePlacement.forImage(1600, 900)
        assertTrue(p.x >= -0.01 && p.y >= -0.01 && p.x + p.width <= p.pageWidth + 0.01 && p.y + p.height <= p.pageHeight + 0.01)
        assertEquals(1600.0 / 900.0, p.width / p.height, 0.0001) // unverzerrt
        val square = PagePlacement.forImage(1000, 1000)
        assertFalse(square.landscape)
    }

    @Test
    fun `US Letter und wie das Foto - richtige Seitengroesse, Vorhersage exakt`() {
        val images = listOf(JpegBytes(jpeg(1000, 1414)), JpegBytes(jpeg(1600, 900)), JpegBytes(jpeg(777, 1333)))
        for (format in PageFormat.entries) {
            val file = tmp.newFile("f_$format.pdf")
            val written = file.outputStream().use { PdfWriter.write(images, it, format) }
            assertEquals(file.length(), written)
            assertEquals(written, PdfWriter.predictSize(images.map { PdfWriter.ImageSpec(it.width, it.height, it.components, it.length) }, format))
            val sizes = PdfInspect.pageSizes(file)
            when (format) {
                PageFormat.A4 -> assertEquals(841.89f, sizes[1].first, 0.01f)
                PageFormat.LETTER -> {
                    assertEquals(612f, sizes[0].first, 0.01f); assertEquals(792f, sizes[0].second, 0.01f)
                    assertEquals(792f, sizes[1].first, 0.01f); assertEquals(612f, sizes[1].second, 0.01f)
                }
                PageFormat.FIT -> listOf(1000 to 1414, 1600 to 900, 777 to 1333).forEachIndexed { i, (w, h) ->
                    // Seite hat das Seitenverhältnis des Fotos, lange Seite wie A4
                    assertEquals(w.toFloat() / h, sizes[i].first / sizes[i].second, 0.002f)
                    assertEquals(841.89f, maxOf(sizes[i].first, sizes[i].second), 0.01f)
                    val p = PagePlacement.forImage(w, h, format)
                    assertEquals(0.0, p.x, 0.0); assertEquals(p.pageWidth, p.width, 0.0)
                }
            }
        }
    }

    @Test
    fun `Seitenformat-Vorgabe nach Region`() {
        assertEquals(PageFormat.LETTER, PageFormat.defaultFor("US"))
        assertEquals(PageFormat.LETTER, PageFormat.defaultFor("ca"))
        assertEquals(PageFormat.A4, PageFormat.defaultFor("DE"))
        assertEquals(PageFormat.A4, PageFormat.defaultFor("BR"))
        assertEquals(PageFormat.A4, PageFormat.defaultFor(null))
        assertEquals(PageFormat.FIT, PageFormat.parse("FIT", PageFormat.A4))
        assertEquals(PageFormat.A4, PageFormat.parse("quatsch", PageFormat.A4))
    }

    @Test
    fun `Zahlen in der PDF sind unabhaengig von der Geraetesprache`() {
        val old = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            val file = tmp.newFile("d.pdf")
            file.outputStream().use { PdfWriter.write(listOf(JpegBytes(jpeg(1001, 1503))), it) }
            val text = String(file.readBytes(), Charsets.ISO_8859_1)
            assertTrue(text.contains("/MediaBox [0 0 595.28 841.89]"))
            assertFalse(Regex("\\d,\\d").containsMatchIn(text.substringBefore("stream")))
            assertEquals(1, PdfInspect.verifier.countPages(file))
        } finally {
            Locale.setDefault(old)
        }
        assertEquals("595.28", PdfWriter.num(595.28))
        assertEquals("0.5", PdfWriter.num(0.5))
        assertEquals("12", PdfWriter.num(12.0))
        assertEquals("0.07", PdfWriter.num(0.07))
    }

    @Test
    fun `PDF enthaelt keine Dokument-Metadaten`() {
        val file = tmp.newFile("e.pdf")
        file.outputStream().use { PdfWriter.write(listOf(JpegBytes(jpeg(800, 600))), it) }
        assertFalse(PdfInspect.hasDocumentMetadata(file))
    }

    private fun indexOf(hay: ByteArray, needle: ByteArray): Int {
        outer@ for (i in 0..hay.size - needle.size) {
            for (j in needle.indices) if (hay[i + j] != needle[j]) continue@outer
            return i
        }
        return -1
    }
}

class JpegToolsTest {

    private fun sample(): ByteArray {
        val img = SyntheticDocuments.document(SyntheticDocuments.Kind.MIETE, 1)
        val small = BufferedImage(620, 877, BufferedImage.TYPE_INT_RGB)
        small.createGraphics().apply { drawImage(img, 0, 0, 620, 877, null); dispose() }
        return TestJpeg.encodeJpeg(small, 85)
    }

    @Test
    fun `EXIF mit GPS und Kameradaten wird entfernt, Bildinhalt bleibt identisch`() {
        val plain = sample()
        val withExif = TestJpeg.withExif(plain, orientation = 6)
        val text = String(withExif, Charsets.ISO_8859_1)
        assertTrue(text.contains("Exif") && text.contains(TestJpeg.EXIF_MODEL))
        assertTrue(JpegMetadata.containsMetadata(withExif))

        val stripped = JpegMetadata.strip(withExif)
        val strippedText = String(stripped, Charsets.ISO_8859_1)
        assertFalse(strippedText.contains("Exif"))
        assertFalse(strippedText.contains(TestJpeg.EXIF_MAKE))
        assertFalse(strippedText.contains(TestJpeg.EXIF_MODEL))
        assertArrayEquals(plain, stripped)
        assertFalse(JpegMetadata.containsMetadata(stripped))

        val a = ImageIO.read(ByteArrayInputStream(plain))
        val b = ImageIO.read(ByteArrayInputStream(stripped))
        assertEquals(a.getRGB(300, 400), b.getRGB(300, 400))
    }

    @Test
    fun `JPEG-Masse werden aus dem SOF gelesen`() {
        val info = JpegInfo.parse(TestJpeg.withExif(sample(), 1))
        assertEquals(JpegInfo(620, 877, 3), info)
    }

    @Test
    fun `abgeschnittene und falsche Dateien werden erkannt`() {
        val full = sample()
        assertEquals(FileIntegrity.COMPLETE, IntegrityCheck.check(ImageFormat.JPEG, ByteArrayInputStream(full)))
        assertEquals(FileIntegrity.COMPLETE, IntegrityCheck.check(ImageFormat.JPEG, ByteArrayInputStream(TestJpeg.withExif(full, 6))))
        for (cut in listOf(0.9, 0.6, 0.2, 0.01)) {
            val truncated = full.copyOf((full.size * cut).toInt().coerceAtLeast(3))
            assertEquals("cut=$cut", FileIntegrity.TRUNCATED, IntegrityCheck.check(ImageFormat.JPEG, ByteArrayInputStream(truncated)))
        }
        val png = TestJpeg.encodePng(SyntheticDocuments.transparentScreenshot(200, 400, 1))
        assertEquals(ImageFormat.PNG, ImageFormat.sniff(png))
        assertEquals(FileIntegrity.COMPLETE, IntegrityCheck.check(ImageFormat.PNG, ByteArrayInputStream(png)))
        assertEquals(FileIntegrity.TRUNCATED, IntegrityCheck.check(ImageFormat.PNG, ByteArrayInputStream(png.copyOf(png.size - 5))))
        assertEquals(ImageFormat.UNKNOWN, ImageFormat.sniff("Das ist kein Bild".toByteArray()))
        assertEquals(ImageFormat.JPEG, ImageFormat.sniff(full))
        val webp = "RIFF\u0000\u0000\u0000\u0000WEBPVP8 ".toByteArray(Charsets.ISO_8859_1)
        assertEquals(ImageFormat.WEBP, ImageFormat.sniff(webp))
        val heic = "\u0000\u0000\u0000\u0018ftypheic".toByteArray(Charsets.ISO_8859_1)
        assertEquals(ImageFormat.HEIF, ImageFormat.sniff(heic))
    }

    @Test
    fun `JPEG mit Fuellbytes und Restart-Markern gilt als vollstaendig`() {
        // Minimal: SOI, COM, SOS mit Daten inkl. FF00 und RST, EOI
        val bytes = byteArrayOf(
            0xFF.toByte(), 0xD8.toByte(),
            0xFF.toByte(), 0xFE.toByte(), 0, 4, 'h'.code.toByte(), 'i'.code.toByte(),
            0xFF.toByte(), 0xDA.toByte(), 0, 2,
            1, 2, 0xFF.toByte(), 0, 3, 0xFF.toByte(), 0xD0.toByte(), 4,
            0xFF.toByte(), 0xFF.toByte(), 0xD9.toByte(),
        )
        assertEquals(FileIntegrity.COMPLETE, IntegrityCheck.checkJpeg(ByteArrayInputStream(bytes)))
        assertEquals(FileIntegrity.TRUNCATED, IntegrityCheck.check(ImageFormat.JPEG, ByteArrayInputStream(bytes.copyOf(bytes.size - 1))))
        val out = ByteArrayOutputStream()
        out.write(bytes)
        assertEquals(bytes.size, out.size())
    }
}
