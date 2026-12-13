package de.passtinsportal.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import kotlin.math.roundToInt

/** Höchste Zoomstufe: genug, um 6-pt-Schrift auf dem Handy-Display zu prüfen. */
const val MAX_ZOOM = 8f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    pageCount: Int,
    renderPage: suspend (index: Int, longEdgePx: Int) -> Bitmap?,
    onClose: () -> Unit,
) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var scale by remember(page) { mutableFloatStateOf(1f) }
    var offset by remember(page) { mutableStateOf(Offset.Zero) }
    var viewport by remember { mutableStateOf(IntSize.Zero) }

    fun clampOffset(o: Offset, s: Float): Offset {
        val maxX = (s - 1f) * viewport.width / 2f
        val maxY = (s - 1f) * viewport.height / 2f
        return Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
    }

    fun zoomTo(newScale: Float, focus: Offset) {
        val s = newScale.coerceIn(1f, MAX_ZOOM)
        val center = Offset(viewport.width / 2f, viewport.height / 2f)
        val rel = focus - center
        offset = clampOffset(rel - (rel - offset) * (s / scale), s)
        scale = s
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.preview_page, page + 1, pageCount),
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(Modifier.navigationBarsPadding().padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(
                        stringResource(R.string.preview_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { page-- }, enabled = page > 0) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.previous_page))
                        }
                        IconButton(onClick = { zoomTo(scale / 1.5f, Offset(viewport.width / 2f, viewport.height / 2f)) }, enabled = scale > 1f) {
                            Icon(painterResource(R.drawable.ic_zoom_out), contentDescription = stringResource(R.string.zoom_out))
                        }
                        Text(
                            stringResource(R.string.zoom_level, (scale * 100).roundToInt()),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        IconButton(onClick = { zoomTo(scale * 1.5f, Offset(viewport.width / 2f, viewport.height / 2f)) }, enabled = scale < MAX_ZOOM) {
                            Icon(painterResource(R.drawable.ic_zoom_in), contentDescription = stringResource(R.string.zoom_in))
                        }
                        IconButton(onClick = { page++ }, enabled = page < pageCount - 1) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.next_page))
                        }
                    }
                }
            }
        },
    ) { padding ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF5A606B))
                .clipToBounds(),
        ) {
            viewport = IntSize(constraints.maxWidth, constraints.maxHeight)
            // Auflösung ≈ eingebettete Bildauflösung (bis 3000 px): Zoomen zeigt echte Details.
            val longEdge = 2800
            val bitmap by produceState<Bitmap?>(initialValue = null, page) { value = renderPage(page, longEdge) }
            val b = bitmap
            if (b == null) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                Image(
                    bitmap = b.asImageBitmap(),
                    contentDescription = stringResource(R.string.preview_page, page + 1, pageCount),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTapGestures(onDoubleTap = { tap ->
                                if (scale > 1.5f) { scale = 1f; offset = Offset.Zero } else zoomTo(3f, tap)
                            })
                        }
                        .pointerInput(page) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                zoomTo(scale * zoom, centroid)
                                offset = clampOffset(offset + pan, scale)
                            }
                        }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        },
                )
            }
        }
    }
}

/** Kleine Box für Platzhalter. */
@Composable
internal fun Centered(content: @Composable () -> Unit) = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
