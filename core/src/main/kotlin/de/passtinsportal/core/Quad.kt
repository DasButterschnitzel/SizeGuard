package de.passtinsportal.core

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Viereck zum Zuschneiden und Entzerren einer Seite.
 *
 * Die vier Ecken sind normiert (0..1) und beziehen sich auf das Foto so, wie es angezeigt wird:
 * nach EXIF-Ausrichtung und nach der Drehung durch die Person. Reihenfolge: oben links,
 * oben rechts, unten rechts, unten links (im Bild also im Uhrzeigersinn).
 */
data class Quad(val points: List<Point>) {

    data class Point(val x: Double, val y: Double)

    init {
        require(points.size == 4) { "Ein Viereck hat vier Ecken" }
    }

    /** Fläche im normierten Raum (ganzes Bild = 1). Positiv bei richtiger Umlaufrichtung. */
    fun signedArea(): Double {
        var sum = 0.0
        for (i in 0 until 4) {
            val a = points[i]
            val b = points[(i + 1) % 4]
            sum += a.x * b.y - b.x * a.y
        }
        return sum / 2
    }

    /**
     * true, wenn das Viereck als Zuschnitt taugt: konvex, richtig herum (keine überkreuzten Ecken)
     * und nicht winzig. Mit überkreuzten Ecken ließe sich die Seite nicht sinnvoll entzerren.
     */
    fun isValid(minArea: Double = MIN_AREA): Boolean {
        for (i in 0 until 4) {
            val a = points[i]
            val b = points[(i + 1) % 4]
            val c = points[(i + 2) % 4]
            val cross = (b.x - a.x) * (c.y - b.y) - (b.y - a.y) * (c.x - b.x)
            if (cross <= 0) return false
        }
        return signedArea() >= minArea
    }

    /** true, wenn das Viereck (fast) das ganze Bild umfasst – dann ist kein Zuschnitt nötig. */
    fun isFull(tolerance: Double = 0.003): Boolean =
        points.zip(FULL.points).all { (p, f) -> abs(p.x - f.x) <= tolerance && abs(p.y - f.y) <= tolerance }

    /** Dasselbe Viereck, nachdem das Bild um 90° im Uhrzeigersinn gedreht wurde. */
    fun rotatedClockwise(): Quad {
        fun rot(p: Point) = Point(1 - p.y, p.x)
        // Die frühere linke untere Ecke liegt nach der Drehung oben links.
        return Quad(listOf(rot(points[3]), rot(points[0]), rot(points[1]), rot(points[2])))
    }

    /** Alle Ecken in den Bildbereich 0..1 gezogen. */
    fun clamped(): Quad = Quad(points.map { Point(it.x.coerceIn(0.0, 1.0), it.y.coerceIn(0.0, 1.0)) })

    /**
     * Pixelmaße der entzerrten Seite für ein Bild mit [widthPx] × [heightPx]:
     * Breite = längere der beiden waagerechten Kanten, Höhe = längere der beiden senkrechten.
     */
    fun outputSize(widthPx: Int, heightPx: Int): Pair<Int, Int> {
        fun d(a: Point, b: Point) = hypot((a.x - b.x) * widthPx, (a.y - b.y) * heightPx)
        val (tl, tr, br, bl) = points
        val w = max(d(tl, tr), d(bl, br))
        val h = max(d(tl, bl), d(tr, br))
        return max(1, w.roundToInt()) to max(1, h.roundToInt())
    }

    /** Ecken als acht Zahlen x0, y0, x1, y1 … (zum Speichern). */
    fun toList(): List<Double> = points.flatMap { listOf(it.x, it.y) }

    companion object {
        const val MIN_AREA = 0.02

        val FULL = Quad(listOf(Point(0.0, 0.0), Point(1.0, 0.0), Point(1.0, 1.0), Point(0.0, 1.0)))

        fun of(vararg xy: Double): Quad {
            require(xy.size == 8)
            return Quad((0 until 4).map { Point(xy[it * 2], xy[it * 2 + 1]) })
        }

        /** Aus gespeicherten acht Zahlen; null, wenn die Daten nicht passen oder das Viereck unbrauchbar ist. */
        fun fromList(values: List<Double>): Quad? {
            if (values.size != 8 || values.any { it.isNaN() || it < -0.01 || it > 1.01 }) return null
            return Quad((0 until 4).map { Point(values[it * 2], values[it * 2 + 1]) }).clamped().takeIf { it.isValid() }
        }

        /** Ordnet vier beliebige Punkte: oben links zuerst, dann im Uhrzeigersinn. */
        fun ordered(points: List<Point>): Quad {
            require(points.size == 4)
            val cx = points.sumOf { it.x } / 4
            val cy = points.sumOf { it.y } / 4
            // In Bildkoordinaten (y nach unten) läuft ein steigender Winkel im Uhrzeigersinn.
            val sorted = points.sortedBy { atan2(it.y - cy, it.x - cx) }
            val start = sorted.indices.minBy { sorted[it].x + sorted[it].y }
            return Quad(List(4) { sorted[(start + it) % 4] })
        }
    }
}

