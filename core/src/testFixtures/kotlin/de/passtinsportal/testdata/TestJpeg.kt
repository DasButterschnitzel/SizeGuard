package de.passtinsportal.testdata

import java.awt.Color
import java.awt.geom.AffineTransform
import java.awt.image.AffineTransformOp
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam

/** JPEG/PNG-Kodierung und EXIF-Erzeugung für Testbilder (nur Testcode). */
object TestJpeg {

    fun encodeJpeg(img: BufferedImage, quality: Int): ByteArray {
        val rgb = if (img.type == BufferedImage.TYPE_INT_RGB) img else toRgbOnWhite(img)
        val writer = ImageIO.getImageWritersByFormatName("jpeg").next()
        val out = ByteArrayOutputStream()
        ImageIO.createImageOutputStream(out).use { ios ->
            writer.output = ios
            val param = writer.defaultWriteParam
            param.compressionMode = ImageWriteParam.MODE_EXPLICIT
            param.compressionQuality = quality / 100f
            writer.write(null, IIOImage(rgb, null, null), param)
        }
        writer.dispose()
        return out.toByteArray()
    }

    fun encodePng(img: BufferedImage): ByteArray {
        val out = ByteArrayOutputStream()
        ImageIO.write(img, "png", out)
        return out.toByteArray()
    }

    fun toRgbOnWhite(img: BufferedImage): BufferedImage {
        val out = BufferedImage(img.width, img.height, BufferedImage.TYPE_INT_RGB)
        val g = out.createGraphics()
        g.color = Color.WHITE
        g.fillRect(0, 0, img.width, img.height)
        g.drawImage(img, 0, 0, null)
        g.dispose()
        return out
    }

    /**
     * Fügt direkt nach SOI ein EXIF-Segment ein: Ausrichtung, Kamera-Hersteller/-Modell und
     * GPS-Position (erfundene Koordinaten). So lässt sich prüfen, dass nichts davon in die PDF gelangt.
     */
    fun withExif(jpeg: ByteArray, orientation: Int, gps: Boolean = true): ByteArray {
        val tiff = buildTiff(orientation, gps)
        val payload = "Exif\u0000\u0000".toByteArray(Charsets.ISO_8859_1) + tiff
        val segLen = payload.size + 2
        val app1 = byteArrayOf(0xFF.toByte(), 0xE1.toByte(), (segLen shr 8).toByte(), segLen.toByte()) + payload
        return jpeg.copyOfRange(0, 2) + app1 + jpeg.copyOfRange(2, jpeg.size)
    }

    const val EXIF_MAKE = "PIPTestkamera"
    const val EXIF_MODEL = "Modell-GEHEIM-42"

    private fun buildTiff(orientation: Int, gps: Boolean): ByteArray {
        val make = (EXIF_MAKE + "\u0000").toByteArray(Charsets.ISO_8859_1)
        val model = (EXIF_MODEL + "\u0000").toByteArray(Charsets.ISO_8859_1)
        val ifd0Count = if (gps) 4 else 3
        val ifd0Size = 2 + ifd0Count * 12 + 4
        val makeOff = 8 + ifd0Size
        val modelOff = makeOff + make.size
        val gpsOff = modelOff + model.size
        val gpsCount = 4
        val gpsIfdSize = 2 + gpsCount * 12 + 4
        val latOff = gpsOff + gpsIfdSize
        val lonOff = latOff + 24
        val total = if (gps) lonOff + 24 else gpsOff
        val b = ByteBuffer.allocate(total).order(ByteOrder.LITTLE_ENDIAN)
        b.put('I'.code.toByte()).put('I'.code.toByte()).putShort(42).putInt(8)
        b.putShort(ifd0Count.toShort())
        fun entry(tag: Int, type: Int, count: Int, value: Int) {
            b.putShort(tag.toShort()).putShort(type.toShort()).putInt(count).putInt(value)
        }
        entry(0x010F, 2, make.size, makeOff)
        entry(0x0110, 2, model.size, modelOff)
        // SHORT-Wert steht linksbündig im 4-Byte-Feld
        b.putShort(0x0112.toShort()).putShort(3).putInt(1).putShort(orientation.toShort()).putShort(0)
        if (gps) entry(0x8825, 4, 1, gpsOff)
        b.putInt(0)
        b.put(make).put(model)
        if (gps) {
            b.putShort(gpsCount.toShort())
            b.putShort(1).putShort(2).putInt(2).put('N'.code.toByte()).put(0).put(0).put(0)
            entry(2, 5, 3, latOff)
            b.putShort(3).putShort(2).putInt(2).put('E'.code.toByte()).put(0).put(0).put(0)
            entry(4, 5, 3, lonOff)
            b.putInt(0)
            // 52° 31' 12" N, 13° 24' 36" E (erfunden)
            listOf(52, 31, 12, 13, 24, 36).forEach { b.putInt(it).putInt(1) }
        }
        return b.array()
    }

