package de.passtinsportal.app.export

import android.graphics.Bitmap
import de.passtinsportal.core.DocumentDetector
import de.passtinsportal.core.Quad
import kotlin.math.max
import kotlin.math.roundToInt

/** Papierkanten auf einem (angezeigten, gedrehten) Foto finden – Vorschlag für den Zuschnitt. */
object EdgeDetection {

    /** Lange Kante des Bildes, auf dem gesucht wird. Mehr bringt keine genaueren Ecken, kostet aber Zeit. */
    const val DETECT_EDGE = 320

    /** null, wenn kein Blatt eindeutig erkennbar ist. */
    fun detect(bitmap: Bitmap): Quad? {
        val long = max(bitmap.width, bitmap.height)
        val f = if (long > DETECT_EDGE) DETECT_EDGE.toFloat() / long else 1f
        val w = max(1, (bitmap.width * f).roundToInt())
        val h = max(1, (bitmap.height * f).roundToInt())
        val small = if (f < 1f) BitmapLoader.scaleHighQuality(bitmap, w, h) else bitmap
        val px = IntArray(w * h)
        small.getPixels(px, 0, w, 0, 0, w, h)
        if (small !== bitmap) small.recycle()
        return DocumentDetector.detect(DocumentDetector.luma(px), w, h)
    }
}
