package de.passtinsportal.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.passtinsportal.app.PasstInsPortalApp
import de.passtinsportal.app.data.Draft
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.data.DraftStore
import de.passtinsportal.app.data.ImageImporter
import de.passtinsportal.app.data.ImportProblem
import de.passtinsportal.app.data.ImportResult
import de.passtinsportal.app.data.PageCombiner
import de.passtinsportal.app.data.PdfImporter
import de.passtinsportal.app.data.SavedPdf
import de.passtinsportal.app.R
import de.passtinsportal.app.export.AndroidPageSource
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.EdgeDetection
import de.passtinsportal.app.export.PageInput
import de.passtinsportal.app.export.PageRenderer
import de.passtinsportal.app.support.DeviceInfo
import de.passtinsportal.app.support.SupportReport
import de.passtinsportal.core.ColorMode
import de.passtinsportal.core.ExportProgress
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.FileNames
import de.passtinsportal.core.PageFormat
import de.passtinsportal.core.PdfExporter
import de.passtinsportal.core.Quad
import de.passtinsportal.core.SizeLimit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

enum class Screen { START, PAGES, CROP, SETTINGS, EXPORTING, RESULT, TOO_LARGE, ERROR, PREVIEW, LIBRARY, INFO, SUPPORT }

/** Bildschirme, die über einen anderen gelegt werden und mit „Zurück" dorthin zurückkehren. */
private val OVERLAYS = setOf(Screen.PREVIEW, Screen.LIBRARY, Screen.INFO, Screen.SUPPORT)

/** Welche PDF die Vorschau zeigt (Ergebnis oder Eintrag aus „Meine PDFs"). */
data class PreviewTarget(val file: File, val pageCount: Int)

sealed interface UiMessage {
    data class Saved(val fileName: String) : UiMessage
    data object SaveFailed : UiMessage
    data object ShareFailed : UiMessage
    data class PageRemoved(val pageNumber: Int) : UiMessage
    data class Deleted(val fileName: String) : UiMessage
    data object RenameFailed : UiMessage
    /** „Alle automatisch zuschneiden": bei [cropped] von [total] Seiten wurde ein Blatt erkannt. */
    data class AutoCropped(val cropped: Int, val total: Int) : UiMessage
    data class SavedAll(val count: Int) : UiMessage
    /** Seiten aus einer PDF übernommen (als Bilder). */
    data class PdfImported(val pageCount: Int) : UiMessage
    /** Seiten [first] und [first]+1 liegen jetzt auf einem Blatt. */
    /** Seitennummern (1-basiert) vor dem Zusammenlegen. */
    data class PagesCombined(val first: Int, val second: Int) : UiMessage
    data object CombineFailed : UiMessage
    data object CameraUnavailable : UiMessage
    data object PdfPickerUnavailable : UiMessage
}

/** Für „Rückgängig" nach dem Zusammenfügen zweier Seiten. */
/** [secondIndex]: Position der zweiten Seite vor dem Zusammenlegen, damit „Rückgängig“ sie dorthin zurücklegt. */
/** „Problem melden": die technischen Angaben, wie sie in der E-Mail stehen würden. */
data class SupportDraft(val details: String, val includesCrash: Boolean)

data class CombineUndo(val first: DraftPage, val second: DraftPage, val combinedId: String, val secondIndex: Int)