    /** Liest die EXIF-Ausrichtung (1–8), 1 wenn keine vorhanden. */
    fun readOrientation(jpeg: ByteArray): Int {
        var i = 2
        while (i + 4 < jpeg.size && (jpeg[i].toInt() and 0xFF) == 0xFF) {
            val marker = jpeg[i + 1].toInt() and 0xFF
            val len = ((jpeg[i + 2].toInt() and 0xFF) shl 8) or (jpeg[i + 3].toInt() and 0xFF)
            if (marker == 0xDA) break
            if (marker == 0xE1 && String(jpeg, i + 4, 4, Charsets.ISO_8859_1) == "Exif") {
                val t = i + 10
                val order = if (jpeg[t].toInt() == 'I'.code) ByteOrder.LITTLE_ENDIAN else ByteOrder.BIG_ENDIAN
                val buf = ByteBuffer.wrap(jpeg, t, len - 8).slice().order(order)
                val ifd = buf.getInt(4)
                val count = buf.getShort(ifd).toInt() and 0xFFFF
                for (e in 0 until count) {
                    val at = ifd + 2 + e * 12
                    if ((buf.getShort(at).toInt() and 0xFFFF) == 0x0112) return buf.getShort(at + 8).toInt()
                }
            }
            i += 2 + len
        }
        return 1
    }

    /**
     * Wandelt ein aufrechtes Bild in die gespeicherten Pixel um, die zusammen mit EXIF-Ausrichtung
     * [orientation] wieder aufrecht angezeigt werden (Umkehrung von [applyOrientation]).
     */
    fun storeForOrientation(upright: BufferedImage, orientation: Int): BufferedImage {
        val inverse = when (orientation) {
            6 -> 8; 8 -> 6
            else -> orientation // 1,2,3,4,5,7 sind selbstinvers
        }
        return applyOrientation(upright, inverse)
    }

    /** Wendet EXIF-Ausrichtung an (wie ein Betrachter es tut). */
    fun applyOrientation(img: BufferedImage, orientation: Int): BufferedImage {
        val w = img.width.toDouble()
        val h = img.height.toDouble()
        val t = AffineTransform()
        val swap = orientation in 5..8
        when (orientation) {
            1 -> return img
            2 -> { t.translate(w, 0.0); t.scale(-1.0, 1.0) }
            3 -> { t.translate(w, h); t.rotate(Math.PI) }
            4 -> { t.translate(0.0, h); t.scale(1.0, -1.0) }
            5 -> { t.rotate(Math.PI / 2); t.scale(1.0, -1.0) }
            6 -> { t.translate(h, 0.0); t.rotate(Math.PI / 2) }
            7 -> { t.scale(-1.0, 1.0); t.translate(-h, 0.0); t.translate(0.0, w); t.rotate(3 * Math.PI / 2) }
            8 -> { t.translate(0.0, w); t.rotate(3 * Math.PI / 2) }
            else -> return img
        }
        val out = BufferedImage(if (swap) img.height else img.width, if (swap) img.width else img.height,
            if (img.type == BufferedImage.TYPE_INT_ARGB) BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB)
        val g = out.createGraphics()
        g.drawImage(img, AffineTransformOp(t, AffineTransformOp.TYPE_NEAREST_NEIGHBOR), 0, 0)
        g.dispose()
        return out
    }

    fun rotate(img: BufferedImage, degrees: Int): BufferedImage = when (((degrees % 360) + 360) % 360) {
        0 -> img
        90 -> applyOrientation(img, 6)
        180 -> applyOrientation(img, 3)
        270 -> applyOrientation(img, 8)
        else -> throw IllegalArgumentException("Nur Vielfache von 90°")
    }
}
