package de.passtinsportal.core

import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException
import java.io.InputStream

/** Bildformat anhand der ersten Bytes (nicht anhand von Dateiendung oder MIME-Typ). */
enum class ImageFormat(val label: String, val officiallySupported: Boolean) {
    JPEG("JPEG", true),
    PNG("PNG", true),
    WEBP("WebP", true),
    /** HEIF/HEIC (auch AVIF). Android dekodiert HEIF erst ab Version 9, AVIF ab Version 12. */
    HEIF("HEIF/HEIC", true),
    GIF("GIF", false),
    BMP("BMP", false),
    UNKNOWN("unbekannt", false);

    companion object {
        fun sniff(head: ByteArray): ImageFormat {
            fun at(i: Int) = if (i < head.size) head[i].toInt() and 0xFF else -1
            fun ascii(from: Int, text: String) =
                text.indices.all { at(from + it) == text[it].code }
            return when {
                at(0) == 0xFF && at(1) == 0xD8 && at(2) == 0xFF -> JPEG
                at(0) == 0x89 && ascii(1, "PNG") -> PNG
                ascii(0, "RIFF") && ascii(8, "WEBP") -> WEBP
                ascii(4, "ftyp") && listOf("heic", "heix", "hevc", "mif1", "msf1", "avif").any { ascii(8, it) } -> HEIF
                ascii(0, "GIF8") -> GIF
                ascii(0, "BM") -> BMP
                else -> UNKNOWN
            }
        }
    }
}

/** Ergebnis der Strukturprüfung einer Eingabedatei. */
enum class FileIntegrity { COMPLETE, TRUNCATED, MALFORMED, NOT_CHECKED }

/**
 * Prüft, ob JPEG-, PNG-, WebP- und HEIF-Dateien vollständig sind. Hintergrund: Android dekodiert eine
 * abgeschnittene JPEG-Datei oft „erfolgreich" und füllt den Rest grau – so eine Seite
 * würde unbemerkt unvollständig in der PDF landen.
 */
object IntegrityCheck {

    fun check(format: ImageFormat, input: InputStream): FileIntegrity = try {
        when (format) {
            ImageFormat.JPEG -> checkJpeg(input)
            ImageFormat.PNG -> checkPng(input)
            ImageFormat.WEBP -> checkWebp(input)
            ImageFormat.HEIF -> checkHeif(input)
            else -> FileIntegrity.NOT_CHECKED
        }
    } catch (e: EOFException) {
        FileIntegrity.TRUNCATED
    }

    private fun InputStream.u8(): Int {
        val b = read()
        if (b < 0) throw EOFException()
        return b
    }

    private fun InputStream.u16(): Int = (u8() shl 8) or u8()

    private fun InputStream.skipFully(count: Long) {
        var remaining = count
        while (remaining > 0) {
            val skipped = skip(remaining)
            if (skipped > 0) {
                remaining -= skipped
            } else {
                u8() // erzwingt EOFException am Dateiende
                remaining--
            }
        }
    }

    fun checkJpeg(input: InputStream): FileIntegrity {
        if (input.u8() != 0xFF || input.u8() != 0xD8) return FileIntegrity.MALFORMED
        var pendingMarker = -1
        while (true) {
            val marker: Int
            if (pendingMarker >= 0) {
                marker = pendingMarker
                pendingMarker = -1
            } else {
                if (input.u8() != 0xFF) return FileIntegrity.MALFORMED
                var m = input.u8()
                while (m == 0xFF) m = input.u8()
                marker = m
            }
            when (marker) {
                0xD9 -> return FileIntegrity.COMPLETE
                in 0xD0..0xD7, 0x01 -> continue
                0xDA -> {
                    val length = input.u16()
                    if (length < 2) return FileIntegrity.MALFORMED
                    input.skipFully((length - 2).toLong())
                    // Entropiekodierte Daten bis zum nächsten echten Marker überspringen.
                    while (true) {
                        val b = input.u8()
                        if (b != 0xFF) continue
                        var n = input.u8()
                        while (n == 0xFF) n = input.u8()
                        if (n == 0x00 || n in 0xD0..0xD7) continue
                        pendingMarker = n
                        break
                    }
                }
                else -> {
                    val length = input.u16()
                    if (length < 2) return FileIntegrity.MALFORMED
                    input.skipFully((length - 2).toLong())
                }
            }
        }
    }

    private fun InputStream.u32le(): Long {
        val b0 = u8().toLong(); val b1 = u8().toLong(); val b2 = u8().toLong(); val b3 = u8().toLong()
        return b0 or (b1 shl 8) or (b2 shl 16) or (b3 shl 24)
    }

    private fun InputStream.u32be(): Long = (u16().toLong() shl 16) or u16().toLong()

    /** RIFF-Container: Die Länge im Kopf muss vollständig vorhanden sein. */
    fun checkWebp(input: InputStream): FileIntegrity {
        val riff = String(CharArray(4) { input.u8().toChar() })
        val size = input.u32le()
        val webp = String(CharArray(4) { input.u8().toChar() })
        if (riff != "RIFF" || webp != "WEBP" || size < 12) return FileIntegrity.MALFORMED
        input.skipFully(size - 4)
        return FileIntegrity.COMPLETE
    }

