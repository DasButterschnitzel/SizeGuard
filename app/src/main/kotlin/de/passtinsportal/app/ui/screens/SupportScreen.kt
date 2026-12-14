package de.passtinsportal.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.ui.SupportDraft

/**
 * „Problem melden": Die Person sieht vorher genau, welche technischen Angaben in der E-Mail stehen, und kann
 * sie abwählen. Gesendet wird nur aus ihrer eigenen Mail-App.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    draft: SupportDraft,
    onBack: () -> Unit,
    onWriteMail: (withDetails: Boolean) -> Unit,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
) {
    var attach by rememberSaveable { mutableStateOf(true) }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.support_title), Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                PrimaryButton(
                    stringResource(R.string.support_write_mail),
                    onClick = { onWriteMail(attach) },
                    icon = rememberVectorPainter(Icons.Filled.Email),
                    modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.support_intro), style = MaterialTheme.typography.bodyLarge)
            if (draft.includesCrash) InfoCard(stringResource(R.string.support_crash_included))
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(value = attach, role = Role.Checkbox, onValueChange = { attach = it }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = attach, onCheckedChange = null)
                Text(
                    stringResource(R.string.support_attach_details),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            if (attach) {
                Text(stringResource(R.string.support_details_heading), style = MaterialTheme.typography.titleSmall)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SelectionContainer {
                        Text(
                            draft.details,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.support_privacy_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Keine Mail-App auf dem Gerät: Adresse zeigen und mit den Angaben in die Zwischenablage kopieren. */
@Composable
fun NoMailAppDialog(address: String, onCopy: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.support_no_mail_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.support_no_mail_text))
                SelectionContainer { Text(address, style = MaterialTheme.typography.titleMedium) }
            }
        },
        confirmButton = { TextButton(onClick = onCopy) { Text(stringResource(R.string.support_copy)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

/** Einmal nach einem Absturz: Bericht ansehen (und dann senden) oder verwerfen. */
@Composable
fun CrashPromptDialog(onView: () -> Unit, onDiscard: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.crash_prompt_title)) },
        text = { Text(stringResource(R.string.crash_prompt_text)) },
        confirmButton = { TextButton(onClick = onView) { Text(stringResource(R.string.crash_prompt_view)) } },
        dismissButton = { TextButton(onClick = onDiscard) { Text(stringResource(R.string.crash_prompt_discard)) } },
    )
}
