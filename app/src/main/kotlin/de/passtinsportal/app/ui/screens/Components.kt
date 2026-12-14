package de.passtinsportal.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import de.passtinsportal.app.R
import de.passtinsportal.app.data.ImportProblem

/** Hauptaktion: groß, volle Breite, mindestens 56 dp hoch – auch bei großer Systemschrift. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: Painter? = null) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = ButtonDefaults.ContentPadding,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Box(Modifier.size(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Painter? = null, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Box(Modifier.size(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Lädt ein Bitmap asynchron (Miniatur/Vorschau) und zeigt es eingepasst, ohne Verzerrung. */
@Composable
fun AsyncBitmap(
    key: Any,
    load: suspend () -> Bitmap?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key) { value = load() }
    Box(modifier, contentAlignment = Alignment.Center) {
        val b = bitmap
        if (b == null || b.isRecycled) {
            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Image(
                bitmap = b.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Rahmen, der ein Blatt andeutet (für Miniaturen und Vorschau). */
fun Modifier.paperFrame(): Modifier = this
    .clip(RoundedCornerShape(6.dp))
    .background(Color.White)
    .border(1.dp, Color(0x33000000), RoundedCornerShape(6.dp))

@Composable
fun InfoCard(text: String, modifier: Modifier = Modifier, warning: Boolean = false) {
    Surface(
        color = if (warning) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
        contentColor = if (warning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun BulletList(items: List<String>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            Row {
                Text("•", Modifier.padding(end = 10.dp), style = MaterialTheme.typography.bodyLarge)
                Text(item, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun pagesText(count: Int): String = pluralStringResource(R.plurals.pages_count, count, count)

@Composable
fun importReasonText(p: ImportProblem): String = when (p.reason) {
    ImportProblem.Reason.DAMAGED -> androidx.compose.ui.res.stringResource(R.string.import_reason_damaged)
    ImportProblem.Reason.UNREADABLE -> androidx.compose.ui.res.stringResource(R.string.import_reason_unreadable)
    ImportProblem.Reason.UNSUPPORTED -> p.format.let { f ->
        if (f == null || f == de.passtinsportal.core.ImageFormat.UNKNOWN) {
            androidx.compose.ui.res.stringResource(R.string.import_reason_unknown_format)
        } else if (f == de.passtinsportal.core.ImageFormat.HEIF) {
            // HEIC kann Android erst ab Version 9 öffnen (AVIF ab 12); auf älteren Geräten ein klarer Hinweis.
            androidx.compose.ui.res.stringResource(R.string.import_reason_heif_old_android)
        } else {
            androidx.compose.ui.res.stringResource(R.string.import_reason_unsupported, f.label)
        }
    }
    ImportProblem.Reason.TOO_BIG -> androidx.compose.ui.res.stringResource(R.string.import_reason_too_big)
    ImportProblem.Reason.IO -> androidx.compose.ui.res.stringResource(R.string.import_reason_io)
    ImportProblem.Reason.PDF_PROTECTED -> androidx.compose.ui.res.stringResource(R.string.import_reason_pdf_protected)
    ImportProblem.Reason.PDF_TOO_MANY_PAGES -> androidx.compose.ui.res.stringResource(
        R.string.import_reason_pdf_too_many_pages, de.passtinsportal.app.data.PdfImporter.MAX_PAGES,
    )
}

/**
 * Gleich breite Knöpfe nebeneinander, solange jede Beschriftung in eine Zeile ihres Anteils passt.
 * Sonst (große Systemschrift, lange Übersetzung wie „Détection auto“) stehen sie in voller Breite
 * untereinander. So bricht nie ein Wort mitten im Knopf um.
 */
@Composable
fun ButtonsSideBySideOrStacked(
    modifier: Modifier = Modifier,
    spacing: Dp = 10.dp,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier) { measurables, constraints ->
        val gap = spacing.roundToPx()
        val width = constraints.maxWidth
        val cell = if (measurables.isEmpty()) width else (width - gap * (measurables.size - 1)) / measurables.size
        val sideBySide = measurables.all { it.maxIntrinsicWidth(Constraints.Infinity) <= cell }
        if (sideBySide) {
            val height = measurables.maxOf { it.minIntrinsicHeight(cell) }.coerceAtLeast(constraints.minHeight)
            val placeables = measurables.map { it.measure(Constraints.fixed(cell, height)) }
            layout(width, height) {
                placeables.forEachIndexed { i, p -> p.placeRelative(i * (cell + gap), 0) }
            }
        } else {
            val placeables = measurables.map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
            val height = placeables.sumOf { it.height } + gap * (placeables.size - 1).coerceAtLeast(0)
            layout(width, height) {
                var y = 0
                placeables.forEach { p -> p.placeRelative(0, y); y += p.height + gap }
            }
        }
    }
}
