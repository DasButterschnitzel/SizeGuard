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
import de.passtinsportal.app.data.SavedPdf
import de.passtinsportal.app.R
import de.passtinsportal.app.export.AndroidPageSource
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.EdgeDetection
import de.passtinsportal.app.export.PageInput
import de.passtinsportal.app.export.PageRenderer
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

enum class Screen { START, PAGES, CROP, SETTINGS, EXPORTING, RESULT, TOO_LARGE, ERROR, PREVIEW, LIBRARY, INFO }

/** Bildschirme, die über einen anderen gelegt werden und mit „Zurück" dorthin zurückkehren. */
private val OVERLAYS = setOf(Screen.PREVIEW, Screen.LIBRARY, Screen.INFO)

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
}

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
    private val exporter = PdfExporter(verifier = pdfBackend.verifier)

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
        val draft = store.load(defaultFileBase, defaultPageFormat)
        // Entwurfsseiten ohne Datei (z. B. nach Speicherbereinigung durch das System) nicht stillschweigend
        // weiterführen: sie werden beim Start als Problem gemeldet.
        val (present, missing) = draft.pages.partition { files.draftFile(it.fileName).exists() }
        val (custom, customText) = customLimitFields(draft.limit)
        return UiState(
            library = library.list(),
            draft = draft.copy(pages = present),
            screen = if (present.isEmpty()) Screen.START else Screen.PAGES,
            importProblems = missing.map { ImportProblem(it.displayName, ImportProblem.Reason.IO) },
            customLimitSelected = custom,
            customLimitText = customText,
            defaultFileBase = defaultFileBase,
        )
    }

    private fun updateDraft(transform: (Draft) -> Draft) {
        _state.update { it.copy(draft = transform(it.draft)) }
        val draft = _state.value.draft
        viewModelScope.launch(Dispatchers.IO) {
            try { store.save(draft) } catch (e: java.io.IOException) { /* nächste Änderung speichert erneut */ }
        }
    }

    // ---------- Fotos ----------

    fun onPhotosPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _state.update { it.copy(importing = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { importer.import(uris) }
            updateDraft { it.copy(pages = it.pages + result.pages) }
            _state.update {
                it.copy(
                    importing = false,
                    importProblems = result.problems,
                    screen = if (it.draft.pages.isEmpty()) Screen.START else Screen.PAGES,
                )
            }
        }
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
        val fresh = Draft(limit = keepLimit, fileBaseName = defaultFileBase, pageFormat = _state.value.draft.pageFormat)
        viewModelScope.launch(Dispatchers.IO) {
            files.deleteDraft()
            store.save(fresh)
        }
        // „Meine PDFs" bleibt erhalten; nur der Entwurf wird verworfen. Ein eigenes Limit bleibt auswählbar.
        val (custom, customText) = customLimitFields(keepLimit)
        _state.value = UiState(
            draft = fresh, screen = Screen.START, library = _state.value.library,
            customLimitSelected = custom, customLimitText = customText, defaultFileBase = defaultFileBase,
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
            Screen.PREVIEW, Screen.INFO -> pop()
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
        exportJob = viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    exporter.export(AndroidPageSource(pages), limit, files.workDir, output, format) { p ->
                        _state.update { it.copy(progress = p) }
                    }
                }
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
                output.parentFile?.deleteRecursively()
                _state.update { it.copy(progress = null, screen = Screen.SETTINGS) }
                throw e
            }
        }
    }

    private fun pageInputs(s: UiState) = s.pages.map { PageInput(files.draftFile(it.fileName), it.rotation, it.crop) }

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
        exportJob = viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    exporter.exportSplit(AndroidPageSource(pages), limit, parts, files.workDir, outputs, format) { part, p ->
                        _state.update { it.copy(progress = p, exportPart = part to parts.size) }
                    }
                }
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
                outputs.forEach { it.parentFile?.deleteRecursively() }
                _state.update { it.copy(progress = null, exportPart = null, screen = Screen.SETTINGS) }
                throw e
            }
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

    fun onSaved(success: Boolean, fileName: String) = _state.update {
        it.copy(message = if (success) UiMessage.Saved(fileName) else UiMessage.SaveFailed)
    }

    fun onShareFailed() = _state.update { it.copy(message = UiMessage.ShareFailed) }
    fun onSavedAll(count: Int, success: Boolean) = _state.update {
        it.copy(message = if (success) UiMessage.SavedAll(count) else UiMessage.SaveFailed)
    }
    fun consumeMessage() = _state.update { it.copy(message = null) }

    // ---------- Meine PDFs ----------

    fun refreshLibrary() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { library.list() }
            _state.update { it.copy(library = list) }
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
