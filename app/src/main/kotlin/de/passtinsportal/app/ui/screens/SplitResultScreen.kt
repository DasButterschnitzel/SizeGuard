package de.passtinsportal.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.ui.rememberTexts
import de.passtinsportal.app.ui.theme.SuccessGreen
import de.passtinsportal.app.ui.theme.SuccessGreenDark
import de.passtinsportal.core.ExportResult
import java.io.File

/**
 * Ergebnis nach dem Aufteilen: mehrere PDFs, jede für sich unter dem Limit.
 * Jede lässt sich einzeln ansehen, teilen und speichern; dazu „Alle teilen" und „Alle speichern".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitResultScreen(
    result: ExportResult.SplitSuccess,
    snackbarHostState: SnackbarHostState,
    loadFirstPage: suspend (File) -> Bitmap?,
    onPreview: (ExportResult.Success) -> Unit,
    onShare: (ExportResult.Success) -> Unit,
    onSave: (ExportResult.Success) -> Unit,
    onShareAll: () -> Unit,
    onSaveAll: () -> Unit,
    onEditPages: () -> Unit,
    onOpenLibrary: () -> Unit = {},
) {
    val texts = rememberTexts()
    val count = result.parts.size
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(pluralStringResource(R.plurals.split_result_title, count, count), Modifier.semantics { heading() })
                },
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
                    stringResource(
                        R.string.split_result_line,
                        texts.limit(result.limit),
                        texts.size(result.parts.sumOf { it.sizeBytes }),
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Text(
                stringResource(R.string.split_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (result.qualityNotice) InfoCard(stringResource(R.string.result_quality_notice))

            result.parts.forEachIndexed { i, part ->
                PartCard(
                    number = i + 1,
                    part = part,
                    line = texts.resultLine(part.sizeBytes, part.limit, part.pageCount),
                    loadFirstPage = loadFirstPage,
                    onPreview = { onPreview(part) },
                    onShare = { onShare(part) },
                    onSave = { onSave(part) },
                )
            }

            PrimaryButton(stringResource(R.string.share_all), onClick = onShareAll, icon = rememberVectorPainter(Icons.Filled.Share))
            SecondaryButton(stringResource(R.string.save_all), onClick = onSaveAll, icon = painterResource(R.drawable.ic_save))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_folder),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.size(10.dp))
                Text(stringResource(R.string.result_in_library_many), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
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

@Composable
private fun PartCard(
    number: Int,
    part: ExportResult.Success,
    line: String,
    loadFirstPage: suspend (File) -> Bitmap?,
    onPreview: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
) {
    val previewLabel = stringResource(R.string.part_preview, number)
    Card(
        modifier = Modifier.fillMaxWidth().testTag("teil_$number"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncBitmap(
                key = part.file.path,
                load = { loadFirstPage(part.file) },
                contentDescription = previewLabel,
                modifier = Modifier
                    .width(76.dp)
                    .aspectRatio(0.707f)
                    .paperFrame()
                    .clickable(onClickLabel = previewLabel, onClick = onPreview),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.split_part_title, number), style = MaterialTheme.typography.titleMedium)
                Text(line, style = MaterialTheme.typography.bodyMedium)
                Text(
                    part.file.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row {
                    IconButton(onClick = onPreview) {
                        Icon(painterResource(R.drawable.ic_zoom_in), contentDescription = previewLabel)
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.part_share, number))
                    }
                    IconButton(onClick = onSave) {
                        Icon(painterResource(R.drawable.ic_save), contentDescription = stringResource(R.string.part_save, number))
                    }
                }
            }
        }
    }
}
