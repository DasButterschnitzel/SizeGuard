package de.passtinsportal.core

import de.passtinsportal.testdata.Java2dPageSource
import de.passtinsportal.testdata.MarkerFinder
import de.passtinsportal.testdata.PdfInspect
import de.passtinsportal.testdata.SyntheticDocuments
import de.passtinsportal.testdata.TestDataSet
import de.passtinsportal.testdata.TestJpeg
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import javax.imageio.ImageIO

/**
 * Ende-zu-Ende-Tests des Exports auf der JVM: echte JPEG-Kodierung (ImageIO/IJG-Qualitätsskala),
 * echte PDF-Datei, unabhängige Prüfung mit PDFBox. Ergebnisse (Bytes, Stufen) werden zusätzlich in
 * build/reports/export/kern-ergebnisse.md protokolliert – Grundlage für den Testbericht.
 */
class PdfExporterTest {

    @get:Rule val tmp = TemporaryFolder()

    private val exporter = PdfExporter(verifier = PdfInspect.verifier)

    private fun source(vararg names: String, rotations: Map<Int, Int> = emptyMap()) =
        Java2dPageSource(names.mapIndexed { i, n -> Java2dPageSource.Page(TestDataSet.bytes(n), rotations[i] ?: 0) })

    private fun run(src: Java2dPageSource, limit: SizeLimit, name: String = "Unterlagen.pdf"): ExportResult = runBlocking {
        exporter.export(src, limit, tmp.root.resolve("work"), tmp.root.resolve("out/$name"))
    }

    private fun inputBytes(vararg names: String) = names.sumOf { TestDataSet.file(it).length() }

    @Test
    fun `3 gemischte Handyfotos - richtige Reihenfolge, Drehung, unter 5 MB, ohne Metadaten`() {
        val names = arrayOf("foto1_entgelt_exif6.jpg", "foto2_kontoauszug_quer.jpg", "foto3_miete_exif3.jpg")
        val src = source(*names)
        val start = System.nanoTime()
        val result = run(src, SizeLimit.megabytes(5))
        val ms = (System.nanoTime() - start) / 1_000_000
        val ok = result as? ExportResult.Success ?: throw AssertionError("Kein Erfolg: $result")

        // Größe: echte Bytes der Datei
        assertEquals(ok.file.length(), ok.sizeBytes)
        assertTrue("${ok.sizeBytes} > Ziel", ok.sizeBytes <= 4_900_000)
        assertEquals(3, ok.pageCount)
        assertEquals(3, PdfInspect.verifier.countPages(ok.file))
        assertEquals(1, src.maxOpenAtOnce) // Seiten nacheinander, nie gleichzeitig im Speicher

        // Seitenformat: 1 hoch, 2 quer, 3 hoch
        val sizes = PdfInspect.pageSizes(ok.file)
        assertTrue(sizes[0].second > sizes[0].first)
        assertTrue(sizes[1].first > sizes[1].second)
        assertTrue(sizes[2].second > sizes[2].first)

        // Reihenfolge und Drehung: Kennfarbe je Seite, Marke oben links
        for (page in 0 until 3) {
            val img = PdfInspect.render(ok.file, page, 40f)
            assertEquals("Seite ${page + 1} falsche Kennfarbe", page, MarkerFinder.dominantMarker(img))
            val hit = MarkerFinder.find(img, SyntheticDocuments.MARKER_COLORS[page])
            assertTrue("Seite ${page + 1}: Marke bei (${hit.cx}, ${hit.cy}) – falsch gedreht?", hit.cx < 0.35 && hit.cy < 0.35)
        }

        // Keine EXIF-/GPS-/Kameradaten in der PDF
        val pdfText = String(ok.file.readBytes(), Charsets.ISO_8859_1)
        assertFalse(pdfText.contains("Exif"))
        assertFalse(pdfText.contains(TestJpeg.EXIF_MAKE))
        assertFalse(pdfText.contains(TestJpeg.EXIF_MODEL))
        assertFalse(PdfInspect.hasDocumentMetadata(ok.file))
        assertTrue(PdfInspect.images(ok.file).all { it.filters == listOf("DCTDecode") })

        // Originale unverändert
        names.forEach { assertEquals(TestDataSet.file(it).length(), TestDataSet.bytes(it).size.toLong()) }

        report("3 gemischte Handyfotos (EXIF 6, quer, EXIF 3) → 5 MB", inputBytes(*names), ok, ms)
        ImageIO.write(PdfInspect.render(ok.file, 0, 150f), "png", reportFile("drei_fotos_seite1_150dpi.png"))
        ok.file.copyTo(reportFile("drei_fotos.pdf"), overwrite = true)
    }

