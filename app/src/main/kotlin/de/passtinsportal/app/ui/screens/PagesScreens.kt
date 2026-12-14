package de.passtinsportal.app.ui.screens

import de.passtinsportal.core.ImageFormat
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.data.DraftPage
import kotlinx.coroutines.flow.collectLatest

@Composable
fun StartScreen(
    importing: Boolean,
    onAddPhotos: () -> Unit,
    onTakePhoto: (() -> Unit)? = null,
    onPickPdf: () -> Unit = {},
    libraryCount: Int = 0,
    onOpenLibrary: () -> Unit = {},
    onOpenInfo: () -> Unit = {},
) {
    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                stringResource(R.string.start_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            BulletList(
                listOf(
                    stringResource(R.string.start_point_1),
                    stringResource(R.string.start_point_2),
                    stringResource(R.string.start_point_3),
                )
            )
            Spacer(Modifier.height(8.dp))
            if (importing) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text(stringResource(R.string.importing), style = MaterialTheme.typography.bodyLarge)
            } else {
                PrimaryButton(
                    stringResource(R.string.add_photos),
                    onClick = onAddPhotos,
                    icon = painterResource(R.drawable.ic_photo),
                )
                if (onTakePhoto != null) {
                    SecondaryButton(
                        stringResource(R.string.take_photo),
                        onClick = onTakePhoto,
                        icon = painterResource(R.drawable.ic_camera),
                    )
                }
                SecondaryButton(
                    stringResource(R.string.shrink_pdf),
                    onClick = onPickPdf,
                    icon = painterResource(R.drawable.ic_pdf),
                )
            }
            if (libraryCount > 0) {
                SecondaryButton(
                    stringResource(R.string.library_open_count, libraryCount),
                    onClick = onOpenLibrary,
                    icon = painterResource(R.drawable.ic_folder),
                )
            }
            Text(
                stringResource(R.string.start_privacy),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onOpenInfo) { Text(stringResource(R.string.info_title)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PagesScreen(
    pages: List<DraftPage>,
    importing: Boolean,
    loadThumbnail: suspend (DraftPage) -> Bitmap?,
    snackbarHostState: SnackbarHostState,
    onAddPhotos: () -> Unit,
    onMove: (index: Int, delta: Int) -> Unit,
    onTakePhoto: (() -> Unit)? = null,
    onPickPdf: () -> Unit = {},
    onCombine: (Int) -> Unit = {},
    onCombinePages: (Int, Int) -> Unit = { _, _ -> },
    combining: Boolean = false,
    onRotate: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onStartOver: () -> Unit,
    onCrop: (Int) -> Unit = {},
    onAutoCropAll: () -> Unit = {},
    autoCropping: Boolean = false,
    onNext: () -> Unit,
    onOpenLibrary: () -> Unit = {},
    onOpenInfo: () -> Unit = {},
    /** Nur für Tests und Kontrollbilder: Auswahlmodus „Zwei Seiten auf ein Blatt“ mit diesen Seiten starten. */
    initiallyPicked: List<String>? = null,
) {
    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val currentPages by rememberUpdatedState(pages)
    val currentOnMove by rememberUpdatedState(onMove)
    val drag = remember(listState) {
        PageDragState(
            listState = listState,
            pageKeys = { currentPages.map { it.id } },
            onMove = { from, to -> currentOnMove(from, to - from) },
            onSwap = { haptics.performHapticFeedback(HapticFeedbackType.SegmentTick) },
        )
    }
    // Auto-Scroll, solange die gezogene Seite über den Rand ragt (auch wenn der Finger stillsteht).
    // Läuft nur am Rand; in der Mitte wartet nichts auf Frames.
    val edgeSpeedPx = with(LocalDensity.current) { 14.dp.toPx() }
    LaunchedEffect(drag.draggingKey) {
        if (drag.draggingKey == null) return@LaunchedEffect
        snapshotFlow { drag.edgeOverscroll() != 0f }.collectLatest { atEdge ->
            while (atEdge) {
                withFrameNanos { }
                val over = drag.edgeOverscroll()
                if (over == 0f) break
                val consumed = listState.scrollBy((over / 6f).coerceIn(-edgeSpeedPx, edgeSpeedPx))
                drag.checkSwap()
                if (consumed == 0f) break // Listenende erreicht
            }
        }
    }
    var menuOpen by remember { mutableStateOf(false) }
    // „Zwei Seiten auf ein Blatt“: erst zwei Seiten antippen, dann bestätigen. Die Seiten müssen nicht nebeneinander liegen.
    var picking by rememberSaveable { mutableStateOf(initiallyPicked != null) }
    var pickedIds by rememberSaveable { mutableStateOf(initiallyPicked.orEmpty()) }
    val pickedNow = pickedIds.filter { id -> pages.any { it.id == id } }
    if (picking && (pages.size < 2 || importing || combining)) {
        picking = false
        pickedIds = emptyList()
    }
    BackHandler(enabled = picking) { picking = false; pickedIds = emptyList() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (picking) pluralStringResource(R.plurals.combine_picked, pickedNow.size, pickedNow.size) else pagesText(pages.size),
                        modifier = Modifier.semantics { heading() },
                    )
                },
                actions = {
                    IconButton(onClick = onOpenLibrary) {
                        Icon(painterResource(R.drawable.ic_folder), contentDescription = stringResource(R.string.library_title))
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.auto_crop_all)) },
                                leadingIcon = { Icon(painterResource(R.drawable.ic_crop), contentDescription = null) },
                                enabled = pages.isNotEmpty() && !autoCropping && !importing,
                                onClick = { menuOpen = false; onAutoCropAll() },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.combine_pick_start)) },
                                leadingIcon = { Icon(painterResource(R.drawable.ic_combine), contentDescription = null) },
                                enabled = pages.size >= 2 && !combining && !importing,
                                onClick = { menuOpen = false; pickedIds = emptyList(); picking = true },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.start_over)) },
                                onClick = { menuOpen = false; onStartOver() },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.info_title)) },
                                onClick = { menuOpen = false; onOpenInfo() },
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
                Box(Modifier.navigationBarsPadding().padding(16.dp)) {
                    if (picking) {
                        ButtonsSideBySideOrStacked {
                            PrimaryButton(
                                stringResource(R.string.combine_pick_confirm),
                                onClick = {
                                    val idx = pickedNow.map { id -> pages.indexOfFirst { it.id == id } }.sorted()
                                    picking = false
                                    pickedIds = emptyList()
                                    if (idx.size == 2) onCombinePages(idx[0], idx[1])
                                },
                                enabled = pickedNow.size == 2,
                                icon = painterResource(R.drawable.ic_combine),
                            )
                            SecondaryButton(stringResource(R.string.cancel), onClick = { picking = false; pickedIds = emptyList() })
                        }
                    } else {
                        PrimaryButton(stringResource(R.string.next), onClick = onNext, enabled = pages.isNotEmpty() && !importing)
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (pages.size > 1) {
                item(key = "hinweis") {
                    Text(
                        stringResource(if (picking) R.string.combine_pick_hint else R.string.drag_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
            itemsIndexed(pages, key = { _, p -> p.id }) { index, page ->
                val dragging = drag.draggingKey == page.id
                val startDrag = {
                    if (drag.start(page.id)) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                PageRow(
                    page = page,
                    index = index,
                    count = pages.size,
                    loadThumbnail = loadThumbnail,
                    onMove = onMove,
                    onRotate = onRotate,
                    onRemove = onRemove,
                    onCrop = onCrop,
                    onCombine = if (combining || picking) null else onCombine,
                    picking = picking,
                    picked = page.id in pickedNow,
                    onPick = {
                        pickedIds = when {
                            page.id in pickedNow -> pickedNow - page.id
                            pickedNow.size >= 2 -> pickedNow.drop(1) + page.id
                            else -> pickedNow + page.id
                        }
                    },
                    dragging = dragging,
                    handleModifier = Modifier.pointerInput(page.id) {
                        detectDragGestures(
                            onDragStart = { startDrag() },
                            onDrag = { change, amount -> change.consume(); drag.drag(amount.y) },
                            onDragEnd = { drag.end() },
                            onDragCancel = { drag.end() },
                        )
                    },
                    modifier = (if (dragging) Modifier else Modifier.animateItem())
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer { translationY = drag.translationOf(page.id) }
                        .pointerInput(page.id, picking) {
                            if (picking) return@pointerInput
                            detectDragGesturesAfterLongPress(
                                onDragStart = { startDrag() },
                                onDrag = { change, amount -> change.consume(); drag.drag(amount.y) },
                                onDragEnd = { drag.end() },
                                onDragCancel = { drag.end() },
                            )
                        },
                )
            }
            item {
                if (importing || autoCropping || combining) {
                    Column(Modifier.fillMaxWidth().padding(8.dp)) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(
                            stringResource(
                                when {
                                    importing -> R.string.importing
                                    combining -> R.string.combining
                                    else -> R.string.auto_crop_running
                                },
                            ),
                            Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SecondaryButton(
                            stringResource(R.string.add_more_photos),
                            onClick = onAddPhotos,
                            icon = rememberVectorPainterAdd(),
                        )
                        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            if (onTakePhoto != null) {
                                TextButton(onClick = onTakePhoto) {
                                    Icon(painterResource(R.drawable.ic_camera), contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.size(8.dp))
                                    Text(stringResource(R.string.take_photo))
                                }
                            }
                            TextButton(onClick = onPickPdf) {
                                Icon(painterResource(R.drawable.ic_pdf), contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.size(8.dp))
                                Text(stringResource(R.string.add_pdf))
                            }
                            if (pages.size >= 2 && !picking) {
                                TextButton(onClick = { pickedIds = emptyList(); picking = true }) {
                                    Icon(painterResource(R.drawable.ic_combine), contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.size(8.dp))
                                    Text(stringResource(R.string.combine_pick_start))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberVectorPainterAdd() = androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Filled.Add)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PageRow(
    page: DraftPage,
    index: Int,
    count: Int,
    loadThumbnail: suspend (DraftPage) -> Bitmap?,
    onMove: (Int, Int) -> Unit,
    onRotate: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onCrop: (Int) -> Unit = {},
    onCombine: ((Int) -> Unit)? = null,
    picking: Boolean = false,
    picked: Boolean = false,
    onPick: () -> Unit = {},
    dragging: Boolean = false,
    handleModifier: Modifier = Modifier,
) {
    val number = index + 1
    val orientation = stringResource(if (page.isLandscape) R.string.page_landscape else R.string.page_portrait)
    val croppedText = stringResource(R.string.page_cropped)
    val description = stringResource(R.string.page_description, number, count, orientation) +
        if (page.crop != null) ". $croppedText" else ""
    val upLabel = stringResource(R.string.move_up_page, number)
    val downLabel = stringResource(R.string.move_down_page, number)
    val rotateLabel = stringResource(R.string.rotate_page, number)
    val removeLabel = stringResource(R.string.remove_page, number)
    val cropLabel = stringResource(R.string.crop_page, number)
    val combineLabel = stringResource(R.string.combine_with_next, number, number + 1)
    val canCombine = onCombine != null && index < count - 1
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (picking) Modifier.toggleable(value = picked, role = Role.Checkbox, onValueChange = { onPick() }) else Modifier)
            .semantics {
                contentDescription = description
                if (!picking) customActions = buildList {
                    if (index > 0) add(CustomAccessibilityAction(upLabel) { onMove(index, -1); true })
                    if (index < count - 1) add(CustomAccessibilityAction(downLabel) { onMove(index, 1); true })
                    add(CustomAccessibilityAction(cropLabel) { onCrop(index); true })
                    add(CustomAccessibilityAction(rotateLabel) { onRotate(index); true })
                    if (canCombine) add(CustomAccessibilityAction(combineLabel) { onCombine(index); true })
                    add(CustomAccessibilityAction(removeLabel) { onRemove(index); true })
                }
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (dragging || picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        border = if (picked) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (dragging) 10.dp else 1.dp),
    ) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val ratio = if (page.isLandscape) 1.414f else 0.707f
            // 100 dp breit: daneben passen die vier 48-dp-Knöpfe auf üblichen Handys in eine Zeile.
            // Tippen auf das Vorschaubild öffnet den Zuschnitt; das Scheren-Symbol zeigt, dass das geht.
            Box(
                Modifier
                    .width(100.dp)
                    .aspectRatio(0.707f)
                    .then(if (picking) Modifier else Modifier.clickable(onClickLabel = cropLabel) { onCrop(index) })
                    .testTag("zuschnitt_$number"),
                contentAlignment = Alignment.Center,
            ) {
                AsyncBitmap(
                    key = Triple(page.id, page.rotation, page.crop),
                    load = { loadThumbnail(page) },
                    contentDescription = stringResource(R.string.thumbnail_cd, number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                        .paperFrame(),
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (page.crop != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = if (page.crop != null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(painterResource(R.drawable.ic_crop), contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.page_label, number),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    if (picking) {
                        // Die ganze Karte ist der Schalter; das Kästchen zeigt nur den Zustand.
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Checkbox(checked = picked, onCheckedChange = null)
                        }
                    } else Box(
                        handleModifier
                            .size(48.dp)
                            .testTag("ziehgriff_$number"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_drag_handle),
                            contentDescription = null,
                            tint = if (dragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    if (page.crop != null) "$orientation · $croppedText" else orientation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    page.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!page.format.officiallySupported) {
                    Text(
                        if (page.format == ImageFormat.UNKNOWN) {
                            stringResource(R.string.format_untested_unknown)
                        } else {
                            stringResource(R.string.format_untested, page.format.label)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (!picking) FlowRow {
                    IconButton(onClick = { onMove(index, -1) }, enabled = index > 0) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = upLabel)
                    }
                    IconButton(onClick = { onMove(index, 1) }, enabled = index < count - 1) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = downLabel)
                    }
                    IconButton(onClick = { onRotate(index) }) {
                        Icon(painterResource(R.drawable.ic_rotate_right), contentDescription = rotateLabel)
                    }
                    // „Zwei Seiten auf ein Blatt“ steht bewusst nicht hier: Ein fünfter 48-dp-Knopf passt auf 360 dp nicht in die
                    // Zeile. Es gibt ihn am Listenende und im Menü, für TalkBack zusätzlich als Aktion an der Karte.
                    IconButton(onClick = { onRemove(index) }) {
                        Icon(Icons.Filled.Delete, contentDescription = removeLabel, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}

/**
 * Umsortieren per Ziehen in einer LazyColumn. Das gezogene Element folgt dem Finger
 * (translationY); sobald seine Mitte über einem Nachbarn liegt, wird in der Liste getauscht.
 * Nach einem Tausch wird erst wieder getauscht, wenn das Layout die neue Position zeigt –
 * so entstehen keine Doppel-Tausche aus veralteten Positionen.
 */
@Stable
class PageDragState(
    private val listState: LazyListState,
    private val pageKeys: () -> List<Any>,
    private val onMove: (from: Int, to: Int) -> Unit,
    private val onSwap: () -> Unit,
) {
    var draggingKey by mutableStateOf<Any?>(null)
        private set
    private var startOffset by mutableIntStateOf(0)
    private var delta by mutableFloatStateOf(0f)
    private var pendingKeyIndex: Int? = null

    private fun visible(key: Any?): LazyListItemInfo? = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }

    fun translationOf(key: Any): Float {
        if (key != draggingKey) return 0f
        val item = visible(key) ?: return 0f
        return startOffset + delta - item.offset
    }

    fun start(key: Any): Boolean {
        val item = visible(key) ?: return false
        draggingKey = key
        startOffset = item.offset
        delta = 0f
        pendingKeyIndex = null
        return true
    }

    fun drag(dy: Float) {
        if (draggingKey == null) return
        delta += dy
        checkSwap()
    }

    /** Tauscht mit dem Nachbarn, über dem die Mitte des gezogenen Elements gerade liegt. */
    fun checkSwap() {
        val key = draggingKey ?: return
        val item = visible(key) ?: return
        val keys = pageKeys()
        val listIndex = keys.indexOf(key)
        if (listIndex < 0) return
        // Nach einem Tausch erst weitermachen, wenn die Liste die neue Position zeigt.
        pendingKeyIndex?.let { expected -> if (listIndex != expected) return else pendingKeyIndex = null }
        val middle = startOffset + delta + item.size / 2f
        val target = listState.layoutInfo.visibleItemsInfo.firstOrNull { other ->
            other.key != key && other.key in keys && middle >= other.offset && middle <= other.offset + other.size
        } ?: return
        val targetIndex = keys.indexOf(target.key)
        if (targetIndex < 0 || targetIndex == listIndex) return
        pendingKeyIndex = targetIndex
        onMove(listIndex, targetIndex)
        onSwap()
    }

    /** Wie weit das gezogene Element über den sichtbaren Bereich hinausragt (für Auto-Scroll). */
    fun edgeOverscroll(): Float {
        val key = draggingKey ?: return 0f
        val item = visible(key) ?: return 0f
        val info = listState.layoutInfo
        val top = startOffset + delta
        val bottom = top + item.size
        return when {
            delta > 0 && bottom > info.viewportEndOffset -> bottom - info.viewportEndOffset
            delta < 0 && top < info.viewportStartOffset -> top - info.viewportStartOffset
            else -> 0f
        }
    }

    fun end() {
        draggingKey = null
        delta = 0f
        pendingKeyIndex = null
    }
}
