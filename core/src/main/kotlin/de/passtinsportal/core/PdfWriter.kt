package de.passtinsportal.core

import java.io.File
import java.io.OutputStream

/** Ein fertig kodiertes JPEG, das unverändert (DCTDecode) in die PDF übernommen wird. */
interface JpegImage {
    val width: Int
    val height: Int
    val components: Int
    val length: Long
    fun writeTo(out: OutputStream)
}

class JpegFile(val file: File, info: JpegInfo) : JpegImage {
    override val width = info.width
    override val height = info.height
    override val components = info.components
    override val length: Long = file.length()
    override fun writeTo(out: OutputStream) {
        file.inputStream().use { it.copyTo(out, 64 * 1024) }
    }
}

class JpegBytes(val bytes: ByteArray) : JpegImage {
    private val info = JpegInfo.parse(bytes)
    override val width = info.width
    override val height = info.height
    override val components = info.components
    override val length: Long = bytes.size.toLong()
    override fun writeTo(out: OutputStream) = out.write(bytes)
}

/**
 * Position eines Bildes auf seiner Seite (Einheit: PDF-Punkte, 1/72 Zoll).
 * Bei A4 und Letter bekommen querformatige Bilder eine quer liegende Seite, alle anderen Hochformat.
 * Das Bild wird vollständig, unverzerrt und zentriert eingepasst – nichts wird abgeschnitten.
 * Bei [PageFormat.FIT] ist die Seite genau so groß wie das Bild (ohne Rand).
 */
data class PagePlacement(
    val pageWidth: Double,
    val pageHeight: Double,
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
) {
    val landscape: Boolean get() = pageWidth > pageHeight

    companion object {
        const val A4_SHORT_PT = 595.28
        const val A4_LONG_PT = 841.89

        fun forImage(widthPx: Int, heightPx: Int, format: PageFormat = PageFormat.A4): PagePlacement {
            require(widthPx > 0 && heightPx > 0)
            val landscape = widthPx > heightPx
            if (format == PageFormat.FIT) {
                // Auf zwei Nachkommastellen gerundet, so wie die Zahlen auch in die Datei geschrieben werden.
                val long = format.longPt
                val short = round2(long * minOf(widthPx, heightPx) / maxOf(widthPx, heightPx))
                val w = if (landscape) long else short
                val h = if (landscape) short else long
                return PagePlacement(w, h, 0.0, 0.0, w, h)
            }
            val pageW = if (landscape) format.longPt else format.shortPt
            val pageH = if (landscape) format.shortPt else format.longPt
            val scale = minOf(pageW / widthPx, pageH / heightPx)
            val w = widthPx * scale
            val h = heightPx * scale
            return PagePlacement(pageW, pageH, (pageW - w) / 2, (pageH - h) / 2, w, h)
        }

        private fun round2(v: Double) = Math.round(v * 100) / 100.0
    }
}

/**
 * Minimaler PDF-1.4-Schreiber: eine Seite pro Bild, das JPEG wird byte-genau eingebettet.
 *
 * Warum kein android.graphics.pdf.PdfDocument? Dessen Renderer (Skia) kodiert gezeichnete
 * Bitmaps selbst neu – wir hätten keine Kontrolle über Kompression und Größe. Hier dagegen
 * gilt: PDF-Größe = Summe der JPEG-Längen + exakt berechenbarer Strukturanteil
 * (siehe [predictSize]). Es werden keine Metadaten (kein Info-Dictionary, kein XMP) geschrieben.
 */
object PdfWriter {

    /** Schreibt die PDF und gibt die Anzahl geschriebener Bytes zurück. */
    fun write(pages: List<JpegImage>, out: OutputStream, format: PageFormat = PageFormat.A4): Long {
        val sink = StreamSink(out)
        serialize(pages.map { PageEntry(it.width, it.height, it.components, it.length, it) }, sink, format)
        return sink.position
    }

    /** Exakte Größe der PDF, die [write] für Bilder dieser Maße und Längen erzeugen würde. */
    fun predictSize(pages: List<ImageSpec>, format: PageFormat = PageFormat.A4): Long {
        val sink = CountingSink()
        serialize(pages.map { PageEntry(it.width, it.height, it.components, it.length, null) }, sink, format)
        return sink.position
    }

    data class ImageSpec(val width: Int, val height: Int, val components: Int, val length: Long)

    private class PageEntry(val width: Int, val height: Int, val components: Int, val length: Long, val image: JpegImage?)

    private abstract class Sink {
        var position = 0L
            protected set
        abstract fun ascii(text: String)
        abstract fun image(entry: PageEntry)
    }