    @Test
    fun `10 bildlastige Seiten - strikt unter Limit oder verstaendliche Absage`() {
        for (mb in listOf(5, 10, 2)) {
            val names = TestDataSet.bildlastig.toTypedArray()
            val start = System.nanoTime()
            val result = run(source(*names), SizeLimit.megabytes(mb), "bild_$mb.pdf")
            val ms = (System.nanoTime() - start) / 1_000_000
            when (result) {
                is ExportResult.Success -> {
                    assertEquals(result.file.length(), result.sizeBytes)
                    assertTrue(result.sizeBytes <= SizeLimit.megabytes(mb).targetBytes)
                    assertEquals(10, PdfInspect.verifier.countPages(result.file))
                    // Reihenfolge erhalten
                    for (p in 0 until 10 step 3) {
                        val img = PdfInspect.render(result.file, p, 30f)
                        val topLeft = img.getSubimage(0, 0, img.width / 4, img.height / 4)
                        assertEquals("Seite ${p + 1}", p % SyntheticDocuments.MARKER_COLORS.size, MarkerFinder.dominantMarker(topLeft))
                    }
                    report("10 bildlastige Seiten → $mb MB", inputBytes(*names), result, ms)
                }
                is ExportResult.TooLarge -> {
                    assertTrue(result.minimumBytes > SizeLimit.megabytes(mb).targetBytes)
                    assertTrue(result.suggestedLimitMb > mb)
                    val groups = result.splitSuggestion ?: throw AssertionError("Aufteilung erwartet")
                    assertEquals((0 until 10).toList(), groups.flatten())
                    assertFalse(tmp.root.resolve("out/bild_$mb.pdf").exists()) // kein falscher Erfolg
                    reportLine("10 bildlastige Seiten → $mb MB", inputBytes(*names),
                        "zu groß: mindestens ${SizeFormat.exactBytes(result.minimumBytes)}; Vorschlag ${result.suggestedLimitMb} MB oder " +
                            groups.joinToString(" + ") { SizeFormat.pageRange(it.first, it.last) }, ms)
                }
                is ExportResult.Failed, is ExportResult.SplitSuccess -> fail("Unerwartet: $result")
            }
        }
    }

    @Test
    fun `zu gross fuer eine Datei - automatisch auf mehrere PDFs aufgeteilt, jede unter dem Limit`() = runBlocking {
        val names = TestDataSet.bildlastig.toTypedArray()
        val limit = SizeLimit.megabytes(1)
        val tooLarge = run(source(*names), limit, "zu_gross.pdf") as? ExportResult.TooLarge ?: throw AssertionError("Erwartet TooLarge")
        val parts = tooLarge.splitSuggestion ?: throw AssertionError("Aufteilung erwartet")
        assertTrue(parts.size >= 2)
        val outputs = parts.indices.map { tmp.root.resolve("out/teil_${it + 1}.pdf") }
        val start = System.nanoTime()
        val split = exporter.exportSplit(source(*names), limit, parts, tmp.root.resolve("work"), outputs)
        val ms = (System.nanoTime() - start) / 1_000_000
        val ok = split as? ExportResult.SplitSuccess ?: throw AssertionError("Kein Erfolg: $split")
        assertEquals(parts.size, ok.parts.size)
        assertEquals(10, ok.pageCount)
        ok.parts.forEachIndexed { i, part ->
            assertEquals(outputs[i], part.file)
            assertEquals(part.file.length(), part.sizeBytes)
            assertTrue("Teil ${i + 1}: ${part.sizeBytes}", limit.accepts(part.sizeBytes))
            assertEquals(parts[i].count(), PdfInspect.verifier.countPages(part.file))
        }
        // Reihenfolge über alle Teile erhalten: erste Seite jedes Teils trägt die richtige Markierung.
        ok.parts.forEachIndexed { i, part ->
            val img = PdfInspect.render(part.file, 0, 30f)
            val topLeft = img.getSubimage(0, 0, img.width / 4, img.height / 4)
            assertEquals(parts[i].first % SyntheticDocuments.MARKER_COLORS.size, MarkerFinder.dominantMarker(topLeft))
        }
        assertTrue(tmp.root.resolve("work").listFiles()!!.isEmpty())
        reportLine("10 bildlastige Seiten → 1 MB, aufgeteilt", inputBytes(*names),
            ok.parts.joinToString(" + ") { "${SizeFormat.exactBytes(it.sizeBytes)} (${it.pageCount} S.)" }, ms)
    }

