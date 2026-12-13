package de.passtinsportal.testdata

import java.awt.AlphaComposite
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import java.awt.image.ConvolveOp
import java.awt.image.Kernel
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Synthetische Testdokumente – ausdrücklich KEINE echten Ausweise, Bewerbungen oder Abrechnungen.
 * Alle Namen, Nummern und Beträge sind erfunden und als „MUSTER" gekennzeichnet.
 *
 * Jedes Dokument trägt eine farbige Eckmarke oben links (Farbe = Seitenkennung), damit Tests
 * Reihenfolge und Drehung im fertigen PDF automatisch prüfen können.
 */
object SyntheticDocuments {

    /** A4 bei 300 dpi. */
    const val A4_W = 2480
    const val A4_H = 3508
    private const val DPI = 300.0

    /** Kennfarben für Seiten 1, 2, 3 … (gut unterscheidbar, auch nach JPEG-Kompression). */
    val MARKER_COLORS = listOf(
        Color(220, 20, 20),   // rot
        Color(20, 160, 40),   // grün
        Color(20, 60, 220),   // blau
        Color(230, 140, 0),   // orange
        Color(150, 30, 170),  // violett
    )

    /** Feste Kleingedruckt-Zeilen je Schriftgröße – Grundlage für die OCR-Lesbarkeitsprüfung. */
    val SMALL_PRINT: Map<Int, String> = linkedMapOf(
        6 to "Hinweis 6 pt: Abschlag 1.482,17 EUR fällig am 15.03.2027, Vertragsnummer 48213-77, Zählernummer 5590412.",
        7 to "Hinweis 7 pt: Steuer-ID 00 000 000 000 (Muster), Freibetrag 2.316,00 EUR, Bescheid vom 04.11.2026.",
        8 to "Hinweis 8 pt: Miete 845,00 EUR zuzüglich Nebenkosten 212,50 EUR, Kaution 2.535,00 EUR, Wohnung 3. OG links.",
        10 to "Hinweis 10 pt: Bitte reichen Sie alle Unterlagen vollständig bis zum 31.01.2027 ein.",
    )

    enum class Kind(val title: String) {
        ENTGELT("Entgeltabrechnung Oktober 2026"),
        KONTOAUSZUG("Kontoauszug Nr. 11/2026"),
        MIETE("Mietbescheinigung"),
    }

    private fun pt(points: Double) = (points / 72.0 * DPI).toInt()

    private fun font(points: Double, bold: Boolean = false) =
        Font("DejaVu Sans", if (bold) Font.BOLD else Font.PLAIN, pt(points))

    private fun Graphics2D.smooth() {
        setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
    }

