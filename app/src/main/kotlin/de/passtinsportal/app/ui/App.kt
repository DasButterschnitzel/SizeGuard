package de.passtinsportal.app.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.passtinsportal.app.R
import de.passtinsportal.app.data.ImportProblem
import de.passtinsportal.app.support.SupportContact
import de.passtinsportal.app.support.SupportReport
import de.passtinsportal.app.ui.screens.CrashPromptDialog
import de.passtinsportal.app.ui.screens.NoMailAppDialog
import de.passtinsportal.app.ui.screens.SupportScreen
import de.passtinsportal.app.ui.screens.ConfirmDialog
import de.passtinsportal.app.ui.screens.CropScreen
import de.passtinsportal.app.ui.screens.ErrorScreen
import de.passtinsportal.app.ui.screens.ExportingScreen
import de.passtinsportal.app.ui.screens.InfoScreen
import de.passtinsportal.app.ui.screens.LibraryScreen
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.PreviewScreen
import de.passtinsportal.app.ui.screens.ResultScreen
import de.passtinsportal.app.ui.screens.SettingsScreen
import de.passtinsportal.app.ui.screens.SplitResultScreen
import de.passtinsportal.app.ui.screens.StartScreen
import de.passtinsportal.app.ui.screens.TooLargeScreen
import de.passtinsportal.app.ui.screens.importReasonText
import de.passtinsportal.core.ExportResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun App(vm: MainViewModel = viewModel(factory = MainViewModel.Factory)) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    val pickPhotos = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        vm.onPhotosPicked(uris)
    }
    val launchPicker = {
        pickPhotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    // „PDF verkleinern" / „PDF hinzufügen": Dateiauswahl des Systems, Lesezugriff nur auf die gewählte Datei.
    val pickPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> vm.onPdfPicked(uri) }
    val launchPdfPicker = {
        try { pickPdf.launch(arrayOf("application/pdf")) } catch (e: ActivityNotFoundException) { vm.onPdfPickerUnavailable() }
    }
    // Foto aufnehmen über die Kamera-App des Systems: keine Kamera-Berechtigung, die Kamera-App darf nur
    // genau diese eine Datei schreiben. Der Pfad übersteht eine neu erzeugte Activity.
    var cameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val file = cameraPath?.let(::File)
        cameraPath = null
        if (file != null) vm.onPhotoTaken(file, ok)
    }
    val hasCamera = remember { context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) }
    val launchCamera: (() -> Unit)? = if (!hasCamera) null else {
        {
            val file = vm.newCameraFile()
            cameraPath = file.path
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.dateien", file)
            try {
                takePicture.launch(uri)
            } catch (e: ActivityNotFoundException) {
                cameraPath = null
                file.delete()
                vm.onCameraUnavailable()
            }
        }
    }
    // Welche Datei gerade über „Speichern unter" gesichert wird (übersteht eine neu erzeugte Activity).
    var savePath by rememberSaveable { mutableStateOf<String?>(null) }
    val saveDocument = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val file = savePath?.let(::File)
        savePath = null
        if (uri != null && file != null && file.exists()) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) { copyAndVerify(context, file, uri) }
                vm.onSaved(ok, file.name)
            }
        }
    }
    val saveFile = { file: File ->
        savePath = file.path
        saveDocument.launch(file.name)
    }
    val shareFile = { file: File -> share(context, file) { vm.onShareFailed() } }

    // „Alle speichern": Ordner wählen, dann jede Datei dort anlegen und zurücklesen.
    var saveAllPaths by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        val files = saveAllPaths.map(::File).filter { it.exists() }
        saveAllPaths = emptyList()
        if (tree != null && files.isNotEmpty()) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) { files.count { saveIntoFolder(context, it, tree) } }
                vm.onSavedAll(saved, saved == files.size)
            }
        }
    }
    val saveAll = { all: List<File> ->
        saveAllPaths = all.map { it.path }
        pickFolder.launch(null)
    }

    BackHandler(enabled = state.screen !in setOf(Screen.START, Screen.PAGES)) { vm.onBack() }

    // Sprache während der Laufzeit gewechselt: Der Vorgabe-Dateiname („Unterlagen" → „Documents")
    // zieht mit, selbst gewählte Namen bleiben.
    val defaultFileBase = rememberTexts().defaultFileBase
    LaunchedEffect(defaultFileBase) { vm.onDefaultFileBaseChanged(defaultFileBase) }

    // „Problem melden": E-Mail in der Mail-App der Person vorbereiten. Gesendet wird nur dort.
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
    }
    val mailIntro = stringResource(R.string.support_mail_intro)
    val mailDetailsHeading = stringResource(R.string.support_mail_details)
    val mailSubject = stringResource(
        if (state.support?.includesCrash == true) R.string.support_mail_subject_crash else R.string.support_mail_subject,
        version,
    )
    // Übersteht Drehen: Der Dialog „keine Mail-App“ kopiert diesen Text.
    var lastMailBody by rememberSaveable { mutableStateOf("") }
    val writeSupportMail = { withDetails: Boolean ->
        val body = SupportReport.body(mailIntro, mailDetailsHeading, state.support?.details?.takeIf { withDetails })
        lastMailBody = body
        if (SupportReport.openMail(context, mailSubject, body)) vm.onSupportMailOpened(withDetails) else vm.onSupportMailUnavailable()
    }
    val copiedText = stringResource(R.string.support_copied)

    // Einmalige Meldungen als Snackbar
    val removedText = state.message.let { m -> if (m is UiMessage.PageRemoved) stringResource(R.string.page_removed, m.pageNumber) else null }
    val undoText = stringResource(R.string.undo)
    val savedText = (state.message as? UiMessage.Saved)?.let { stringResource(R.string.saved, it.fileName) }
    val saveFailedText = stringResource(R.string.save_failed)
    val shareFailedText = stringResource(R.string.share_failed)
    val deletedText = (state.message as? UiMessage.Deleted)?.let { stringResource(R.string.deleted, it.fileName) }
    val renameFailedText = stringResource(R.string.rename_failed)
    val autoCropText = (state.message as? UiMessage.AutoCropped)?.let {
        if (it.cropped == 0) {
            stringResource(R.string.auto_crop_none)
        } else {
            pluralStringResource(R.plurals.auto_crop_done, it.total, it.cropped, it.total)
        }
    }
    val savedAllText = (state.message as? UiMessage.SavedAll)?.let { pluralStringResource(R.plurals.saved_all, it.count, it.count) }
    val pdfImportedText = (state.message as? UiMessage.PdfImported)?.let { pluralStringResource(R.plurals.pdf_imported, it.pageCount, it.pageCount) }
    val combinedText = (state.message as? UiMessage.PagesCombined)?.let { stringResource(R.string.pages_combined, it.first, it.second) }
    val combineFailedText = stringResource(R.string.combine_failed)
    val cameraUnavailableText = stringResource(R.string.camera_unavailable)
    val pdfPickerUnavailableText = stringResource(R.string.pdf_picker_unavailable)
    LaunchedEffect(state.message) {
        val m = state.message ?: return@LaunchedEffect
        // Eigener Scope: consumeMessage() ändert den Schlüssel dieses Effekts und würde eine hier
        // laufende Snackbar sofort abbrechen.
        scope.launch {
            when (m) {
                is UiMessage.PageRemoved -> {
                    val r = snackbar.showSnackbar(removedText!!, actionLabel = undoText, duration = SnackbarDuration.Long)
                    if (r == SnackbarResult.ActionPerformed) vm.undoRemove()
                }
                is UiMessage.Saved -> snackbar.showSnackbar(savedText!!)
                UiMessage.SaveFailed -> snackbar.showSnackbar(saveFailedText)
                UiMessage.ShareFailed -> snackbar.showSnackbar(shareFailedText)
                is UiMessage.Deleted -> snackbar.showSnackbar(deletedText!!)
                UiMessage.RenameFailed -> snackbar.showSnackbar(renameFailedText)
                is UiMessage.AutoCropped -> snackbar.showSnackbar(autoCropText!!, duration = SnackbarDuration.Long)
                is UiMessage.SavedAll -> snackbar.showSnackbar(savedAllText!!)
                is UiMessage.PdfImported -> snackbar.showSnackbar(pdfImportedText!!, withDismissAction = true, duration = SnackbarDuration.Long)
                is UiMessage.PagesCombined -> {
                    val r = snackbar.showSnackbar(combinedText!!, actionLabel = undoText, duration = SnackbarDuration.Long)
                    if (r == SnackbarResult.ActionPerformed) vm.undoCombine()
                }
                UiMessage.CombineFailed -> snackbar.showSnackbar(combineFailedText)
                UiMessage.CameraUnavailable -> snackbar.showSnackbar(cameraUnavailableText)
                UiMessage.PdfPickerUnavailable -> snackbar.showSnackbar(pdfPickerUnavailableText)
            }
        }
        vm.consumeMessage()
    }

    when (state.screen) {
        Screen.START -> StartScreen(
            importing = state.importing,
            onAddPhotos = launchPicker,
            onTakePhoto = launchCamera,
            onPickPdf = launchPdfPicker,
            libraryCount = state.library.size,
            onOpenLibrary = vm::openLibrary,
            onOpenInfo = vm::openInfo,
        )
        Screen.PAGES -> PagesScreen(
            pages = state.pages,
            importing = state.importing,
            loadThumbnail = { page -> withContext(Dispatchers.IO) { vm.thumbnails.load(page) } },
            snackbarHostState = snackbar,
            onAddPhotos = launchPicker,
            onTakePhoto = launchCamera,
            onPickPdf = launchPdfPicker,
            onCombine = vm::combineWithNext,
            onCombinePages = vm::combinePages,
            combining = state.combining,
            onMove = vm::movePage,
            onRotate = vm::rotatePage,
            onRemove = vm::removePage,
            onStartOver = vm::askStartOver,
            onCrop = vm::openCrop,
            onAutoCropAll = vm::autoCropAll,
            autoCropping = state.autoCropping,
            onNext = vm::goToSettings,
            onOpenLibrary = vm::openLibrary,
            onOpenInfo = vm::openInfo,
        )
        Screen.CROP -> state.cropIndex?.let { index ->
            state.pages.getOrNull(index)?.let { page ->
                CropScreen(
                    page = page,
                    pageNumber = index + 1,
                    loadSource = vm::loadCropSource,
                    detect = vm::detectEdges,
                    onApply = { vm.applyCrop(index, it) },
                    onCancel = vm::closeCrop,
                )
            }
        }
        Screen.SETTINGS -> SettingsScreen(
            pageCount = state.pages.size,
            limit = state.draft.limit,
            customSelected = state.customLimitSelected,
            customText = state.customLimitText,
            customError = state.customLimitError,
            fileBaseName = state.draft.fileBaseName,
            pageFormat = state.draft.pageFormat,
            colorMode = state.draft.colorMode,
            onColorMode = vm::selectColorMode,
            onBack = vm::goToPages,
            onPreset = vm::selectPreset,
            onCustom = vm::selectCustom,
            onCustomText = vm::onCustomLimitChanged,
            onFileName = vm::onFileNameChanged,
            onPageFormat = vm::selectPageFormat,
            onCreate = vm::createPdf,
        )
        Screen.EXPORTING -> ExportingScreen(state.progress, state.pages.size, onCancel = vm::cancelExport, part = state.exportPart)
        Screen.RESULT -> when (val result = state.result) {
            is ExportResult.SplitSuccess -> SplitResultScreen(
                result = result,
                snackbarHostState = snackbar,
                loadFirstPage = { vm.renderFirstPage(it, 600) },
                onPreview = vm::openPreview,
                onShare = { shareFile(it.file) },
                onSave = { saveFile(it.file) },
                onShareAll = { shareAll(context, result.parts.map { it.file }) { vm.onShareFailed() } },
                onSaveAll = { saveAll(result.parts.map { it.file }) },
                onEditPages = vm::goToPages,
                onOpenLibrary = vm::openLibrary,
            )
            is ExportResult.Success -> ResultScreen(
                result = result,
                snackbarHostState = snackbar,
                loadFirstPage = { vm.renderResultFirstPage(1000) },
                onShare = { shareFile(result.file) },
                onSave = { saveFile(result.file) },
                onPreview = { vm.openPreview() },
                onEditPages = vm::goToPages,
                onOpenLibrary = vm::openLibrary,
            )
            else -> Unit
        }
        Screen.PREVIEW -> state.preview?.let { preview ->
            PreviewScreen(preview.pageCount, renderPage = vm::renderPreview, onClose = vm::closePreview)
        }
        Screen.LIBRARY -> LibraryScreen(
            entries = state.library,
            snackbarHostState = snackbar,
            loadThumbnail = vm::libraryThumbnail,
            onBack = vm::closeOverlay,
            onView = { vm.openPreview(it) },
            onShare = { shareFile(it.file) },
            onSave = { saveFile(it.file) },
            onShareMany = { list -> shareAll(context, list.map { it.file }) { vm.onShareFailed() } },
            onSaveMany = { list -> saveAll(list.map { it.file }) },
            onAddPages = vm::addPagesFromLibrary,
            onRename = vm::askRename,
            onDelete = vm::askDelete,
            onDeleteAll = vm::askDeleteAll,
            renamingId = state.renaming?.id,
            onRenameConfirm = vm::rename,
            onRenameCancel = vm::dismissLibraryDialog,
        )
        Screen.INFO -> InfoScreen(onBack = vm::closeOverlay, onReportProblem = vm::openSupport)
        Screen.SUPPORT -> state.support?.let { draft ->
            SupportScreen(draft = draft, onBack = vm::closeOverlay, onWriteMail = writeSupportMail, snackbarHostState = snackbar)
        }
        Screen.TOO_LARGE -> (state.result as? ExportResult.TooLarge)?.let { result ->
            TooLargeScreen(
                result,
                onUseLimit = vm::useLimitAndRetry,
                onChangeLimit = vm::goToSettings,
                onEditPages = vm::goToPages,
                onSplit = vm::createSplitPdfs,
            )
        }
        Screen.ERROR -> (state.result as? ExportResult.Failed)?.let { result ->
            ErrorScreen(result, onRetry = vm::createPdf, onEditPages = vm::goToPages, onReportProblem = vm::openSupport)
        }
    }

    if (state.importProblems.isNotEmpty()) ImportProblemsDialog(state.importProblems, vm::dismissImportProblems)
    if (state.crashPrompt && state.importProblems.isEmpty() && state.screen in setOf(Screen.START, Screen.PAGES)) {
        CrashPromptDialog(onView = vm::openSupport, onDiscard = vm::discardCrash, onDismiss = vm::dismissCrashPrompt)
    }
    if (state.supportNoMailApp) {
        NoMailAppDialog(
            address = SupportContact.address,
            onCopy = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText(SupportContact.address, SupportContact.address + "\n\n" + mailSubject + "\n\n" + lastMailBody))
                vm.dismissNoMailApp()
                scope.launch { snackbar.showSnackbar(copiedText) }
            },
            onDismiss = vm::dismissNoMailApp,
        )
    }
    state.confirmDelete?.let { entry ->
        ConfirmDialog(
            title = stringResource(R.string.delete_title, entry.name),
            text = stringResource(R.string.delete_text),
            confirm = stringResource(R.string.delete),
            onConfirm = { vm.delete(entry) },
            onDismiss = vm::dismissLibraryDialog,
        )
    }
    if (state.confirmDeleteAll) {
        ConfirmDialog(
            title = stringResource(R.string.delete_all_title),
            text = stringResource(R.string.delete_all_text),
            confirm = stringResource(R.string.delete_all),
            onConfirm = vm::deleteAll,
            onDismiss = vm::dismissLibraryDialog,
        )
    }
    if (state.confirmStartOver) {
        AlertDialog(
            onDismissRequest = vm::dismissStartOver,
            title = { Text(stringResource(R.string.start_over_title)) },
            text = { Text(stringResource(R.string.start_over_text)) },
            confirmButton = { TextButton(onClick = vm::startOver) { Text(stringResource(R.string.discard)) } },
            dismissButton = { TextButton(onClick = vm::dismissStartOver) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
fun ImportProblemsDialog(problems: List<ImportProblem>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(pluralStringResource(R.plurals.import_problems_title, problems.size, problems.size)) },
        text = {
            Column {
                problems.forEach { p ->
                    Text(p.displayName ?: stringResource(R.string.unknown_file), style = MaterialTheme.typography.titleSmall)
                    Text(importReasonText(p), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 10.dp))
                }
                Text(stringResource(R.string.import_problems_hint), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ok)) } },
    )
}

