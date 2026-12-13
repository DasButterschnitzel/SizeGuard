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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.export.AndroidPageSource
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.PageInput
import de.passtinsportal.app.testing.PdfBoxBackend
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.ResultScreen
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

/**
 * Store-Motive (1080 × 1920 px, 9:16) und Kontrollbilder für große Schrift.
 * Ausgabe: app/build/reports/screenshots/. Inhalte: nur synthetische Musterdokumente.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "w360dp-h640dp-xxhdpi")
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
    fun `Motiv 1 - 7 Fotos zu 1 PDF mit 4,6 MB`() {
        val real = exportSeven()
        assertTrue(real.sizeBytes <= SizeLimit.megabytes(5).targetBytes)
        val preview = PdfBoxBackend.openRenderer(real.file).use { it.render(0, 1000) }
        // Beispieldaten für das Motiv (Vorgabe „4,6 MB"); die Vorschau ist die echte erste Seite des Exports.
        val sample = real.copy(sizeBytes = 4_612_345, pageLevels = List(7) { 1 })
        compose.setContent {
            StoreFrame("7 Fotos → 1 PDF · 4,6 MB", "Unter 5 MB – in der fertigen Datei gemessen") {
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
        val result = ExportResult.Success(file, 4_612_345, 7, SizeLimit.DEFAULT, List(7) { 3 }, List(7) { 2600 to 1950 }, de.passtinsportal.core.QualityLadder.DEFAULT)
        compose.setContent {
            PasstInsPortalTheme {
                ResultScreen(result, SnackbarHostState(), loadFirstPage = { null }, onShare = {}, onSave = {}, onPreview = {}, onEditPages = {})
            }
        }
        capture("schrift200_ergebnis.png")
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
