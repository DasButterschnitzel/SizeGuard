package de.passtinsportal.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.ui.rememberTexts
import de.passtinsportal.core.ColorMode
import de.passtinsportal.core.FileNames
import de.passtinsportal.core.PageFormat
import de.passtinsportal.core.SizeLimit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    pageCount: Int,
    limit: SizeLimit,
    customSelected: Boolean,
    customText: String,
    customError: Boolean,
    fileBaseName: String,
    onBack: () -> Unit,
    onPreset: (Int) -> Unit,
    onCustom: () -> Unit,
    onCustomText: (String) -> Unit,
    onFileName: (String) -> Unit,
    onCreate: () -> Unit,
    pageFormat: PageFormat = PageFormat.A4,
    onPageFormat: (PageFormat) -> Unit = {},
    colorMode: ColorMode = ColorMode.COLOR,
    onColorMode: (ColorMode) -> Unit = {},
) {
    val effective = if (customSelected) SizeLimit.parseMegabytes(customText) else limit
    val texts = rememberTexts()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title), Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
                Column(Modifier.navigationBarsPadding().imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(
                            R.string.settings_summary,
                            pagesText(pageCount),
                            effective?.let { texts.limit(it) } ?: "–",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrimaryButton(stringResource(R.string.create_pdf), onClick = onCreate, icon = painterResource(R.drawable.ic_pdf))
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.limit_question),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Column(Modifier.selectableGroup()) {
                SizeLimit.PRESETS_MB.forEach { mb ->
                    OptionRow(
                        text = texts.limit(SizeLimit.megabytes(mb)),
                        selected = !customSelected && limit.limitBytes == mb * SizeLimit.BYTES_PER_MB,
                        onClick = { onPreset(mb) },
                    )
                }
                OptionRow(stringResource(R.string.limit_custom), selected = customSelected, onClick = onCustom)
            }
            if (customSelected) {
                OutlinedTextField(
                    value = customText,
                    onValueChange = onCustomText,
                    label = { Text(stringResource(R.string.limit_custom_label)) },
                    suffix = { Text(stringResource(R.string.unit_mb_label)) },
                    singleLine = true,
                    isError = customError,
                    supportingText = { if (customError) Text(texts.customLimitError()) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(
                stringResource(R.string.limit_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(
                stringResource(R.string.page_format_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Column(Modifier.selectableGroup()) {
                PageFormat.entries.forEach { format ->
                    OptionRow(
                        text = stringResource(
                            when (format) {
                                PageFormat.A4 -> R.string.page_format_a4
                                PageFormat.LETTER -> R.string.page_format_letter
                                PageFormat.FIT -> R.string.page_format_fit
                            },
                        ),
                        selected = pageFormat == format,
                        onClick = { onPageFormat(format) },
                    )
                }
            }
            Text(
                stringResource(R.string.page_format_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(
                stringResource(R.string.color_mode_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Column(Modifier.selectableGroup()) {
                ColorMode.entries.forEach { mode ->
                    OptionRow(
                        text = stringResource(
                            when (mode) {
                                ColorMode.COLOR -> R.string.color_mode_color
                                ColorMode.GRAY -> R.string.color_mode_gray
                                ColorMode.DOCUMENT -> R.string.color_mode_document
                            },
                        ),
                        selected = colorMode == mode,
                        onClick = { onColorMode(mode) },
                    )
                }
            }
            Text(
                stringResource(R.string.color_mode_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(
                stringResource(R.string.file_name),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            OutlinedTextField(
                value = fileBaseName,
                onValueChange = onFileName,
                label = { Text(stringResource(R.string.file_name)) },
                suffix = { Text(".pdf") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            val sanitized = FileNames.sanitize(fileBaseName, texts.defaultFileBase)
            if (sanitized != "${fileBaseName.trim()}.pdf") {
                Text(
                    stringResource(R.string.file_name_will_be, sanitized),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(Modifier.heightIn(min = 24.dp))
        }
    }
}

@Composable
private fun OptionRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text, Modifier.padding(start = 14.dp), style = MaterialTheme.typography.bodyLarge)
    }
}
