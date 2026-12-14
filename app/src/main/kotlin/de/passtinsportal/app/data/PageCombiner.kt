package de.passtinsportal.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import androidx.core.graphics.createBitmap
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.SheetLayout
import java.util.UUID
import kotlin.math.max

/**
 * Legt zwei Seiten des Entwurfs auf ein Blatt, etwa Vorder- und Rückseite eines Ausweises.
 * Drehung und Zuschnitt beider Seiten werden übernommen. Das Ergebnis ist eine neue Seite
 * (JPEG im Entwurfsordner); die beiden Ausgangsfotos bleiben unverändert liegen, damit
 * „Rückgängig" sie zurückholen kann.
 */
class PageCombiner(private val files: AppFiles) {

    /** null, wenn eines der Fotos sich nicht lesen lässt oder der Speicher nicht reicht. */
    fun combine(first: DraftPage, second: DraftPage, displayName: String): DraftPage? {
        val budget = Runtime.getRuntime().maxMemory() / 6
        var a: Bitmap? = null
        var b: Bitmap? = null
        var sheet: Bitmap? = null
        try {
            a = BitmapLoader.loadCropped(files.draftFile(first.fileName), first.rotation, first.crop, PART_EDGE, budget) ?: return null
            b = BitmapLoader.loadCropped(files.draftFile(second.fileName), second.rotation, second.crop, PART_EDGE, budget) ?: return null
            val stacked = SheetLayout.isStacked(a.width, a.height, b.width, b.height)
            val edge = if (stacked) max(a.width, b.width) else max(a.height, b.height)
            val layout = SheetLayout.combine(a.width, a.height, b.width, b.height, edge)
            sheet = createBitmap(layout.width, layout.height)
            val canvas = Canvas(sheet)
            canvas.drawColor(Color.WHITE)
            val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
            canvas.drawBitmap(a, null, layout.first.rect(), paint)
            canvas.drawBitmap(b, null, layout.second.rect(), paint)
            sheet.setHasAlpha(false)

            val id = UUID.randomUUID().toString()
            val fileName = "$id.jpeg"
            files.draftDir.mkdirs()
            files.draftFile(fileName).outputStream().buffered().use { out ->
                check(sheet.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) { "JPEG-Kodierung fehlgeschlagen" }
            }
            return DraftPage(
                id = id,
                fileName = fileName,
                displayName = displayName,
                rotation = 0,
                format = ImageFormat.JPEG,
                uprightWidth = layout.width,
                uprightHeight = layout.height,
            )
        } catch (e: OutOfMemoryError) {
            return null
        } catch (e: Exception) {
            return null
        } finally {
            a?.recycle()
            b?.recycle()
            sheet?.recycle()
        }
    }

    private fun SheetLayout.Placement.rect() = Rect(left, top, left + width, top + height)

    companion object {
        /** Lange Kante je Teil: reicht für die erste Qualitätsstufe des Exports, auch wenn das Blatt verkleinert wird. */
        const val PART_EDGE = 2400
        const val JPEG_QUALITY = 95
    }
}