    @Test
    fun `Aufteilen abgebrochen oder fehlgeschlagen - keine halben Teile bleiben liegen`() = runBlocking {
        val names = arrayOf("foto1_entgelt_exif6.jpg", "kaputt_kein_bild.jpg", "foto3_miete_exif3.jpg")
        val src = Java2dPageSource(names.map { Java2dPageSource.Page(TestDataSet.bytes(it)) })
        val outputs = listOf(tmp.root.resolve("out/a.pdf"), tmp.root.resolve("out/b.pdf"))
        val result = exporter.exportSplit(src, SizeLimit.megabytes(5), listOf(0..0, 1..2), tmp.root.resolve("work"), outputs)
        val failed = result as? ExportResult.Failed ?: throw AssertionError("Erwartet Fehler, war $result")
        assertEquals(ExportError.PageUnreadable(1), failed.error) // Seitennummer bezogen auf alle Seiten
        assertFalse(outputs[0].exists())
        assertFalse(outputs[1].exists())
    }

    @Test
    fun `Seitenformat wie das Foto - Seite ohne Rand im Seitenverhaeltnis des Bildes`() = runBlocking {
        val r = exporter.export(source("foto2_kontoauszug_quer.jpg"), SizeLimit.megabytes(5), tmp.root.resolve("work"),
            tmp.root.resolve("out/fit.pdf"), PageFormat.FIT) as? ExportResult.Success ?: throw AssertionError("Kein Erfolg")
        val (pw, ph) = PdfInspect.pageSizes(r.file)[0]
        val (iw, ih) = r.pagePixels[0]
        assertEquals(iw.toFloat() / ih, pw / ph, 0.002f)
        assertEquals(r.file.length(), r.sizeBytes)
    }

    @Test
    fun `extrem kleines Limit - ehrliche Absage statt unleserlicher PDF`() {
        val names = arrayOf("foto1_entgelt_exif6.jpg", "foto2_kontoauszug_quer.jpg", "foto3_miete_exif3.jpg")
        val start = System.nanoTime()
        val result = run(source(*names), SizeLimit(100_000))
        val ms = (System.nanoTime() - start) / 1_000_000
        val tooLarge = result as? ExportResult.TooLarge ?: throw AssertionError("Erwartet TooLarge, war $result")
        assertTrue(tooLarge.minimumBytes > 95_904)
        assertEquals(null, tooLarge.splitSuggestion)
        assertEquals(0, tooLarge.oversizedPage)
        assertFalse(tmp.root.resolve("out/Unterlagen.pdf").exists())
        assertTrue(tmp.root.resolve("work").listFiles()!!.isEmpty())
        reportLine("3 Fotos → 0,1 MB (extrem klein)", inputBytes(*names),
            "zu groß: mindestens ${SizeFormat.exactBytes(tooLarge.minimumBytes)}, Seite 1 allein zu groß", ms)
    }

    @Test
    fun `beschaedigte Eingabe wird mit Seitennummer gemeldet, nicht uebersprungen`() {
        for (broken in listOf("kaputt_abgeschnitten.jpg", "kaputt_kein_bild.jpg")) {
            val result = run(source("foto2_kontoauszug_quer.jpg", broken, "foto1_entgelt_exif6.jpg"), SizeLimit.megabytes(5))
            assertEquals("bei $broken", ExportResult.Failed(ExportError.PageUnreadable(1)), result)
            assertFalse(tmp.root.resolve("out/Unterlagen.pdf").exists())
        }
    }

