package de.passtinsportal.app.export

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorSpace
import android.graphics.Matrix
import android.graphics.Paint
import androidx.exifinterface.media.ExifInterface
import de.passtinsportal.core.PageImageSource
import de.passtinsportal.core.PageReadException
import de.passtinsportal.core.PreparedPage
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/** Eine Seite für den Export: lokale Kopie des Fotos plus Drehung durch die Person (0/90/180/270). */
data class PageInput(val file: File, val rotationDegrees: Int)

/**
 * Android-Bildquelle für den Export.
 *
 * Speicher: Fotos werden mit passendem inSampleSize dekodiert (nie mehr als nötig, Budget ein
 * Drittel des Heaps), sofort in einem Schritt gedreht und auf die Startgröße verkleinert und
 * nur eine Seite auf einmal gehalten. Bei OutOfMemoryError wird einmal gröber dekodiert.
 */
class AndroidPageSource(
    private val pages: List<PageInput>,
    private val memoryBudgetBytes: Long = Runtime.getRuntime().maxMemory() / 3,
) : PageImageSource {

    override val pageCount: Int get() = pages.size

    override fun open(index: Int, minLongEdgePx: Int): PreparedPage {
        val input = pages[index]
        val bitmap = try {
            BitmapLoader.loadUpright(input.file, input.rotationDegrees, minLongEdgePx, memoryBudgetBytes)
        } catch (e: OutOfMemoryError) {
            try {
                BitmapLoader.loadUpright(input.file, input.rotationDegrees, minLongEdgePx, memoryBudgetBytes / 4)
            } catch (again: OutOfMemoryError) {
                throw PageReadException(index, PageReadException.Reason.OUT_OF_MEMORY, again)
            }
        } ?: throw PageReadException(index, PageReadException.Reason.UNREADABLE)
        return BitmapPreparedPage(bitmap)
    }
}

private class BitmapPreparedPage(private val source: Bitmap) : PreparedPage {
    override val widthPx: Int = source.width
    override val heightPx: Int = source.height

    private var cachedEdge = -1
    private var cached: Bitmap? = null

    override fun encodeJpeg(maxLongEdgePx: Int, quality: Int): ByteArray {
        val bitmap = scaledTo(maxLongEdgePx)
        val out = ByteArrayOutputStream(bitmap.width * bitmap.height / 4)
        check(bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)) { "JPEG-Kodierung fehlgeschlagen" }
        return out.toByteArray()
    }

    private fun scaledTo(maxLongEdge: Int): Bitmap {
        val long = max(source.width, source.height)
        if (long <= maxLongEdge) return source
        if (cachedEdge == maxLongEdge) cached?.let { return it }
        cached?.recycle()
        val f = maxLongEdge.toDouble() / long
        val scaled = BitmapLoader.scaleHighQuality(
            source,
            max(1, (source.width * f).roundToInt()),
            max(1, (source.height * f).roundToInt()),
        )
        cached = scaled
        cachedEdge = maxLongEdge
        return scaled
    }

    override fun close() {
        cached?.recycle()
        cached = null
        source.recycle()
    }
}

/** Dekodieren, EXIF-Ausrichtung, Drehung, Transparenz – gemeinsam für Export und Miniaturen. */
object BitmapLoader {

    /** Maße und EXIF-Ausrichtung ohne Dekodieren der Pixel. */
    data class Info(val width: Int, val height: Int, val exifOrientation: Int, val mimeType: String?) {
        private val swaps get() = exifOrientation in 5..8
        val uprightWidth get() = if (swaps) height else width
        val uprightHeight get() = if (swaps) width else height
    }

    fun info(file: File): Info? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, opts)
        if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
        return Info(opts.outWidth, opts.outHeight, exifOrientation(file), opts.outMimeType)
    }

    fun exifOrientation(file: File): Int = try {
        ExifInterface(file).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    } catch (e: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }

    /** Größtes inSampleSize (Zweierpotenz), bei dem die lange Kante noch ≥ [minLongEdge] bleibt. */
    fun sampleSize(width: Int, height: Int, minLongEdge: Int, budgetBytes: Long): Int {
        var sample = 1
        val long = max(width, height)
        while (long / (sample * 2) >= minLongEdge) sample *= 2
        while ((width.toLong() / sample) * (height.toLong() / sample) * 4 > budgetBytes && sample < 64) sample *= 2
        return sample
    }

    /**
     * Lädt ein Foto aufrecht (EXIF + [userRotation]), mit langer Kante höchstens [targetLongEdge]
     * (kleinere Originale bleiben in Originalgröße) und ohne Transparenz (auf Weiß gelegt).
     * null, wenn sich die Datei nicht dekodieren lässt.
     */
    fun loadUpright(file: File, userRotation: Int, targetLongEdge: Int, budgetBytes: Long): Bitmap? {
        val info = info(file) ?: return null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(info.width, info.height, targetLongEdge, budgetBytes)
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inPreferredColorSpace = ColorSpace.get(ColorSpace.Named.SRGB)
        }
        val decoded = BitmapFactory.decodeFile(file.path, opts) ?: return null
        val long = max(decoded.width, decoded.height)
        val scale = if (long > targetLongEdge) targetLongEdge.toFloat() / long else 1f
        val matrix = orientationMatrix(info.exifOrientation).apply {
            postRotate(normalize(userRotation).toFloat())
            if (scale < 1f) postScale(scale, scale)
        }
        val upright = if (matrix.isIdentity) decoded else {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it !== decoded) decoded.recycle()
            }
        }
        return flattenOnWhite(upright)
    }

    fun normalize(degrees: Int) = ((degrees % 360) + 360) % 360

    /** EXIF-Ausrichtung 1–8 als Matrix (Spiegelungen inklusive). */
    fun orientationMatrix(orientation: Int): Matrix = Matrix().apply {
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> { setRotate(180f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(-90f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(-90f)
            else -> reset()
        }
    }

    /** Transparente Bereiche (PNG) werden weiß statt – wie beim JPEG-Kodieren sonst – schwarz. */
    fun flattenOnWhite(bitmap: Bitmap): Bitmap {
        if (!bitmap.hasAlpha()) return bitmap
        val out = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(bitmap, 0f, 0f, Paint(Paint.FILTER_BITMAP_FLAG))
        out.setHasAlpha(false)
        bitmap.recycle()
        return out
    }

    /** Verkleinert in Halbierungsschritten (gegen Treppeneffekte bei Text), dann bilinear. */
    fun scaleHighQuality(src: Bitmap, width: Int, height: Int): Bitmap {
        var cur = src
        while (cur.width / 2 >= width && cur.height / 2 >= height) {
            val next = Bitmap.createScaledBitmap(cur, cur.width / 2, cur.height / 2, true)
            if (cur !== src) cur.recycle()
            cur = next
        }
        val result = Bitmap.createScaledBitmap(cur, width, height, true)
        if (cur !== src && cur !== result) cur.recycle()
        return result
    }
}
