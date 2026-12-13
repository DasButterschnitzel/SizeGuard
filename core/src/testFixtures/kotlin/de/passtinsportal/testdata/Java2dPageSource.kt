package de.passtinsportal.testdata

import de.passtinsportal.core.FileIntegrity
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.IntegrityCheck
import de.passtinsportal.core.PageImageSource
import de.passtinsportal.core.PageReadException
import de.passtinsportal.core.PdfVerifier
import de.passtinsportal.core.PreparedPage
import org.apache.pdfbox.Loader
import org.apache.pdfbox.cos.COSName
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject
import org.apache.pdfbox.rendering.PDFRenderer
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * JVM-Gegenstück zur Android-Bildquelle für Kern-Tests: dekodiert mit ImageIO, wendet EXIF-
 * Ausrichtung und Nutzer-Drehung an, legt Transparenz auf Weiß und kodiert mit ImageIO-JPEG
 * (gleiche IJG-Qualitätsskala wie libjpeg-turbo auf Android).
 */
class Java2dPageSource(private val pages: List<Page>) : PageImageSource {

    class Page(val bytes: ByteArray, val userRotation: Int = 0)

    var openCount = 0
        private set
    var maxOpenAtOnce = 0
        private set
    private var currentlyOpen = 0

    override val pageCount: Int get() = pages.size

    override fun open(index: Int, minLongEdgePx: Int): PreparedPage {
        val page = pages[index]
        val format = ImageFormat.sniff(page.bytes.copyOf(16))
        val integrity = IntegrityCheck.check(format, ByteArrayInputStream(page.bytes))
        if (integrity == FileIntegrity.TRUNCATED || integrity == FileIntegrity.MALFORMED) {
            throw PageReadException(index, PageReadException.Reason.UNREADABLE)
        }
        val decoded = try {
            ImageIO.read(ByteArrayInputStream(page.bytes))
        } catch (e: Exception) {
            throw PageReadException(index, PageReadException.Reason.UNREADABLE, e)
        } ?: throw PageReadException(index, PageReadException.Reason.UNREADABLE)
        val orientation = if (format == ImageFormat.JPEG) TestJpeg.readOrientation(page.bytes) else 1
        val upright = TestJpeg.rotate(TestJpeg.applyOrientation(TestJpeg.toRgbOnWhite(decoded), orientation), page.userRotation)
        openCount++
        currentlyOpen++
        maxOpenAtOnce = max(maxOpenAtOnce, currentlyOpen)
        return object : PreparedPage {
            override val widthPx = upright.width
            override val heightPx = upright.height
            override fun encodeJpeg(maxLongEdgePx: Int, quality: Int): ByteArray =
                TestJpeg.encodeJpeg(scaleToLongEdge(upright, maxLongEdgePx), quality)
            override fun close() { currentlyOpen-- }
        }
    }

    companion object {
        /** Verkleinert hochwertig (schrittweise Halbierung, dann bilinear); vergrößert nie. */
        fun scaleToLongEdge(img: BufferedImage, maxLongEdge: Int): BufferedImage {
            val long = max(img.width, img.height)
            if (long <= maxLongEdge) return img
            val factor = maxLongEdge.toDouble() / long
            val targetW = max(1, (img.width * factor).roundToInt())
            val targetH = max(1, (img.height * factor).roundToInt())
            var cur = img
            while (cur.width / 2 >= targetW && cur.height / 2 >= targetH) cur = resize(cur, cur.width / 2, cur.height / 2)
            return resize(cur, targetW, targetH)
        }

        private fun resize(img: BufferedImage, w: Int, h: Int): BufferedImage {
            val out = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
            val g = out.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
            g.drawImage(img, 0, 0, w, h, null)
            g.dispose()
            return out
        }
    }
}

/** Unabhängige PDF-Prüfung mit Apache PDFBox (nur Tests). */
object PdfInspect {

    val verifier = PdfVerifier { file -> Loader.loadPDF(file).use { it.numberOfPages } }

    data class EmbeddedImage(val page: Int, val width: Int, val height: Int, val filters: List<String>, val encodedLength: Int)

    fun images(file: File): List<EmbeddedImage> = Loader.loadPDF(file).use { doc ->
        doc.pages.flatMapIndexed { index, page ->
            val res = page.resources
            res.xObjectNames.mapNotNull { name ->
                val x = res.getXObject(name) as? PDImageXObject ?: return@mapNotNull null
                val stream = x.cosObject
                val filters = stream.filters?.let { f ->
                    when (f) {
                        is COSName -> listOf(f.name)
                        is org.apache.pdfbox.cos.COSArray -> f.map { (it as COSName).name }
                        else -> emptyList()
                    }
                } ?: emptyList()
                EmbeddedImage(index, x.width, x.height, filters, stream.getInt(COSName.LENGTH))
            }
        }
    }

    fun pageSizes(file: File): List<Pair<Float, Float>> = Loader.loadPDF(file).use { doc ->
        doc.pages.map { it.mediaBox.width to it.mediaBox.height }
    }

    fun render(file: File, page: Int, dpi: Float): BufferedImage = Loader.loadPDF(file).use { doc ->
        PDFRenderer(doc).renderImageWithDPI(page, dpi)
    }

    /** Ob die PDF ein Info-Dictionary oder XMP-Metadaten enthält. */
    fun hasDocumentMetadata(file: File): Boolean = Loader.loadPDF(file).use { doc ->
        doc.documentCatalog.metadata != null ||
            doc.document.trailer.getDictionaryObject(COSName.INFO) != null
    }
}

/** Findet den Schwerpunkt einer Kennfarbe im Bild (für Drehungs-/Reihenfolgeprüfung). */
object MarkerFinder {
    data class Hit(val count: Int, val cx: Double, val cy: Double)

    fun find(img: BufferedImage, marker: java.awt.Color): Hit {
        var n = 0; var sx = 0.0; var sy = 0.0
        val step = max(1, max(img.width, img.height) / 1200)
        for (y in 0 until img.height step step) for (x in 0 until img.width step step) {
            val p = img.getRGB(x, y)
            val r = p shr 16 and 0xFF; val g = p shr 8 and 0xFF; val b = p and 0xFF
            if (matches(r, g, b, marker)) { n++; sx += x; sy += y }
        }
        return if (n == 0) Hit(0, -1.0, -1.0) else Hit(n, sx / n / img.width, sy / n / img.height)
    }

    /** Welche der Kennfarben am häufigsten vorkommt (Index), oder -1. */
    fun dominantMarker(img: BufferedImage): Int {
        val counts = SyntheticDocuments.MARKER_COLORS.map { find(img, it).count }
        val best = counts.indices.maxBy { counts[it] }
        return if (counts[best] > 20) best else -1
    }

    private fun matches(r: Int, g: Int, b: Int, m: java.awt.Color): Boolean {
        val dr = r - m.red; val dg = g - m.green; val db = b - m.blue
        return dr * dr + dg * dg + db * db < 55 * 55
    }
}