/**
 * Findet ein Blatt Papier auf einem Foto (helles Viereck vor dunklerem Hintergrund).
 *
 * Vorgehen auf einem kleinen Graustufenbild (etwa 300 px lange Kante):
 * 1. leicht weichzeichnen, Schwelle nach Otsu (trennt hell und dunkel automatisch),
 * 2. größte zusammenhängende helle Fläche suchen,
 * 3. deren konvexe Hülle bilden und das größte Viereck mit Ecken auf der Hülle wählen,
 * 4. nur annehmen, wenn die Fläche wirklich ein Viereck ist und einen vernünftigen Teil des Bildes einnimmt.
 *
 * Gibt null zurück, wenn kein Blatt eindeutig erkennbar ist (z. B. Bildschirmfotos, Papier füllt
 * schon das ganze Bild, heller Hintergrund). Dann bleibt das ganze Foto, und die Person kann die
 * Ecken selbst setzen. Ein falscher Zuschnitt wäre schlimmer als keiner.
 */
object DocumentDetector {

    /** Helligkeit 0..255 aus ARGB-Pixeln (Rec. 601). */
    fun luma(argb: IntArray): IntArray = IntArray(argb.size) { i ->
        val p = argb[i]
        (((p shr 16) and 0xFF) * 299 + ((p shr 8) and 0xFF) * 587 + (p and 0xFF) * 114) / 1000
    }

    fun detect(luma: IntArray, width: Int, height: Int): Quad? {
        require(luma.size == width * height)
        if (width < 24 || height < 24) return null
        val n = width * height
        val blurred = boxBlur(luma, width, height)
        val threshold = otsu(blurred)

        // Größte zusammenhängende helle Fläche (4er-Nachbarschaft).
        val label = IntArray(n)
        val queue = IntArray(n)
        var bestLabel = 0
        var bestArea = 0
        var next = 0
        for (start in 0 until n) {
            if (label[start] != 0 || blurred[start] <= threshold) continue
            next++
            var head = 0
            var tail = 0
            queue[tail++] = start
            label[start] = next
            while (head < tail) {
                val p = queue[head++]
                val x = p % width
                val y = p / width
                if (x > 0) tail = visit(p - 1, next, threshold, blurred, label, queue, tail)
                if (x < width - 1) tail = visit(p + 1, next, threshold, blurred, label, queue, tail)
                if (y > 0) tail = visit(p - width, next, threshold, blurred, label, queue, tail)
                if (y < height - 1) tail = visit(p + width, next, threshold, blurred, label, queue, tail)
            }
            if (tail > bestArea) { bestArea = tail; bestLabel = next }
        }
        val areaShare = bestArea.toDouble() / n
        if (areaShare < MIN_PAPER_SHARE || areaShare > MAX_PAPER_SHARE) return null

        // Randpunkte je Zeile → konvexe Hülle.
        val edge = ArrayList<Quad.Point>(height * 2)
        for (y in 0 until height) {
            var minX = -1
            var maxX = -1
            val row = y * width
            for (x in 0 until width) {
                if (label[row + x] == bestLabel) { if (minX < 0) minX = x; maxX = x }
            }
            if (minX >= 0) {
                edge += Quad.Point(minX.toDouble(), y.toDouble())
                if (maxX != minX) edge += Quad.Point(maxX.toDouble(), y.toDouble())
            }
        }
        var hull = convexHull(edge)
        if (hull.size < 4) return null
        if (hull.size > MAX_HULL_POINTS) {
            val step = hull.size.toDouble() / MAX_HULL_POINTS
            hull = List(MAX_HULL_POINTS) { hull[(it * step).toInt()] }
        }
        val corners = largestQuad(hull) ?: return null
        val quadAreaPx = abs(polygonArea(corners))
        val hullAreaPx = abs(polygonArea(hull))
        if (quadAreaPx <= 0 || hullAreaPx <= 0) return null
        // Die helle Fläche muss das Viereck gut ausfüllen (Text und Linien sind Löcher, daher nicht 100 %),
        // und die Hülle selbst muss nahezu viereckig sein.
        if (bestArea / quadAreaPx < MIN_FILL || quadAreaPx / hullAreaPx < MIN_QUAD_OF_HULL) return null

        val normalized = corners.map { Quad.Point((it.x + 0.5) / width, (it.y + 0.5) / height) }
        val quad = Quad.ordered(normalized).clamped()
        return quad.takeIf { it.isValid() && !it.isFull(0.01) }
    }

