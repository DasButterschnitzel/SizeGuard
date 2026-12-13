package de.passtinsportal.app.export

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import de.passtinsportal.core.PdfVerifier
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/** Rendert Seiten einer fertigen PDF (für die Vorschau). */
interface PageRenderer : AutoCloseable {
    /** Seite [index] mit langer Kante [longEdgePx] auf weißem Grund. */
    fun render(index: Int, longEdgePx: Int): Bitmap
}

/**
 * Womit die App fertige PDFs prüft und anzeigt. Auf dem Gerät ist das der PDF-Renderer des
 * Systems ([SystemPdfBackend]); Tests unter Robolectric (ohne PdfRenderer) ersetzen ihn.
 */
interface PdfBackend {
    val verifier: PdfVerifier
    fun openRenderer(file: File): PageRenderer
}

object SystemPdfBackend : PdfBackend {
    override val verifier: PdfVerifier get() = PdfRendererVerifier
    override fun openRenderer(file: File): PageRenderer = PdfPageRenderer(file)
}

/**
 * Unabhängige Prüfung der fertigen Datei mit dem PDF-Renderer des Systems:
 * Datei öffnen, Seitenzahl lesen, erste und letzte Seite tatsächlich rendern.
 */
object PdfRendererVerifier : PdfVerifier {
    override fun countPages(file: File): Int =
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
            PdfRenderer(fd).use { renderer ->
                val count = renderer.pageCount
                listOf(0, count - 1).distinct().filter { it >= 0 }.forEach { index ->
                    renderer.openPage(index).use { page ->
                        val bmp = Bitmap.createBitmap(60, 85, Bitmap.Config.ARGB_8888)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp.recycle()
                    }
                }
                count
            }
        }
}

/**
 * Rendert Seiten einer PDF für die Vorschau. Nicht threadsicher – Aufrufe nacheinander
 * (der ViewModel nutzt dafür einen eigenen Ein-Thread-Dispatcher).
 */
class PdfPageRenderer(file: File) : PageRenderer {
    private val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer = PdfRenderer(fd)

    val pageCount: Int get() = renderer.pageCount

    override fun render(index: Int, longEdgePx: Int): Bitmap = renderer.openPage(index).use { page ->
        val scale = longEdgePx.toFloat() / max(page.width, page.height)
        val bmp = Bitmap.createBitmap(
            max(1, (page.width * scale).roundToInt()),
            max(1, (page.height * scale).roundToInt()),
            Bitmap.Config.ARGB_8888,
        )
        bmp.eraseColor(Color.WHITE)
        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        bmp
    }

    override fun close() {
        renderer.close()
        fd.close()
    }
}
