package de.passtinsportal.app

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.data.SavedPdf
import de.passtinsportal.app.export.AndroidPageSource
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.PageInput
import de.passtinsportal.app.testing.PdfBoxBackend
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.screens.InfoScreen
import de.passtinsportal.app.ui.screens.LibraryScreen
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.ResultScreen
import de.passtinsportal.app.ui.screens.ExportingScreen
import de.passtinsportal.app.ui.screens.StartScreen
import de.passtinsportal.app.ui.screens.SettingsScreen
import de.passtinsportal.app.ui.theme.Accent
import de.passtinsportal.app.ui.theme.PasstInsPortalTheme
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.PdfExporter
import de.passtinsportal.core.SizeFormat
import de.passtinsportal.core.SizeLimit
import de.passtinsportal.testdata.PdfInspect
import de.passtinsportal.testdata.TestDataSet
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.RandomAccessFile

/**
 * Store-Motive (1080 × 1920 px, 9:16) und Kontrollbilder für große Schrift.
 * Ausgabe: app/build/reports/screenshots/. Inhalte: nur synthetische Musterdokumente.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "de-rDE-w360dp-h640dp-xxhdpi")
class StoreScreenshotsTest {

    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val outDir = File(File(System.getProperty("export.report.dir") ?: "build/reports/export").parentFile, "screenshots").apply { mkdirs() }

    private fun capture(name: String) {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage(File(outDir, name).path)
    }

    /** Die sieben Testfotos als Entwurfsseiten mit echten Miniaturen (Android-Dekodierung inkl. EXIF). */
    private fun sevenPages(): Pair<List<DraftPage>, Map<String, Bitmap>> {
        val pages = mutableListOf<DraftPage>()
        val thumbs = mutableMapOf<String, Bitmap>()
        TestDataSet.sieben.forEachIndexed { i, name ->
            val file = TestDataSet.file(name)
            val info = BitmapLoader.info(file)!!
            pages += DraftPage("s$i", name, "IMG_2026120${i + 1}_0915${i}2.jpg", 0, ImageFormat.JPEG, info.uprightWidth, info.uprightHeight)
            thumbs["s$i"] = BitmapLoader.loadUpright(file, 0, 480, 64L shl 20)!!
        }
        return pages to thumbs
    }

    /** Echter Export der sieben Fotos (Android-Kodierung) – liefert Datei für die Vorschau und Messwerte fürs Protokoll. */
    private fun exportSeven(): ExportResult.Success = runBlocking {
        val inputs = TestDataSet.sieben.map { PageInput(TestDataSet.file(it).copyTo(File(tmp.root, it)), 0) }
        val result = PdfExporter(PdfInspect.verifier).export(
            AndroidPageSource(inputs), SizeLimit.megabytes(5), File(tmp.root, "arbeit"), File(tmp.root, "export/Unterlagen.pdf"),
        )
        val ok = result as ExportResult.Success
        val inputBytes = TestDataSet.sieben.sumOf { TestDataSet.file(it).length() }
        File(outDir.parentFile, "export/sieben-fotos.md").apply { parentFile!!.mkdirs() }.writeText(
            "| Fall | Eingang | Ergebnis |\n|---|---|---|\n" +
                "| Android (Robolectric): 7 Dokumentfotos → 5 MB | ${SizeFormat.exactBytes(inputBytes)} | " +
                "${SizeFormat.resultLine(ok.sizeBytes, ok.limit, ok.pageCount)} (${SizeFormat.exactBytes(ok.sizeBytes)}), Stufen ${ok.pageLevels} |\n"
        )
        ok
    }

    @Test
    fun `Motiv 1 - 7 Fotos zu 1 PDF mit 4,7 MB`() {
        val real = exportSeven()
        assertTrue(real.sizeBytes <= SizeLimit.megabytes(5).targetBytes)
        val preview = PdfBoxBackend.openRenderer(real.file).use { it.render(0, 1000) }
        // Beispieldaten für das Motiv (Größe wie im echten Export: 4.731.531 Bytes); die Vorschau ist die echte erste Seite des Exports.
        val sample = real.copy(sizeBytes = 4_731_531, pageLevels = List(7) { 1 })
        compose.setContent {
            StoreFrame("7 Fotos → 1 PDF · 4,7 MB", "Unter 5 MB – in der fertigen Datei gemessen") {
                ResultScreen(sample, SnackbarHostState(), loadFirstPage = { preview }, onShare = {}, onSave = {}, onPreview = {}, onEditPages = {})
            }
        }
        capture("store_1_ergebnis.png")
    }

    @Test
    fun `Motiv 2 - Seiten pruefen`() {
        val (pages, thumbs) = sevenPages()
        compose.setContent {
            StoreFrame("Reihenfolge und Drehung prüfen", "Nichts wird abgeschnitten – jedes Foto bleibt ganz sichtbar") {
                PagesScreen(pages, false, loadThumbnail = { thumbs[it.id] }, snackbarHostState = SnackbarHostState(),
                    onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {}, onNext = {})
            }
        }
        capture("store_2_seiten.png")
    }

    @Test
    fun `Motiv 3 - Dateigrenze waehlen`() {
        compose.setContent {
            StoreFrame("Dateigrenze wählen", "2, 5 oder 10 MB – oder dein eigenes Limit") {
                SettingsScreen(7, SizeLimit.DEFAULT, false, "", false, "Unterlagen", {}, {}, {}, {}, {}, {})
            }
        }
        capture("store_3_limit.png")
    }

    @Test
    fun `Motiv 2b - Seite per Ziehen einsortieren`() {
        val (pages, thumbs) = sevenPages()
        compose.setContent {
            StoreFrame("Per Ziehen sortieren", "Seite am Griff fassen und an die richtige Stelle schieben") {
                PagesScreen(pages, false, loadThumbnail = { thumbs[it.id] }, snackbarHostState = SnackbarHostState(),
                    onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {}, onNext = {})
            }
        }
        // Finger bleibt unten: Seite 2 schwebt mitten im Ziehen (kein Tausch, da onMove hier nichts tut)
        compose.onNodeWithTag("ziehgriff_2").performTouchInput {
            down(center)
            repeat(10) { moveBy(Offset(0f, 9f)) }
        }
        capture("store_2b_ziehen.png")
    }

    /** Drei Beispiel-Einträge für „Meine PDFs" (erste Größe wie im echten Export, die anderen Platzhalter; Vorschaubilder echte Testfotos). */
    private fun sampleLibrary(): Pair<List<SavedPdf>, Map<String, Bitmap>> {
        val (_, thumbs) = sevenPages()
        val base = 1_797_099_420_000L // 12.12.2026, 18:17 (UTC, Zeitzone unter Robolectric)
        fun entry(id: String, name: String, bytes: Long, pages: Int, limitMb: Int, minutesAgo: Long): SavedPdf {
            val file = File(tmp.root, "$id/$name").apply { parentFile!!.mkdirs() }
            RandomAccessFile(file, "rw").use { it.setLength(bytes) }
            return SavedPdf(id, file, pages, SizeLimit.megabytes(limitMb).limitBytes, base - minutesAgo * 60_000)
        }
        val entries = listOf(
            entry("a", "Unterlagen Wohnung.pdf", 4_731_531, 7, 5, 12),
            entry("b", "Gehaltsnachweise.pdf", 1_873_210, 3, 2, 60 * 26),
            entry("c", "Kontoauszüge Mai.pdf", 812_904, 2, 5, 60 * 24 * 6),
        )
        // Vorschaubild passend zum Namen: Mietbescheinigung, Entgeltabrechnung, Kontoauszug (quer)
        val pics = mapOf("a" to thumbs["s2"]!!, "b" to thumbs["s0"]!!, "c" to thumbs["s1"]!!)
        return entries to pics
    }

    @Test
    fun `Motiv 4 - Meine PDFs`() {
        val (entries, pics) = sampleLibrary()
        compose.setContent {
            StoreFrame("Meine PDFs", "Fertige PDFs bleiben auf deinem Handy – jederzeit wieder teilen") {
                LibraryScreen(entries, SnackbarHostState(), loadThumbnail = { pics[it.id] }, onBack = {}, onView = {}, onShare = {},
                    onSave = {}, onRename = {}, onDelete = {}, onDeleteAll = {})
            }
        }
        capture("store_4_meine_pdfs.png")
    }

    @Test
    @Config(fontScale = 2.0f)
    fun `Kontrollbild - grosse Schrift Meine PDFs mit Umbenennen`() {
        val (entries, pics) = sampleLibrary()
        compose.setContent {
            PasstInsPortalTheme {
                LibraryScreen(entries, SnackbarHostState(), loadThumbnail = { pics[it.id] }, onBack = {}, onView = {}, onShare = {},
                    onSave = {}, onRename = {}, onDelete = {}, onDeleteAll = {}, renamingId = "a")
            }
        }
        capture("schrift200_meine_pdfs.png")
    }

    @Test
    fun `Kontrollbild - Datenschutz und Info`() {
        compose.setContent { PasstInsPortalTheme { InfoScreen(onBack = {}) } }
        capture("info.png")
    }

    @Test
    @Config(fontScale = 2.0f)
    fun `Kontrollbild - grosse Schrift Seitenliste`() {
        val (pages, thumbs) = sevenPages()
        compose.setContent {
            PasstInsPortalTheme {
                PagesScreen(pages.take(3), false, loadThumbnail = { thumbs[it.id] }, snackbarHostState = SnackbarHostState(),
                    onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {}, onNext = {})
            }
        }
        capture("schrift200_seiten.png")
    }

    @Test
    @Config(fontScale = 2.0f)
    fun `Kontrollbild - grosse Schrift Limit`() {
        compose.setContent {
            PasstInsPortalTheme { SettingsScreen(7, SizeLimit.DEFAULT, false, "", false, "Unterlagen", {}, {}, {}, {}, {}, {}) }
        }
        capture("schrift200_limit.png")
    }

    @Test
    @Config(fontScale = 2.0f)
    fun `Kontrollbild - grosse Schrift Ergebnis`() {
        val file = File(tmp.root, "Unterlagen.pdf").apply { writeBytes(ByteArray(0)) }
        val result = ExportResult.Success(file, 4_731_531, 7, SizeLimit.DEFAULT, List(7) { 3 }, List(7) { 2600 to 1950 }, de.passtinsportal.core.QualityLadder.DEFAULT)
        compose.setContent {
            PasstInsPortalTheme {
                ResultScreen(result, SnackbarHostState(), loadFirstPage = { null }, onShare = {}, onSave = {}, onPreview = {}, onEditPages = {})
            }
        }
        capture("schrift200_ergebnis.png")
    }
    // ---------- Rohbildschirme für Werbematerial (1080 × 2340 px, ohne Rahmen) ----------
    // Echte App-Oberfläche mit synthetischen Musterdokumenten; Ausgabe: screenshots/roh_*.png.

    private fun captureRaw(name: String, content: @Composable () -> Unit) {
        compose.setContent { PasstInsPortalTheme { content() } }
        capture("roh_$name.png")
    }

    @Test
    @Config(qualifiers = "de-rDE-w360dp-h780dp-xxhdpi")
    fun `Werbung - Rohbildschirm Start`() = captureRaw("start") { StartScreen(importing = false, onAddPhotos = {}, libraryCount = 3) }

    @Test
    @Config(qualifiers = "de-rDE-w360dp-h780dp-xxhdpi")
    fun `Werbung - Rohbildschirm Seiten`() {
        val (pages, thumbs) = sevenPages()
        captureRaw("seiten") {
            PagesScreen(pages, false, loadThumbnail = { thumbs[it.id] }, snackbarHostState = SnackbarHostState(),
                onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {}, onNext = {})
        }
    }

    @Test
    @Config(qualifiers = "de-rDE-w360dp-h780dp-xxhdpi")
    fun `Werbung - Rohbildschirm Limit`() =
        captureRaw("limit") { SettingsScreen(7, SizeLimit.DEFAULT, false, "", false, "Unterlagen Wohnung", {}, {}, {}, {}, {}, {}) }

    @Test
    @Config(qualifiers = "de-rDE-w360dp-h780dp-xxhdpi")
    fun `Werbung - Rohbildschirm Erstellen`() = captureRaw("erstellen") {
        ExportingScreen(de.passtinsportal.core.ExportProgress(de.passtinsportal.core.ExportProgress.Phase.OPTIMIZING, 5, 7, 0.68f), 7, onCancel = {})
    }

    @Test
    @Config(qualifiers = "de-rDE-w360dp-h780dp-xxhdpi")
    fun `Werbung - Rohbildschirm Meine PDFs`() {
        val (entries, pics) = sampleLibrary()
        captureRaw("meine_pdfs") {
            LibraryScreen(entries, SnackbarHostState(), loadThumbnail = { pics[it.id] }, onBack = {}, onView = {}, onShare = {},
                onSave = {}, onRename = {}, onDelete = {}, onDeleteAll = {})
        }
    }

    @Test
    @Config(qualifiers = "de-rDE-w360dp-h780dp-xxhdpi")
    fun `Werbung - Rohbildschirm Ergebnis mit echter Vorschau`() {
        val real = exportSeven()
        val preview = PdfBoxBackend.openRenderer(real.file).use { it.render(0, 1000) }
        // Echte Messwerte des Exports (keine Beispielzahl), nur der Dateiname ist für die Werbung gewählt.
        val sample = real.copy(file = File(real.file.parentFile, "Unterlagen Wohnung.pdf"))
        captureRaw("ergebnis") {
            ResultScreen(sample, SnackbarHostState(), loadFirstPage = { preview }, onShare = {}, onSave = {}, onPreview = {}, onEditPages = {})
        }
    }

    @Test
    @Config(qualifiers = "de-rDE-w360dp-h780dp-xxhdpi")
    fun `Werbung - Rohbildschirm Ziehen`() {
        val (pages, thumbs) = sevenPages()
        captureRaw("ziehen_0") {
            PagesScreen(pages, false, loadThumbnail = { thumbs[it.id] }, snackbarHostState = SnackbarHostState(),
                onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {}, onNext = {})
        }
        compose.onNodeWithTag("ziehgriff_2").performTouchInput {
            down(center)
            repeat(10) { moveBy(Offset(0f, 9f)) }
        }
        capture("roh_ziehen.png")
    }
}

/** Store-Rahmen: Überschrift auf Akzentfarbe, darunter der echte App-Bildschirm in einem angedeuteten Gerät. */
@Composable
private fun StoreFrame(title: String, subtitle: String, screen: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Accent),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Spacer(Modifier.height(26.dp))
        Text(
            title, color = Color.White, fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 18.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            subtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp, lineHeight = 20.sp,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 28.dp),
        )
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth().weight(1f).clipToBounds(), contentAlignment = Alignment.TopCenter) {
            Box(
                Modifier
                    .wrapContentSize(Alignment.TopCenter, unbounded = true)
                    .requiredSize(372.dp, 760.dp)
                    .graphicsLayer { scaleX = 0.8f; scaleY = 0.8f; transformOrigin = TransformOrigin(0.5f, 0f) }
                    .clip(RoundedCornerShape(40.dp))
                    .background(Color(0xFF15181D))
                    .padding(6.dp)
                    .clip(RoundedCornerShape(34.dp)),
            ) {
                PasstInsPortalTheme { screen() }
            }
        }
    }
}
