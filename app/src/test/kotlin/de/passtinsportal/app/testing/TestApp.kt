package de.passtinsportal.app.testing

import android.graphics.Bitmap
import de.passtinsportal.app.PasstInsPortalApp
import de.passtinsportal.app.export.PageRenderer
import de.passtinsportal.app.export.PdfBackend
import de.passtinsportal.core.PdfVerifier
import de.passtinsportal.testdata.PdfInspect
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.rendering.PDFRenderer
import java.io.File
import kotlin.math.max

/**
 * Robolectric hat keinen System-PdfRenderer. Für UI-Tests prüft und rendert PDFBox die fertige
 * Datei – unabhängig vom eigenen PDF-Schreiber, also weiterhin eine echte Gegenprüfung.
 */
object PdfBoxBackend : PdfBackend {
    override val verifier: PdfVerifier get() = PdfInspect.verifier

    override fun openRenderer(file: File): PageRenderer = object : PageRenderer {
        // Wie der System-Renderer: Passwortschutz meldet sich als SecurityException.
        private val doc: PDDocument = try {
            Loader.loadPDF(file)
        } catch (e: org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException) {
            throw SecurityException("Passwort erforderlich", e)
        }
        private val renderer = PDFRenderer(doc)

        override val pageCount: Int get() = doc.numberOfPages

        override fun render(index: Int, longEdgePx: Int): Bitmap {
            val box = doc.getPage(index).mediaBox
            val scale = longEdgePx / max(box.width, box.height)
            val img = renderer.renderImage(index, scale)
            val px = IntArray(img.width * img.height)
            img.getRGB(0, 0, img.width, img.height, px, 0, img.width)
            return Bitmap.createBitmap(px, img.width, img.height, Bitmap.Config.ARGB_8888)
        }

        override fun close() = doc.close()
    }
}

class TestApp : PasstInsPortalApp() {
    override val pdfBackend: PdfBackend get() = PdfBoxBackend
}
