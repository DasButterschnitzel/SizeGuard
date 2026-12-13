package de.passtinsportal.app.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import de.passtinsportal.app.ui.screens.ErrorScreen
import de.passtinsportal.app.ui.screens.ExportingScreen
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.PreviewScreen
import de.passtinsportal.app.ui.screens.ResultScreen
import de.passtinsportal.app.ui.screens.SettingsScreen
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
    val saveDocument = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val file = vm.resultFile
        if (uri != null && file != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) { copyAndVerify(context, file, uri) }
                vm.onSaved(ok)
            }
        }
    }

    BackHandler(enabled = state.screen !in setOf(Screen.START, Screen.PAGES)) { vm.onBack() }

    // Einmalige Meldungen als Snackbar
    val removedText = state.message.let { m -> if (m is UiMessage.PageRemoved) stringResource(R.string.page_removed, m.pageNumber) else null }
    val undoText = stringResource(R.string.undo)
    val savedText = (state.message as? UiMessage.Saved)?.let { stringResource(R.string.saved, it.fileName) }
    val saveFailedText = stringResource(R.string.save_failed)
    val shareFailedText = stringResource(R.string.share_failed)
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
            }
        }
        vm.consumeMessage()
    }

    when (state.screen) {
        Screen.START -> StartScreen(importing = state.importing, onAddPhotos = launchPicker)
        Screen.PAGES -> PagesScreen(
            pages = state.pages,
            importing = state.importing,
            loadThumbnail = { page -> withContext(Dispatchers.IO) { vm.thumbnails.load(page) } },
            snackbarHostState = snackbar,
            onAddPhotos = launchPicker,
            onMove = vm::movePage,
            onRotate = vm::rotatePage,
            onRemove = vm::removePage,
            onStartOver = vm::askStartOver,
            onNext = vm::goToSettings,
        )
        Screen.SETTINGS -> SettingsScreen(
            pageCount = state.pages.size,
            limit = state.draft.limit,
            customSelected = state.customLimitSelected,
            customText = state.customLimitText,
            customError = state.customLimitError,
            fileBaseName = state.draft.fileBaseName,
            onBack = vm::goToPages,
            onPreset = vm::selectPreset,
            onCustom = vm::selectCustom,
            onCustomText = vm::onCustomLimitChanged,
            onFileName = vm::onFileNameChanged,
            onCreate = vm::createPdf,
        )
        Screen.EXPORTING -> ExportingScreen(state.progress, state.pages.size, onCancel = vm::cancelExport)
        Screen.RESULT -> (state.result as? ExportResult.Success)?.let { result ->
            ResultScreen(
                result = result,
                snackbarHostState = snackbar,
                loadFirstPage = { vm.renderPreview(0, 1000) },
                onShare = { share(context, result.file) { vm.onShareFailed() } },
                onSave = { saveDocument.launch(result.file.name) },
                onPreview = vm::openPreview,
                onEditPages = vm::goToPages,
            )
        }
        Screen.PREVIEW -> (state.result as? ExportResult.Success)?.let { result ->
            PreviewScreen(result.pageCount, renderPage = vm::renderPreview, onClose = vm::closePreview)
        }
        Screen.TOO_LARGE -> (state.result as? ExportResult.TooLarge)?.let { result ->
            TooLargeScreen(result, onUseLimit = vm::useLimitAndRetry, onChangeLimit = vm::goToSettings, onEditPages = vm::goToPages)
        }
        Screen.ERROR -> (state.result as? ExportResult.Failed)?.let { result ->
            ErrorScreen(result, onRetry = vm::createPdf, onEditPages = vm::goToPages)
        }
    }

    if (state.importProblems.isNotEmpty()) ImportProblemsDialog(state.importProblems, vm::dismissImportProblems)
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