/** Teilen über das Android-Sharesheet; nur Lesezugriff auf genau diese Datei. */
fun share(context: Context, file: File, onFailed: () -> Unit) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.dateien", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TITLE, file.name)
        clipData = ClipData.newUri(context.contentResolver, file.name, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_chooser)))
    } catch (e: ActivityNotFoundException) {
        onFailed()
    }
}

/** Teilt mehrere PDFs auf einmal (z. B. alle Teile nach dem Aufteilen). */
fun shareAll(context: Context, files: List<File>, onFailed: () -> Unit) {
    if (files.size == 1) return share(context, files.single(), onFailed)
    val uris = files.map { FileProvider.getUriForFile(context, "${context.packageName}.dateien", it) }
    val send = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = "application/pdf"
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        clipData = ClipData.newUri(context.contentResolver, files.first().name, uris.first()).apply {
            uris.drop(1).forEach { addItem(ClipData.Item(it)) }
        }
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_chooser)))
    } catch (e: ActivityNotFoundException) {
        onFailed()
    }
}

/** Legt die PDF in einem per Ordnerauswahl freigegebenen Ordner an und prüft sie wie beim Speichern. */
fun saveIntoFolder(context: Context, file: File, tree: Uri): Boolean = try {
    val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
    val target = DocumentsContract.createDocument(context.contentResolver, parent, "application/pdf", file.name)
    target != null && copyAndVerify(context, file, target)
} catch (e: Exception) {
    false
}

/** Kopiert die PDF an den gewählten Ort und liest sie zur Kontrolle vollständig zurück. */
fun copyAndVerify(context: Context, file: File, target: Uri): Boolean = try {
    val resolver = context.contentResolver
    resolver.openOutputStream(target, "w")?.use { out -> file.inputStream().use { it.copyTo(out) } } ?: error("kein Ziel")
    val readBack = resolver.openInputStream(target)?.use { input ->
        val buf = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            total += n
        }
        total
    }
    readBack == file.length()
} catch (e: Exception) {
    false
}
