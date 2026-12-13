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
import de.passtinsportal.app.export.AndroidPageSource
import de.passtinsportal.app.export.PageInput
import de.passtinsportal.app.export.PageRenderer
import de.passtinsportal.core.ExportProgress
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.FileNames
import de.passtinsportal.core.PdfExporter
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

enum class Screen { START, PAGES, SETTINGS, EXPORTING, RESULT, TOO_LARGE, ERROR, PREVIEW }

sealed interface UiMessage {
    data class Saved(val fileName: String) : UiMessage
    data object SaveFailed : UiMessage
    data object ShareFailed : UiMessage
    data class PageRemoved(val pageNumber: Int) : UiMessage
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
) {
    val pages: List<DraftPage> get() = draft.pages
    val fileName: String get() = FileNames.sanitize(draft.fileBaseName)

    /** Gültiges Limit oder null (bei ungültiger eigener Eingabe). */
    val effectiveLimit: SizeLimit?
        get() = if (customLimitSelected) SizeLimit.parseMegabytes(customLimitText) else draft.limit
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PasstInsPortalApp
    private val files = app.files
    private val store = DraftStore(files)
    val thumbnails = app.thumbnails
    private val importer = ImageImporter(application.contentResolver, files, thumbnails)
    private val pdfBackend = app.pdfBackend
    private val exporter = PdfExporter(verifier = pdfBackend.verifier)

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var exportJob: Job? = null
    private var renderer: PageRenderer? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    private val renderDispatcher = Dispatchers.IO.limitedParallelism(1)

    private fun initialState(): UiState {
        val draft = store.load()
        // Entwurfsseiten ohne Datei (z. B. nach Speicherbereinigung durch das System) nicht stillschweigend
        // weiterführen: sie werden beim Start als Problem gemeldet.
        val (present, missing) = draft.pages.partition { files.draftFile(it.fileName).exists() }
        val custom = draft.limit.limitBytes !in SizeLimit.PRESETS_MB.map { it * SizeLimit.BYTES_PER_MB }
        return UiState(
            draft = draft.copy(pages = present),
            screen = if (present.isEmpty()) Screen.START else Screen.PAGES,
            importProblems = missing.map { ImportProblem(it.displayName, ImportProblem.Reason.IO) },
            customLimitSelected = custom,
            customLimitText = if (custom) de.passtinsportal.core.SizeFormat.limit(draft.limit).removeSuffix(" MB") else "",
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

    fun rotatePage(index: Int) = updateDraft { d ->
        d.copy(pages = d.pages.mapIndexed { i, p -> if (i == index) p.copy(rotation = (p.rotation + 90) % 360) else p })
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
        viewModelScope.launch(Dispatchers.IO) {
            files.deleteDraft()
            store.save(Draft(limit = keepLimit))
        }
        _state.value = UiState(draft = Draft(limit = keepLimit), screen = Screen.START)
    }

    // ---------- Navigation ----------

    fun goToSettings() = _state.update { it.copy(screen = Screen.SETTINGS) }
    fun goToPages() = _state.update { it.copy(screen = if (it.pages.isEmpty()) Screen.START else Screen.PAGES) }
    fun openPreview() = _state.update { it.copy(screen = Screen.PREVIEW) }
    fun closePreview() = _state.update { it.copy(screen = Screen.RESULT) }

    /** Systemweites „Zurück". true, wenn die App den Schritt selbst behandelt hat. */
    fun onBack(): Boolean {
        when (_state.value.screen) {
            Screen.START, Screen.PAGES -> return false
            Screen.SETTINGS, Screen.RESULT, Screen.TOO_LARGE, Screen.ERROR -> goToPages()
            Screen.EXPORTING -> cancelExport()
            Screen.PREVIEW -> closePreview()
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
        val pages = s.pages.map { PageInput(files.draftFile(it.fileName), it.rotation) }
        val output = files.newExportFile(s.fileName)
        _state.update { it.copy(screen = Screen.EXPORTING, progress = null, result = null) }
        exportJob = viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    exporter.export(AndroidPageSource(pages), limit, files.workDir, output) { p ->
                        _state.update { it.copy(progress = p) }
                    }
                }
                if (result !is ExportResult.Success) output.parentFile?.deleteRecursively()
                if (result is ExportResult.Success) files.cleanExports(keep = result.file)
                _state.update {
                    it.copy(
                        result = result,
                        progress = null,
                        screen = when (result) {
                            is ExportResult.Success -> Screen.RESULT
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

    fun cancelExport() {
        exportJob?.cancel()
        _state.update { it.copy(progress = null, screen = Screen.SETTINGS) }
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

    suspend fun renderPreview(page: Int, longEdgePx: Int): Bitmap? = withContext(renderDispatcher) {
        val file = resultFile ?: return@withContext null
        try {
            val r = renderer ?: pdfBackend.openRenderer(file).also { renderer = it }
            r.render(page, longEdgePx)
        } catch (e: Exception) {
            null
        } catch (e: OutOfMemoryError) {
            null
        }
    }

    fun onSaved(success: Boolean) = _state.update {
        it.copy(message = if (success) UiMessage.Saved(resultFile?.name ?: it.fileName) else UiMessage.SaveFailed)
    }

    fun onShareFailed() = _state.update { it.copy(message = UiMessage.ShareFailed) }
    fun consumeMessage() = _state.update { it.copy(message = null) }

    private fun closeRenderer() {
        val r = renderer ?: return
        renderer = null
        viewModelScope.launch(renderDispatcher) { try { r.close() } catch (e: Exception) { } }
    }

    override fun onCleared() {
        try { renderer?.close() } catch (e: Exception) { }
        renderer = null
    }

    companion object {
        /** Nimmt die Application aus den CreationExtras der Activity (nicht aus einem statischen Zwischenspeicher). */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { MainViewModel(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!) }
        }
    }
}
