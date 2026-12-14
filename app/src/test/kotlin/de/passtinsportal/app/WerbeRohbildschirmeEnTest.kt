package de.passtinsportal.app

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.export.AndroidPageSource
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.EdgeDetection
import de.passtinsportal.app.export.PageInput
import de.passtinsportal.app.testing.PdfBoxBackend
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.screens.CropScreen
import de.passtinsportal.app.ui.screens.ExportingScreen
import de.passtinsportal.app.ui.screens.LibraryScreen
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.ResultScreen
import de.passtinsportal.app.ui.screens.SettingsScreen
import de.passtinsportal.app.ui.screens.SplitResultScreen
import de.passtinsportal.app.ui.screens.StartScreen
import de.passtinsportal.app.ui.screens.TooLargeScreen
import de.passtinsportal.app.ui.theme.PasstInsPortalTheme
import de.passtinsportal.core.ExportProgress
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.PdfExporter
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

/**
 * Englische Rohbildschirme für die englischen Werbemotive (1080 × 2340 px, ohne Rahmen).
 * Gleiche Bildschirme und Musterdaten wie die deutschen in [StoreScreenshotsTest], aber mit englischer Oberfläche
 * (values/strings.xml) und englischen Dateinamen. Die Musterdokumente auf den Fotos bleiben deutsch.
 * Ausgabe: app/build/reports/screenshots/en/roh_*.png.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "en-rUS-w360dp-h780dp-xxhdpi")
class WerbeRohbildschirmeEnTest {

    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val outDir = File(File(System.getProperty("export.report.dir") ?: "build/reports/export").parentFile, "screenshots/en").apply { mkdirs() }

    private fun capture(name: String) {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage(File(outDir, name).path)
    }

    private fun captureRaw(name: String, content: @Composable () -> Unit) {
        compose.setContent { PasstInsPortalTheme { content() } }
        capture("roh_$name.png")
    }

    @Test
    fun `EN Rohbildschirm Start`() {
        captureRaw("start") { StartScreen(importing = false, onAddPhotos = {}, libraryCount = 3) }
        compose.onNodeWithText("Sizeguard").assertExists()
    }

    @Test
    fun `EN Rohbildschirm Seiten`() {
        val (pages, thumbs) = Musterdaten.siebenSeiten()
        captureRaw("seiten") {
            PagesScreen(pages, false, loadThumbnail = { thumbs[it.id] }, snackbarHostState = SnackbarHostState(),
                onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {}, onNext = {})
        }
    }

    @Test
    fun `EN Rohbildschirm Limit`() =
        captureRaw("limit") { SettingsScreen(7, SizeLimit.DEFAULT, false, "", false, "Lease documents", {}, {}, {}, {}, {}, {}) }

    @Test
    fun `EN Rohbildschirm Erstellen`() = captureRaw("erstellen") {
        ExportingScreen(ExportProgress(ExportProgress.Phase.OPTIMIZING, 5, 7, 0.68f), 7, onCancel = {})
    }

    @Test
    fun `EN Rohbildschirm Meine PDFs`() {
        val (entries, pics) = Musterdaten.ablage(tmp.root, Musterdaten.ablageEn)
        captureRaw("meine_pdfs") {
            LibraryScreen(entries, SnackbarHostState(), loadThumbnail = { pics[it.id] }, onBack = {}, onView = {}, onShare = {},
                onSave = {}, onRename = {}, onDelete = {}, onDeleteAll = {})
        }
    }

    @Test
    fun `EN Rohbildschirm Ergebnis mit echter Vorschau`() {
        val real = Musterdaten.siebenExportieren(tmp.root, "Documents.pdf")
        val preview = PdfBoxBackend.openRenderer(real.file).use { it.render(0, 1000) }
        // Echte Messwerte des Exports, nur der Dateiname ist für die Werbung gewählt.
        val sample = real.copy(file = File(real.file.parentFile, "Lease documents.pdf"))
        captureRaw("ergebnis") {
            ResultScreen(sample, SnackbarHostState(), loadFirstPage = { preview }, onShare = {}, onSave = {}, onPreview = {}, onEditPages = {})
        }
        // Englisches Zahlenformat mit Punkt als Dezimaltrenner
        compose.onNodeWithText("4.7 MB", substring = true).assertExists()
    }

    @Test
    fun `EN Rohbildschirm Ziehen`() {
        val (pages, thumbs) = Musterdaten.siebenSeiten()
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

    // ---------- Für das Store-Video: Zuschnitt, „zu groß“ mit Aufteilen, echte PDF-Seite ----------

    @Test
    fun `EN Rohbildschirm Zuschneiden mit gefundenen Papierkanten`() {
        val photo = BitmapLoader.loadUpright(TestDataSet.file("foto6_miete_exif1.jpg"), 0, 1600, 64L shl 20)!!
        val page = DraftPage("p1", "p1.jpg", "IMG_20261206_091562.jpg", 0, ImageFormat.JPEG, 3024, 4032)
        compose.setContent {
            PasstInsPortalTheme {
                CropScreen(page, 1, loadSource = { photo }, detect = { EdgeDetection.detect(it) }, onApply = {}, onCancel = {})
            }
        }
        compose.waitUntil(20_000) { compose.onAllNodes(hasText("Paper edges found. Check the corners.")).fetchSemanticsNodes().isNotEmpty() }
        capture("roh_zuschnitt.png")
    }

    /**
     * Echter Export der zehn bildlastigen Testfotos mit 1 MB: Die App verkleinert nicht unter die Lesbarkeitsgrenze,
     * meldet „zu groß“ und schlägt Aufteilen vor. Danach echtes Aufteilen; beide Bildschirme zeigen gemessene Werte.
     */
    private fun zuGross(): Triple<AndroidPageSource, PdfExporter, ExportResult.TooLarge> {
        val inputs = TestDataSet.bildlastig.map { PageInput(TestDataSet.file(it).copyTo(File(tmp.root, it), overwrite = true), 0) }
        val source = AndroidPageSource(inputs)
        val exporter = PdfExporter(PdfInspect.verifier)
        val tooLarge = runBlocking {
            exporter.export(source, SizeLimit.megabytes(1), File(tmp.root, "arbeit"), File(tmp.root, "export/Application.pdf"))
        } as ExportResult.TooLarge
        return Triple(source, exporter, tooLarge)
    }

    @Test
    fun `EN Rohbildschirm Zu gross (echter Export mit 1 MB)`() {
        val (_, _, tooLarge) = zuGross()
        captureRaw("zu_gross") { TooLargeScreen(tooLarge, onUseLimit = {}, onChangeLimit = {}, onEditPages = {}, onSplit = {}) }
    }

    @Test
    fun `EN Rohbildschirm Aufgeteilt (echter Export mit 1 MB)`() {
        val (source, exporter, tooLarge) = zuGross()
        val parts = tooLarge.splitSuggestion!!
        assertTrue("Vorschlag $parts", parts.size >= 2)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val outputs = parts.indices.map { File(tmp.root, "teile/" + ctx.getString(R.string.part_file_name, "Application", it + 1, parts.size) + ".pdf") }
        val split = runBlocking {
            exporter.exportSplit(source, SizeLimit.megabytes(1), parts, File(tmp.root, "arbeit2"), outputs)
        } as ExportResult.SplitSuccess
        split.parts.forEach { assertTrue(it.sizeBytes <= it.limit.targetBytes) }
        val firstPages = split.parts.associate { it.file to PdfBoxBackend.openRenderer(it.file).use { r -> r.render(0, 600) } }
        captureRaw("aufgeteilt") {
            SplitResultScreen(split, SnackbarHostState(), loadFirstPage = { firstPages[it] }, onPreview = {}, onShare = {}, onSave = {},
                onShareAll = {}, onSaveAll = {}, onEditPages = {})
        }
    }

    /** Seite 1 der echten 4,7-MB-Datei in hoher Auflösung, für die Lupe im Video (Kleinschrift bleibt lesbar). */
    @Test
    fun `EN echte PDF-Seite in hoher Aufloesung`() {
        val real = Musterdaten.siebenExportieren(tmp.root, "Documents.pdf")
        val page = PdfBoxBackend.openRenderer(real.file).use { it.render(0, 3000) }
        File(outDir, "pdf_seite1.png").outputStream().use { page.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
