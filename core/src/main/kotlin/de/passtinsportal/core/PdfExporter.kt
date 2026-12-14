package de.passtinsportal.core

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.IOException

/**
 * Plattformabhängige Bildquelle (Android: BitmapFactory + EXIF; Tests: Java2D).
 * Seiten werden nacheinander geöffnet und sofort wieder geschlossen, nie alle gleichzeitig.
 */
interface PageImageSource {
    val pageCount: Int

    /**
     * Dekodiert Seite [index] mit angewandter Drehung (EXIF + Nutzer) und auf Weiß gelegter
     * Transparenz. Die lange Kante soll mindestens [minLongEdgePx] betragen, sofern das Original
     * so groß ist; größere Originale dürfen beim Dekodieren passend verkleinert werden.
     * @throws PageReadException wenn die Seite nicht gelesen werden kann
     */
    fun open(index: Int, minLongEdgePx: Int): PreparedPage
}

/** Ausschnitt [range] einer Quelle als eigene Quelle (für das Aufteilen auf mehrere Dateien). */
fun PageImageSource.slice(range: IntRange): PageImageSource {
    val parent = this
    require(range.first >= 0 && range.last < parent.pageCount && !range.isEmpty())
    return object : PageImageSource {
        override val pageCount: Int = range.last - range.first + 1
        override fun open(index: Int, minLongEdgePx: Int): PreparedPage = try {
            parent.open(range.first + index, minLongEdgePx)
        } catch (e: PageReadException) {
            throw PageReadException(index, e.reason, e)
        }
    }
}

interface PreparedPage : AutoCloseable {
    val widthPx: Int
    val heightPx: Int

    /** JPEG der Seite, verkleinert auf höchstens [maxLongEdgePx] lange Kante (nie vergrößert). */
    fun encodeJpeg(maxLongEdgePx: Int, quality: Int): ByteArray
}

class PageReadException(
    val pageIndex: Int,
    val reason: Reason,
    cause: Throwable? = null,
) : Exception("Seite ${pageIndex + 1}: $reason", cause) {
    enum class Reason { UNREADABLE, OUT_OF_MEMORY }
}

/** Öffnet eine fertige PDF unabhängig vom Schreiber und zählt die Seiten (Android: PdfRenderer). */
fun interface PdfVerifier {
    /** @throws Exception wenn die Datei sich nicht öffnen lässt */
    fun countPages(file: File): Int
}

fun interface StorageInfo {
    fun usableBytes(dir: File): Long

    companion object {
        val DEFAULT = StorageInfo { dir -> dir.usableSpace }
    }
}

data class ExportProgress(val phase: Phase, val page: Int, val pageCount: Int, val fraction: Float) {
    enum class Phase { PREPARING, OPTIMIZING, WRITING, VERIFYING }
}

sealed interface ExportResult {
    data class Success(
        val file: File,
        val sizeBytes: Long,
        val pageCount: Int,
        val limit: SizeLimit,
        /** Qualitätsstufe je Seite (Index in der Leiter). */
        val pageLevels: List<Int>,
        /** Pixelmaße je Seite in der PDF. */
        val pagePixels: List<Pair<Int, Int>>,
        val ladder: QualityLadder,
    ) : ExportResult {
        val strongestLevel: Int get() = pageLevels.max()
        /** true, wenn für das Limit spürbar komprimiert werden musste → Hinweis „bitte prüfen". */
        val qualityNotice: Boolean get() = strongestLevel >= QualityLadder.NOTICE_FROM_LEVEL
    }

    data class TooLarge(
        val limit: SizeLimit,
        /** Kleinstmögliche Größe bei noch lesbarer Qualität (Untergrenze), gemessen. */
        val minimumBytes: Long,
        val pageCount: Int,
        /** Vorschlag für mehrere Dateien; null, wenn schon eine einzelne Seite zu groß ist. */
        val splitSuggestion: List<IntRange>?,
        /** Seite, die allein schon zu groß ist (nur wenn [splitSuggestion] null ist). */
        val oversizedPage: Int?,
        /** Kleinstes Limit in ganzen MB, mit dem es passen würde. */
        val suggestedLimitMb: Int,
    ) : ExportResult

