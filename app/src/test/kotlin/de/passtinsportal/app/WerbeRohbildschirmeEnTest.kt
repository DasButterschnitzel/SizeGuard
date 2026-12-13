package de.passtinsportal.app

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import de.passtinsportal.app.testing.PdfBoxBackend
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.screens.ExportingScreen
import de.passtinsportal.app.ui.screens.LibraryScreen
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.ResultScreen
import de.passtinsportal.app.ui.screens.SettingsScreen
import de.passtinsportal.app.ui.screens.StartScreen
import de.passtinsportal.app.ui.theme.PasstInsPortalTheme
import de.passtinsportal.core.ExportProgress
import de.passtinsportal.core.SizeLimit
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
}
