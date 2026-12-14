package de.passtinsportal.core

import de.passtinsportal.testdata.Java2dPageSource
import de.passtinsportal.testdata.SyntheticDocuments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Polygon
import java.awt.RenderingHints
import java.awt.geom.AffineTransform
import java.awt.geom.Point2D
import java.awt.image.BufferedImage
import kotlin.math.abs
import kotlin.random.Random

/** Viereck-Mathematik und automatische Papiererkennung (ohne Android, auf synthetischen Bildern). */
class ZuschnittTest {

    @Test
    fun `viermal drehen ergibt wieder dasselbe Viereck, Ecken bleiben in Reihenfolge`() {
        val q = Quad.of(0.1, 0.05, 0.92, 0.12, 0.88, 0.95, 0.04, 0.9)
        var r = q
        repeat(4) { r = r.rotatedClockwise(); assertTrue(r.isValid()) }
        q.points.zip(r.points).forEach { (a, b) -> assertEquals(a.x, b.x, 1e-9); assertEquals(a.y, b.y, 1e-9) }
        // Eine Drehung: die frühere linke untere Ecke liegt jetzt oben links.
        val once = q.rotatedClockwise()
        assertEquals(1 - 0.9, once.points[0].x, 1e-9)
        assertEquals(0.04, once.points[0].y, 1e-9)
    }

    @Test
    fun `ueberkreuzte oder winzige Vierecke sind ungueltig, ganzes Bild wird erkannt`() {
        assertTrue(Quad.FULL.isValid())
        assertTrue(Quad.FULL.isFull())
        assertFalse(Quad.of(0.0, 0.0, 1.0, 1.0, 1.0, 0.0, 0.0, 1.0).isValid()) // überkreuzt
        assertFalse(Quad.of(0.0, 0.0, 0.0, 1.0, 1.0, 1.0, 1.0, 0.0).isValid()) // falsch herum
        assertFalse(Quad.of(0.5, 0.5, 0.55, 0.5, 0.55, 0.55, 0.5, 0.55).isValid()) // 0,25 % des Bildes
        assertNull(Quad.fromList(listOf(0.0, 0.0, 1.0)))
        assertEquals(Quad.FULL, Quad.fromList(Quad.FULL.toList()))
        val shuffled = listOf(Quad.Point(0.9, 0.9), Quad.Point(0.1, 0.1), Quad.Point(0.1, 0.85), Quad.Point(0.95, 0.12))
        val ordered = Quad.ordered(shuffled)
        assertEquals(listOf(Quad.Point(0.1, 0.1), Quad.Point(0.95, 0.12), Quad.Point(0.9, 0.9), Quad.Point(0.1, 0.85)), ordered.points)
    }

    @Test
    fun `Ausgabegroesse folgt den laengeren Kanten`() {
        val q = Quad.of(0.1, 0.1, 0.9, 0.1, 0.8, 0.9, 0.2, 0.9)
        assertEquals(1600 to 1612, q.outputSize(2000, 2000)) // linke Kante: 200 px quer, 1600 px hoch
        assertEquals(3024 to 4032, Quad.FULL.outputSize(3024, 4032))
    }

    // ---------- Erkennung ----------

    private fun luma(img: BufferedImage): Triple<IntArray, Int, Int> {
        val small = Java2dPageSource.scaleToLongEdge(img, 320)
        val px = small.getRGB(0, 0, small.width, small.height, null, 0, small.width)
        return Triple(DocumentDetector.luma(px), small.width, small.height)
    }

