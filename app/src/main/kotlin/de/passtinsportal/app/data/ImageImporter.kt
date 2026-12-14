package de.passtinsportal.app.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import android.util.LruCache
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.core.Quad
import de.passtinsportal.core.FileIntegrity
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.IntegrityCheck
import java.io.File
import java.io.IOException
import java.util.UUID

data class ImportProblem(val displayName: String?, val reason: Reason, val format: ImageFormat? = null) {
    enum class Reason { DAMAGED, UNREADABLE, UNSUPPORTED, TOO_BIG, IO, PDF_PROTECTED, PDF_TOO_MANY_PAGES }
}

data class ImportResult(val pages: List<DraftPage>, val problems: List<ImportProblem>)

/**
 * Übernimmt ausgewählte Fotos: Kopie in den (backup-freien) Entwurfsordner, Formaterkennung
 * anhand der Bytes, Vollständigkeitsprüfung für JPEG/PNG, Probe-Dekodierung. Jede Datei, die
 * nicht übernommen wird, erscheint einzeln mit Grund in [ImportResult.problems] – keine Seite
 * fällt stillschweigend weg. Originale werden nur gelesen.
 */
class ImageImporter(
    private val resolver: ContentResolver,
    private val files: AppFiles,
    private val thumbnails: Thumbnails? = null,
) {

    fun import(uris: List<Uri>): ImportResult {
        files.draftDir.mkdirs()
        val pages = mutableListOf<DraftPage>()
        val problems = mutableListOf<ImportProblem>()
        for (uri in uris) {
            val name = displayName(uri)
            when (val r = importOne(uri, name)) {
                is DraftPage -> pages += r
                is ImportProblem -> problems += r
            }
        }
        return ImportResult(pages, problems)
    }

    private fun importOne(uri: Uri, name: String?): Any {
        val id = UUID.randomUUID().toString()
        val tmp = File(files.draftDir, "$id.tmp")
        try {
            val input = resolver.openInputStream(uri) ?: return ImportProblem(name, ImportProblem.Reason.IO)
            input.use { inp ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val n = inp.read(buf)
                        if (n < 0) break
                        total += n
                        if (total > MAX_FILE_BYTES) {
                            out.close(); tmp.delete()
                            return ImportProblem(name, ImportProblem.Reason.TOO_BIG)
                        }
                        out.write(buf, 0, n)
                    }
                }
            }
        } catch (e: IOException) {
            tmp.delete()
            return ImportProblem(name, ImportProblem.Reason.IO)
        } catch (e: SecurityException) {
            tmp.delete()
            return ImportProblem(name, ImportProblem.Reason.IO)
        }

        val head = ByteArray(32)
        val read = tmp.inputStream().use { it.read(head) }
        val format = ImageFormat.sniff(if (read > 0) head.copyOf(read) else ByteArray(0))
        val integrity = tmp.inputStream().buffered().use { IntegrityCheck.check(format, it) }
        if (integrity == FileIntegrity.TRUNCATED || integrity == FileIntegrity.MALFORMED) {
            tmp.delete()
            return ImportProblem(name, ImportProblem.Reason.DAMAGED, format)
        }
        val info = BitmapLoader.info(tmp)
        if (info == null) {
            tmp.delete()
            return ImportProblem(name, undecodableReason(format, android.os.Build.VERSION.SDK_INT), format)
        }
        // Probe: Bildinhalt muss sich tatsächlich dekodieren lassen (Miniatur fällt dabei ab).
        val thumb = try {
            BitmapLoader.loadUpright(tmp, 0, Thumbnails.LONG_EDGE, 16L * 1024 * 1024)
        } catch (e: OutOfMemoryError) {
            null
        }
        if (thumb == null) {
            tmp.delete()
            return ImportProblem(name, ImportProblem.Reason.DAMAGED, format)
        }
        val fileName = "$id.${format.name.lowercase()}"
        val target = files.draftFile(fileName)
        if (!tmp.renameTo(target)) {
            tmp.delete(); thumb.recycle()
            return ImportProblem(name, ImportProblem.Reason.IO)
        }
        thumbnails?.put(id, 0, thumb) ?: thumb.recycle()
        return DraftPage(
            id = id,
            fileName = fileName,
            displayName = name ?: fileName,
            rotation = 0,
            format = format,
            uprightWidth = info.uprightWidth,
            uprightHeight = info.uprightHeight,
        )
    }

    private fun displayName(uri: Uri): String? = try {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: uri.lastPathSegment
    } catch (e: Exception) {
        uri.lastPathSegment
    }

    companion object {
        const val MAX_FILE_BYTES = 60L * 1_000_000
    }
}

/** Miniaturen im Arbeitsspeicher (nie auf Datenträger). */
class Thumbnails(private val files: AppFiles) {
    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    private fun key(id: String, rotation: Int, crop: Quad?) =
        "$id@${BitmapLoader.normalize(rotation)}" + (crop?.toList()?.joinToString(",", prefix = "#") { "%.4f".format(java.util.Locale.ROOT, it) } ?: "")

    fun put(id: String, rotation: Int, bitmap: Bitmap, crop: Quad? = null) {
        cache.put(key(id, rotation, crop), bitmap)
    }

    fun peek(id: String, rotation: Int, crop: Quad? = null): Bitmap? = cache.get(key(id, rotation, crop))

    /** Blockierend (auf einem Hintergrund-Thread aufrufen). Mit Zuschnitt, wie die Seite in der PDF aussieht. */
    fun load(page: DraftPage): Bitmap? {
        peek(page.id, page.rotation, page.crop)?.let { return it }
        val bmp = try {
            BitmapLoader.loadCropped(files.draftFile(page.fileName), page.rotation, page.crop, LONG_EDGE, 16L * 1024 * 1024)
        } catch (e: OutOfMemoryError) {
            null
        } catch (e: IllegalStateException) {
            null
        } ?: return null
        put(page.id, page.rotation, bmp, page.crop)
        return bmp
    }

    fun clear() = cache.evictAll()

    companion object {
        const val LONG_EDGE = 480
    }
}

/**
 * Why a file whose structure passed the integrity check still could not be decoded.
 * HEIC/HEIF: Android can only decode it from version 9 (API 28). Before that the app says so plainly instead of
 * calling the photo damaged. From version 9 on, a failed decode most likely means the device cannot decode this
 * particular file (missing codec), not that it is broken, so it reads "could not be read as an image".
 */
internal fun undecodableReason(format: ImageFormat, sdkInt: Int): ImportProblem.Reason = when {
    format == ImageFormat.HEIF && sdkInt < 28 -> ImportProblem.Reason.UNSUPPORTED
    format == ImageFormat.HEIF -> ImportProblem.Reason.UNREADABLE
    format.officiallySupported -> ImportProblem.Reason.DAMAGED
    format == ImageFormat.UNKNOWN -> ImportProblem.Reason.UNREADABLE
    else -> ImportProblem.Reason.UNSUPPORTED
}