    /**
     * ISO-Boxen (HEIF/HEIC/AVIF): Die erste Box ist „ftyp", eine „meta"-Box muss vorkommen, und die
     * letzte Box muss genau am Dateiende enden. Eine Box mit Länge 0 reicht bis zum Dateiende.
     */
    fun checkHeif(input: InputStream): FileIntegrity {
        var first = true
        var hasMeta = false
        while (true) {
            val b = input.read()
            if (b < 0) return if (hasMeta) FileIntegrity.COMPLETE else FileIntegrity.TRUNCATED
            val size32 = (b.toLong() shl 24) or (input.u8().toLong() shl 16) or (input.u16().toLong())
            val type = String(CharArray(4) { input.u8().toChar() })
            if (first && type != "ftyp") return FileIntegrity.MALFORMED
            first = false
            if (type == "meta") hasMeta = true
            val (size, header) = when (size32) {
                0L -> return if (hasMeta) FileIntegrity.COMPLETE else FileIntegrity.MALFORMED
                1L -> input.u32be().shl(32).or(input.u32be()) to 16L
                else -> size32 to 8L
            }
            if (size < header) return FileIntegrity.MALFORMED
            input.skipFully(size - header)
        }
    }

    fun checkPng(input: InputStream): FileIntegrity {
        val signature = intArrayOf(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        for (expected in signature) if (input.u8() != expected) return FileIntegrity.MALFORMED
        while (true) {
            val length = (input.u16().toLong() shl 16) or input.u16().toLong()
            val type = String(CharArray(4) { input.u8().toChar() })
            input.skipFully(length + 4) // Daten + CRC
            if (type == "IEND") return FileIntegrity.COMPLETE
        }
    }
}

/** Breite, Höhe und Farbkanäle aus dem SOF-Segment einer JPEG-Datei. */
data class JpegInfo(val width: Int, val height: Int, val components: Int) {
    companion object {
        fun parse(jpeg: ByteArray): JpegInfo {
            var i = 2
            require(jpeg.size > 4 && u8(jpeg, 0) == 0xFF && u8(jpeg, 1) == 0xD8) { "Keine JPEG-Daten" }
            while (i + 4 <= jpeg.size) {
                if (u8(jpeg, i) != 0xFF) throw IOException("JPEG-Struktur defekt bei $i")
                val marker = u8(jpeg, i + 1)
                if (marker == 0xFF) { i++; continue }
                if (marker in 0xD0..0xD7 || marker == 0x01) { i += 2; continue }
                val length = (u8(jpeg, i + 2) shl 8) or u8(jpeg, i + 3)
                val isSof = marker in 0xC0..0xCF && marker != 0xC4 && marker != 0xC8 && marker != 0xCC
                if (isSof) {
                    val height = (u8(jpeg, i + 5) shl 8) or u8(jpeg, i + 6)
                    val width = (u8(jpeg, i + 7) shl 8) or u8(jpeg, i + 8)
                    val components = u8(jpeg, i + 9)
                    return JpegInfo(width, height, components)
                }
                if (marker == 0xDA) break
                i += 2 + length
            }
            throw IOException("Kein SOF-Segment gefunden")
        }

        private fun u8(b: ByteArray, i: Int) = b[i].toInt() and 0xFF
    }
}

/**
 * Entfernt alle Metadaten-Segmente aus einer JPEG-Datei: EXIF/XMP (APP1), ICC (APP2),
 * weitere APPn sowie Kommentare. Erhalten bleiben APP0 (JFIF) und APP14 (Adobe, wichtig für
 * die Farbinterpretation) und alles, was zum Bild gehört. Ab dem ersten SOS wird unverändert kopiert.
 *
 * Unsere eigenen JPEGs werden frisch aus Pixeln kodiert und enthalten ohnehin keine EXIF-Daten;
 * das hier ist die zweite Sicherung, damit keine Standort- oder Kameradaten in die PDF gelangen.
 */
object JpegMetadata {
    fun strip(jpeg: ByteArray): ByteArray {
        require(jpeg.size > 4 && (jpeg[0].toInt() and 0xFF) == 0xFF && (jpeg[1].toInt() and 0xFF) == 0xD8) { "Keine JPEG-Daten" }
        val out = ByteArrayOutputStream(jpeg.size)
        out.write(0xFF); out.write(0xD8)
        var i = 2
        while (i < jpeg.size) {
            if ((jpeg[i].toInt() and 0xFF) != 0xFF) throw IOException("JPEG-Struktur defekt bei $i")
            val marker = jpeg[i + 1].toInt() and 0xFF
            if (marker == 0xFF) { i++; continue }
            if (marker in 0xD0..0xD7 || marker == 0x01) { out.write(jpeg, i, 2); i += 2; continue }
            if (marker == 0xD9) { out.write(jpeg, i, 2); return out.toByteArray() }
            if (marker == 0xDA) {
                out.write(jpeg, i, jpeg.size - i)
                return out.toByteArray()
            }
            val length = ((jpeg[i + 2].toInt() and 0xFF) shl 8) or (jpeg[i + 3].toInt() and 0xFF)
            val segmentEnd = i + 2 + length
            if (segmentEnd > jpeg.size) throw IOException("JPEG-Segment über Dateiende hinaus")
            val keep = when (marker) {
                0xE0, 0xEE -> true            // JFIF, Adobe
                in 0xE1..0xEF -> false        // EXIF, XMP, ICC, Herstellerdaten …
                0xFE -> false                 // Kommentar
                else -> true                  // DQT, DHT, SOF, DRI …
            }
            if (keep) out.write(jpeg, i, segmentEnd - i)
            i = segmentEnd
        }
        throw IOException("JPEG ohne Bilddaten")
    }

    /** true, wenn vor dem ersten SOS ein Segment steht, das [strip] entfernen würde. */
    fun containsMetadata(jpeg: ByteArray): Boolean = strip(jpeg).size != jpeg.size
}