    private class CountingSink : Sink() {
        override fun ascii(text: String) { position += text.length }
        override fun image(entry: PageEntry) { position += entry.length }
    }

    private class StreamSink(private val out: OutputStream) : Sink() {
        override fun ascii(text: String) {
            val bytes = ByteArray(text.length) { text[it].code.toByte() }
            out.write(bytes)
            position += bytes.size
        }
        override fun image(entry: PageEntry) {
            val counter = CountingOutputStream(out)
            entry.image!!.writeTo(counter)
            check(counter.count == entry.length) {
                "Bilddaten: ${counter.count} Bytes geschrieben, ${entry.length} erwartet"
            }
            position += counter.count
        }
    }

    private class CountingOutputStream(private val target: OutputStream) : OutputStream() {
        var count = 0L
        override fun write(b: Int) { target.write(b); count++ }
        override fun write(b: ByteArray, off: Int, len: Int) { target.write(b, off, len); count += len }
    }

    private fun serialize(pages: List<PageEntry>, sink: Sink, format: PageFormat) {
        require(pages.isNotEmpty()) { "Mindestens eine Seite" }
        val objectCount = 2 + pages.size * 3
        val offsets = LongArray(objectCount + 1)

        // Kopfzeile plus Binärkommentar (signalisiert Programmen „Binärdatei").
        sink.ascii("%PDF-1.4\n%âãÏÓ\n")

        offsets[1] = sink.position
        sink.ascii("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")

        offsets[2] = sink.position
        val kids = pages.indices.joinToString(" ") { "${pageObj(it)} 0 R" }
        sink.ascii("2 0 obj\n<< /Type /Pages /Count ${pages.size} /Kids [$kids] >>\nendobj\n")

        pages.forEachIndexed { index, page ->
            val placement = PagePlacement.forImage(page.width, page.height, format)
            val pageNo = pageObj(index)
            val contentNo = pageNo + 1
            val imageNo = pageNo + 2

            offsets[pageNo] = sink.position
            sink.ascii(
                "$pageNo 0 obj\n<< /Type /Page /Parent 2 0 R " +
                    "/MediaBox [0 0 ${num(placement.pageWidth)} ${num(placement.pageHeight)}] " +
                    "/Resources << /XObject << /Im0 $imageNo 0 R >> /ProcSet [/PDF /ImageC /ImageB] >> " +
                    "/Contents $contentNo 0 R >>\nendobj\n"
            )

            val content = "q\n${num(placement.width)} 0 0 ${num(placement.height)} " +
                "${num(placement.x)} ${num(placement.y)} cm\n/Im0 Do\nQ\n"
            offsets[contentNo] = sink.position
            sink.ascii("$contentNo 0 obj\n<< /Length ${content.length} >>\nstream\n${content}endstream\nendobj\n")

            val colorSpace = when (page.components) {
                1 -> "/DeviceGray"
                3 -> "/DeviceRGB"
                else -> throw IllegalArgumentException("JPEG mit ${page.components} Kanälen wird nicht unterstützt")
            }
            offsets[imageNo] = sink.position
            sink.ascii(
                "$imageNo 0 obj\n<< /Type /XObject /Subtype /Image /Width ${page.width} /Height ${page.height} " +
                    "/ColorSpace $colorSpace /BitsPerComponent 8 /Filter /DCTDecode /Length ${page.length} >>\nstream\n"
            )
            sink.image(page)
            sink.ascii("\nendstream\nendobj\n")
        }

        val xrefOffset = sink.position
        val xref = StringBuilder()
        xref.append("xref\n0 ${objectCount + 1}\n")
        xref.append("0000000000 65535 f \n")
        for (obj in 1..objectCount) {
            xref.append(offsets[obj].toString().padStart(10, '0')).append(" 00000 n \n")
        }
        sink.ascii(xref.toString())
        sink.ascii("trailer\n<< /Size ${objectCount + 1} /Root 1 0 R >>\nstartxref\n$xrefOffset\n%%EOF\n")
    }

    private fun pageObj(index: Int) = 3 + index * 3

    /** Zahl mit höchstens zwei Nachkommastellen, unabhängig von der Gerätesprache (immer Punkt). */
    internal fun num(value: Double): String {
        val hundredths = Math.round(value * 100)
        val sign = if (hundredths < 0) "-" else ""
        val abs = kotlin.math.abs(hundredths)
        val whole = abs / 100
        val frac = abs % 100
        return when {
            frac == 0L -> "$sign$whole"
            frac % 10 == 0L -> "$sign$whole.${frac / 10}"
            else -> "$sign$whole.${frac.toString().padStart(2, '0')}"
        }
    }
}