    @Test
    fun `Abbruch hinterlaesst keine Dateien, danach klappt ein neuer Versuch`() = runBlocking {
        val work = tmp.root.resolve("work")
        val out = tmp.root.resolve("out/Unterlagen.pdf")
        var job: Job? = null
        val deferred = async(kotlinx.coroutines.Dispatchers.Default) {
            exporter.export(source(*TestDataSet.bildlastig.toTypedArray()), SizeLimit.megabytes(5), work, out) { progress ->
                if (progress.page >= 2) job?.cancel()
            }
        }
        job = deferred
        try {
            deferred.await()
            fail("Hätte abgebrochen werden müssen")
        } catch (expected: CancellationException) {
        }
        assertFalse(out.exists())
        assertTrue("Arbeitsdateien übrig: ${work.list()?.toList()}", work.listFiles()!!.isEmpty())

        val retry = exporter.export(source("foto1_entgelt_exif6.jpg"), SizeLimit.megabytes(5), work, out)
        assertTrue(retry is ExportResult.Success)
        assertTrue(work.listFiles()!!.isEmpty())
    }

    @Test
    fun `wenig Speicherplatz - klare Meldung, danach erneuter Versuch`() = runBlocking {
        val work = tmp.root.resolve("work")
        val out = tmp.root.resolve("out/Unterlagen.pdf")
        // a) schon vor dem Start zu wenig frei
        val full = PdfExporter(PdfInspect.verifier, storage = { 5_000_000 })
        val r1 = full.export(source("foto1_entgelt_exif6.jpg"), SizeLimit.megabytes(5), work, out)
        assertEquals(ExportResult.Failed(ExportError.NotEnoughStorage(5_000_000)), r1)

        // b) Speicher läuft während des Schreibens voll (Schreibfehler + danach wenig frei)
        var calls = 0
        val fillingUp = PdfExporter(PdfInspect.verifier, storage = { if (calls++ == 0) 500_000_000 else 1_000 })
        work.mkdirs()
        val blocker = File(work, "${PdfExporter.WORK_PREFIX}0_0.jpg").apply { mkdirs() } // Schreiben scheitert
        val r2 = fillingUp.export(source("foto1_entgelt_exif6.jpg"), SizeLimit.megabytes(5), work, out)
        assertEquals(ExportResult.Failed(ExportError.NotEnoughStorage(1_000)), r2)
        assertFalse(out.exists())
        blocker.deleteRecursively()

        // c) erneuter Versuch mit Platz
        val r3 = exporter.export(source("foto1_entgelt_exif6.jpg"), SizeLimit.megabytes(5), work, out)
        assertTrue(r3 is ExportResult.Success)
    }

    @Test
    fun `zu wenig Arbeitsspeicher wird gemeldet`() = runBlocking {
        val oom = object : PageImageSource {
            override val pageCount = 2
            override fun open(index: Int, minLongEdgePx: Int): PreparedPage {
                if (index == 1) throw OutOfMemoryError("simuliert")
                return source("foto1_entgelt_exif6.jpg").open(0, minLongEdgePx)
            }
        }
        val r = exporter.export(oom, SizeLimit.megabytes(5), tmp.root.resolve("work"), tmp.root.resolve("out/x.pdf"))
        assertEquals(ExportResult.Failed(ExportError.OutOfMemory(1)), r)
    }

    @Test
    fun `gleicher Dateiname zweimal - zweite Datei ersetzt die erste sauber`() {
        val first = run(source("foto1_entgelt_exif6.jpg"), SizeLimit.megabytes(5)) as ExportResult.Success
        val firstSize = first.sizeBytes
        val second = run(source("foto2_kontoauszug_quer.jpg", "foto3_miete_exif3.jpg"), SizeLimit.megabytes(5)) as ExportResult.Success
        assertEquals(first.file, second.file)
        assertEquals(2, PdfInspect.verifier.countPages(second.file))
        assertTrue(second.sizeBytes != firstSize)
        assertEquals(listOf("Unterlagen.pdf"), tmp.root.resolve("out").list()!!.toList())
    }

