package de.passtinsportal.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.core.Quad
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

/** Was die automatische Kantensuche ergeben hat (für den Hinweistext). */
private enum class DetectStatus { DETECTED, NOT_DETECTED }

/**
 * Zuschneiden mit Entzerrung: Das ganze (gedrehte) Foto wird eingepasst, darüber liegen vier
 * Ecken, die man auf die Papierecken zieht. Beim Erstellen der PDF wird das Viereck zu einem
 * Rechteck entzerrt. Beim ersten Öffnen sucht die App das Blatt selbst und schlägt die Ecken vor.
 *
 * Für TalkBack: Die Ecken lassen sich nicht ohne Sehen ziehen; die Knöpfe „Kanten finden" und
 * „Ganzes Foto" funktionieren ohne Ziehen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropScreen(
    page: DraftPage,
    pageNumber: Int,
    loadSource: suspend (DraftPage) -> Bitmap?,
    detect: suspend (Bitmap) -> Quad?,
    onApply: (Quad?) -> Unit,
    onCancel: () -> Unit,
) {
    var bitmap by remember(page.id, page.rotation) { mutableStateOf<Bitmap?>(null) }
    var loadFailed by remember(page.id, page.rotation) { mutableStateOf(false) }
    var quad by remember(page.id, page.rotation) { mutableStateOf(page.crop ?: Quad.FULL) }
    var status by remember(page.id, page.rotation) { mutableStateOf<DetectStatus?>(null) }
    var detecting by remember(page.id, page.rotation) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(page.id, page.rotation) {
        val b = loadSource(page)
        if (b == null) {
            loadFailed = true
            return@LaunchedEffect
        }
        bitmap = b
        if (page.crop == null) {
            detecting = true
            val found = detect(b)
            detecting = false
            if (found != null) quad = found
            status = if (found != null) DetectStatus.DETECTED else DetectStatus.NOT_DETECTED
        }
    }

    val valid = quad.isValid()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.crop_page, pageNumber), Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
                Column(
                    Modifier.navigationBarsPadding().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val message = when {
                        loadFailed -> stringResource(R.string.crop_load_failed)
                        !valid -> stringResource(R.string.crop_invalid)
                        status == DetectStatus.DETECTED -> stringResource(R.string.crop_detected)
                        status == DetectStatus.NOT_DETECTED -> stringResource(R.string.crop_not_detected)
                        else -> stringResource(R.string.crop_hint)
                    }
                    Text(
                        message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (!valid || loadFailed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    // Nebeneinander, solange beide Beschriftungen in den halben Knopf passen; sonst
                    // untereinander (sonst bräche z. B. „Détection“ bei 200 % Schrift mitten im Wort um).
                    ButtonsSideBySideOrStacked(Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val b = bitmap ?: return@OutlinedButton
                                scope.launch {
                                    detecting = true
                                    val found = detect(b)
                                    detecting = false
                                    if (found != null) quad = found
                                    status = if (found != null) DetectStatus.DETECTED else DetectStatus.NOT_DETECTED
                                }
                            },
                            enabled = bitmap != null && !detecting,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) { Text(stringResource(R.string.crop_detect), textAlign = TextAlign.Center) }
                        OutlinedButton(
                            onClick = { quad = Quad.FULL; status = null },
                            enabled = bitmap != null,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) { Text(stringResource(R.string.crop_whole), textAlign = TextAlign.Center) }
                    }
                    PrimaryButton(
                        stringResource(R.string.crop_apply),
                        onClick = { onApply(quad) },
                        enabled = bitmap != null && valid && !detecting,
                    )
                }
            }
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val b = bitmap
            when {
                loadFailed -> InfoCard(stringResource(R.string.crop_load_failed), warning = true)
                b == null -> CircularProgressIndicator()
                else -> CropEditor(
                    bitmap = b,
                    quad = quad,
                    onQuadChange = { quad = it; status = null },
                    description = stringResource(R.string.crop_hint),
                )
            }
            if (detecting && b != null) CircularProgressIndicator()
        }
    }
}

/**
 * Foto mit verschiebbaren Ecken. Außerhalb des Vierecks wird abgedunkelt, beim Ziehen zeigt
 * eine Lupe die Umgebung der Ecke vergrößert (der Finger verdeckt sie sonst).
 */