    /**
     * Rendert ein Dokument im Hochformat (oder [landscape]) bei 300 dpi.
     * @param pageNumber 1-basiert, bestimmt Eckmarke und große Seitenbeschriftung
     */
    fun document(kind: Kind, pageNumber: Int, landscape: Boolean = false, seed: Int = pageNumber): BufferedImage {
        val w = if (landscape) A4_H else A4_W
        val h = if (landscape) A4_W else A4_H
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.smooth()
        g.color = Color(252, 251, 247)
        g.fillRect(0, 0, w, h)
        val rnd = Random(seed)
        val left = pt(54.0)
        var y = pt(60.0)

        // Eckmarke: Kennfarbe der Seite, oben links.
        g.color = MARKER_COLORS[(pageNumber - 1) % MARKER_COLORS.size]
        g.fillRect(left, y - pt(10.0), pt(40.0), pt(40.0))

        g.color = Color(30, 30, 30)
        g.font = font(11.0, bold = true)
        g.drawString("MUSTER – synthetisches Testdokument, keine echten Daten", left + pt(52.0), y + pt(4.0))
        g.font = font(22.0, bold = true)
        g.drawString("SEITE $pageNumber", w - pt(54.0) - g.fontMetrics.stringWidth("SEITE $pageNumber"), y + pt(8.0))
        y += pt(56.0)

        g.font = font(18.0, bold = true)
        g.drawString(kind.title, left, y)
        y += pt(24.0)
        g.font = font(9.5)
        listOf(
            "Musterfirma Beispiel GmbH · Beispielstraße 1 · 12345 Musterstadt",
            "Erika Beispiel · Testweg 7 · 54321 Probehausen",
            "Personalnummer 000${100 + seed} · Abrechnungszeitraum 01.10.2026 – 31.10.2026",
        ).forEach { g.drawString(it, left, y); y += pt(14.0) }
        y += pt(10.0)

        // Tabelle mit feinen Linien (0,25 pt ≈ 1 Pixel bei 300 dpi) und Zahlen.
        val cols = if (landscape) listOf("Datum", "Buchungstext", "Verwendungszweck", "Wert", "Soll", "Haben", "Saldo")
        else listOf("Lohnart", "Bezeichnung", "Menge", "Faktor", "Betrag EUR")
        val tableW = w - 2 * left
        val colW = tableW / cols.size
        val rowH = pt(15.0)
        val rows = if (landscape) 18 else 16
        g.color = Color(225, 235, 248)
        g.fillRect(left, y, tableW, rowH)
        g.color = Color(20, 20, 20)
        g.font = font(8.5, bold = true)
        cols.forEachIndexed { i, c -> g.drawString(c, left + i * colW + pt(3.0), y + rowH - pt(4.0)) }
        g.font = font(8.0)
        g.stroke = BasicStroke(pt(0.25).toFloat().coerceAtLeast(1f))
        for (r in 1..rows) {
            val ry = y + r * rowH
            if (r % 2 == 0) {
                g.color = Color(246, 246, 246); g.fillRect(left, ry, tableW, rowH)
            }
            g.color = Color(20, 20, 20)
            cols.indices.forEach { i ->
                val text = when (i) {
                    0 -> if (landscape) "%02d.10.2026".format(r) else "%04d".format(1000 + rnd.nextInt(8999))
                    1 -> listOf("Grundgehalt", "Zuschlag", "Fahrtkosten", "Abschlag", "Gutschrift", "Lastschrift", "Dauerauftrag").random(rnd)
                    2 -> if (landscape) "Ref. ${rnd.nextInt(100000, 999999)}" else "%d,%02d".format(rnd.nextInt(1, 200), rnd.nextInt(100))
                    else -> "%d.%03d,%02d".format(rnd.nextInt(0, 9), rnd.nextInt(1000), rnd.nextInt(100))
                }
                g.drawString(text, left + i * colW + pt(3.0), ry + rowH - pt(4.0))
            }
        }
        g.color = Color(60, 60, 60)
        for (r in 0..rows + 1) g.drawLine(left, y + r * rowH, left + tableW, y + r * rowH)
        for (c in 0..cols.size) g.drawLine(left + c * colW, y, left + c * colW, y + (rows + 1) * rowH)
        y += (rows + 1) * rowH + pt(22.0)

        // Kleingedrucktes in 6/7/8/10 pt.
        g.color = Color(25, 25, 25)
        SMALL_PRINT.forEach { (size, text) ->
            g.font = font(size.toDouble())
            g.drawString(text, left, y)
            y += pt(size * 1.8)
        }
        // Kontrastarme Schrift (hellgrau).
        g.color = Color(165, 165, 165)
        g.font = font(8.0)
        g.drawString("Kontrastarm 8 pt: Seite gedruckt am 05.11.2026 um 14:32 Uhr, Vorgang 7731-AB-2026.", left, y)
        y += pt(16.0)
        g.color = Color(120, 150, 200)
        g.drawString("Blauer Vermerk: geprüft, Sachbearbeitung Team 4, Durchwahl 0000-123.", left, y)
        y += pt(24.0)

        // Fließtext füllt den Rest.
        g.color = Color(35, 35, 35)
        g.font = font(9.5)
        val words = ("Die Angaben in diesem Beispieldokument sind frei erfunden und dienen ausschließlich " +
            "dem Test der Bildkompression. Kleine Ziffern wie 0, 8, 6 und 9 sowie Umlaute ä ö ü ß müssen nach " +
            "der Verarbeitung noch eindeutig lesbar sein.").split(" ")
        val lineWidth = w - 2 * left
        while (y < h - pt(70.0)) {
            val line = StringBuilder()
            while (true) {
                val next = words.random(rnd)
                if (g.fontMetrics.stringWidth("$line $next") > lineWidth) break
                if (line.isNotEmpty()) line.append(' ')
                line.append(next)
            }
            g.drawString(line.toString(), left, y)
            y += pt(13.5)
        }
        g.font = font(7.0)
        g.color = Color(90, 90, 90)
        g.drawString("Seite $pageNumber – Fußzeile 7 pt – Musterfirma Beispiel GmbH – Amtsgericht Musterstadt HRB 00000", left, h - pt(36.0))
        g.dispose()
        return img
    }

    /**
     * Simuliert ein Handyfoto eines Dokuments: Schreibtisch-Hintergrund, leichte Schräglage,
     * Lichtverlauf, Sensorrauschen, leichte Unschärfe. Ergebnis ist das AUFRECHTE Bild.
     */
    fun photograph(doc: BufferedImage, width: Int, height: Int, seed: Int, tiltDegrees: Double = 1.8, fill: Double = 0.86): BufferedImage {
        val rnd = Random(seed)
        val out = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val g = out.createGraphics()
        g.smooth()
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
        g.color = Color(118, 92, 66)
        g.fillRect(0, 0, width, height)
        repeat(40) {
            g.color = Color(100 + rnd.nextInt(50), 75 + rnd.nextInt(35), 50 + rnd.nextInt(30), 60)
            val y = rnd.nextInt(height)
            g.fillRect(0, y, width, 4 + rnd.nextInt(30))
        }
        val scale = min(width * fill / doc.width, height * fill / doc.height)
        val tx = AffineTransform()
        tx.translate(width / 2.0, height / 2.0)
        tx.rotate(Math.toRadians(tiltDegrees))
        tx.scale(scale, scale)
        tx.translate(-doc.width / 2.0, -doc.height / 2.0)
        // Schatten
        g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f)
        g.color = Color.BLACK
        val shadow = AffineTransform(tx).apply { preConcatenate(AffineTransform.getTranslateInstance(18.0, 22.0)) }
        g.fill(shadow.createTransformedShape(java.awt.Rectangle(0, 0, doc.width, doc.height)))
        g.composite = AlphaComposite.SrcOver
        g.drawImage(doc, tx, null)
        g.dispose()

