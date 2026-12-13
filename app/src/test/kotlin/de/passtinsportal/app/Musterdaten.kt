package de.passtinsportal.app

import android.graphics.Bitmap
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.data.SavedPdf
import de.passtinsportal.app.export.AndroidPageSource
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.PageInput
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.PdfExporter
import de.passtinsportal.core.SizeLimit
import de.passtinsportal.testdata.PdfInspect
import de.passtinsportal.testdata.TestDataSet
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.RandomAccessFile

/**
 * Gemeinsame synthetische Musterdaten für Store-Motive und Werbe-Rohbildschirme (alle Sprachen).
 * Nur Musterdokumente aus [TestDataSet], keine echten Unterlagen.
 */
internal object Musterdaten {

    /** Die sieben Testfotos als Entwurfsseiten mit echten Miniaturen (Android-Dekodierung inkl. EXIF). */
    fun siebenSeiten(): Pair<List<DraftPage>, Map<String, Bitmap>> {
        val pages = mutableListOf<DraftPage>()
        val thumbs = mutableMapOf<String, Bitmap>()
        TestDataSet.sieben.forEachIndexed { i, name ->
            val file = TestDataSet.file(name)
            val info = BitmapLoader.info(file)!!
            pages += DraftPage("s$i", name, "IMG_2026120${i + 1}_0915${i}2.jpg", 0, ImageFormat.JPEG, info.uprightWidth, info.uprightHeight)
            thumbs["s$i"] = BitmapLoader.loadUpright(file, 0, 480, 64L shl 20)!!
        }
        return pages to thumbs
    }

    /** Echter Export der sieben Fotos unter 5 MB (Android-Kodierung, Prüfung mit PDFBox). */
    fun siebenExportieren(root: File, fileName: String): ExportResult.Success = runBlocking {
        val inputs = TestDataSet.sieben.map { PageInput(TestDataSet.file(it).copyTo(File(root, it), overwrite = true), 0) }
        val result = PdfExporter(PdfInspect.verifier).export(
            AndroidPageSource(inputs), SizeLimit.megabytes(5), File(root, "arbeit"), File(root, "export/$fileName"),
        )
        result as ExportResult.Success
    }

    /**
     * Drei Einträge für „Meine PDFs": der erste mit der Größe des echten Exports (4.731.531 Bytes, 7 Seiten),
     * die anderen beiden Platzhalter. Vorschaubilder sind echte Testfotos.
     */
    fun ablage(root: File, names: List<String>): Pair<List<SavedPdf>, Map<String, Bitmap>> {
        require(names.size == 3)
        val (_, thumbs) = siebenSeiten()
        val base = 1_797_099_420_000L // 12.12.2026, 18:17 (UTC, Zeitzone unter Robolectric)
        fun entry(id: String, name: String, bytes: Long, pages: Int, limitMb: Int, minutesAgo: Long): SavedPdf {
            val file = File(root, "$id/$name").apply { parentFile!!.mkdirs() }
            RandomAccessFile(file, "rw").use { it.setLength(bytes) }
            return SavedPdf(id, file, pages, SizeLimit.megabytes(limitMb).limitBytes, base - minutesAgo * 60_000)
        }
        val entries = listOf(
            entry("a", names[0], 4_731_531, 7, 5, 12),
            entry("b", names[1], 1_873_210, 3, 2, 60 * 26),
            entry("c", names[2], 812_904, 2, 5, 60 * 24 * 6),
        )
        // Vorschaubild passend zum Namen: Mietbescheinigung, Entgeltabrechnung, Kontoauszug (quer)
        val pics = mapOf("a" to thumbs["s2"]!!, "b" to thumbs["s0"]!!, "c" to thumbs["s1"]!!)
        return entries to pics
    }

    val ablageDe = listOf("Unterlagen Wohnung.pdf", "Gehaltsnachweise.pdf", "Kontoauszüge Mai.pdf")
    val ablageEn = listOf("Lease documents.pdf", "Payslips.pdf", "Bank statements May.pdf")
}