    @Test
    fun `transparentes PNG wird weiss, grosses Foto wird begrenzt, Nutzer-Drehung wirkt`() {
        val result = run(source("screenshot_transparent.png", "riesig_50mp.jpg", "foto2_kontoauszug_quer.jpg",
            rotations = mapOf(2 to 90)), SizeLimit.megabytes(5)) as ExportResult.Success
        // PNG: Ecke weiß statt schwarz
        val page1 = PdfInspect.render(result.file, 0, 30f)
        val corner = page1.getRGB(page1.width / 2, page1.height - 10)
        assertTrue("Ecke nicht weiß: %06x".format(corner and 0xFFFFFF), (corner shr 16 and 0xFF) > 240 && (corner and 0xFF) > 240)
        // 50 MP: lange Kante ≤ 3000 px
        val (w, h) = result.pagePixels[1]
        assertTrue(maxOf(w, h) <= QualityLadder.DEFAULT.start.maxLongEdgePx)
        // Querformat um 90° gedreht → jetzt Hochformat-Seite
        val sizes = PdfInspect.pageSizes(result.file)
        assertTrue(sizes[2].second > sizes[2].first)
    }

    @Test
    fun `Qualitaetsstufen fuer Lesbarkeitspruefung exportieren`() {
        // Kein Bestehen/Scheitern: schreibt jede Stufe als JPEG für OCR und Sichtprüfung (tools/lesbarkeit.py).
        val dir = reportFile("stufen").apply { mkdirs() }
        val csv = StringBuilder("stufe;lange_kante;qualitaet;dpi_a4;bytes_foto1;bytes_bildlastig\n")
        val doc = source("foto1_entgelt_exif6.jpg").open(0, 3000)
        File(dir, "foto1_original.jpg").writeBytes(doc.encodeJpeg(10_000, 95))
        val photo = source("bildlastig_01.jpg").open(0, 3000)
        QualityLadder.DEFAULT.levels.forEachIndexed { i, level ->
            val a = doc.encodeJpeg(level.maxLongEdgePx, level.jpegQuality)
            val b = photo.encodeJpeg(level.maxLongEdgePx, level.jpegQuality)
            File(dir, "foto1_stufe$i.jpg").writeBytes(a)
            csv.append("$i;${level.maxLongEdgePx};${level.jpegQuality};${level.approxDpiOnA4};${a.size};${b.size}\n")
        }
        // Zum Vergleich: Einstellungen UNTERHALB der Untergrenze (werden von der App nie verwendet).
        listOf(1700 to 45, 1400 to 40, 1200 to 35, 1000 to 30).forEach { (edge, q) ->
            val a = doc.encodeJpeg(edge, q)
            File(dir, "foto1_unter_${edge}_q$q.jpg").writeBytes(a)
            csv.append("u${edge}_$q;$edge;$q;${Math.round(edge / 11.69)};${a.size};\n")
        }
        doc.close(); photo.close()
        File(dir, "stufen.csv").writeText(csv.toString())
    }

    private fun report(case: String, inputBytes: Long, ok: ExportResult.Success, ms: Long) {
        val levels = ok.pageLevels.joinToString(",")
        reportLine(case, inputBytes, "${SizeFormat.resultLine(ok.sizeBytes, ok.limit, ok.pageCount)} " +
            "(${SizeFormat.exactBytes(ok.sizeBytes)}), Stufen je Seite [$levels], Pixel ${ok.pagePixels.joinToString { "${it.first}×${it.second}" }}", ms)
    }

    private fun reportLine(case: String, inputBytes: Long, outcome: String, ms: Long) {
        synchronized(lines) { lines += "| $case | ${SizeFormat.exactBytes(inputBytes)} | $outcome | ${ms} ms |" }
    }

    companion object {
        private val lines = mutableListOf<String>()
        private val reportDir = File(System.getProperty("export.report.dir") ?: "build/reports/export").apply { mkdirs() }
        fun reportFile(name: String) = File(reportDir, name)

        @JvmStatic @AfterClass
        fun writeReport() {
            if (lines.isEmpty()) return
            val f = reportFile("kern-ergebnisse.md")
            val header = "| Fall | Eingang | Ergebnis | Dauer (JVM) |\n|---|---|---|---|\n"
            f.writeText(header + lines.joinToString("\n") + "\n")
        }

        init {
            // ImageIO-Cache aus, damit Tests nicht in /tmp schreiben
            ImageIO.setUseCache(false)
        }
    }
}
