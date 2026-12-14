package de.passtinsportal.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportPlannerTest {

    /** Kandidaten mit gegebenen Längen je Stufe (Maße fix). */
    private fun page(vararg lengths: Long) = lengths.map { Candidate(2000, 3000, 3, it) }

    private fun overhead(pages: Int) = PdfWriter.predictSize(List(pages) { PdfWriter.ImageSpec(2000, 3000, 3, 0) })

    @Test
    fun `passt auf bester Stufe - keine Verschlechterung`() {
        val c = listOf(page(1_000_000, 500_000), page(1_000_000, 500_000))
        val plan = ExportPlanner.plan(c, 4_900_000) as ExportPlanner.Plan.Fits
        assertEquals(listOf(0, 0), plan.levels)
        assertEquals(ExportPlanner.size(c, listOf(0, 0)), plan.predictedBytes)
        assertTrue(plan.predictedBytes - 2_000_000 in 1..overhead(2) + 100)
    }

    @Test
    fun `nur so weit absenken wie noetig, guenstige Seiten bleiben besser`() {
        // Seite 0: Textseite, wird kaum kleiner. Seite 1+2: große Fotos.
        val c = listOf(
            page(300_000, 280_000, 260_000, 240_000),
            page(3_000_000, 2_000_000, 1_500_000, 1_000_000),
            page(3_000_000, 2_000_000, 1_500_000, 1_000_000),
        )
        val target = 4_400_000L
        val plan = ExportPlanner.plan(c, target) as ExportPlanner.Plan.Fits
        assertTrue(plan.predictedBytes <= target)
        // gemeinsame Stufe wäre 1 (300k+2M+2M ≈ 4,28 MB); Textseite darf zurück auf Stufe 0
        assertEquals(0, plan.levels[0])
        assertTrue(plan.levels.all { it <= 1 })
        assertEquals(plan.predictedBytes, ExportPlanner.size(c, plan.levels))
    }

    @Test
    fun `keine Seite wird schlechter als die gemeinsame Stufe`() {
        val c = List(5) { i -> page(2_000_000L + i * 10_000, 1_200_000, 900_000, 700_000, 500_000) }
        val target = 5_000_000L
        val plan = ExportPlanner.plan(c, target) as ExportPlanner.Plan.Fits
        val uniform = (0 until 5).first { lvl -> ExportPlanner.size(c, List(5) { lvl }) <= target }
        assertTrue(plan.levels.all { it <= uniform })
        assertTrue(plan.predictedBytes <= target)
    }

    @Test
    fun `zu gross selbst an der Untergrenze`() {
        val c = listOf(page(5_000_000, 4_000_000), page(5_000_000, 4_000_000))
        val plan = ExportPlanner.plan(c, 4_900_000) as ExportPlanner.Plan.TooLarge
        assertEquals(ExportPlanner.size(c, listOf(1, 1)), plan.minimumBytes)
        assertTrue(plan.minimumBytes > 8_000_000)
    }

    @Test
    fun `nicht monotone Stufen - kleinere bessere Stufe wird bevorzugt`() {
        // Stufe 2 ist hier größer als Stufe 1 → effektiv bleibt die Seite auf Stufe 1
        val c = listOf(page(3_000_000, 1_000_000, 1_100_000, 900_000))
        val plan = ExportPlanner.plan(c, 1_050_000) as ExportPlanner.Plan.Fits
        assertEquals(listOf(1), plan.levels)
    }

    @Test
    fun `Aufteilungs-Vorschlag in fortlaufende Gruppen`() {
        val floor = List(10) { Candidate(2000, 1500, 3, 700_000) }
        val groups = ExportPlanner.splitSuggestion(floor, 1_960_000)!!
        assertEquals(listOf(0..1, 2..3, 4..5, 6..7, 8..9), groups)
        groups.forEach { g -> assertTrue(PdfWriter.predictSize(floor.slice(g).map { it.spec() }) <= 1_960_000) }

        val oneTooBig = listOf(Candidate(2000, 1500, 3, 100_000), Candidate(2000, 1500, 3, 3_000_000))
        assertNull(ExportPlanner.splitSuggestion(oneTooBig, 1_960_000))
    }

    @Test
    fun `Aufteilung gleicht aus - gleiche Anzahl Dateien, groesste Datei kleiner`() {
        // 7 Seiten à 1,3 MB unter 4,9 MB: gierig wären es 3 + 3 + 1 Seiten, ausgeglichen 3 + 2 + 2.
        val floor = List(7) { Candidate(2000, 1500, 3, 1_300_000) }
        val target = 4_900_000L
        val groups = ExportPlanner.splitSuggestion(floor, target)!!
        assertEquals(3, groups.size)
        assertEquals((0 until 7).toList(), groups.flatMap { it.toList() })
        assertEquals(listOf(3, 2, 2), groups.map { it.count() }.sortedDescending())
        groups.forEach { g -> assertTrue(PdfWriter.predictSize(floor.slice(g).map { it.spec() }) <= target) }

        // Unterschiedlich große Seiten: die größte Datei ist nicht größer als bei der gierigen Aufteilung.
        val mixed = listOf(400_000L, 2_500_000, 300_000, 2_000_000, 900_000, 1_800_000, 200_000, 2_400_000).map { Candidate(2000, 1500, 3, it) }
        val balanced = ExportPlanner.splitSuggestion(mixed, target)!!
        val maxBalanced = balanced.maxOf { g -> PdfWriter.predictSize(mixed.slice(g).map { it.spec() }) }
        assertTrue(balanced.all { g -> PdfWriter.predictSize(mixed.slice(g).map { it.spec() }) <= target })
        assertEquals((0 until 8).toList(), balanced.flatMap { it.toList() })
        assertTrue("größte Datei $maxBalanced", maxBalanced <= 4_450_000) // gierig wären es 4,7 MB
    }

    @Test
    fun `Limit-Vorschlag in ganzen MB beruecksichtigt den Puffer`() {
        assertEquals(5, PdfExporter.suggestLimitMb(4_900_000))
        assertEquals(6, PdfExporter.suggestLimitMb(4_900_001))
        assertEquals(1, PdfExporter.suggestLimitMb(10))
    }
}
