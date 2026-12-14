package de.passtinsportal.app.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.PdfBackend
import de.passtinsportal.core.ImageFormat
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Übernimmt die Seiten einer vorhandenen PDF in den Entwurf, etwa um eine zu große PDF unter das
 * Limit zu bringen oder eine fertige PDF um Seiten zu ergänzen.
 *
 * Jede Seite wird mit dem PDF-Renderer als Bild gezeichnet (lange Kante [RENDER_EDGE], so viel wie die
 * erste Qualitätsstufe des Exports nutzt) und als JPEG in den Entwurfsordner gelegt. Danach gilt sie wie
 * ein Foto. Text bleibt lesbar, lässt sich in der neuen PDF aber nicht mehr markieren oder durchsuchen.
 * Die Original-PDF wird nur gelesen; eine Arbeitskopie im Cache wird sofort wieder gelöscht.
 */
class PdfImporter(
    private val resolver: ContentResolver,
    private val files: AppFiles,
    private val backend: PdfBackend,
    private val thumbnails: Thumbnails? = null,
) {

    /** Liest die PDF hinter [uri]. [pageName] bildet den Anzeigenamen einer Seite (Dateiname, Seitennummer). */
    fun import(uri: Uri, pageName: (String, Int) -> String): ImportResult {
        val name = displayName(uri) ?: uri.lastPathSegment ?: "PDF"
        files.workDir.mkdirs()
        val copy = File(files.workDir, "import-${UUID.randomUUID()}.pdf")
        try {
            val input = resolver.openInputStream(uri) ?: return problem(name, ImportProblem.Reason.IO)
            input.use { inp ->
                copy.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val n = inp.read(buf)
                        if (n < 0) break
                        total += n
                        if (total > MAX_FILE_BYTES) {
                            out.close(); copy.delete()
                            return problem(name, ImportProblem.Reason.TOO_BIG)
                        }
                        out.write(buf, 0, n)
                    }
                }
            }
            return importFile(copy, name, pageName)
        } catch (e: IOException) {
            return problem(name, ImportProblem.Reason.IO)
        } catch (e: SecurityException) {
            return problem(name, ImportProblem.Reason.IO)
        } finally {
            copy.delete()
        }
    }

    /** Liest eine PDF, die schon als Datei vorliegt (etwa aus „Meine PDFs"). */
    fun importFile(file: File, name: String, pageName: (String, Int) -> String): ImportResult {
        if (!isPdf(file)) return problem(name, ImportProblem.Reason.UNREADABLE)
        val renderer = try {
            backend.openRenderer(file)
        } catch (e: SecurityException) {
            return problem(name, ImportProblem.Reason.PDF_PROTECTED)
        } catch (e: Exception) {
            return problem(name, ImportProblem.Reason.DAMAGED)
        }
        files.draftDir.mkdirs()
        val pages = mutableListOf<DraftPage>()
        val written = mutableListOf<File>()
        try {
            renderer.use { r ->
                val count = r.pageCount
                if (count <= 0) return problem(name, ImportProblem.Reason.DAMAGED)
                if (count > MAX_PAGES) return problem(name, ImportProblem.Reason.PDF_TOO_MANY_PAGES)
                for (i in 0 until count) {
                    val bmp = try {
                        r.render(i, RENDER_EDGE)
                    } catch (e: OutOfMemoryError) {
                        r.render(i, FALLBACK_EDGE)
                    }
                    val id = UUID.randomUUID().toString()
                    val fileName = "$id.jpeg"
                    val target = files.draftFile(fileName)
                    written += target
                    target.outputStream().buffered().use { out ->
                        check(bmp.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) { "JPEG-Kodierung fehlgeschlagen" }
                    }
                    thumbnails?.put(id, 0, thumbnailOf(bmp))
                    pages += DraftPage(
                        id = id,
                        fileName = fileName,
                        displayName = pageName(name, i + 1),
                        rotation = 0,
                        format = ImageFormat.JPEG,
                        uprightWidth = bmp.width,
                        uprightHeight = bmp.height,
                    )
                    bmp.recycle()
                }
            }
        } catch (e: Exception) {
            written.forEach { it.delete() }
            return problem(name, ImportProblem.Reason.DAMAGED)
        } catch (e: OutOfMemoryError) {
            written.forEach { it.delete() }
            return problem(name, ImportProblem.Reason.TOO_BIG)
        }
        return ImportResult(pages, emptyList())
    }

    private fun thumbnailOf(bmp: Bitmap): Bitmap {
        val f = Thumbnails.LONG_EDGE.toDouble() / max(bmp.width, bmp.height)
        if (f >= 1.0) return bmp.copy(Bitmap.Config.ARGB_8888, false)
        return BitmapLoader.scaleHighQuality(bmp, max(1, (bmp.width * f).roundToInt()), max(1, (bmp.height * f).roundToInt()))
    }

    private fun problem(name: String, reason: ImportProblem.Reason) = ImportResult(emptyList(), listOf(ImportProblem(name, reason)))

    private fun displayName(uri: Uri): String? = try {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    } catch (e: Exception) {
        null
    }

    companion object {
        /** Lange Kante der gezeichneten Seite: wie die erste Qualitätsstufe des Exports (≈ 257 dpi auf A4). */
        const val RENDER_EDGE = 3000
        const val FALLBACK_EDGE = 2000
        const val JPEG_QUALITY = 92
        const val MAX_PAGES = 100
        const val MAX_FILE_BYTES = 200L * 1_000_000

        /** PDF-Dateien beginnen mit „%PDF-" (vor dem Kopf darf laut Norm etwas Müll stehen, hier bis 1 KB). */
        fun isPdf(head: ByteArray): Boolean {
            val text = String(head, Charsets.ISO_8859_1)
            return text.indexOf("%PDF-").let { it in 0..1024 }
        }

        fun isPdf(file: File): Boolean = try {
            file.inputStream().use { input ->
                val head = ByteArray(1100)
                val n = input.read(head)
                n > 0 && isPdf(head.copyOf(n))
            }
        } catch (e: IOException) {
            false
        }
    }
}