    /** Mehrere PDFs, jede für sich unter dem Limit und geprüft (Seiten der Reihe nach aufgeteilt). */
    data class SplitSuccess(val parts: List<Success>) : ExportResult {
        val pageCount: Int get() = parts.sumOf { it.pageCount }
        val limit: SizeLimit get() = parts.first().limit
        val qualityNotice: Boolean get() = parts.any { it.qualityNotice }
    }

    data class Failed(val error: ExportError) : ExportResult
}

sealed interface ExportError {
    data class PageUnreadable(val pageIndex: Int) : ExportError
    data class OutOfMemory(val pageIndex: Int) : ExportError
    data class NotEnoughStorage(val usableBytes: Long) : ExportError
    data class VerificationFailed(val detail: String) : ExportError
    data class Io(val detail: String) : ExportError
}

/**
 * Erzeugt aus den Seiten einer [PageImageSource] eine PDF unter einem [SizeLimit].
 *
 * Ablauf:
 * - Durchgang 1: jede Seite einmal dekodieren und auf der besten Stufe kodieren.
 *   Zeichnet sich ab, dass das Limit eng wird, werden ab dann gleich alle Stufen gemessen.
 * - Passt es nicht: fehlende Stufen nachmessen (Durchgang 2), dann [ExportPlanner].
 * - PDF schreiben, Bytes der fertigen Datei messen, mit unabhängigem [PdfVerifier] öffnen
 *   und Seitenzahl prüfen. Nur dann ist es ein Erfolg.
 *
 * Abbruch: über Coroutine-Abbruch; Arbeitsdateien und halbfertige Ausgabe werden gelöscht.
 */
