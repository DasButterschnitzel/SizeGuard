@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package de.passtinsportal.app.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Surface
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.data.SavedPdf
import de.passtinsportal.core.FileNames
import de.passtinsportal.core.SizeLimit
import de.passtinsportal.app.ui.rememberTexts

/** „Meine PDFs": fertige PDFs auf diesem Gerät, zum erneuten Teilen, Speichern oder Ansehen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    entries: List<SavedPdf>,
    snackbarHostState: SnackbarHostState,
    loadThumbnail: suspend (SavedPdf) -> Bitmap?,
    onBack: () -> Unit,
    onView: (SavedPdf) -> Unit,
    onShare: (SavedPdf) -> Unit,
    onSave: (SavedPdf) -> Unit,
    onRename: (SavedPdf) -> Unit,
    onDelete: (SavedPdf) -> Unit,
    onDeleteAll: () -> Unit,
    onShareMany: (List<SavedPdf>) -> Unit = {},
    onSaveMany: (List<SavedPdf>) -> Unit = {},
    onAddPages: (SavedPdf) -> Unit = {},
    renamingId: String? = null,
    onRenameConfirm: (SavedPdf, String) -> Unit = { _, _ -> },
    onRenameCancel: () -> Unit = {},
    /** Nur für Tests und Kontrollbilder: mit dieser Mehrfachauswahl starten. */
    initiallySelected: List<String>? = null,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val texts = rememberTexts()
    // Mehrfachauswahl zum gemeinsamen Teilen oder Speichern (übersteht Drehen).
    var selecting by rememberSaveable { mutableStateOf(initiallySelected != null) }
    var selectedIds by rememberSaveable { mutableStateOf(initiallySelected.orEmpty()) }
    val selected = entries.filter { it.id in selectedIds }
    if (selecting && entries.isEmpty()) selecting = false
    val endSelection = { selecting = false; selectedIds = emptyList() }
    BackHandler(enabled = selecting) { endSelection() }
    Scaffold(
        topBar = {
            if (selecting) {
                TopAppBar(
                    title = {
                        Text(
                            pluralStringResource(R.plurals.library_selected, selected.size, selected.size),
                            Modifier.semantics { heading() },
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = endSelection) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.selection_end))
                        }
                    },
                    // „Alle auswählen“ steht in der Liste, nicht hier: Bei 200 % Schrift ließ der Knopf dem Titel
                    // kaum Platz, „2 ausgewählt“ brach dann mitten im Wort (LaengenTest).
                )
            } else {
                TopAppBar(
                    title = { Text(stringResource(R.string.library_title), Modifier.semantics { heading() }) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    },
                    actions = {
                        if (entries.isNotEmpty()) {
                            Box {
                                IconButton(onClick = { menuOpen = true }) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    if (entries.size > 1) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.select_several)) },
                                            leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                                            onClick = { menuOpen = false; selecting = true },
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.delete_all)) },
                                        leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                                        onClick = { menuOpen = false; onDeleteAll() },
                                    )
                                }
                            }
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (selecting) {
                Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
                    Box(Modifier.navigationBarsPadding().padding(16.dp)) {
                        ButtonsSideBySideOrStacked {
                            PrimaryButton(
                                stringResource(R.string.share_selected, selected.size),
                                onClick = { onShareMany(selected) },
                                enabled = selected.isNotEmpty(),
                                icon = rememberVectorPainter(Icons.Filled.Share),
                            )
                            SecondaryButton(
                                stringResource(R.string.save_selected, selected.size),
                                onClick = { onSaveMany(selected) },
                                enabled = selected.isNotEmpty(),
                                icon = painterResource(R.drawable.ic_save),
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        if (entries.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    painterResource(R.drawable.ic_folder),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                )
                Text(stringResource(R.string.library_empty_title), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.library_empty_text), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.library_privacy),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        pluralStringResource(
                            R.plurals.library_summary, entries.size, entries.size,
                            texts.size(entries.sumOf { it.sizeBytes }),
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        stringResource(R.string.library_privacy),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (selecting) {
                        TextButton(
                            onClick = { selectedIds = entries.map { it.id } },
                            enabled = selected.size < entries.size,
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                        ) {
                            Text(stringResource(R.string.select_all))
                        }
                    }
                }
            }
            items(entries, key = { it.id }) { entry ->
                val isSelected = entry.id in selectedIds
                val toggle = { selectedIds = if (isSelected) selectedIds - entry.id else selectedIds + entry.id }
                LibraryItem(
                    entry, loadThumbnail, onView, onShare, onSave, onRename, onDelete,
                    renaming = entry.id == renamingId,
                    onRenameConfirm = { onRenameConfirm(entry, it) },
                    onRenameCancel = onRenameCancel,
                    onAddPages = onAddPages,
                    selecting = selecting,
                    selected = isSelected,
                    onToggle = toggle,
                    onStartSelection = if (entries.size > 1) {
                        { selecting = true; selectedIds = listOf(entry.id) }
                    } else null,
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun LibraryItem(
    entry: SavedPdf,
    loadThumbnail: suspend (SavedPdf) -> Bitmap?,
    onView: (SavedPdf) -> Unit,
    onShare: (SavedPdf) -> Unit,
    onSave: (SavedPdf) -> Unit,
    onRename: (SavedPdf) -> Unit,
    onDelete: (SavedPdf) -> Unit,
    renaming: Boolean,
    onRenameConfirm: (String) -> Unit,
    onRenameCancel: () -> Unit,
    modifier: Modifier = Modifier,
    onAddPages: (SavedPdf) -> Unit = {},
    selecting: Boolean = false,
    selected: Boolean = false,
    onToggle: () -> Unit = {},
    onStartSelection: (() -> Unit)? = null,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val texts = rememberTexts()
    val viewLabel = stringResource(R.string.library_view, entry.name)
    val shareLabel = stringResource(R.string.library_share, entry.name)
    val saveLabel = stringResource(R.string.library_save, entry.name)
    val selectLabel = stringResource(R.string.library_select, entry.name)
    val cardColor =
        if (selecting && selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            Modifier
                .then(
                    if (selecting) {
                        Modifier.toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() })
                    } else {
                        Modifier.combinedClickable(
                            onClickLabel = viewLabel,
                            onLongClickLabel = if (onStartSelection != null) selectLabel else null,
                            onLongClick = onStartSelection,
                            onClick = { onView(entry) },
                        )
                    },
                )
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Im Auswahlmodus sitzt das Häkchen auf der Miniatur. Eine eigene Spalte dafür machte den Namen bei großer
            // Schrift so schmal, dass „Unterlagen.pdf“ mitten im Wort brach (LaengenTest „ablage_auswahl“).
            Box(Modifier.width(64.dp)) {
                AsyncBitmap(
                    key = entry.file.path to entry.file.lastModified(),
                    load = { loadThumbnail(entry) },
                    contentDescription = if (selecting) null else viewLabel,
                    modifier = Modifier.fillMaxWidth().aspectRatio(0.707f).paperFrame(),
                )
                if (selecting) {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = null,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-8).dp, y = (-8).dp)
                            .background(cardColor, CircleShape),
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // Ganz zeigen, nicht kürzen: Bei großer Schrift fiele sonst genau „(Teil 2 von 2)" weg, und
                // am Namen erkennt man, welche Datei ins Portal gehört.
                Text(
                    entry.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(R.string.library_item_meta, texts.size(entry.sizeBytes), texts.pages(entry.pageCount)),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    stringResource(R.string.library_item_checked, texts.dateTime(entry.createdAt), texts.limit(SizeLimit(entry.limitBytes))),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (selecting) return@Card
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        if (renaming) {
            RenameEditor(entry, onConfirm = onRenameConfirm, onCancel = onRenameCancel)
            return@Card
        }
        // Bei großer Schrift rutschen Knöpfe in die nächste Zeile, statt „Guardar“ mitten im Wort zu trennen.
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.End,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { onShare(entry) }, modifier = Modifier.semantics { contentDescription = shareLabel }) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.share))
            }
            TextButton(onClick = { onSave(entry) }, modifier = Modifier.semantics { contentDescription = saveLabel }) {
                Icon(painterResource(R.drawable.ic_save), contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.save))
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.library_more, entry.name))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.add_pages)) },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        onClick = { menuOpen = false; onAddPages(entry) },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.rename)) },
                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                        onClick = { menuOpen = false; onRename(entry) },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete)) },
                        leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                        onClick = { menuOpen = false; onDelete(entry) },
                    )
                }
            }
        }
    }
}

