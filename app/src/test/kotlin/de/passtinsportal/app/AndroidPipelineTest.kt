package de.passtinsportal.app

import android.graphics.Bitmap
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.passtinsportal.app.data.AppFiles
import de.passtinsportal.app.data.Draft
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.data.DraftStore
import de.passtinsportal.app.data.PdfLibrary
import de.passtinsportal.app.data.ImageImporter
import de.passtinsportal.app.data.ImportProblem
import de.passtinsportal.app.export.AndroidPageSource
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.PageInput
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.PdfExporter
import de.passtinsportal.core.SizeFormat
import de.passtinsportal.core.SizeLimit
import de.passtinsportal.testdata.MarkerFinder
import de.passtinsportal.testdata.PdfInspect
import de.passtinsportal.testdata.SyntheticDocuments
import de.passtinsportal.testdata.TestDataSet
import de.passtinsportal.testdata.TestJpeg
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File

/**
 * Android-Bildpipeline unter Robolectric mit nativer Grafik (echtes Skia/libjpeg-turbo für
 * BitmapFactory und Bitmap.compress). PdfRenderer gibt es unter Robolectric nicht – die fertige
 * PDF wird hier mit PDFBox geprüft; auf dem Gerät übernimmt das PdfRendererVerifier.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AndroidPipelineTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun copy(name: String): File = TestDataSet.file(name).copyTo(File(tmp.root, "in/$name"), overwrite = true)

    @Test
    fun `3 gemischte Handyfotos mit Android-Dekodierung und -Kodierung`(): Unit = runBlocking {
        val names = listOf("foto1_entgelt_exif6.jpg", "foto2_kontoauszug_quer.jpg", "foto3_miete_exif3.jpg")
        val source = AndroidPageSource(names.map { PageInput(copy(it), 0) })
        val start = System.nanoTime()
        val result = PdfExporter(PdfInspect.verifier).export(source, SizeLimit.megabytes(5), File(tmp.root, "work"), File(tmp.root, "out/Unterlagen.pdf"))
        val ms = (System.nanoTime() - start) / 1_000_000
        val ok = result as? ExportResult.Success ?: throw AssertionError("Kein Erfolg: $result")
        assertEquals(ok.file.length(), ok.sizeBytes)
        assertTrue(ok.sizeBytes <= 4_900_000)
        assertEquals(3, PdfInspect.verifier.countPages(ok.file))
        for (page in 0 until 3) {
            val img = PdfInspect.render(ok.file, page, 40f)
            assertEquals("Seite ${page + 1}", page, MarkerFinder.dominantMarker(img))
            val hit = MarkerFinder.find(img, SyntheticDocuments.MARKER_COLORS[page])
            assertTrue("Seite ${page + 1} falsch gedreht: ${hit.cx},${hit.cy}", hit.cx < 0.35 && hit.cy < 0.35)
        }
        val text = String(ok.file.readBytes(), Charsets.ISO_8859_1)
        assertFalse(text.contains("Exif"))
        assertFalse(text.contains(TestJpeg.EXIF_MODEL))
        assertFalse(text.contains(TestJpeg.EXIF_MAKE))
        // Originale unverändert
        names.forEach { assertEquals(TestDataSet.file(it).length(), File(tmp.root, "in/$it").length()) }
        report("Android (Robolectric): 3 gemischte Handyfotos → 5 MB", names.sumOf { TestDataSet.file(it).length() },
            "${SizeFormat.resultLine(ok.sizeBytes, ok.limit, ok.pageCount)} (${SizeFormat.exactBytes(ok.sizeBytes)}), Stufen ${ok.pageLevels}", ms)
        ok.file.copyTo(reportFile("android_drei_fotos.pdf"), overwrite = true)
    }

    @Test
    fun `10 bildlastige Seiten mit Android-Kodierung`(): Unit = runBlocking {
        for (mb in listOf(5, 2, 1)) {
            val names = TestDataSet.bildlastig
            val source = AndroidPageSource(names.map { PageInput(copy(it), 0) })
            val start = System.nanoTime()
            val result = PdfExporter(PdfInspect.verifier).export(source, SizeLimit.megabytes(mb), File(tmp.root, "work"), File(tmp.root, "out/b$mb.pdf"))
            val ms = (System.nanoTime() - start) / 1_000_000
            val input = names.sumOf { TestDataSet.file(it).length() }
            when (result) {
                is ExportResult.Success -> {
                    assertTrue(result.sizeBytes <= SizeLimit.megabytes(mb).targetBytes)
                    assertEquals(result.file.length(), result.sizeBytes)
                    assertEquals(10, PdfInspect.verifier.countPages(result.file))
                    report("Android: 10 bildlastige Seiten → $mb MB", input,
                        "${SizeFormat.resultLine(result.sizeBytes, result.limit, 10)} (${SizeFormat.exactBytes(result.sizeBytes)}), Stufen ${result.pageLevels}", ms)
                }
                is ExportResult.TooLarge -> {
                    assertTrue(result.minimumBytes > SizeLimit.megabytes(mb).targetBytes)
                    assertFalse(File(tmp.root, "out/b$mb.pdf").exists())
                    report("Android: 10 bildlastige Seiten → $mb MB", input,
                        "zu groß, mindestens ${SizeFormat.exactBytes(result.minimumBytes)}; Vorschlag ${result.suggestedLimitMb} MB / " +
                            (result.splitSuggestion?.joinToString(" + ") { SizeFormat.pageRange(it.first, it.last) } ?: "–"), ms)
                }
                is ExportResult.Failed, is ExportResult.SplitSuccess -> fail("$result")
            }
        }
    }

    /** Aufrechtes Testbild 600×400: rot oben links, blau unten rechts. */
    private fun upright(): BufferedImage {
        val img = BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.color = Color.WHITE; g.fillRect(0, 0, 600, 400)
        g.color = Color(220, 20, 20); g.fillRect(0, 0, 150, 100)
        g.color = Color(20, 60, 220); g.fillRect(450, 300, 150, 100)
        g.dispose()
        return img
    }

    private fun pixel(b: Bitmap, fx: Double, fy: Double): Int = b.getPixel((b.width * fx).toInt(), (b.height * fy).toInt())

    private fun isRed(c: Int) = (c shr 16 and 0xFF) > 150 && (c shr 8 and 0xFF) < 90 && (c and 0xFF) < 90
    private fun isBlue(c: Int) = (c and 0xFF) > 150 && (c shr 16 and 0xFF) < 90

    @Test
    fun `Ort und Kameradaten aus dem Foto landen nicht in der PDF`(): Unit = runBlocking {
        val photo = copy("foto1_entgelt_exif6.jpg")
        ExifInterface(photo.path).apply {
            setLatLong(50.110924, 8.682127)
            setAttribute(ExifInterface.TAG_MAKE, "TESTKAMERA-HERSTELLER")
            setAttribute(ExifInterface.TAG_MODEL, "TESTMODELL-XYZ")
            setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, "2026:12:01 09:15:02")
            saveAttributes()
        }
        // Vorbedingung: das Eingangsfoto trägt die Daten wirklich
        ExifInterface(photo.path).let { exif ->
            assertNotNull(exif.latLong)
            assertEquals("TESTKAMERA-HERSTELLER", exif.getAttribute(ExifInterface.TAG_MAKE))
            assertEquals(ExifInterface.ORIENTATION_ROTATE_90, exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 0))
        }
        val result = PdfExporter(PdfInspect.verifier).export(
            AndroidPageSource(listOf(PageInput(photo, 0))), SizeLimit.megabytes(5), File(tmp.root, "work"), File(tmp.root, "out/ohne-exif.pdf"),
        ) as ExportResult.Success
        val pdf = result.file.readBytes()
        val text = String(pdf, Charsets.ISO_8859_1)
        for (needle in listOf("Exif", "TESTKAMERA", "TESTMODELL", "2026:12:01", "GPS")) {
            assertFalse("„$needle“ steht in der PDF", text.contains(needle))
        }
        // Auch kein APP1-Segment (EXIF/XMP) in den eingebetteten JPEGs
        val app1 = (0 until pdf.size - 1).count { pdf[it] == 0xFF.toByte() && pdf[it + 1] == 0xE1.toByte() }
        assertEquals("APP1-Segmente in der PDF", 0, app1)
    }

    @Test
    fun `alle 8 EXIF-Ausrichtungen inklusive Spiegelungen werden korrekt angewandt`() {
        for (orientation in 1..8) {
            val stored = TestJpeg.storeForOrientation(upright(), orientation)
            val file = File(tmp.root, "o$orientation.jpg")
            file.writeBytes(TestJpeg.withExif(TestJpeg.encodeJpeg(stored, 92), orientation))
            assertEquals(orientation, BitmapLoader.exifOrientation(file))
            val b = BitmapLoader.loadUpright(file, 0, 3000, 64L * 1024 * 1024)!!
            assertEquals("Breite bei $orientation", 600, b.width)
            assertEquals("Höhe bei $orientation", 400, b.height)
            assertTrue("Rot nicht oben links bei $orientation", isRed(pixel(b, 0.1, 0.1)))
            assertTrue("Blau nicht unten rechts bei $orientation", isBlue(pixel(b, 0.9, 0.9)))
        }
    }

    @Test
    fun `Drehung durch die Person wird zusaetzlich zur EXIF-Ausrichtung angewandt`() {
        val file = File(tmp.root, "r.jpg")
        file.writeBytes(TestJpeg.withExif(TestJpeg.encodeJpeg(TestJpeg.storeForOrientation(upright(), 6), 92), 6))
        val b = BitmapLoader.loadUpright(file, 90, 3000, 64L * 1024 * 1024)!!
        assertEquals(400, b.width); assertEquals(600, b.height)
        assertTrue(isRed(pixel(b, 0.9, 0.1)))   // rot wandert nach oben rechts
        val b180 = BitmapLoader.loadUpright(file, 180, 3000, 64L * 1024 * 1024)!!
        assertTrue(isRed(pixel(b180, 0.9, 0.9)))
    }

    @Test
    fun `transparentes PNG wird auf Weiss gelegt`() {
        val b = BitmapLoader.loadUpright(copy("screenshot_transparent.png"), 0, 3000, 64L * 1024 * 1024)!!
        assertFalse(b.hasAlpha())
        val c = b.getPixel(b.width / 2, b.height - 5)
        assertEquals(0xFFFFFFFF.toInt(), c)
        val jpeg = java.io.ByteArrayOutputStream().also { b.compress(Bitmap.CompressFormat.JPEG, 85, it) }.toByteArray()
        val decoded = javax.imageio.ImageIO.read(jpeg.inputStream())
        assertTrue((decoded.getRGB(decoded.width / 2, decoded.height - 5) and 0xFF) > 240)
    }

    @Test
    fun `grosse Fotos werden speicherschonend dekodiert`() {
        assertEquals(1, BitmapLoader.sampleSize(4032, 3024, 3000, 200L * 1024 * 1024))
        assertEquals(2, BitmapLoader.sampleSize(8160, 6120, 3000, 200L * 1024 * 1024))
        assertEquals(4, BitmapLoader.sampleSize(12000, 9000, 3000, 200L * 1024 * 1024))
        // knappes Budget (z. B. Einsteigergerät) → gröber dekodieren
        assertEquals(4, BitmapLoader.sampleSize(8160, 6120, 3000, 20L * 1024 * 1024))
        val b = BitmapLoader.loadUpright(copy("riesig_50mp.jpg"), 0, 3000, Runtime.getRuntime().maxMemory() / 3)!!
        assertEquals(3000, maxOf(b.width, b.height))
    }

    @Test
    fun `Import meldet defekte Dateien einzeln und uebernimmt den Rest`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val files = AppFiles(context)
        val importer = ImageImporter(context.contentResolver, files)
        val inputs = listOf("foto1_entgelt_exif6.jpg", "kaputt_abgeschnitten.jpg", "screenshot_transparent.png", "kaputt_kein_bild.jpg")
        val result = importer.import(inputs.map { Uri.fromFile(copy(it)) })
        assertEquals(2, result.pages.size)
        assertEquals(listOf("foto1_entgelt_exif6.jpg", "screenshot_transparent.png"), result.pages.map { it.displayName })
        assertEquals(ImageFormat.JPEG, result.pages[0].format)
        // EXIF 6: aufrecht Hochformat, obwohl Sensor quer gespeichert hat
        assertTrue(result.pages[0].uprightHeight > result.pages[0].uprightWidth)
        assertEquals(
            listOf("kaputt_abgeschnitten.jpg" to ImportProblem.Reason.DAMAGED, "kaputt_kein_bild.jpg" to ImportProblem.Reason.UNREADABLE),
            result.problems.map { it.displayName to it.reason },
        )
        // Kopien liegen im backup-freien Ordner, Originale unverändert
        result.pages.forEach { assertTrue(files.draftFile(it.fileName).exists()) }
        assertTrue(files.draftDir.path.contains("no_backup"))
        assertEquals(TestDataSet.file("foto1_entgelt_exif6.jpg").length(), File(tmp.root, "in/foto1_entgelt_exif6.jpg").length())
        assertTrue(files.draftDir.listFiles()!!.none { it.name.endsWith(".tmp") })
    }

    @Test
    fun `Entwurf uebersteht Neustart, Aufraeumen schont laufende Exporte und Meine PDFs`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val files = AppFiles(context)
        val store = DraftStore(files)
        val draft = Draft(
            pages = listOf(DraftPage("a", "a.jpeg", "IMG_1.jpg", 90, ImageFormat.JPEG, 3024, 4032)),
            limit = SizeLimit(3_500_000),
            fileBaseName = "Lohnnachweise März",
        )
        store.save(draft)
        assertEquals(draft, store.load())

        // Meine PDFs liegt im App-Speicher (filesDir), nicht im Cache – das System räumt es nicht weg.
        assertTrue(files.libraryRoot.path.startsWith(context.filesDir.path))
        val library = PdfLibrary(files.libraryRoot)
        val now = System.currentTimeMillis()
        val abgebrochen = library.newEntryFile("Unterlagen.pdf", now = now - 3_600_000).apply { writeText("halb") }
        val laeuftGerade = library.newEntryFile("Unterlagen.pdf", now = now - 60_000).apply { writeText("läuft") }
        val fertig = library.newEntryFile("Unterlagen.pdf", now = now - 48L * 60 * 60 * 1000).apply { writeText("%PDF") }
        library.complete(fertig, pageCount = 2, limitBytes = 5_000_000, now = now - 48L * 60 * 60 * 1000)
        // Gleicher Dateiname → eigene Ordner, nichts wird überschrieben
        assertNotEquals(abgebrochen.parentFile, laeuftGerade.parentFile)
        library.cleanIncomplete(now)
        assertFalse("Abgebrochener Export bleibt nicht liegen", abgebrochen.parentFile!!.exists())
        assertTrue("Jüngerer Ordner könnte ein laufender Export sein", laeuftGerade.exists())
        assertTrue("Fertige PDFs bleiben, auch nach 48 Stunden", fertig.exists())
        assertEquals(listOf(fertig), library.list().map { it.file })

        files.draftDir.mkdirs()
        File(files.draftDir, "verwaist.jpeg").apply { writeText("x"); setLastModified(System.currentTimeMillis() - 3_600_000) }
        File(files.draftDir, "gerade_importiert.jpeg").writeText("x")
        File(files.draftDir, "a.jpeg").writeText("x")
        files.cleanDraft(setOf("a.jpeg"))
        assertFalse(File(files.draftDir, "verwaist.jpeg").exists())
        assertTrue(File(files.draftDir, "gerade_importiert.jpeg").exists())
        assertTrue(File(files.draftDir, "a.jpeg").exists())
        assertTrue(File(files.draftDir, DraftStore.INDEX_FILE).exists())
    }

    @Test
    fun `Meine PDFs - auflisten, umbenennen, loeschen, defekte Eintraege werden uebersprungen`() {
        val library = PdfLibrary(tmp.newFolder("ablage"))
        val a = library.newEntryFile("Unterlagen.pdf", now = 1_000).apply { writeBytes(ByteArray(1234)) }
        library.complete(a, pageCount = 3, limitBytes = 5_000_000, now = 1_000)
        val b = library.newEntryFile("Unterlagen.pdf", now = 2_000).apply { writeBytes(ByteArray(10)) }
        library.complete(b, pageCount = 1, limitBytes = 2_000_000, now = 2_000)
        // Defekt: info.json zeigt auf eine fehlende Datei → wird übersprungen, nicht angezeigt
        val c = library.newEntryFile("weg.pdf", now = 3_000)
        File(c.parentFile, PdfLibrary.INFO_FILE).writeText("""{"file":"weg.pdf","pages":1,"limitBytes":1,"created":3000}""")
        // Defekt: kaputtes JSON
        val d = library.newEntryFile("kaputt.pdf", now = 4_000).apply { writeText("%PDF") }
        File(d.parentFile, PdfLibrary.INFO_FILE).writeText("{kein json")

        val list = library.list()
        assertEquals("neueste zuerst, defekte übersprungen", listOf(2_000L, 1_000L), list.map { it.createdAt })
        assertEquals(1234L, list[1].sizeBytes)
        assertEquals(3, list[1].pageCount)
        assertEquals(5_000_000L, list[1].limitBytes)
        assertEquals(1244L, library.totalBytes(list))

        val renamed = assertNotNullValue(library.rename(list[1], "Lohn Juni: 2026"))
        assertEquals("Lohn Juni- 2026.pdf", renamed.name)
        assertTrue(renamed.file.exists())
        assertFalse(a.exists())
        assertEquals("Name bleibt nach erneutem Laden", "Lohn Juni- 2026.pdf", library.list()[1].name)
        assertEquals(list[1].createdAt, library.list()[1].createdAt)

        assertTrue(library.delete(library.list()[0]))
        assertFalse(b.exists())
        assertEquals(listOf("Lohn Juni- 2026.pdf"), library.list().map { it.name })
        library.deleteAll()
        assertTrue(library.list().isEmpty())
    }

    private fun <T> assertNotNullValue(value: T?): T {
        assertTrue("Wert fehlt", value != null)
        return value!!
    }

    private fun report(case: String, inputBytes: Long, outcome: String, ms: Long) {
        synchronized(lines) { lines += "| $case | ${SizeFormat.exactBytes(inputBytes)} | $outcome | $ms ms |" }
    }

    companion object {
        private val lines = mutableListOf<String>()
        private val reportDir = File(System.getProperty("export.report.dir") ?: "build/reports/export").apply { mkdirs() }
        fun reportFile(name: String) = File(reportDir, name)

        @JvmStatic @AfterClass
        fun writeReport() {
            if (lines.isEmpty()) return
            reportFile("android-ergebnisse.md").writeText(
                "| Fall | Eingang | Ergebnis | Dauer (Robolectric) |\n|---|---|---|---|\n" + lines.joinToString("\n") + "\n"
            )
        }
    }
}