@Composable
private fun CropEditor(bitmap: Bitmap, quad: Quad, onQuadChange: (Quad) -> Unit, description: String) {
    val image = remember(bitmap) { bitmap.asImageBitmap() }
    val density = LocalDensity.current
    val touchRadius = with(density) { 48.dp.toPx() }
    val handleRadius = with(density) { 11.dp.toPx() }
    val loupeRadius = with(density) { 56.dp.toPx() }
    val primary = MaterialTheme.colorScheme.primary
    var active by remember { mutableStateOf<Int?>(null) }
    // Aktuelles Viereck auch innerhalb der Geste (der pointerInput-Block startet nicht bei jeder Änderung neu).
    val dragQuad by rememberUpdatedState(quad)

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val boxW = constraints.maxWidth.toFloat()
        val boxH = constraints.maxHeight.toFloat()
        // Platz für die halben Griffe am Rand, sonst lassen sich Ecken am Bildrand schlecht greifen.
        val inset = handleRadius * 1.5f
        val scale = min((boxW - 2 * inset) / bitmap.width, (boxH - 2 * inset) / bitmap.height)
        val imgW = bitmap.width * scale
        val imgH = bitmap.height * scale
        val left = (boxW - imgW) / 2
        val top = (boxH - imgH) / 2
        fun toScreen(p: Quad.Point) = Offset(left + (p.x * imgW).toFloat(), top + (p.y * imgH).toFloat())
        fun toImage(o: Offset) = Quad.Point(
            ((o.x - left) / imgW).toDouble().coerceIn(0.0, 1.0),
            ((o.y - top) / imgH).toDouble().coerceIn(0.0, 1.0),
        )

        Canvas(
            Modifier
                .fillMaxSize()
                .testTag("zuschnitt_editor")
                .semantics { contentDescription = description }
                .pointerInput(bitmap, boxW, boxH) {
                    // Die Ecke wird dort gegriffen, wo der Finger aufsetzt (nicht erst nach der Ziehschwelle),
                    // und folgt dann der Bewegung – ohne unter den Finger zu springen.
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val corners = dragQuad.points.map(::toScreen)
                        val nearest = corners.indices.minBy { (corners[it] - down.position).getDistance() }
                        if ((corners[nearest] - down.position).getDistance() > touchRadius) return@awaitEachGesture
                        val grabOffset = corners[nearest] - down.position
                        active = nearest
                        down.consume()
                        drag(down.id) { change ->
                            val pts = dragQuad.points.toMutableList()
                            pts[nearest] = toImage(change.position + grabOffset)
                            onQuadChange(Quad(pts))
                            change.consume()
                        }
                        active = null
                    }
                },
        ) {
            drawImage(
                image,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(imgW.roundToInt(), imgH.roundToInt()),
            )
            val corners = quad.points.map(::toScreen)
            val outline = Path().apply {
                moveTo(corners[0].x, corners[0].y)
                corners.drop(1).forEach { lineTo(it.x, it.y) }
                close()
            }
            // Abdunkeln außerhalb des Vierecks (Bildfläche minus Viereck).
            val outside = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(left, top, left + imgW, top + imgH))
                addPath(outline)
            }
            drawPath(outside, Color.Black.copy(alpha = 0.55f))
            drawPath(outline, Color.White, style = Stroke(width = 5.dp.toPx()))
            drawPath(outline, primary, style = Stroke(width = 2.5.dp.toPx()))
            corners.forEachIndexed { i, c ->
                drawCircle(Color.White, radius = handleRadius + 2.dp.toPx(), center = c)
                drawCircle(if (i == active) primary.copy(alpha = 0.6f) else primary, radius = handleRadius, center = c)
            }

            // Lupe: in der oberen Ecke gegenüber dem Finger, 3-fach vergrößert, mit Fadenkreuz.
            val a = active
            if (a != null) {
                val c = corners[a]
                val margin = 12.dp.toPx() + loupeRadius
                val center = Offset(if (c.x < size.width / 2) size.width - margin else margin, margin)
                val zoom = 3f
                val loupe = Path().apply { addOval(Rect(center, loupeRadius)) }
                drawCircle(Color.White, radius = loupeRadius + 3.dp.toPx(), center = center)
                clipPath(loupe, ClipOp.Intersect) {
                    drawRect(Color.Black, topLeft = center - Offset(loupeRadius, loupeRadius), size = Size(2 * loupeRadius, 2 * loupeRadius))
                    // Bildausschnitt um die Ecke, in Bildpixeln
                    val px = ((c.x - left) / scale)
                    val py = ((c.y - top) / scale)
                    val half = loupeRadius / (scale * zoom)
                    val srcX = (px - half).roundToInt()
                    val srcY = (py - half).roundToInt()
                    val srcSize = (2 * half).roundToInt().coerceAtLeast(1)
                    // Teile außerhalb des Bildes bleiben schwarz.
                    val sx0 = srcX.coerceIn(0, bitmap.width - 1)
                    val sy0 = srcY.coerceIn(0, bitmap.height - 1)
                    val sx1 = (srcX + srcSize).coerceIn(sx0 + 1, bitmap.width)
                    val sy1 = (srcY + srcSize).coerceIn(sy0 + 1, bitmap.height)
                    val k = 2 * loupeRadius / srcSize
                    drawImage(
                        image,
                        srcOffset = IntOffset(sx0, sy0),
                        srcSize = IntSize(sx1 - sx0, sy1 - sy0),
                        dstOffset = IntOffset(
                            (center.x - loupeRadius + (sx0 - srcX) * k).roundToInt(),
                            (center.y - loupeRadius + (sy0 - srcY) * k).roundToInt(),
                        ),
                        dstSize = IntSize(((sx1 - sx0) * k).roundToInt(), ((sy1 - sy0) * k).roundToInt()),
                    )
                    val arm = 10.dp.toPx()
                    drawLine(primary, center - Offset(arm, 0f), center + Offset(arm, 0f), strokeWidth = 2.dp.toPx())
                    drawLine(primary, center - Offset(0f, arm), center + Offset(0f, arm), strokeWidth = 2.dp.toPx())
                }
                drawCircle(primary, radius = loupeRadius, center = center, style = Stroke(width = 2.dp.toPx()))
            }
        }
    }
}