data class UiState(
    val draft: Draft = Draft(),
    val screen: Screen = Screen.START,
    val importing: Boolean = false,
    val importProblems: List<ImportProblem> = emptyList(),
    val customLimitSelected: Boolean = false,
    val customLimitText: String = "",
    val customLimitError: Boolean = false,
    val progress: ExportProgress? = null,
    val result: ExportResult? = null,
    val lastRemoved: Pair<Int, DraftPage>? = null,
    val message: UiMessage? = null,
    val confirmStartOver: Boolean = false,
    /** „Meine PDFs", neueste zuerst. */
    val library: List<SavedPdf> = emptyList(),
    /** Rücksprungziele für Überlagerungen (Vorschau, Meine PDFs, Info). */
    val backStack: List<Screen> = emptyList(),
    val preview: PreviewTarget? = null,
    val confirmDelete: SavedPdf? = null,
    val confirmDeleteAll: Boolean = false,
    val renaming: SavedPdf? = null,
    /** Vorgabe-Dateiname in der Sprache des Geräts („Unterlagen", „Documents" …). */
    val defaultFileBase: String = FileNames.DEFAULT_BASE,
    /** Seite, die gerade zugeschnitten wird (Index), nur auf [Screen.CROP]. */
    val cropIndex: Int? = null,
    /** Beim Aufteilen: welcher Teil gerade entsteht (Index, Anzahl). */
    val exportPart: Pair<Int, Int>? = null,
    /** „Alle automatisch zuschneiden" läuft. */
    val autoCropping: Boolean = false,
    /** Zwei Seiten werden gerade auf ein Blatt gelegt. */
    val combining: Boolean = false,
    val lastCombined: CombineUndo? = null,
    /** Fehlerbericht vom letzten Absturz, solange er weder gesendet noch verworfen ist. */
    val crashReport: String? = null,
    /** Beim Start einmal fragen, ob der Fehlerbericht gesendet werden soll. */
    val crashPrompt: Boolean = false,
    val support: SupportDraft? = null,
    /** Keine Mail-App gefunden: Adresse zum Abschreiben und Kopieren anzeigen. */
    val supportNoMailApp: Boolean = false,
) {
    val pages: List<DraftPage> get() = draft.pages
    val fileName: String get() = FileNames.sanitize(draft.fileBaseName, defaultFileBase)

    /** Gültiges Limit oder null (bei ungültiger eigener Eingabe). */
    val effectiveLimit: SizeLimit?
        get() = if (customLimitSelected) SizeLimit.parseMegabytes(customLimitText) else draft.limit
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PasstInsPortalApp
    private val files = app.files
    private val store = DraftStore(files)
    private val library = app.library
    val thumbnails = app.thumbnails
    private val importer = ImageImporter(application.contentResolver, files, thumbnails)
    private val pdfBackend = app.pdfBackend
    private val pdfImporter = PdfImporter(application.contentResolver, files, pdfBackend, thumbnails)
    private val combiner = PageCombiner(files)
    private val exporter = PdfExporter(verifier = pdfBackend.verifier)
    private val log = app.sessionLog
    private val crashStore = app.crashStore

    /**
     * Vorgabenamen aller App-Sprachen; ein Entwurf mit einem davon folgt der aktuellen Sprache.
     * Steht vor [_state], weil [initialState] sie schon beim Erzeugen braucht.
     */
    private val knownDefaultBases: Set<String> by lazy { defaultFileBasesOfAllLanguages(app) }

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var exportJob: Job? = null
    private var renderer: PageRenderer? = null
    private var rendererFile: File? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    private val renderDispatcher = Dispatchers.IO.limitedParallelism(1)

    private fun texts() = Texts(app.resources, app.resources.configuration.locales[0])

    private val defaultFileBase: String get() = texts().defaultFileBase

    /** Seitenformat für neue Entwürfe: US Letter in Nord- und Teilen Lateinamerikas, sonst A4. */
    private val defaultPageFormat: PageFormat get() = PageFormat.defaultFor(app.resources.configuration.locales[0].country)

    /** Eigenes Limit (keine der Vorgaben 2/5/10 MB) als vorausgefülltes Eingabefeld. */
    private fun customLimitFields(limit: SizeLimit): Pair<Boolean, String> {
        val custom = limit.limitBytes !in SizeLimit.PRESETS_MB.map { it * SizeLimit.BYTES_PER_MB }
        return custom to (if (custom) texts().limitNumber(limit) else "")
    }

    private fun initialState(): UiState {
        val base = defaultFileBase
        // Ein Entwurf, der z. B. auf Deutsch begonnen wurde, heißt nach dem Umstellen auf Englisch
        // „Documents" statt „Unterlagen". Selbst gewählte Namen bleiben.
        val draft = store.load(base, defaultPageFormat).let {
            it.copy(fileBaseName = FileNames.followLanguage(it.fileBaseName, knownDefaultBases, base))
        }
        // Entwurfsseiten ohne Datei (z. B. nach Speicherbereinigung durch das System) nicht stillschweigend
        // weiterführen: sie werden beim Start als Problem gemeldet.
        val (present, missing) = draft.pages.partition { files.draftFile(it.fileName).exists() }
        val (custom, customText) = customLimitFields(draft.limit)
        val crash = crashStore.load()
        return UiState(
            crashReport = crash,
            crashPrompt = crash != null && !crashStore.asked,
            library = library.list(),
            draft = draft.copy(pages = present),
            screen = if (present.isEmpty()) Screen.START else Screen.PAGES,
            importProblems = missing.map { ImportProblem(it.displayName, ImportProblem.Reason.IO) },
            customLimitSelected = custom,
            customLimitText = customText,
            defaultFileBase = base,
        )
    }

    /**
     * Die Sprache wurde gewechselt, während die App lief (Android → Apps → Sizeguard → Sprache oder
     * Systemsprache). [base] ist der Vorgabename in der neuen Sprache, so wie die Oberfläche ihn zeigt.
     */
    fun onDefaultFileBaseChanged(base: String) {
        val previous = _state.value.defaultFileBase
        if (previous == base) return
        _state.update { it.copy(defaultFileBase = base) }
        val current = _state.value.draft.fileBaseName
        val followed = FileNames.followLanguage(current, knownDefaultBases + previous, base)
        if (followed != current) updateDraft { it.copy(fileBaseName = followed) }
    }

    private fun updateDraft(transform: (Draft) -> Draft) {
        _state.update { it.copy(draft = transform(it.draft)) }
        val draft = _state.value.draft
        viewModelScope.launch(Dispatchers.IO) {
            try { store.save(draft) } catch (e: java.io.IOException) { /* nächste Änderung speichert erneut */ }
        }
    }

    // ---------- Fotos ----------

    fun onPhotosPicked(uris: List<Uri>) = importAll(uris)

    /**
     * Übernimmt Fotos und PDFs in der gegebenen Reihenfolge. PDFs werden an ihren ersten Bytes erkannt
     * (nicht am Dateinamen) und Seite für Seite als Bilder übernommen. [after] läuft danach auf einem
     * Hintergrund-Thread, etwa um ein Kamerafoto zu löschen.
     */
    private fun importAll(uris: List<Uri>, after: () -> Unit = {}) {
        if (uris.isEmpty()) return
        _state.update { it.copy(importing = true) }
        viewModelScope.launch {
            val (result, pdfPages) = withContext(Dispatchers.IO) {
                val pages = mutableListOf<DraftPage>()
                val problems = mutableListOf<ImportProblem>()
                var fromPdf = 0
                for (uri in uris) {
                    val r = if (isPdf(uri)) pdfImporter.import(uri, ::pdfPageName).also { fromPdf += it.pages.size } else importer.import(listOf(uri))
                    pages += r.pages
                    problems += r.problems
                }
                try { after() } catch (e: Exception) { }
                ImportResult(pages, problems) to fromPdf
            }
            log.add(
                "import: items=${uris.size} pages=${result.pages.size} fromPdf=$pdfPages problems=" +
                    result.problems.joinToString(",", "[", "]") { p -> listOfNotNull(p.reason.name, p.format?.name).joinToString("/") },
            )
            updateDraft { it.copy(pages = it.pages + result.pages) }
            _state.update {
                it.copy(
                    importing = false,
                    importProblems = result.problems,
                    screen = if (it.draft.pages.isEmpty()) Screen.START else Screen.PAGES,
                    message = if (pdfPages > 0) UiMessage.PdfImported(pdfPages) else it.message,
                )
            }
        }
    }

    private fun isPdf(uri: Uri): Boolean = try {
        app.contentResolver.openInputStream(uri)?.use { input ->
            val head = ByteArray(1100)
            val n = input.read(head)
            n > 0 && PdfImporter.isPdf(head.copyOf(n))
        } ?: false
    } catch (e: Exception) {
        false
    }

    private fun pdfPageName(fileName: String, page: Int): String = app.resources.getString(R.string.pdf_page_name, fileName, page)

    /** Eine PDF aus der Dateiauswahl des Systems („PDF verkleinern"). */
    fun onPdfPicked(uri: Uri?) {
        if (uri != null) importAll(listOf(uri))
    }

    // ---------- Kamera ----------

    /** Neue Datei für ein Kamerafoto. Die Kamera-App erhält Schreibzugriff nur auf genau diese Datei. */
    fun newCameraFile(): File {
        files.cameraDir.mkdirs()
        val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.ROOT).format(java.util.Date())
        return File(files.cameraDir, "IMG_$stamp.jpg")
    }

    /** Ergebnis der Kamera: Foto übernehmen und die Datei im Cache danach löschen. */
    fun onPhotoTaken(file: File, success: Boolean) {
        if (!success || !file.exists() || file.length() == 0L) {
            file.delete()
            return
        }
        importAll(listOf(Uri.fromFile(file))) { file.delete() }
    }

    fun onCameraUnavailable() {
        log.add("camera app unavailable")
        _state.update { it.copy(message = UiMessage.CameraUnavailable) }
    }

    fun onPdfPickerUnavailable() {
        log.add("pdf picker unavailable")
        _state.update { it.copy(message = UiMessage.PdfPickerUnavailable) }
    }

    // ---------- Zwei Seiten auf ein Blatt ----------

    /** Legt Seite [index] und die folgende auf ein Blatt (TalkBack-Aktion an der Seitenkarte). */
    fun combineWithNext(index: Int) = combinePages(index, index + 1)

    /**
     * Legt zwei Seiten auf ein Blatt, z. B. Vorder- und Rückseite einer Karte. Sie müssen nicht nebeneinander liegen.
     * Die frühere Seite der Liste kommt nach oben bzw. links, das Blatt nimmt ihren Platz ein, die andere Seite
     * verschwindet aus der Liste. „Rückgängig“ stellt beide an ihren alten Plätzen wieder her.
     */
    fun combinePages(a: Int, b: Int) {
        val s = _state.value
        if (s.combining || s.importing || a == b || a !in s.pages.indices || b !in s.pages.indices) return
        val (i, j) = if (a < b) a to b else b to a
        val first = s.pages[i]
        val second = s.pages[j]
        _state.update { it.copy(combining = true) }
        viewModelScope.launch {
            val name = app.resources.getString(R.string.combined_page_name)
            val combined = withContext(Dispatchers.Default) { combiner.combine(first, second, name) }
            val now = _state.value.pages
            // Während des Zusammenlegens darf sich nichts verschoben haben, sonst lieber nichts ändern.
            if (combined == null || now.getOrNull(i)?.id != first.id || now.getOrNull(j)?.id != second.id) {
                combined?.let { withContext(Dispatchers.IO) { files.draftFile(it.fileName).delete() } }
                log.add("combine failed: ${if (combined == null) "render" else "list changed"}")
                _state.update { it.copy(combining = false, message = UiMessage.CombineFailed) }
                return@launch
            }
            updateDraft { d ->
                d.copy(pages = d.pages.toMutableList().apply { this[i] = combined; removeAt(j) })
            }
            log.add("combine ok: pages ${i + 1}+${j + 1}")
            _state.update {
                it.copy(
                    combining = false,
                    lastCombined = CombineUndo(first, second, combined.id, j),
                    message = UiMessage.PagesCombined(i + 1, j + 1),
                )
            }
        }
    }

    fun undoCombine() {
        val undo = _state.value.lastCombined ?: return
        updateDraft { d ->
            val k = d.pages.indexOfFirst { it.id == undo.combinedId }
            if (k < 0) {
                d
            } else {
                d.copy(
                    pages = d.pages.toMutableList().apply {
                        this[k] = undo.first
                        add(undo.secondIndex.coerceIn(k + 1, size), undo.second)
                    },
                )
            }
        }
        _state.update { it.copy(lastCombined = null) }
    }

    /** Fotos, die eine andere App mit „Teilen" geschickt hat: wie ausgewählte Fotos anhängen. */
    fun onPhotosShared(uris: List<Uri>) {
        if (uris.isEmpty()) return
        if (_state.value.screen == Screen.EXPORTING) return
        _state.update { it.copy(backStack = emptyList(), preview = null) }
        onPhotosPicked(uris)
    }

    fun dismissImportProblems() = _state.update { it.copy(importProblems = emptyList()) }

    fun movePage(index: Int, delta: Int) {
        val pages = _state.value.pages
        val target = index + delta
        if (index !in pages.indices || target !in pages.indices) return
        updateDraft { d ->
            val list = d.pages.toMutableList()
            val p = list.removeAt(index)
            list.add(target, p)
            d.copy(pages = list)
        }
    }

    /** Dreht um 90° im Uhrzeigersinn; ein Zuschnitt dreht mit. */
    fun rotatePage(index: Int) = updateDraft { d ->
        d.copy(pages = d.pages.mapIndexed { i, p ->
            if (i == index) p.copy(rotation = (p.rotation + 90) % 360, crop = p.crop?.rotatedClockwise()) else p
        })
    }

    // ---------- Zuschneiden ----------

    fun openCrop(index: Int) {
        if (index !in _state.value.pages.indices) return
        _state.update { it.copy(screen = Screen.CROP, cropIndex = index, backStack = emptyList()) }
    }

    fun closeCrop() = _state.update {
        it.copy(screen = if (it.pages.isEmpty()) Screen.START else Screen.PAGES, cropIndex = null)
    }

    /** Übernimmt den Zuschnitt (null oder ganzes Bild = kein Zuschnitt) und kehrt zur Seitenliste zurück. */
    fun applyCrop(index: Int, quad: Quad?) {
        val crop = quad?.clamped()?.takeIf { it.isValid() && !it.isFull() }
        updateDraft { d -> d.copy(pages = d.pages.mapIndexed { i, p -> if (i == index) p.copy(crop = crop) else p }) }
        closeCrop()
    }

    /** Ganzes Foto (ohne Zuschnitt, aber gedreht) für den Zuschnitt-Bildschirm. */
    suspend fun loadCropSource(page: DraftPage): Bitmap? = withContext(Dispatchers.IO) {
        try {
            BitmapLoader.loadUpright(files.draftFile(page.fileName), page.rotation, CROP_EDGE, 48L * 1024 * 1024)
        } catch (e: OutOfMemoryError) {
            null
        }
    }

    /** Vorschlag für die Papierecken; null, wenn kein Blatt erkennbar ist. */
    suspend fun detectEdges(bitmap: Bitmap): Quad? = withContext(Dispatchers.Default) {
        try { EdgeDetection.detect(bitmap) } catch (e: Exception) { null } catch (e: OutOfMemoryError) { null }
    }

    /** Sucht auf allen Seiten ohne Zuschnitt das Blatt und schneidet zu, wo es eindeutig erkannt wird. */
    fun autoCropAll() {
        val pages = _state.value.pages
        if (pages.isEmpty() || _state.value.autoCropping) return
        _state.update { it.copy(autoCropping = true) }
        viewModelScope.launch {
            val found = withContext(Dispatchers.Default) {
                pages.filter { it.crop == null }.mapNotNull { page ->
                    val bmp = try {
                        BitmapLoader.loadUpright(files.draftFile(page.fileName), page.rotation, AUTO_CROP_EDGE, 16L * 1024 * 1024)
                    } catch (e: OutOfMemoryError) { null } ?: return@mapNotNull null
                    val quad = try { EdgeDetection.detect(bmp) } catch (e: Exception) { null }
                    bmp.recycle()
                    quad?.let { page.id to it }
                }.toMap()
            }
            if (found.isNotEmpty()) {
                updateDraft { d -> d.copy(pages = d.pages.map { p -> found[p.id]?.let { q -> if (p.crop == null) p.copy(crop = q) else p } ?: p }) }
            }
            log.add("auto crop: ${found.size}/${pages.size}")
            _state.update { it.copy(autoCropping = false, message = UiMessage.AutoCropped(found.size, pages.size)) }
        }
    }

    fun removePage(index: Int) {
        val page = _state.value.pages.getOrNull(index) ?: return
        updateDraft { d -> d.copy(pages = d.pages.filterIndexed { i, _ -> i != index }) }
        _state.update {
            it.copy(
                lastRemoved = index to page,
                message = UiMessage.PageRemoved(index + 1),
                screen = if (it.draft.pages.isEmpty()) Screen.START else it.screen,
            )
        }
    }

    fun undoRemove() {
        val (index, page) = _state.value.lastRemoved ?: return
        updateDraft { d ->
            val list = d.pages.toMutableList()
            list.add(index.coerceAtMost(list.size), page)
            d.copy(pages = list)
        }
        _state.update { it.copy(lastRemoved = null, screen = if (it.screen == Screen.START) Screen.PAGES else it.screen) }
    }

    fun askStartOver() = _state.update { it.copy(confirmStartOver = true) }
    fun dismissStartOver() = _state.update { it.copy(confirmStartOver = false) }

    fun startOver() {
        exportJob?.cancel()
        closeRenderer()
        thumbnails.clear()
        val keepLimit = _state.value.draft.limit
        val base = _state.value.defaultFileBase
        val fresh = Draft(limit = keepLimit, fileBaseName = base, pageFormat = _state.value.draft.pageFormat)
        viewModelScope.launch(Dispatchers.IO) {
            files.deleteDraft()
            store.save(fresh)
        }
        // „Meine PDFs" bleibt erhalten; nur der Entwurf wird verworfen. Ein eigenes Limit bleibt auswählbar.
        val (custom, customText) = customLimitFields(keepLimit)
        _state.value = UiState(
            draft = fresh, screen = Screen.START, library = _state.value.library,
            customLimitSelected = custom, customLimitText = customText, defaultFileBase = base,
        )
    }

    // ---------- Navigation ----------

    fun goToSettings() = _state.update { it.copy(screen = Screen.SETTINGS, backStack = emptyList()) }
    fun goToPages() = _state.update {
        it.copy(screen = if (it.pages.isEmpty()) Screen.START else Screen.PAGES, backStack = emptyList())
    }

    private fun push(screen: Screen) = _state.update { s ->
        if (s.screen == screen) s
        else s.copy(screen = screen, backStack = (s.backStack + s.screen).filter { it != screen })
    }

    /** Zurück aus einer Überlagerung; landet nie auf einem Ergebnis, das es nicht mehr gibt. */
    private fun pop() {
        val s = _state.value
        val target = s.backStack.lastOrNull()
        val valid = when (target) {
            null -> false
            Screen.RESULT -> s.result is ExportResult.Success || s.result is ExportResult.SplitSuccess
            Screen.TOO_LARGE -> s.result is ExportResult.TooLarge
            Screen.ERROR -> s.result is ExportResult.Failed
            Screen.PREVIEW -> s.preview != null && s.preview.file.exists()
            Screen.EXPORTING -> false
            else -> true
        }
        if (target == Screen.PREVIEW || s.screen == Screen.PREVIEW) closeRenderer()
        _state.update {
            it.copy(
                screen = if (valid) target!! else if (it.pages.isEmpty()) Screen.START else Screen.PAGES,
                backStack = if (valid) it.backStack.dropLast(1) else emptyList(),
                preview = if (it.screen == Screen.PREVIEW) null else it.preview,
            )
        }
    }

    fun openPreview() {
        val r = _state.value.result as? ExportResult.Success ?: return
        openPreview(PreviewTarget(r.file, r.pageCount))
    }

    fun openPreview(entry: SavedPdf) = openPreview(PreviewTarget(entry.file, entry.pageCount))

    /** Vorschau eines Teils nach dem Aufteilen. */
    fun openPreview(part: ExportResult.Success) = openPreview(PreviewTarget(part.file, part.pageCount))

    private fun openPreview(target: PreviewTarget) {
        _state.update { it.copy(preview = target) }
        push(Screen.PREVIEW)
    }

    fun closePreview() = pop()
    fun openLibrary() { refreshLibrary(); push(Screen.LIBRARY) }
    fun openInfo() = push(Screen.INFO)
    fun closeOverlay() = pop()

    /** Systemweites „Zurück". true, wenn die App den Schritt selbst behandelt hat. */
    fun onBack(): Boolean {
        when (_state.value.screen) {
            Screen.START, Screen.PAGES -> return false
            Screen.CROP -> closeCrop()
            Screen.SETTINGS, Screen.RESULT, Screen.TOO_LARGE, Screen.ERROR -> goToPages()
            Screen.EXPORTING -> cancelExport()
            Screen.LIBRARY -> if (_state.value.renaming != null) dismissLibraryDialog() else pop()
            Screen.PREVIEW, Screen.INFO, Screen.SUPPORT -> pop()
        }
        return true
    }

    // ---------- Limit & Name ----------

    fun selectPreset(mb: Int) = updateDraft { it.copy(limit = SizeLimit.megabytes(mb)) }.also {
        _state.update { it.copy(customLimitSelected = false, customLimitError = false) }
    }

    fun selectCustom() = _state.update { it.copy(customLimitSelected = true) }

    fun onCustomLimitChanged(text: String) {
        _state.update { it.copy(customLimitText = text, customLimitError = false) }
        SizeLimit.parseMegabytes(text)?.let { limit -> updateDraft { it.copy(limit = limit) } }
    }

    fun onFileNameChanged(text: String) = updateDraft { it.copy(fileBaseName = text.take(120)) }

    fun selectPageFormat(format: PageFormat) = updateDraft { it.copy(pageFormat = format) }

    fun selectColorMode(mode: ColorMode) = updateDraft { it.copy(colorMode = mode) }

    // ---------- Export ----------

    fun createPdf() {
        val s = _state.value
        val limit = s.effectiveLimit
        if (limit == null) {
            _state.update { it.copy(customLimitError = true) }
            return
        }
        if (s.pages.isEmpty() || exportJob?.isActive == true) return
        closeRenderer()
        val pages = pageInputs(s)
        val format = s.draft.pageFormat
        val output = library.newEntryFile(s.fileName)
        _state.update {
            it.copy(screen = Screen.EXPORTING, progress = null, result = null, backStack = emptyList(), preview = null, exportPart = null)
        }
        log.add("export start: pages=${pages.size} limit=${limit.limitBytes} format=$format color=${s.draft.colorMode}")
        val started = System.nanoTime()
        exportJob = viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    exporter.export(AndroidPageSource(pages), limit, files.workDir, output, format) { p ->
                        _state.update { it.copy(progress = p) }
                    }
                }
                log.add(describe(result, started))
                if (result is ExportResult.Success) {
                    withContext(Dispatchers.IO) {
                        // Ohne info.json bleibt die PDF nutzbar, erscheint aber nicht in „Meine PDFs".
                        try { library.complete(result.file, result.pageCount, limit.limitBytes) } catch (e: IOException) { }
                    }
                    refreshLibrary()
                } else {
                    output.parentFile?.deleteRecursively()
                }
                _state.update {
                    it.copy(
                        result = result,
                        progress = null,
                        screen = when (result) {
                            is ExportResult.Success, is ExportResult.SplitSuccess -> Screen.RESULT
                            is ExportResult.TooLarge -> Screen.TOO_LARGE
                            is ExportResult.Failed -> Screen.ERROR
                        },
                    )
                }
            } catch (e: CancellationException) {
                log.add("export cancelled")
                output.parentFile?.deleteRecursively()
                _state.update { it.copy(progress = null, screen = Screen.SETTINGS) }
                throw e
            }
        }
    }

    private fun pageInputs(s: UiState) = s.pages.map { PageInput(files.draftFile(it.fileName), it.rotation, it.crop, s.draft.colorMode) }

    /** Dateiname eines Teils: „Unterlagen (Teil 1 von 2).pdf". */
    private fun partFileName(s: UiState, part: Int, parts: Int): String {
        val base = s.draft.fileBaseName.trim().ifEmpty { defaultFileBase }
        return FileNames.sanitize(app.resources.getString(R.string.part_file_name, base, part + 1, parts), defaultFileBase)
    }

    /**
     * Passt nicht in eine Datei: auf mehrere PDFs aufteilen, wie auf dem Hinweis-Bildschirm vorgeschlagen.
     * Jede Datei liegt für sich unter dem Limit und landet als eigener Eintrag in „Meine PDFs".
     */
    fun createSplitPdfs() {
        val s = _state.value
        val tooLarge = s.result as? ExportResult.TooLarge ?: return
        val parts = tooLarge.splitSuggestion?.takeIf { it.size > 1 } ?: return
        if (exportJob?.isActive == true || parts.last().last != s.pages.lastIndex) return
        closeRenderer()
        val pages = pageInputs(s)
        val format = s.draft.pageFormat
        val limit = tooLarge.limit
        val now = System.currentTimeMillis()
        // Teil 1 bekommt den jüngsten Zeitstempel und steht in „Meine PDFs" damit oben.
        val outputs = parts.indices.map { library.newEntryFile(partFileName(s, it, parts.size), now - it) }
        _state.update {
            it.copy(
                screen = Screen.EXPORTING, progress = null, result = null, backStack = emptyList(), preview = null,
                exportPart = 0 to parts.size,
            )
        }
        log.add("split export start: pages=${pages.size} parts=${parts.size} limit=${limit.limitBytes} format=$format color=${s.draft.colorMode}")
        val started = System.nanoTime()
        exportJob = viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    exporter.exportSplit(AndroidPageSource(pages), limit, parts, files.workDir, outputs, format) { part, p ->
                        _state.update { it.copy(progress = p, exportPart = part to parts.size) }
                    }
                }
                log.add(describe(result, started))
                if (result is ExportResult.SplitSuccess) {
                    withContext(Dispatchers.IO) {
                        result.parts.forEachIndexed { i, part ->
                            try { library.complete(part.file, part.pageCount, limit.limitBytes, now - i) } catch (e: IOException) { }
                        }
                    }
                    refreshLibrary()
                } else {
                    outputs.forEach { it.parentFile?.deleteRecursively() }
                }
                _state.update {
                    it.copy(
                        result = result,
                        progress = null,
                        exportPart = null,
                        screen = when (result) {
                            is ExportResult.SplitSuccess, is ExportResult.Success -> Screen.RESULT
                            is ExportResult.TooLarge -> Screen.TOO_LARGE
                            is ExportResult.Failed -> Screen.ERROR
                        },
                    )
                }
            } catch (e: CancellationException) {
                log.add("split export cancelled")
                outputs.forEach { it.parentFile?.deleteRecursively() }
                _state.update { it.copy(progress = null, exportPart = null, screen = Screen.SETTINGS) }
                throw e
            }
        }
    }

    /** Kurzbeschreibung eines Exports für das Protokoll, ohne Dateinamen. */
    private fun describe(result: ExportResult, startedNanos: Long): String {
        val ms = (System.nanoTime() - startedNanos) / 1_000_000
        return when (result) {
            is ExportResult.Success -> "export ok: pages=${result.pageCount} bytes=${result.sizeBytes} levels=${result.pageLevels} ms=$ms"
            is ExportResult.SplitSuccess -> "split export ok: parts=${result.parts.size} bytes=${result.parts.map { it.sizeBytes }} ms=$ms"
            is ExportResult.TooLarge ->
                "export too large: min=${result.minimumBytes} suggestedMb=${result.suggestedLimitMb} split=${result.splitSuggestion?.size} oversizedPage=${result.oversizedPage} ms=$ms"
            is ExportResult.Failed -> "export failed: ${result.error} ms=$ms"
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        _state.update { it.copy(progress = null, exportPart = null, screen = Screen.SETTINGS) }
    }

    /** „Wenn das Portal mehr erlaubt": neues Limit setzen und direkt neu erstellen. */
    fun useLimitAndRetry(mb: Int) {
        if (mb in SizeLimit.PRESETS_MB) {
            selectPreset(mb)
        } else {
            _state.update { it.copy(customLimitSelected = true, customLimitText = mb.toString()) }
            updateDraft { it.copy(limit = SizeLimit.megabytes(mb)) }
        }
        createPdf()
    }

    // ---------- Ergebnis ----------

    val resultFile: File? get() = (_state.value.result as? ExportResult.Success)?.file

    /** Seite der aktuell geöffneten Vorschau. */
    suspend fun renderPreview(page: Int, longEdgePx: Int): Bitmap? {
        val file = _state.value.preview?.file ?: return null
        return renderPage(file, page, longEdgePx)
    }

    /** Erste Seite des Ergebnisses (für die Ergebnis-Ansicht). */
    suspend fun renderResultFirstPage(longEdgePx: Int): Bitmap? {
        val file = resultFile ?: return null
        return renderPage(file, 0, longEdgePx)
    }

    /** Erste Seite einer beliebigen fertigen PDF, ohne den Vorschau-Renderer offen zu halten (Teile nach dem Aufteilen). */
    suspend fun renderFirstPage(file: File, longEdgePx: Int): Bitmap? = renderPage(file, 0, longEdgePx, keepOpen = false)

    /** Kleine Vorschau der ersten Seite eines Eintrags in „Meine PDFs" (im Speicher zwischengespeichert). */
    suspend fun libraryThumbnail(entry: SavedPdf): Bitmap? {
        val key = "${entry.file.path}@${entry.file.lastModified()}"
        libraryThumbs.get(key)?.let { return it }
        return renderPage(entry.file, 0, LIBRARY_THUMB_PX, keepOpen = false)?.also { libraryThumbs.put(key, it) }
    }

    private val libraryThumbs = object : android.util.LruCache<String, Bitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    private suspend fun renderPage(file: File, page: Int, longEdgePx: Int, keepOpen: Boolean = true): Bitmap? =
        withContext(renderDispatcher) {
            try {
                if (!keepOpen && rendererFile != file) {
                    pdfBackend.openRenderer(file).use { it.render(page, longEdgePx) }
                } else {
                    if (rendererFile != file) {
                        try { renderer?.close() } catch (e: Exception) { }
                        renderer = null
                        rendererFile = null
                    }
                    val r = renderer ?: pdfBackend.openRenderer(file).also { renderer = it; rendererFile = file }
                    r.render(page, longEdgePx)
                }
            } catch (e: Exception) {
                null
            } catch (e: OutOfMemoryError) {
                null
            }
        }

    fun onSaved(success: Boolean, fileName: String) {
        log.add(if (success) "save ok" else "save failed")
        _state.update { it.copy(message = if (success) UiMessage.Saved(fileName) else UiMessage.SaveFailed) }
    }

    fun onShareFailed() {
        log.add("share failed: no target app")
        _state.update { it.copy(message = UiMessage.ShareFailed) }
    }

    fun onSavedAll(count: Int, success: Boolean) {
        log.add("save all: saved=$count ok=$success")
        _state.update { it.copy(message = if (success) UiMessage.SavedAll(count) else UiMessage.SaveFailed) }
    }

    // ---------- Problem melden ----------

    /** Öffnet „Problem melden" mit den technischen Angaben, die die Person vor dem Senden sieht. */
    fun openSupport() {
        val crash = _state.value.crashReport
        if (crash != null) crashStore.markAsked()
        val details = SupportReport.details(DeviceInfo.of(app, app.buildTypeName), log.snapshot(), crash)
        _state.update { it.copy(support = SupportDraft(details, includesCrash = crash != null), crashPrompt = false) }
        push(Screen.SUPPORT)
    }

    /** Frage nach dem Absturz geschlossen, ohne zu entscheiden: Der Bericht bleibt unter „Problem melden". */
    fun dismissCrashPrompt() {
        crashStore.markAsked()
        _state.update { it.copy(crashPrompt = false) }
    }

    /** „Nicht senden": Fehlerbericht löschen. */
    fun discardCrash() {
        crashStore.clear()
        _state.update { it.copy(crashReport = null, crashPrompt = false) }
    }

    /**
     * Die Mail-App ist geöffnet. Ein mitgeschickter Fehlerbericht steht jetzt in der E-Mail und wird in der App
     * gelöscht; die App kann nicht wissen, ob die E-Mail auch abgeschickt wird.
     */
    fun onSupportMailOpened(withDetails: Boolean) {
        val crashSent = withDetails && _state.value.support?.includesCrash == true
        if (crashSent) crashStore.clear()
        log.add("support mail opened: details=$withDetails")
        _state.update { it.copy(crashReport = if (crashSent) null else it.crashReport) }
        pop()
    }

    fun onSupportMailUnavailable() {
        log.add("support: no mail app")
        _state.update { it.copy(supportNoMailApp = true) }
    }

    fun dismissNoMailApp() = _state.update { it.copy(supportNoMailApp = false) }
    fun consumeMessage() = _state.update { it.copy(message = null) }

    // ---------- Meine PDFs ----------

    fun refreshLibrary() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { library.list() }
            _state.update { it.copy(library = list) }
        }
    }

    /**
     * „Seiten ergänzen": Die Seiten einer fertigen PDF kommen ans Ende des Entwurfs. War der Entwurf leer,
     * übernimmt er auch den Dateinamen. Danach lassen sich Seiten hinzufügen, umsortieren und neu erstellen.
     */
    fun addPagesFromLibrary(entry: SavedPdf) {
        if (_state.value.importing || _state.value.screen == Screen.EXPORTING) return
        closeRenderer()
        _state.update {
            it.copy(
                importing = true, backStack = emptyList(), preview = null,
                screen = if (it.pages.isEmpty()) Screen.START else Screen.PAGES,
            )
        }
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { pdfImporter.importFile(entry.file, entry.name, ::pdfPageName) }
            val wasEmpty = _state.value.pages.isEmpty()
            updateDraft { d ->
                d.copy(
                    pages = d.pages + r.pages,
                    fileBaseName = if (wasEmpty && r.pages.isNotEmpty()) FileNames.baseName(entry.name) else d.fileBaseName,
                )
            }
            _state.update {
                it.copy(
                    importing = false,
                    importProblems = r.problems,
                    screen = if (it.draft.pages.isEmpty()) Screen.START else Screen.PAGES,
                    message = if (r.pages.isNotEmpty()) UiMessage.PdfImported(r.pages.size) else it.message,
                )
            }
        }
    }

    fun askDelete(entry: SavedPdf) = _state.update { it.copy(confirmDelete = entry) }
    fun askDeleteAll() = _state.update { it.copy(confirmDeleteAll = true) }
    fun askRename(entry: SavedPdf) = _state.update { it.copy(renaming = entry) }
    fun dismissLibraryDialog() = _state.update { it.copy(confirmDelete = null, confirmDeleteAll = false, renaming = null) }

    fun delete(entry: SavedPdf) {
        dismissLibraryDialog()
        viewModelScope.launch {
            releaseIfOpen(entry.file)
            val ok = withContext(Dispatchers.IO) { library.delete(entry) }
            forgetFile(entry.file)
            if (ok) _state.update { it.copy(message = UiMessage.Deleted(entry.name)) }
            refreshLibrary()
        }
    }

    fun deleteAll() {
        dismissLibraryDialog()
        viewModelScope.launch {
            withContext(renderDispatcher) {
                try { renderer?.close() } catch (e: Exception) { }
                renderer = null
                rendererFile = null
            }
            withContext(Dispatchers.IO) { library.deleteAll() }
            libraryThumbs.evictAll()
            _state.update { s ->
                s.copy(
                    result = if (s.result is ExportResult.Success || s.result is ExportResult.SplitSuccess) null else s.result,
                    preview = null,
                    backStack = s.backStack.filter { it != Screen.RESULT && it != Screen.PREVIEW },
                )
            }
            refreshLibrary()
        }
    }

    fun rename(entry: SavedPdf, newBaseName: String) {
        dismissLibraryDialog()
        viewModelScope.launch {
            releaseIfOpen(entry.file)
            val renamed = withContext(Dispatchers.IO) { library.rename(entry, newBaseName, defaultFileBase) }
            if (renamed == null) {
                _state.update { it.copy(message = UiMessage.RenameFailed) }
            } else if (renamed.file != entry.file) {
                _state.update { s ->
                    val r = s.result
                    s.copy(
                        result = when {
                            r is ExportResult.Success && r.file == entry.file -> r.copy(file = renamed.file)
                            r is ExportResult.SplitSuccess -> r.copy(parts = r.parts.map { if (it.file == entry.file) it.copy(file = renamed.file) else it })
                            else -> r
                        },
                        preview = s.preview?.let { p -> if (p.file == entry.file) p.copy(file = renamed.file) else p },
                    )
                }
            }
            refreshLibrary()
        }
    }

    /** Schließt den Renderer, falls er gerade diese Datei offen hat (vor Löschen/Umbenennen). */
    private suspend fun releaseIfOpen(file: File) = withContext(renderDispatcher) {
        if (rendererFile == file) {
            try { renderer?.close() } catch (e: Exception) { }
            renderer = null
            rendererFile = null
        }
    }

    /** Nach dem Löschen: kein Ergebnis und keine Vorschau mehr auf eine Datei zeigen lassen, die es nicht gibt. */
    private fun forgetFile(file: File) = _state.update { s ->
        val r = s.result
        if (r is ExportResult.SplitSuccess && r.parts.any { it.file == file }) {
            val rest = r.parts.filter { it.file != file }
            val previewGone = s.preview?.file == file
            return@update s.copy(
                result = if (rest.isEmpty()) null else r.copy(parts = rest),
                preview = if (previewGone) null else s.preview,
                backStack = s.backStack.filter { (it != Screen.RESULT || rest.isNotEmpty()) && (it != Screen.PREVIEW || !previewGone) },
            )
        }
        val resultGone = r is ExportResult.Success && r.file == file
        val previewGone = s.preview?.file == file
        s.copy(
            result = if (resultGone) null else r,
            preview = if (previewGone) null else s.preview,
            backStack = s.backStack.filter { (it != Screen.RESULT || !resultGone) && (it != Screen.PREVIEW || !previewGone) },
        )
    }

    private fun closeRenderer() {
        val r = renderer ?: return
        renderer = null
        rendererFile = null
        viewModelScope.launch(renderDispatcher) { try { r.close() } catch (e: Exception) { } }
    }

    override fun onCleared() {
        try { renderer?.close() } catch (e: Exception) { }
        renderer = null
    }

    companion object {
        const val LIBRARY_THUMB_PX = 360
        /** Lange Kante des Fotos auf dem Zuschnitt-Bildschirm (scharf genug für die Lupe). */
        const val CROP_EDGE = 1600
        /** Lange Kante für „Alle automatisch zuschneiden" (die Erkennung selbst arbeitet mit 320 px). */
        const val AUTO_CROP_EDGE = 640

        /** Nimmt die Application aus den CreationExtras der Activity (nicht aus einem statischen Zwischenspeicher). */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { MainViewModel(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!) }
        }
    }
}
