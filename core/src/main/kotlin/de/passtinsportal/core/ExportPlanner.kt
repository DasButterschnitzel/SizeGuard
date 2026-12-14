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
    fun plan(candidates: List<List<Candidate?>>, target: Long, format: PageFormat = PageFormat.A4): Plan {
        require(candidates.isNotEmpty())
        require(candidates.all { it.isNotEmpty() && it[0] != null }) { "Stufe 0 fehlt" }

        val best = candidates.map { 0 }
        val bestSize = size(candidates, best, format)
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
            if (size(candidates, assignment, format) <= target) { uniform = level; break }
        }
        if (uniform < 0) {
            val floor = effective.map { it[levelCount - 1] }
            return Plan.TooLarge(size(candidates, floor, format))
        }

        // Schritt 3: gezielt verbessern.
        val current = IntArray(candidates.size) { uniform }          // logische Stufe
        val blocked = BooleanArray(candidates.size)
        var total = size(candidates, current.indices.map { effective[it][current[it]] }, format)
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
            val trial = size(candidates, current.indices.map { effective[it][current[it]] }, format)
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

    fun size(candidates: List<List<Candidate?>>, levels: List<Int>, format: PageFormat = PageFormat.A4): Long =
        PdfWriter.predictSize(levels.mapIndexed { page, level -> candidates[page][level]!!.spec() }, format)

    /**
     * Aufteilung auf mehrere Dateien: fortlaufende Seitengruppen, die jeweils als eigene PDF
     * (auf der Untergrenze) unter [target] passen. null, wenn schon eine einzelne Seite zu groß ist.
     *
     * 1. So wenige Dateien wie möglich (gierig von vorn – für fortlaufende Gruppen optimal).
     * 2. Bei gleicher Anzahl die Seiten so verteilen, dass die größte Datei möglichst klein wird.
     *    Dann haben alle Teile mehr Luft und bekommen beim eigentlichen Export bessere Qualität,
     *    statt dass die erste Datei randvoll ist und die letzte fast leer.
     * Jede Gruppe wird am Ende exakt mit [PdfWriter.predictSize] geprüft.
     */
    fun splitSuggestion(floorCandidates: List<Candidate>, target: Long, format: PageFormat = PageFormat.A4): List<IntRange>? {
        val n = floorCandidates.size
        if (n == 0) return emptyList()
        val specs = floorCandidates.map { it.spec() }
        fun exact(first: Int, last: Int) = PdfWriter.predictSize(specs.subList(first, last + 1), format)
        if (specs.indices.any { exact(it, it) > target }) return null

        val greedy = mutableListOf<IntRange>()
        var start = 0
        while (start < n) {
            var end = start
            while (end + 1 < n && exact(start, end + 1) <= target) end++
            greedy += start..end
            start = end + 1
        }
        val parts = greedy.size
        if (parts <= 1 || n > BALANCE_MAX_PAGES) return greedy

        // Ausgleich per dynamischer Programmierung über eine Näherung der Größe; geprüft wird exakt.
        val prefix = LongArray(n + 1)
        for (i in 0 until n) prefix[i + 1] = prefix[i] + specs[i].length
        fun approx(from: Int, to: Int) = prefix[to] - prefix[from] + APPROX_PAGE_OVERHEAD * (to - from) + APPROX_FILE_OVERHEAD
        val inf = Long.MAX_VALUE
        val best = Array(parts + 1) { LongArray(n + 1) { inf } }
        val cut = Array(parts + 1) { IntArray(n + 1) }
        best[0][0] = 0
        for (j in 1..parts) {
            for (i in j..n) {
                for (m in (j - 1) until i) {
                    if (best[j - 1][m] == inf) continue
                    val c = approx(m, i)
                    if (c > target) continue
                    val worst = maxOf(best[j - 1][m], c)
                    if (worst < best[j][i]) { best[j][i] = worst; cut[j][i] = m }
                }
            }
        }
        if (best[parts][n] == inf) return greedy
        val balanced = ArrayList<IntRange>(parts)
        var i = n
        for (j in parts downTo 1) {
            val m = cut[j][i]
            balanced.add(0, m until i)
            i = m
        }
        return if (balanced.all { exact(it.first, it.last) <= target }) balanced else greedy
    }

    /** Oberhalb dieser Seitenzahl wird nur gierig aufgeteilt (Rechenzeit). */
    private const val BALANCE_MAX_PAGES = 400
    private const val APPROX_PAGE_OVERHEAD = 600L
    private const val APPROX_FILE_OVERHEAD = 400L
}
