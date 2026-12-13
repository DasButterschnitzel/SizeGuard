package de.passtinsportal.app.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.data.DraftPage

@Composable
fun StartScreen(importing: Boolean, onAddPhotos: () -> Unit) {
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
            }
            Text(
                stringResource(R.string.start_privacy),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagesScreen(
    pages: List<DraftPage>,
    importing: Boolean,
    loadThumbnail: suspend (DraftPage) -> Bitmap?,
    snackbarHostState: SnackbarHostState,
    onAddPhotos: () -> Unit,
    onMove: (index: Int, delta: Int) -> Unit,
    onRotate: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onStartOver: () -> Unit,
    onNext: () -> Unit,
) {
    val listState = rememberLazyListState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pagesText(pages.size), modifier = Modifier.semantics { heading() }) },
                actions = { TextButton(onClick = onStartOver) { Text(stringResource(R.string.start_over)) } },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
                Box(Modifier.navigationBarsPadding().padding(16.dp)) {
                    PrimaryButton(stringResource(R.string.next), onClick = onNext, enabled = pages.isNotEmpty() && !importing)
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
            itemsIndexed(pages, key = { _, p -> p.id }) { index, page ->
                PageRow(
                    page = page,
                    index = index,
                    count = pages.size,
                    loadThumbnail = loadThumbnail,
                    onMove = onMove,
                    onRotate = onRotate,
                    onRemove = onRemove,
                    modifier = Modifier.animateItem(),
                )
            }
            item {
                if (importing) {
                    Column(Modifier.fillMaxWidth().padding(8.dp)) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(stringResource(R.string.importing), Modifier.padding(top = 8.dp))
                    }
                } else {
                    SecondaryButton(
                        stringResource(R.string.add_more_photos),
                        onClick = onAddPhotos,
                        icon = rememberVectorPainterAdd(),
                    )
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
) {
    val number = index + 1
    val orientation = stringResource(if (page.isLandscape) R.string.page_landscape else R.string.page_portrait)
    val description = stringResource(R.string.page_description, number, count, orientation)
    val upLabel = stringResource(R.string.move_up_page, number)
    val downLabel = stringResource(R.string.move_down_page, number)
    val rotateLabel = stringResource(R.string.rotate_page, number)
    val removeLabel = stringResource(R.string.remove_page, number)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = description
                customActions = buildList {
                    if (index > 0) add(CustomAccessibilityAction(upLabel) { onMove(index, -1); true })
                    if (index < count - 1) add(CustomAccessibilityAction(downLabel) { onMove(index, 1); true })
                    add(CustomAccessibilityAction(rotateLabel) { onRotate(index); true })
                    add(CustomAccessibilityAction(removeLabel) { onRemove(index); true })
                }
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val ratio = if (page.isLandscape) 1.414f else 0.707f
            // 100 dp breit: daneben passen die vier 48-dp-Knöpfe auf üblichen Handys in eine Zeile.
            Box(Modifier.width(100.dp).aspectRatio(0.707f), contentAlignment = Alignment.Center) {
                AsyncBitmap(
                    key = page.id to page.rotation,
                    load = { loadThumbnail(page) },
                    contentDescription = stringResource(R.string.thumbnail_cd, number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                        .paperFrame(),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.page_label, number), style = MaterialTheme.typography.titleLarge)
                Text(
                    orientation,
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
                        stringResource(R.string.format_untested, page.format.label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                FlowRow {
                    IconButton(onClick = { onMove(index, -1) }, enabled = index > 0) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = upLabel)
                    }
                    IconButton(onClick = { onMove(index, 1) }, enabled = index < count - 1) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = downLabel)
                    }
                    IconButton(onClick = { onRotate(index) }) {
                        Icon(painterResource(R.drawable.ic_rotate_right), contentDescription = rotateLabel)
                    }
                    IconButton(onClick = { onRemove(index) }) {
                        Icon(Icons.Filled.Delete, contentDescription = removeLabel, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}
