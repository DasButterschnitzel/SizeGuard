package de.passtinsportal.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.data.SavedPdf
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.screens.CropScreen
import de.passtinsportal.app.ui.screens.ExportingScreen
import de.passtinsportal.app.ui.screens.InfoScreen
import de.passtinsportal.app.support.SupportReport
import de.passtinsportal.app.support.DeviceInfo
import de.passtinsportal.app.ui.SupportDraft
import de.passtinsportal.app.ui.screens.SupportScreen
import de.passtinsportal.app.ui.screens.LibraryScreen
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.ResultScreen
import de.passtinsportal.app.ui.screens.SettingsScreen
import de.passtinsportal.app.ui.screens.SplitResultScreen
import de.passtinsportal.app.ui.screens.StartScreen
import de.passtinsportal.app.ui.screens.TooLargeScreen
import de.passtinsportal.app.ui.theme.PasstInsPortalTheme
import de.passtinsportal.core.FileNames
import de.passtinsportal.core.ExportProgress
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.PageFormat
import de.passtinsportal.core.QualityLadder
import de.passtinsportal.core.Quad
import de.passtinsportal.core.SizeLimit
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.RandomAccessFile
import java.util.Locale

/**
 * Längenprüfung für alle 10 Sprachen: jeder wichtige Bildschirm bei **200 % Schrift** auf einem
 * kleinen Handy (360 dp breit). Gesucht wird automatisch nach
 *  - Texten, die abgeschnitten werden (Text passt nicht in seinen Platz, z. B. Titelzeile), und
 *  - Umbrüchen mitten im Wort (ein einzelnes Wort ist breiter als die Zeile).
 * Zusätzlich entsteht je Bildschirm und Sprache ein Kontrollbild in build/reports/screenshots/laengen/.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, fontScale = 2.0f, qualifiers = "w360dp-h1400dp-xhdpi")
class LaengenTest {

    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val outDir = File(
        File(System.getProperty("export.report.dir") ?: "build/reports/export").parentFile, "screenshots/laengen",
    ).apply { mkdirs() }

    private val app: Context = ApplicationProvider.getApplicationContext()

    private val locales = listOf("en-US", "de-DE", "es-ES", "fr-FR", "id-ID", "it-IT", "nl-NL", "pl-PL", "pt-BR", "tr-TR")

    private fun page(n: Int, landscape: Boolean = false, crop: Quad? = null) =
        DraftPage("p$n", "p$n.jpg", "IMG_$n.jpg", 0, ImageFormat.JPEG, if (landscape) 4032 else 3024, if (landscape) 3024 else 4032, crop)

    private val cropQuad = Quad.FULL.let { q -> Quad(q.points.mapIndexed { i, p -> p.copy(x = p.x * 0.9 + 0.05, y = p.y * 0.9 + if (i < 2) 0.03 else 0.05) }) }

    private val photo: Bitmap by lazy {
        Bitmap.createBitmap(900, 1200, Bitmap.Config.ARGB_8888).also { b ->
            val c = Canvas(b)
            c.drawColor(Color.rgb(120, 90, 60))
            c.drawRect(90f, 80f, 810f, 1110f, Paint().apply { color = Color.rgb(245, 244, 238) })
        }
    }

    private fun success(file: File, size: Long, pages: Int, limitMb: Int, level: Int = 0) = ExportResult.Success(
        file, size, pages, SizeLimit.megabytes(limitMb), List(pages) { level }, List(pages) { 2480 to 3508 }, QualityLadder.DEFAULT,
    )

    private fun pdf(name: String, bytes: Long): File =
        File(tmp.root, name).also { f -> f.parentFile!!.mkdirs(); RandomAccessFile(f, "rw").use { it.setLength(bytes) } }

    /**
     * Bildschirme in der Reihenfolge, wie man sie in der App sieht. Die Dateinamen entstehen wie in der
     * App aus dem Vorgabenamen der jeweiligen Sprache („Documents.pdf", „Documentos (parte 1 de 2).pdf" …).
     */
    private fun screens(tag: String): List<Pair<String, @Composable () -> Unit>> {
        val res = resources(Locale.forLanguageTag(tag))
        val base = res.getString(R.string.default_file_name)
        fun part(n: Int) = FileNames.sanitize(res.getString(R.string.part_file_name, base, n, 2), base)
        val one = pdf("$tag/a/$base.pdf", 4_731_531)
        val partA = pdf("$tag/b/${part(1)}", 890_901)
        val partB = pdf("$tag/b/${part(2)}", 888_709)
        val saved = listOf(
            SavedPdf("a", one, 7, SizeLimit.megabytes(5).limitBytes, 1_797_099_420_000L),
            SavedPdf("b", partA, 5, SizeLimit.megabytes(1).limitBytes, 1_797_099_000_000L),
        )
        val pages = listOf(page(1, crop = cropQuad), page(2, landscape = true), page(3))
        return listOf(
            "start" to { StartScreen(importing = false, onAddPhotos = {}, libraryCount = 2) },
            "seiten" to {
                PagesScreen(
                    pages = pages, importing = false, loadThumbnail = { null }, snackbarHostState = SnackbarHostState(),
                    onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {},
                    autoCropping = true, onNext = {},
                )
            },
            "seiten_auswahl" to {
                PagesScreen(
                    pages = pages, importing = false, loadThumbnail = { null }, snackbarHostState = SnackbarHostState(),
                    onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {},
                    autoCropping = true, onNext = {},
                    onCombinePages = { _, _ -> }, initiallyPicked = listOf(pages[0].id),
                )
            },
            "zuschnitt" to { CropScreen(page(1), 1, loadSource = { photo }, detect = { cropQuad }, onApply = {}, onCancel = {}) },
            "zuschnitt_ohne" to { CropScreen(page(2), 2, loadSource = { photo }, detect = { null }, onApply = {}, onCancel = {}) },
            "limit" to {
                SettingsScreen(
                    pageCount = 7, limit = SizeLimit.DEFAULT, customSelected = true, customText = "3,5", customError = true,
                    fileBaseName = base, onBack = {}, onPreset = {}, onCustom = {}, onCustomText = {},
                    onFileName = {}, onCreate = {}, pageFormat = PageFormat.FIT, onPageFormat = {},
                )
            },
            "export" to {
                ExportingScreen(ExportProgress(ExportProgress.Phase.OPTIMIZING, 3, 5, 0.4f), 10, onCancel = {}, part = 1 to 2)
            },
            "zu_gross" to {
                TooLargeScreen(
                    ExportResult.TooLarge(SizeLimit.megabytes(1), 1_572_733, 10, listOf(0..4, 5..9), null, 2),
                    onUseLimit = {}, onChangeLimit = {}, onEditPages = {}, onSplit = {},
                )
            },
            "zu_gross_seite" to {
                TooLargeScreen(
                    ExportResult.TooLarge(SizeLimit.megabytes(1), 1_572_733, 10, null, 2, 2),
                    onUseLimit = {}, onChangeLimit = {}, onEditPages = {},
                )
            },
            "ergebnis" to {
                ResultScreen(
                    success(one, 4_731_531, 7, 5, level = 6), SnackbarHostState(), loadFirstPage = { null },
                    onShare = {}, onSave = {}, onPreview = {}, onEditPages = {},
                )
            },
            "aufgeteilt" to {
                SplitResultScreen(
                    ExportResult.SplitSuccess(listOf(success(partA, 890_901, 5, 1, 6), success(partB, 888_709, 5, 1, 6))),
                    SnackbarHostState(), loadFirstPage = { null }, onPreview = {}, onShare = {}, onSave = {},
                    onShareAll = {}, onSaveAll = {}, onEditPages = {},
                )
            },
            "ablage" to {
                LibraryScreen(
                    saved, SnackbarHostState(), loadThumbnail = { null }, onBack = {}, onView = {}, onShare = {},
                    onSave = {}, onRename = {}, onDelete = {}, onDeleteAll = {},
                )
            },
            "ablage_auswahl" to {
                LibraryScreen(
                    saved, SnackbarHostState(), loadThumbnail = { null }, onBack = {}, onView = {}, onShare = {},
                    onSave = {}, onRename = {}, onDelete = {}, onDeleteAll = {}, initiallySelected = listOf("a", "b"),
                )
            },
            "info" to { InfoScreen(onBack = {}, onReportProblem = {}) },
            "hilfe" to {
                SupportScreen(
                    SupportDraft(
                        SupportReport.details(
                            DeviceInfo("1.0.0", 3, "release", "15", 35, "Google Pixel 8", tag, 51_234, 256),
                            listOf("0:12 import: items=7 pages=7 fromPdf=0 problems=[]", "1:03 export ok: pages=7 bytes=4731531 levels=[3, 2, 3] ms=4700"),
                            null,
                        ),
                        includesCrash = true,
                    ),
                    onBack = {}, onWriteMail = {},
                )
            },
        )
    }

    private data class Finding(val locale: String, val screen: String, val kind: String, val text: String) {
        override fun toString() = "$locale $screen $kind: „$text“"
    }

    private fun findings(locale: String, screen: String): List<Finding> {
        val out = mutableListOf<Finding>()
        // Obere Titelzeile: 64 dp. Nur dort zählt „verdeckt“; weiter unten ist ein beschnittener Text
        // nur hinter die untere Leiste gescrollt und beim Scrollen voll lesbar.
        val topBar = 64 * app.resources.displayMetrics.density
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes()
        for (node in nodes) {
            val results = mutableListOf<TextLayoutResult>()
            val filled = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results) ?: false
            if (!filled) continue
            for (r in results) {
                val text = r.layoutInput.text.text
                if (text.isBlank()) continue
                // Breiteste Zeile gegen den Platz des Texts; dazu „passt nicht in maxLines“ und Höhe.
                val widest = (0 until r.lineCount).maxOf { r.getLineRight(it) - r.getLineLeft(it) }
                val tooWide = widest > r.size.width + 1
                val tooTall = r.multiParagraph.didExceedMaxLines || r.multiParagraph.height > r.size.height + 1
                if (tooWide || tooTall) out += Finding(locale, screen, "abgeschnitten", text)
                // In der Titelzeile vom umgebenden Element unten beschnitten (zweizeiliger Titel in fester Höhe).
                val top = node.positionInRoot.y
                val clip = node.boundsInRoot
                if (top < topBar && clip.height > 0 && clip.bottom < top + node.size.height - 2) {
                    out += Finding(locale, screen, "verdeckt", text)
                }
                // E-Mail-Adressen haben keine Wortgrenze; dort ist der Umbruch an beliebiger Stelle gewollt.
                if ('@' in text) continue
                for (line in 0 until r.lineCount - 1) {
                    val end = r.getLineEnd(line)
                    if (end in 1 until text.length && text[end - 1].isLetter() && text[end].isLetter() && !hyphenated(r, line, end)) {
                        out += Finding(locale, screen, "Wortumbruch", "${text.substring(maxOf(0, end - 14), end)}|${text.substring(end, minOf(text.length, end + 14))}")
                    }
                }
            }
        }
        return out
    }

    /**
     * Wurde an dieser Stelle mit Trennstrich getrennt (Silbentrennung)? Dann ragt die Zeile um die
     * Breite des Strichs über den letzten Buchstaben hinaus. Ein harter Umbruch ohne Strich endet
     * direkt am letzten Buchstaben.
     */
    private fun hyphenated(r: TextLayoutResult, line: Int, end: Int): Boolean {
        val last = r.getBoundingBox(end - 1)
        return r.getLineRight(line) - last.right > last.width * 0.3f
    }

    private var current by mutableStateOf<Pair<String, @Composable () -> Unit>?>(null)
    private var currentLocale by mutableStateOf(Locale.US)

    @Composable
    private fun Localized(locale: Locale, content: @Composable () -> Unit) {
        val base = LocalContext.current
        val baseConfig = LocalConfiguration.current
        val config = remember(locale, baseConfig) { Configuration(baseConfig).apply { setLocale(locale) } }
        val context = remember(config) { base.createConfigurationContext(config) }
        CompositionLocalProvider(
            LocalContext provides context,
            LocalResources provides context.resources,
            LocalConfiguration provides config,
        ) { content() }
    }

    private fun resources(locale: Locale) =
        app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(locale) }).resources

    private fun string(locale: Locale, id: Int): String = resources(locale).getString(id)

    @Test
    fun `alle Sprachen bei 200 Prozent Schrift - nichts abgeschnitten, kein Umbruch mitten im Wort`() {
        compose.setContent {
            PasstInsPortalTheme {
                Localized(currentLocale) { current?.second?.invoke() }
            }
        }
        val all = mutableListOf<Finding>()
        val original = Locale.getDefault()
        try {
        for (tag in locales) {
            val locale = Locale.forLanguageTag(tag)
            // Wie auf dem Gerät: Die Silbentrennung richtet sich nach der Sprache des Systems.
            Locale.setDefault(locale)
            for (screen in screens(tag)) {
                compose.runOnIdle { currentLocale = locale; current = screen }
                compose.waitForIdle()
                if (screen.first.startsWith("zuschnitt")) {
                    // Warten, bis Foto geladen und Kantensuche fertig ist (Statuszeile erscheint).
                    compose.waitUntil(10_000) {
                        val want = string(locale, if (screen.first == "zuschnitt") R.string.crop_detected else R.string.crop_not_detected)
                        compose.onAllNodes(SemanticsMatcher("text") { n ->
                            n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text).orEmpty().any { it.text == want }
                        }).fetchSemanticsNodes().isNotEmpty()
                    }
                }
                all += findings(tag, screen.first)
                compose.onRoot().captureRoboImage(File(outDir, "${screen.first}_$tag.png").path)
                if (screen.first == "seiten") {
                    // Menü der Seitenliste aufklappen: dort steht der längste Menüpunkt.
                    compose.onNodeWithContentDescription(string(locale, R.string.more_options)).performClick()
                    compose.waitForIdle()
                    all += findings(tag, "seiten_menue")
                    captureScreenRoboImage(File(outDir, "seiten_menue_$tag.png").path)
                    compose.runOnIdle { current = null }
                    compose.waitForIdle()
                }
            }
        }
        } finally {
            Locale.setDefault(original)
        }
        val report = File(outDir, "befunde.txt")
        report.writeText(if (all.isEmpty()) "keine Befunde\n" else all.joinToString("\n", postfix = "\n"))
        assertTrue("${all.size} Befunde, siehe ${report.path}:\n" + all.joinToString("\n"), all.isEmpty())
    }
}