class PdfExporter(
    private val verifier: PdfVerifier,
    private val ladder: QualityLadder = QualityLadder.DEFAULT,
    private val storage: StorageInfo = StorageInfo.DEFAULT,
) {

    suspend fun export(
        source: PageImageSource,
        limit: SizeLimit,
        workDir: File,
        output: File,
        format: PageFormat = PageFormat.A4,
        onProgress: (ExportProgress) -> Unit = {},
    ): ExportResult {
        val pageCount = source.pageCount
        require(pageCount > 0) { "Keine Seiten" }
        val target = limit.targetBytes
        val tmpOutput = File(output.parentFile, output.name + ".part")
        var success = false
        try {
            if (!workDir.isDirectory && !workDir.mkdirs()) return ExportResult.Failed(ExportError.Io("Arbeitsordner"))
            output.parentFile?.mkdirs()
            val usable = storage.usableBytes(workDir)
            if (usable < MIN_FREE_BYTES) return ExportResult.Failed(ExportError.NotEnoughStorage(usable))

            val candidates = List(pageCount) { arrayOfNulls<Candidate>(ladder.size) }
            val files = List(pageCount) { arrayOfNulls<File>(ladder.size) }
            var measureAll = false
            var level0Sum = 0L

            // Durchgang 1
            for (page in 0 until pageCount) {
                currentCoroutineContext().ensureActive()
                onProgress(ExportProgress(ExportProgress.Phase.PREPARING, page, pageCount, 0.6f * page / pageCount))
                if (page > 0 && !measureAll) {
                    val projected = level0Sum * pageCount / page
                    if (projected > target * 9 / 10) measureAll = true
                }
                val levels = if (measureAll) ladder.levels.indices.toList() else listOf(0)
                encodePage(source, page, levels, workDir, candidates, files)
                level0Sum += candidates[page][0]!!.length
            }

            var levels = List(pageCount) { 0 }
            var predicted = ExportPlanner.size(candidates.map { it.toList() }, levels, format)
            if (predicted > target) {
                // Durchgang 2: fehlende Stufen messen
                val missing = (0 until pageCount).filter { p -> candidates[p].any { it == null } }
                missing.forEachIndexed { n, page ->
                    currentCoroutineContext().ensureActive()
                    onProgress(
                        ExportProgress(ExportProgress.Phase.OPTIMIZING, page, pageCount, 0.6f + 0.3f * n / missing.size)
                    )
                    encodePage(source, page, ladder.levels.indices.filter { candidates[page][it] == null }, workDir, candidates, files)
                }
                when (val plan = ExportPlanner.plan(candidates.map { it.toList() }, target, format)) {
                    is ExportPlanner.Plan.TooLarge -> return tooLarge(limit, plan.minimumBytes, candidates, format)
                    is ExportPlanner.Plan.Fits -> { levels = plan.levels; predicted = plan.predictedBytes }
                }
            }

            currentCoroutineContext().ensureActive()
            onProgress(ExportProgress(ExportProgress.Phase.WRITING, pageCount, pageCount, 0.92f))
            val images = levels.mapIndexed { page, level ->
                val c = candidates[page][level]!!
                val file = files[page][level]!!
                JpegFile(file, JpegInfo(c.width, c.height, c.components))
            }
            val written = try {
                tmpOutput.outputStream().buffered(256 * 1024).use { PdfWriter.write(images, it, format) }
            } catch (e: IOException) {
                return ioFailure(e, workDir)
            }
            currentCoroutineContext().ensureActive()
            if (output.exists()) output.delete()
            if (!tmpOutput.renameTo(output)) return ExportResult.Failed(ExportError.Io("Umbenennen fehlgeschlagen"))

            // Prüfung der fertigen Datei – nicht der Vorhersage.
            onProgress(ExportProgress(ExportProgress.Phase.VERIFYING, pageCount, pageCount, 0.97f))
            val measured = output.length()
            if (measured != written || measured != predicted) {
                return ExportResult.Failed(
                    ExportError.VerificationFailed("Größe $measured, geschrieben $written, erwartet $predicted")
                )
            }
            if (!limit.accepts(measured)) {
                return ExportResult.Failed(ExportError.VerificationFailed("Größe $measured über Ziel $target"))
            }
            val pagesInFile = try {
                verifier.countPages(output)
            } catch (e: Exception) {
                return ExportResult.Failed(ExportError.VerificationFailed("PDF lässt sich nicht öffnen: ${e.message}"))
            }
            if (pagesInFile != pageCount) {
                return ExportResult.Failed(ExportError.VerificationFailed("$pagesInFile statt $pageCount Seiten"))
            }
            onProgress(ExportProgress(ExportProgress.Phase.VERIFYING, pageCount, pageCount, 1f))
            success = true
            return ExportResult.Success(
                file = output,
                sizeBytes = measured,
                pageCount = pageCount,
                limit = limit,
                pageLevels = levels,
                pagePixels = levels.mapIndexed { p, l -> candidates[p][l]!!.let { it.width to it.height } },
                ladder = ladder,
            )
        } catch (e: PageReadException) {
            return when (e.reason) {
                PageReadException.Reason.UNREADABLE -> ExportResult.Failed(ExportError.PageUnreadable(e.pageIndex))
                PageReadException.Reason.OUT_OF_MEMORY -> ExportResult.Failed(ExportError.OutOfMemory(e.pageIndex))
            }
        } catch (e: IOException) {
            return ioFailure(e, workDir)
        } finally {
            workDir.listFiles()?.forEach { if (it.name.startsWith(WORK_PREFIX)) it.delete() }
            tmpOutput.delete()
            if (!success) output.delete()
        }
    }

    private fun encodePage(
        source: PageImageSource,
        page: Int,
        levelIndices: List<Int>,
        workDir: File,
        candidates: List<Array<Candidate?>>,
        files: List<Array<File?>>,
    ) {
        if (levelIndices.isEmpty()) return
        val prepared = try {
            source.open(page, ladder.start.maxLongEdgePx)
        } catch (e: OutOfMemoryError) {
            throw PageReadException(page, PageReadException.Reason.OUT_OF_MEMORY, e)
        }
        prepared.use { p ->
            for (level in levelIndices) {
                val q = ladder[level]
                val jpeg = try {
                    JpegMetadata.strip(p.encodeJpeg(q.maxLongEdgePx, q.jpegQuality))
                } catch (e: OutOfMemoryError) {
                    throw PageReadException(page, PageReadException.Reason.OUT_OF_MEMORY, e)
                }
                val info = JpegInfo.parse(jpeg)
                val file = File(workDir, "${WORK_PREFIX}${page}_$level.jpg")
                file.writeBytes(jpeg)
                candidates[page][level] = Candidate(info.width, info.height, info.components, jpeg.size.toLong())
                files[page][level] = file
            }
        }
    }

    /**
     * Erzeugt mehrere PDFs: Seiten [parts] (fortlaufend, lückenlos) jeweils mit dem normalen Export.
     * Jede Datei bekommt dabei die beste Qualität, die in ihr Limit passt, und wird einzeln geprüft.
     * Schlägt ein Teil fehl oder wird abgebrochen, werden alle schon erzeugten Teile wieder gelöscht.
     * [onProgress] erhält den Index des Teils und dessen Fortschritt.
     */
    suspend fun exportSplit(
        source: PageImageSource,
        limit: SizeLimit,
        parts: List<IntRange>,
        workDir: File,
        outputs: List<File>,
        format: PageFormat = PageFormat.A4,
        onProgress: (part: Int, ExportProgress) -> Unit = { _, _ -> },
    ): ExportResult {
        require(parts.isNotEmpty() && parts.size == outputs.size)
        require(parts.flatMap { it.toList() } == (0 until source.pageCount).toList()) { "Teile müssen alle Seiten der Reihe nach abdecken" }
        val done = mutableListOf<ExportResult.Success>()
        var complete = false
        try {
            parts.forEachIndexed { i, range ->
                val result = export(source.slice(range), limit, workDir, outputs[i], format) { onProgress(i, it) }
                when (result) {
                    is ExportResult.Success -> done += result
                    is ExportResult.Failed -> return ExportResult.Failed(result.error.shifted(range.first))
                    // Kann nur passieren, wenn ein Teil wider Erwarten nicht mehr passt (Untergrenze wurde vorher gemessen).
                    is ExportResult.TooLarge -> return ExportResult.Failed(ExportError.VerificationFailed("Teil ${i + 1} passt nicht"))
                    is ExportResult.SplitSuccess -> error("verschachtelt")
                }
            }
            complete = true
            return ExportResult.SplitSuccess(done)
        } finally {
            if (!complete) done.forEach { it.file.delete() }
        }
    }

    private fun ExportError.shifted(offset: Int): ExportError = when (this) {
        is ExportError.PageUnreadable -> copy(pageIndex = pageIndex + offset)
        is ExportError.OutOfMemory -> copy(pageIndex = pageIndex + offset)
        else -> this
    }

    private fun tooLarge(
        limit: SizeLimit,
        minimumBytes: Long,
        candidates: List<Array<Candidate?>>,
        format: PageFormat,
    ): ExportResult.TooLarge {
        // Je Seite die kleinste Variante (Untergrenze) – Grundlage für den Aufteilungs-Vorschlag.
        val floor = candidates.map { arr -> arr.filterNotNull().minBy { it.length } }
        val split = ExportPlanner.splitSuggestion(floor, limit.targetBytes, format)
        val oversized = if (split == null) {
            floor.indices.first { PdfWriter.predictSize(listOf(floor[it].spec()), format) > limit.targetBytes }
        } else null
        return ExportResult.TooLarge(
            limit = limit,
            minimumBytes = minimumBytes,
            pageCount = candidates.size,
            splitSuggestion = split,
            oversizedPage = oversized,
            suggestedLimitMb = suggestLimitMb(minimumBytes),
        )
    }

    private fun ioFailure(e: IOException, dir: File): ExportResult {
        val usable = storage.usableBytes(dir)
        val noSpace = e.message?.let { "ENOSPC" in it || "No space" in it } == true || usable < MIN_FREE_BYTES
        return ExportResult.Failed(
            if (noSpace) ExportError.NotEnoughStorage(usable) else ExportError.Io(e.message ?: e.javaClass.simpleName)
        )
    }

    companion object {
        const val WORK_PREFIX = "seite_"
        /** Mindestens so viel freier Speicher wird vor dem Start verlangt. */
        const val MIN_FREE_BYTES = 30L * 1_000_000

        /** Kleinstes ganzzahliges MB-Limit, dessen Ziel (Limit minus Puffer) [bytes] fasst. */
        fun suggestLimitMb(bytes: Long): Int {
            var mb = 1
            while (SizeLimit(mb * SizeLimit.BYTES_PER_MB).targetBytes < bytes && mb < 100) mb++
            return mb
        }
    }
}
