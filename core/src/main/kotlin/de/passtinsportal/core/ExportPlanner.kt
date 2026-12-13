package de.passtinsportal.core

/** Ein gemessenes JPEG einer Seite auf einer Qualitätsstufe. */
data class Candidate(val width: Int, val height: Int, val components: Int, val length: Long) {
    fun spec() = PdfWriter.ImageSpec(width, height, components, length)
}

/**
 * Wählt pro Seite eine Qualitätsstufe, sodass die fertige PDF höchstens [target] Bytes hat.
 *
 * Vorgehen:
 * 1. Alle Seiten auf der besten Stufe? Wenn das passt: fertig.
 * 2. Sonst die beste gemeinsame Stufe suchen, bei der alle Seiten zusammen passen.
 * 3. Den verbleibenden Platz nutzen: Seiten, deren Verbesserung wenig Bytes kostet, werden
 *    einzeln wieder auf bessere Stufen gehoben. Keine Seite wird schlechter als in Schritt 2.
 *    So werden nicht pauschal alle Seiten heruntergerechnet, nur weil einzelne Fotos groß sind.
 * 4. Passt selbst die Untergrenze nicht: [Plan.TooLarge] mit der kleinstmöglichen Größe.
 *
 * Die PDF-Größe wird dabei exakt über [PdfWriter.predictSize] berechnet – inklusive Overhead.
 */
object ExportPlanner {

    sealed interface Plan {
        /** [levels]: Stufen-Index je Seite (Index in [candidates] der jeweiligen Seite). */
        data class Fits(val levels: List<Int>, val predictedBytes: Long) : Plan
        data class TooLarge(val minimumBytes: Long) : Plan
    }

    /**
     * @param candidates je Seite eine Liste von Kandidaten, Index = Qualitätsstufe (0 = beste).
     *        null = nicht gemessen. Stufe 0 muss für jede Seite vorhanden sein.
     */
    fun plan(candidates: List<List<Candidate?>>, target: Long): Plan {
        require(candidates.isNotEmpty())
        require(candidates.all { it.isNotEmpty() && it[0] != null }) { "Stufe 0 fehlt" }

        val best = candidates.map { 0 }
        val bestSize = size(candidates, best)
        if (bestSize <= target) return Plan.Fits(best, bestSize)

        // Effektive Stufe: wenn eine schlechtere Stufe zufällig größer ist als eine bessere,
        // wird die bessere (kleinere) verwendet. Dadurch sinkt die Größe je Seite monoton.
        val levelCount = candidates.maxOf { it.size }
        val effective: List<IntArray> = candidates.map { pageCandidates ->
            IntArray(levelCount) { level ->
                var chosen = 0
                for (k in 0..minOf(level, pageCandidates.lastIndex)) {
                    val c = pageCandidates[k] ?: continue
                    if (c.length <= pageCandidates[chosen]!!.length) chosen = k
                }
                chosen
            }
        }

        var uniform = -1
        for (level in 0 until levelCount) {
            val assignment = effective.map { it[level] }
            if (size(candidates, assignment) <= target) { uniform = level; break }
        }
        if (uniform < 0) {
            val floor = effective.map { it[levelCount - 1] }
            return Plan.TooLarge(size(candidates, floor))
        }

        // Schritt 3: gezielt verbessern.
        val current = IntArray(candidates.size) { uniform }          // logische Stufe
        val blocked = BooleanArray(candidates.size)
        var total = size(candidates, current.indices.map { effective[it][current[it]] })
        while (true) {
            var pick = -1
            var pickDelta = Long.MAX_VALUE
            for (page in candidates.indices) {
                if (blocked[page] || current[page] == 0) continue
                val now = candidates[page][effective[page][current[page]]]!!.length
                val better = candidates[page][effective[page][current[page] - 1]]!!.length
                val delta = better - now
                if (delta < pickDelta) { pickDelta = delta; pick = page }
            }
            if (pick < 0) break
            current[pick]--
            val trial = size(candidates, current.indices.map { effective[it][current[it]] })
            if (trial <= target) {
                total = trial
            } else {
                current[pick]++
                blocked[pick] = true
            }
        }
        val levels = current.indices.map { effective[it][current[it]] }
        return Plan.Fits(levels, total)
    }

    fun size(candidates: List<List<Candidate?>>, levels: List<Int>): Long =
        PdfWriter.predictSize(levels.mapIndexed { page, level -> candidates[page][level]!!.spec() })

    /**
     * Vorschlag „weniger Seiten pro Datei": fortlaufende Seitengruppen, die jeweils als eigene PDF
     * (auf der Untergrenze) unter [target] passen. null, wenn schon eine einzelne Seite zu groß ist.
     * Es wird nichts automatisch aufgeteilt – das ist nur ein Hinweis für die Person.
     */
    fun splitSuggestion(floorCandidates: List<Candidate>, target: Long): List<IntRange>? {
        val groups = mutableListOf<IntRange>()
        var start = 0
        while (start < floorCandidates.size) {
            if (PdfWriter.predictSize(listOf(floorCandidates[start].spec())) > target) return null
            var end = start
            while (end + 1 < floorCandidates.size &&
                PdfWriter.predictSize(floorCandidates.subList(start, end + 2).map { it.spec() }) <= target
            ) end++
            groups += start..end
            start = end + 1
        }
        return groups
    }
}