    private fun visit(q: Int, id: Int, threshold: Int, img: IntArray, label: IntArray, queue: IntArray, tail: Int): Int {
        if (label[q] != 0 || img[q] <= threshold) return tail
        label[q] = id
        queue[tail] = q
        return tail + 1
    }

    /** 3×3-Mittelwert, an den Rändern mit den vorhandenen Nachbarn. */
    private fun boxBlur(src: IntArray, w: Int, h: Int): IntArray {
        val out = IntArray(src.size)
        for (y in 0 until h) {
            for (x in 0 until w) {
                var sum = 0
                var count = 0
                for (dy in -1..1) {
                    val yy = y + dy
                    if (yy < 0 || yy >= h) continue
                    for (dx in -1..1) {
                        val xx = x + dx
                        if (xx < 0 || xx >= w) continue
                        sum += src[yy * w + xx]
                        count++
                    }
                }
                out[y * w + x] = sum / count
            }
        }
        return out
    }

    /** Schwelle nach Otsu: maximiert die Varianz zwischen hellen und dunklen Pixeln. */
    internal fun otsu(img: IntArray): Int {
        val hist = IntArray(256)
        img.forEach { hist[it.coerceIn(0, 255)]++ }
        val total = img.size.toDouble()
        var sumAll = 0.0
        for (i in 0..255) sumAll += i * hist[i].toDouble()
        var sumB = 0.0
        var weightB = 0.0
        var best = 0.0
        var threshold = 127
        for (t in 0..255) {
            weightB += hist[t]
            if (weightB == 0.0) continue
            val weightF = total - weightB
            if (weightF == 0.0) break
            sumB += t * hist[t].toDouble()
            val meanB = sumB / weightB
            val meanF = (sumAll - sumB) / weightF
            val between = weightB * weightF * (meanB - meanF) * (meanB - meanF)
            if (between > best) { best = between; threshold = t }
        }
        return threshold
    }

    /** Konvexe Hülle (Andrews Monotone Chain), Ecken im Uhrzeigersinn (Bildkoordinaten). */
    internal fun convexHull(points: List<Quad.Point>): List<Quad.Point> {
        val pts = points.distinct().sortedWith(compareBy({ it.x }, { it.y }))
        if (pts.size < 3) return pts
        fun cross(o: Quad.Point, a: Quad.Point, b: Quad.Point) = (a.x - o.x) * (b.y - o.y) - (a.y - o.y) * (b.x - o.x)
        val lower = ArrayList<Quad.Point>()
        for (p in pts) {
            while (lower.size >= 2 && cross(lower[lower.size - 2], lower[lower.size - 1], p) <= 0) lower.removeAt(lower.size - 1)
            lower += p
        }
        val upper = ArrayList<Quad.Point>()
        for (p in pts.asReversed()) {
            while (upper.size >= 2 && cross(upper[upper.size - 2], upper[upper.size - 1], p) <= 0) upper.removeAt(upper.size - 1)
            upper += p
        }
        lower.removeAt(lower.size - 1)
        upper.removeAt(upper.size - 1)
        return lower + upper
    }

    /** Größtes Viereck mit Ecken auf den Hüllpunkten (für jede Diagonale die besten Dreiecke beiderseits). */
    private fun largestQuad(hull: List<Quad.Point>): List<Quad.Point>? {
        val n = hull.size
        if (n < 4) return null
        fun tri(a: Quad.Point, b: Quad.Point, c: Quad.Point) = abs((b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)) / 2
        var best = -1.0
        var result: List<Quad.Point>? = null
        for (i in 0 until n) {
            for (k in i + 2 until n) {
                if (i == 0 && k == n - 1) continue
                var bestJ = -1
                var areaJ = -1.0
                for (j in i + 1 until k) {
                    val a = tri(hull[i], hull[j], hull[k])
                    if (a > areaJ) { areaJ = a; bestJ = j }
                }
                var bestL = -1
                var areaL = -1.0
                var l = (k + 1) % n
                while (l != i) {
                    val a = tri(hull[k], hull[l], hull[i])
                    if (a > areaL) { areaL = a; bestL = l }
                    l = (l + 1) % n
                }
                if (bestJ < 0 || bestL < 0) continue
                val total = areaJ + areaL
                if (total > best) {
                    best = total
                    result = listOf(hull[i], hull[bestJ], hull[k], hull[bestL])
                }
            }
        }
        return result
    }

    private fun polygonArea(poly: List<Quad.Point>): Double {
        var sum = 0.0
        for (i in poly.indices) {
            val a = poly[i]
            val b = poly[(i + 1) % poly.size]
            sum += a.x * b.y - b.x * a.y
        }
        return sum / 2
    }

    private const val MIN_PAPER_SHARE = 0.12
    private const val MAX_PAPER_SHARE = 0.97
    private const val MIN_FILL = 0.72
    private const val MIN_QUAD_OF_HULL = 0.90
    private const val MAX_HULL_POINTS = 160
}
