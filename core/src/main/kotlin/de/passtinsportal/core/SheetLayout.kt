package de.passtinsportal.core

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Zwei Fotos auf einem Blatt, etwa Vorder- und Rückseite eines Ausweises.
 * Querformatige Teile liegen übereinander, sonst nebeneinander. Beide Teile werden auf dieselbe
 * Breite (übereinander) bzw. Höhe (nebeneinander) gebracht, mit weißem Rand und Abstand.
 */
object SheetLayout {

    data class Placement(val left: Int, val top: Int, val width: Int, val height: Int)
    data class Sheet(val width: Int, val height: Int, val first: Placement, val second: Placement)

    /** Rand und Abstand in Anteilen der gemeinsamen Kante. */
    const val MARGIN = 0.05
    const val GAP = 0.06

    /** Übereinander, wenn beide Teile querformatig sind (Ausweiskarten), sonst nebeneinander. */
    fun isStacked(w1: Int, h1: Int, w2: Int, h2: Int): Boolean = w1 > h1 && w2 > h2

    /**
     * @param edge gemeinsame Kante in Pixeln: Breite beider Teile (übereinander) oder Höhe (nebeneinander)
     */
    fun combine(w1: Int, h1: Int, w2: Int, h2: Int, edge: Int): Sheet {
        require(w1 > 0 && h1 > 0 && w2 > 0 && h2 > 0 && edge > 0)
        val margin = max(1, (edge * MARGIN).roundToInt())
        val gap = max(1, (edge * GAP).roundToInt())
        val stacked = isStacked(w1, h1, w2, h2)
        return if (stacked) {
            val a = max(1, (edge.toDouble() * h1 / w1).roundToInt())
            val b = max(1, (edge.toDouble() * h2 / w2).roundToInt())
            Sheet(
                width = edge + 2 * margin,
                height = a + gap + b + 2 * margin,
                first = Placement(margin, margin, edge, a),
                second = Placement(margin, margin + a + gap, edge, b),
            )
        } else {
            val a = max(1, (edge.toDouble() * w1 / h1).roundToInt())
            val b = max(1, (edge.toDouble() * w2 / h2).roundToInt())
            Sheet(
                width = a + gap + b + 2 * margin,
                height = edge + 2 * margin,
                first = Placement(margin, margin, a, edge),
                second = Placement(margin + a + gap, margin, b, edge),
            )
        }
    }
}
