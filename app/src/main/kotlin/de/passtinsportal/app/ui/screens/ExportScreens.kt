package de.passtinsportal.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.ui.theme.ResultStyle
import de.passtinsportal.app.ui.theme.SuccessGreen
import de.passtinsportal.app.ui.theme.SuccessGreenDark
import de.passtinsportal.core.ExportError
import de.passtinsportal.core.ExportProgress
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.SizeLimit
import de.passtinsportal.app.ui.rememberTexts
import androidx.compose.foundation.isSystemInDarkTheme

@Composable
fun ExportingScreen(progress: ExportProgress?, pageCount: Int, onCancel: () -> Unit, part: Pair<Int, Int>? = null) {
    // Beim Aufteilen zählt der Fortschritt die Seiten des gerade entstehenden Teils.
    val total = progress?.pageCount ?: pageCount
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.exporting_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            val text = when (progress?.phase) {
                null, ExportProgress.Phase.PREPARING ->
                    stringResource(R.string.progress_preparing, (progress?.page ?: 0) + 1, total)
                ExportProgress.Phase.OPTIMIZING ->
                    stringResource(R.string.progress_optimizing, progress.page + 1, total)
                ExportProgress.Phase.WRITING -> stringResource(R.string.progress_writing)
                ExportProgress.Phase.VERIFYING -> stringResource(R.string.progress_verifying)
            }
            if (part != null) {
                Text(
                    stringResource(R.string.exporting_part, part.first + 1, part.second),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            LinearProgressIndicator(
                progress = { progress?.fraction ?: 0f },
                modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp).height(8.dp),
            )
            Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Text(
                stringResource(R.string.exporting_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SecondaryButton(stringResource(R.string.cancel), onClick = onCancel, modifier = Modifier.widthIn(max = 480.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    result: ExportResult.Success,
    snackbarHostState: SnackbarHostState,
    loadFirstPage: suspend () -> Bitmap?,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onPreview: () -> Unit,
    onEditPages: () -> Unit,
    onOpenLibrary: () -> Unit = {},
) {
    val texts = rememberTexts()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.result_title), Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onEditPages) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.edit_pages))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (isSystemInDarkTheme()) SuccessGreenDark else SuccessGreen,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(Modifier.size(12.dp))
                Text(
                    texts.resultLine(result.sizeBytes, result.limit, result.pageCount),
                    style = ResultStyle,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Text(
                stringResource(R.string.result_exact, texts.exactBytes(result.sizeBytes), result.file.name),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (result.qualityNotice) InfoCard(stringResource(R.string.result_quality_notice))

            val previewLabel = stringResource(R.string.preview_open)
            AsyncBitmap(
                key = result.file.path,
                load = loadFirstPage,
                contentDescription = previewLabel,
                modifier = Modifier
                    .fillMaxWidth(0.62f)
                    .align(Alignment.CenterHorizontally)
                    .aspectRatio(0.707f)
                    .paperFrame()
                    .clickable(onClickLabel = previewLabel, onClick = onPreview),
            )
            TextButton(onClick = onPreview, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(painterResource(R.drawable.ic_zoom_in), contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.preview_open))
            }
            PrimaryButton(stringResource(R.string.share), onClick = onShare, icon = rememberVectorPainter(Icons.Filled.Share))
            SecondaryButton(stringResource(R.string.save), onClick = onSave, icon = painterResource(R.drawable.ic_save))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_folder),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.size(10.dp))
                Text(stringResource(R.string.result_in_library), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
            TextButton(onClick = onOpenLibrary) { Text(stringResource(R.string.library_title)) }
            Text(
                stringResource(R.string.result_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onEditPages) { Text(stringResource(R.string.edit_pages)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TooLargeScreen(
    result: ExportResult.TooLarge,
    onUseLimit: (Int) -> Unit,
    onChangeLimit: () -> Unit,
    onEditPages: () -> Unit,
    onSplit: () -> Unit = {},
) {
    val texts = rememberTexts()
    val split = result.splitSuggestion?.takeIf { it.size > 1 }
    // Vorschlag nur bis 100 MB (größere Limits bietet die App nicht an).
    val suggestedLimit = if (result.suggestedLimitMb <= 100) texts.limit(SizeLimit.megabytes(result.suggestedLimitMb)) else ""
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.too_large_title), Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onEditPages) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(32.dp))
                Spacer(Modifier.size(12.dp))
                Text(stringResource(R.string.too_large_title), style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                stringResource(R.string.too_large_text, texts.size(result.minimumBytes), texts.limit(result.limit)),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Text(stringResource(R.string.too_large_options), style = MaterialTheme.typography.titleMedium)
            val options = buildList {
                if (result.suggestedLimitMb <= 100) {
                    add(stringResource(R.string.too_large_option_limit, suggestedLimit))
                }
                if (split != null) {
                    val parts = split.map { texts.pageRange(it.first, it.last) }
                    add(stringResource(R.string.too_large_option_split, texts.list(parts)))
                }
                result.oversizedPage?.let { add(stringResource(R.string.too_large_single, texts.pageRange(it, it))) }
            }
            BulletList(options)
            Text(
                stringResource(R.string.too_large_no_lower),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // Aufteilen hält das gewählte Limit ein und kommt deshalb zuerst; ein höheres Limit hilft
            // nur, wenn das Portal es wirklich erlaubt.
            if (split != null) {
                PrimaryButton(
                    pluralStringResource(R.plurals.split_button, split.size, split.size, texts.limit(result.limit)),
                    onClick = onSplit,
                )
            }
            if (result.suggestedLimitMb <= 100) {
                val label = stringResource(R.string.too_large_option_limit, suggestedLimit)
                if (split == null) {
                    PrimaryButton(label, onClick = { onUseLimit(result.suggestedLimitMb) })
                } else {
                    SecondaryButton(label, onClick = { onUseLimit(result.suggestedLimitMb) })
                }
            }
            SecondaryButton(stringResource(R.string.change_limit), onClick = onChangeLimit)
            SecondaryButton(stringResource(R.string.edit_pages), onClick = onEditPages)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErrorScreen(result: ExportResult.Failed, onRetry: () -> Unit, onEditPages: () -> Unit, onReportProblem: (() -> Unit)? = null) {
    val message = when (val e = result.error) {
        is ExportError.PageUnreadable -> stringResource(R.string.error_page_unreadable, e.pageIndex + 1)
        is ExportError.OutOfMemory -> stringResource(R.string.error_oom, e.pageIndex + 1)
        is ExportError.NotEnoughStorage -> stringResource(R.string.error_storage)
        is ExportError.VerificationFailed -> stringResource(R.string.error_verification)
        is ExportError.Io -> stringResource(R.string.error_io)
    }
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.error_title), Modifier.semantics { heading() }) }) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            InfoCard(message, warning = true, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            PrimaryButton(stringResource(R.string.retry), onClick = onRetry)
            SecondaryButton(stringResource(R.string.edit_pages), onClick = onEditPages)
            if (onReportProblem != null) {
                TextButton(onClick = onReportProblem, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.support_title))
                }
            }
        }
    }
}