        // Lichtverlauf + Rauschen
        val px = IntArray(width)
        var state = seed.toLong() * 6364136223846793005L + 1442695040888963407L
        for (y in 0 until height) {
            out.getRGB(0, y, width, 1, px, 0, width)
            for (x in 0 until width) {
                val light = 0.80 + 0.22 * (x.toDouble() / width) + 0.06 * (y.toDouble() / height)
                state = state xor (state shl 13); state = state xor (state ushr 7); state = state xor (state shl 17)
                val noise = ((state ushr 40).toInt() and 0xF) - 8
                val p = px[x]
                val r = clamp(((p shr 16 and 0xFF) * light).toInt() + noise)
                val gg = clamp(((p shr 8 and 0xFF) * light).toInt() + noise)
                val b = clamp(((p and 0xFF) * light * 0.97).toInt() + noise)
                px[x] = (r shl 16) or (gg shl 8) or b
            }
            out.setRGB(0, y, width, 1, px, 0, width)
        }
        return blur(out)
    }

    /** Bildlastige Seite: Farbfoto-artiger Inhalt mit viel Detail (schwer zu komprimieren). */
    fun colorPhoto(width: Int, height: Int, seed: Int, pageNumber: Int): BufferedImage {
        val rnd = Random(seed)
        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.smooth()
        g.paint = java.awt.GradientPaint(0f, 0f, Color(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256)),
            width.toFloat(), height.toFloat(), Color(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256)))
        g.fillRect(0, 0, width, height)
        repeat(900) {
            g.color = Color(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256), 70 + rnd.nextInt(150))
            val r = 10 + rnd.nextInt(max(20, width / 10))
            g.fillOval(rnd.nextInt(width) - r, rnd.nextInt(height) - r, 2 * r, 2 * r)
        }
        // Kennmarke + Seitenzahl (für Reihenfolge-/Drehungsprüfung)
        g.color = Color.WHITE
        g.fillRect(width / 30 - 10, height / 30 - 10, width / 8 + 20, width / 8 + 20)
        g.color = MARKER_COLORS[(pageNumber - 1) % MARKER_COLORS.size]
        g.fillRect(width / 30, height / 30, width / 8, width / 8)
        g.color = Color.WHITE
        g.font = Font("DejaVu Sans", Font.BOLD, height / 14)
        g.drawString("FOTO $pageNumber", width / 2 - g.fontMetrics.stringWidth("FOTO $pageNumber") / 2, height / 2)
        g.dispose()
        // starkes, feines Rauschen = viele Details
        val px = IntArray(width)
        var state = seed.toLong() * 2862933555777941757L + 3037000493L
        for (y in 0 until height) {
            img.getRGB(0, y, width, 1, px, 0, width)
            for (x in 0 until width) {
                state = state xor (state shl 13); state = state xor (state ushr 7); state = state xor (state shl 17)
                val n = ((state ushr 35).toInt() and 0x3F) - 32
                val p = px[x]
                px[x] = (clamp((p shr 16 and 0xFF) + n) shl 16) or (clamp((p shr 8 and 0xFF) + n / 2) shl 8) or clamp((p and 0xFF) - n / 2)
            }
            img.setRGB(0, y, width, 1, px, 0, width)
        }
        return img
    }

    /** PNG-Bildschirmfoto mit transparentem Hintergrund (muss im PDF weiß werden, nicht schwarz). */
    fun transparentScreenshot(width: Int, height: Int, pageNumber: Int): BufferedImage {
        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        g.smooth()
        g.color = MARKER_COLORS[(pageNumber - 1) % MARKER_COLORS.size]
        g.fillRect(width / 20, height / 40, width / 8, width / 8)
        g.color = Color(20, 20, 20)
        g.font = Font("DejaVu Sans", Font.PLAIN, width / 40)
        var y = height / 6
        listOf("MUSTER – Bildschirmfoto mit transparentem Hintergrund", "Bestätigung Online-Antrag (Beispiel)",
            "Vorgangsnummer 2026-000-0000", "Eingang: 12.11.2026, 09:41 Uhr").forEach {
            g.drawString(it, width / 20, y); y += width / 25
        }
        g.dispose()
        return img
    }

    private fun clamp(v: Int) = if (v < 0) 0 else if (v > 255) 255 else v

    private fun blur(img: BufferedImage): BufferedImage {
        val k = floatArrayOf(0.05f, 0.1f, 0.05f, 0.1f, 0.4f, 0.1f, 0.05f, 0.1f, 0.05f)
        val dst = BufferedImage(img.width, img.height, BufferedImage.TYPE_INT_RGB)
        ConvolveOp(Kernel(3, 3, k), ConvolveOp.EDGE_NO_OP, null).filter(img, dst)
        return dst
    }
}