    /** Blatt als beliebiges Viereck auf Holz, mit Textzeilen, Schatten, Lichtverlauf und Rauschen. */
    private fun paperOnDesk(w: Int, h: Int, corners: List<Pair<Double, Double>>, seed: Int): BufferedImage {
        val rnd = Random(seed)
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(112, 86, 60); g.fillRect(0, 0, w, h)
        val poly = Polygon(corners.map { (it.first * w).toInt() }.toIntArray(), corners.map { (it.second * h).toInt() }.toIntArray(), 4)
        g.color = Color(40, 30, 20); g.translate(14, 18); g.fillPolygon(poly); g.translate(-14, -18)
        g.color = Color(238, 236, 230); g.fillPolygon(poly)
        g.clip = poly
        g.color = Color(30, 30, 30); g.stroke = BasicStroke(h / 160f)
        var y = poly.bounds.y + h / 12
        while (y < poly.bounds.y + poly.bounds.height - h / 14) {
            g.drawLine(poly.bounds.x + w / 10, y, poly.bounds.x + poly.bounds.width * (6 + rnd.nextInt(4)) / 10, y)
            y += h / 30
        }
        g.dispose()
        for (yy in 0 until h step 2) for (xx in 0 until w step 2) {
            val p = img.getRGB(xx, yy)
            val light = 0.82 + 0.2 * xx / w
            val n = rnd.nextInt(17) - 8
            fun c(v: Int) = ((v * light).toInt() + n).coerceIn(0, 255)
            img.setRGB(xx, yy, (c(p shr 16 and 0xFF) shl 16) or (c(p shr 8 and 0xFF) shl 8) or c(p and 0xFF))
        }
        return img
    }

    private fun assertNear(expected: List<Pair<Double, Double>>, actual: Quad, tolerance: Double) {
        expected.zip(actual.points).forEachIndexed { i, (e, a) ->
            assertTrue("Ecke $i: erwartet $e, erkannt (${a.x}, ${a.y})", abs(e.first - a.x) <= tolerance && abs(e.second - a.y) <= tolerance)
        }
    }

    @Test
    fun `schraeg fotografiertes Blatt - alle vier Ecken werden gefunden`() {
        val corners = listOf(0.18 to 0.10, 0.86 to 0.16, 0.93 to 0.90, 0.08 to 0.84)
        val (l, w, h) = luma(paperOnDesk(1500, 2000, corners, 7))
        val quad = DocumentDetector.detect(l, w, h)
        assertNotNull("Blatt nicht erkannt", quad)
        assertNear(corners, quad!!, 0.02)
    }

    @Test
    fun `synthetisches Handyfoto aus dem Testdatensatz - Blatt mit Schraeglage erkannt`() {
        val doc = SyntheticDocuments.document(SyntheticDocuments.Kind.ENTGELT, 7)
        val w = 1512; val h = 2016; val tilt = 3.0; val fill = 0.86
        val photo = SyntheticDocuments.photograph(doc, w, h, seed = 77, tiltDegrees = tilt, fill = fill)
        val scale = minOf(w * fill / doc.width, h * fill / doc.height)
        val tx = AffineTransform().apply {
            translate(w / 2.0, h / 2.0); rotate(Math.toRadians(tilt)); scale(scale, scale); translate(-doc.width / 2.0, -doc.height / 2.0)
        }
        val expected = listOf(0.0 to 0.0, doc.width.toDouble() to 0.0, doc.width.toDouble() to doc.height.toDouble(), 0.0 to doc.height.toDouble())
            .map { (x, y) -> tx.transform(Point2D.Double(x, y), null).let { it.x / w to it.y / h } }
        val (l, sw, sh) = luma(photo)
        val quad = DocumentDetector.detect(l, sw, sh)
        assertNotNull("Blatt nicht erkannt", quad)
        assertNear(expected, quad!!, 0.02)
    }

    @Test
    fun `kein Blatt erkennbar - Bildschirmfoto, Farbfoto, Papier fuellt alles`() {
        val (l1, w1, h1) = luma(SyntheticDocuments.transparentScreenshot(1080, 2400, 5).let { src ->
            BufferedImage(src.width, src.height, BufferedImage.TYPE_INT_RGB).also { out ->
                val g = out.createGraphics(); g.color = Color.WHITE; g.fillRect(0, 0, out.width, out.height); g.drawImage(src, 0, 0, null); g.dispose()
            }
        })
        assertNull(DocumentDetector.detect(l1, w1, h1))
        val (l2, w2, h2) = luma(SyntheticDocuments.colorPhoto(1600, 1200, seed = 3, pageNumber = 1))
        assertNull(DocumentDetector.detect(l2, w2, h2))
        val (l3, w3, h3) = luma(paperOnDesk(1200, 1600, listOf(0.0 to 0.0, 1.0 to 0.0, 1.0 to 1.0, 0.0 to 1.0), 9))
        assertNull(DocumentDetector.detect(l3, w3, h3))
    }
}