/**
 * Umbenennen direkt in der Karte (kein extra Dialogfenster): Feld, Vorschau des bereinigten
 * Dateinamens, „Abbrechen" und „Umbenennen".
 */
@Composable
private fun RenameEditor(entry: SavedPdf, onConfirm: (String) -> Unit, onCancel: () -> Unit) {
    var text by rememberSaveable(entry.id) { mutableStateOf(FileNames.baseName(entry.name)) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(entry.id) { runCatching { focus.requestFocus() }.onFailure { /* Feld noch nicht im Layout: dann eben ohne Fokus */ } }
    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.rename_title), style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.take(120) },
            label = { Text(stringResource(R.string.file_name)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onConfirm(text) }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
        Text(
            stringResource(R.string.file_name_will_be, FileNames.sanitize(text, rememberTexts().defaultFileBase)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
            TextButton(onClick = { onConfirm(text) }) { Text(stringResource(R.string.rename)) }
        }
    }
}

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** Datenschutzerklärung, Version und Lizenzen – direkt in der App, ohne Internet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(onBack: () -> Unit, onReportProblem: (() -> Unit)? = null) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
    }
    val resources = LocalResources.current
    var showLicense by rememberSaveable { mutableStateOf(false) }
    val licenseText = remember(showLicense, resources) {
        if (showLicense) resources.openRawResource(R.raw.apache_license_2_0).bufferedReader().use { it.readText() } else ""
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.info_title), Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (onReportProblem != null) {
                Text(stringResource(R.string.help_heading), style = MaterialTheme.typography.headlineSmall.hyphenated(), modifier = Modifier.semantics { heading() })
                Text(stringResource(R.string.help_text), style = MaterialTheme.typography.bodyLarge.hyphenated())
                SecondaryButton(
                    stringResource(R.string.support_title),
                    onClick = onReportProblem,
                    icon = rememberVectorPainter(Icons.Filled.Email),
                )
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
            }
            Text(stringResource(R.string.privacy_heading), style = MaterialTheme.typography.headlineSmall.hyphenated(), modifier = Modifier.semantics { heading() })
            Section(R.string.privacy_short_heading, R.string.privacy_short)
            Section(R.string.privacy_data_heading, R.string.privacy_data)
            Section(R.string.privacy_storage_heading, R.string.privacy_storage)
            Section(R.string.privacy_sharing_heading, R.string.privacy_sharing)
            Section(R.string.privacy_support_heading, R.string.privacy_support)
            Section(R.string.privacy_purchase_heading, R.string.privacy_purchase)
            Section(R.string.privacy_rights_heading, R.string.privacy_rights)
            Section(R.string.privacy_controller_heading, R.string.privacy_controller)
            Text(stringResource(R.string.privacy_date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.about_heading), style = MaterialTheme.typography.headlineSmall.hyphenated(), modifier = Modifier.semantics { heading() })
            Text("${stringResource(R.string.app_name)} · ${stringResource(R.string.about_version, version)}", style = MaterialTheme.typography.bodyLarge.hyphenated())
            Text(stringResource(R.string.about_no_guarantee), style = MaterialTheme.typography.bodyMedium.hyphenated())

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.licenses_heading), style = MaterialTheme.typography.headlineSmall.hyphenated(), modifier = Modifier.semantics { heading() })
            Text(stringResource(R.string.licenses_intro), style = MaterialTheme.typography.bodyMedium.hyphenated())
            BulletList(OPEN_SOURCE_LIBRARIES)
            TextButton(onClick = { showLicense = !showLicense }) {
                Text(stringResource(if (showLicense) R.string.licenses_hide else R.string.licenses_show))
            }
            if (showLicense) {
                Text(licenseText, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/**
 * Silbentrennung nur im Datenschutz- und Infotext: Dort stehen lange Fachwörter wie
 * „Datenschutzerklärung“ oder „Verwerkingsverantwoordelijke“. Bei 200 % Schrift sind sie
 * breiter als die Zeile. Mit Trennung bricht Android sie an der weichen Trennstelle (U+00AD) oder an
 * einer Silbe mit Bindestrich um, ohne Trennung an einer beliebigen Stelle.
 */
private fun TextStyle.hyphenated() = copy(hyphens = Hyphens.Auto)

@Composable
private fun Section(titleRes: Int, bodyRes: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(titleRes), style = MaterialTheme.typography.titleMedium.hyphenated(), modifier = Modifier.semantics { heading() })
        Text(stringResource(bodyRes), style = MaterialTheme.typography.bodyLarge.hyphenated())
    }
}

/**
 * Mitgelieferte Bibliotheken (Release-Build), alle Apache License 2.0. Siehe docs/BIBLIOTHEKEN.md.
 * Eigennamen in Originalschreibweise, daher in allen Sprachen gleich.
 */
val OPEN_SOURCE_LIBRARIES = listOf(
    "Android Jetpack (AndroidX): Activity, Core, Lifecycle, ExifInterface … – The Android Open Source Project",
    "Jetpack Compose, Material 3, Material Icons – The Android Open Source Project",
    "Kotlin Standard Library, kotlinx.coroutines, kotlinx.serialization – JetBrains s.r.o.",
    "Guava ListenableFuture – Google LLC",
    "JetBrains Annotations – JetBrains s.r.o.",
    "JSpecify – The JSpecify Authors",
)
