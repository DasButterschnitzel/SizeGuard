package de.passtinsportal.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import de.passtinsportal.app.data.Draft
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.data.DraftStore
import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.app.export.EdgeDetection
import de.passtinsportal.app.export.Perspective
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.screens.CropScreen
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.SettingsScreen
import de.passtinsportal.app.ui.screens.SplitResultScreen
import de.passtinsportal.app.ui.screens.TooLargeScreen
import de.passtinsportal.app.ui.theme.PasstInsPortalTheme
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.PageFormat
import de.passtinsportal.core.QualityLadder
import de.passtinsportal.core.Quad
import de.passtinsportal.core.SizeLimit
import de.passtinsportal.testdata.TestDataSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs
import kotlin.math.min

/**
 * Zuschneiden, Seitenformat und Aufteilen: Bildschirme einzeln (Robolectric, echte Bitmaps)
 * plus die Android-Teile dahinter (Entzerrung, Kantensuche, Entwurf speichern).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "de-rDE-w411dp-h914dp-xxhdpi")
class ZuschnittAufteilenScreensTest {

    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val outDir = File(File(System.getProperty("export.report.dir") ?: "build/reports/export").parentFile, "screenshots").apply { mkdirs() }

    private fun page(n: Int, crop: Quad? = null) = DraftPage("p$n", "p$n.jpg", "IMG_$n.jpg", 0, ImageFormat.JPEG, 3024, 4032, crop)

    private fun <T> nn(value: T?): T {
        assertNotNull(value)
        return value!!
    }

    private fun near(a: Double, b: Double, tol: Double) = assertTrue("$a ≠ $b (±$tol)", abs(a - b) <= tol)

    // ---------- Android-Teile ----------

    @Test
    fun `Entzerrung macht aus einem schraeg fotografierten Blatt ein gerades Rechteck`() {
        val w = 1200
        val h = 900
        val quad = Quad.of(0.20, 0.15, 0.85, 0.10, 0.90, 0.92, 0.12, 0.85)
        val src = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Canvas(src).apply {
            drawColor(Color.rgb(48, 48, 48))
            val p = quad.points.map { (it.x * w).toFloat() to (it.y * h).toFloat() }
            drawPath(Path().apply {
                moveTo(p[0].first, p[0].second); p.drop(1).forEach { lineTo(it.first, it.second) }; close()
            }, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        }
        val out = Perspective.warp(src, quad, 1000)
        val (ew, eh) = quad.outputSize(w, h)
        val s = min(1.0, 1000.0 / maxOf(ew, eh))
        near(out.width.toDouble(), ew * s, 1.0)
        near(out.height.toDouble(), eh * s, 1.0)
        // Innen (2 px Rand für Kantenglättung) ist alles Papier, nichts vom dunklen Hintergrund.
        var dark = 0
        var total = 0
        for (y in 2 until out.height - 2 step 3) for (x in 2 until out.width - 2 step 3) {
            total++
            if (Color.red(out.getPixel(x, y)) < 200) dark++
        }
        assertTrue("dunkle Pixel: $dark von $total", dark <= total / 200)
    }

    @Test
    fun `Kantensuche findet das Blatt auf einem Testfoto, nicht auf einem Bildschirmfoto`() {
        val photo = BitmapLoader.loadUpright(TestDataSet.file("foto6_miete_exif1.jpg"), 0, 1600, 64L shl 20)!!
        val quad = nn(EdgeDetection.detect(photo))
        assertTrue(quad.isValid() && !quad.isFull())
        val area = abs(quad.signedArea())
        assertTrue("Fläche $area", area in 0.3..0.95)
        val screenshot = BitmapLoader.loadUpright(TestDataSet.file("screenshot_transparent.png"), 0, 1600, 64L shl 20)!!
        assertNull(EdgeDetection.detect(screenshot))
    }

    @Test
    fun `Zuschnitt laedt scharf und entzerrt, auch nach Drehen`() {
        val file = TestDataSet.file("foto6_miete_exif1.jpg")
        val info = BitmapLoader.info(file)!!
        val quad = Quad.of(0.1, 0.1, 0.9, 0.1, 0.9, 0.9, 0.1, 0.9)
        val cropped = BitmapLoader.loadCropped(file, 0, quad, 2000, 64L shl 20)!!
        assertEquals(2000, maxOf(cropped.width, cropped.height))
        val (ew, eh) = quad.outputSize(info.uprightWidth, info.uprightHeight)
        near(cropped.width.toDouble() / cropped.height, ew.toDouble() / eh, 0.01)
        // Gedreht: Zuschnitt dreht mit, Seitenverhältnis kippt
        val turned = BitmapLoader.loadCropped(file, 90, quad.rotatedClockwise(), 2000, 64L shl 20)!!
        near(turned.width.toDouble() / turned.height, eh.toDouble() / ew, 0.01)
    }

    @Test
    fun `Entwurf speichert Zuschnitt und Seitenformat und liest beides zurueck`() {
        val quad = Quad.of(0.11, 0.07, 0.93, 0.05, 0.95, 0.96, 0.08, 0.94)
        val draft = Draft(pages = listOf(page(1, quad), page(2)), limit = SizeLimit.megabytes(2), fileBaseName = "Bewerbung", pageFormat = PageFormat.FIT)
        val back = DraftStore.parse(DraftStore.serialize(draft))
        assertEquals(draft, back)
        // Alte Entwürfe ohne Format: Vorgabe nach Region
        val old = DraftStore.serialize(draft).replace("\"pageFormat\":\"FIT\",", "").replace(",\"pageFormat\":\"FIT\"", "")
        assertEquals(PageFormat.LETTER, DraftStore.parse(old, defaultFormat = PageFormat.LETTER).pageFormat)
    }

    // ---------- Bildschirme ----------

    @Test
    fun `Zuschneiden - Vorschlag uebernehmen, Ecke ziehen, ungueltiges Viereck sperrt Uebernehmen`() {
        val photo = BitmapLoader.loadUpright(TestDataSet.file("foto6_miete_exif1.jpg"), 0, 1600, 64L shl 20)!!
        val applied = mutableListOf<Quad?>()
        compose.setContent {
            PasstInsPortalTheme {
                CropScreen(page(1), 1, loadSource = { photo }, detect = { EdgeDetection.detect(it) }, onApply = { applied += it }, onCancel = {})
            }
        }
        compose.waitUntil(20_000) { compose.onAllNodes(hasText("Papierkanten gefunden. Prüfe die Ecken.")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Seite 1 zuschneiden").assertIsDisplayed()
        compose.onRoot().captureRoboImage(File(outDir, "zuschnitt.png").path)
        compose.onNode(hasText("Übernehmen") and hasClickAction()).assertIsEnabled().performClick()
        val detected = nn(applied.last())
        assertEquals(EdgeDetection.detect(photo), detected)

        // Ganzes Foto, dann linke obere Ecke um 10 % nach innen ziehen
        compose.onNode(hasText("Ganzes Foto") and hasClickAction()).performClick()
        val inset = 11.dp * 1.5f
        fun imageRect(width: Float, height: Float, insetPx: Float): FloatArray {
            val scale = min((width - 2 * insetPx) / photo.width, (height - 2 * insetPx) / photo.height)
            val iw = photo.width * scale
            val ih = photo.height * scale
            return floatArrayOf((width - iw) / 2, (height - ih) / 2, iw, ih)
        }
        compose.onNodeWithTag("zuschnitt_editor").performTouchInput {
            val (l, t, iw, ih) = imageRect(width.toFloat(), height.toFloat(), inset.toPx())
            down(Offset(l + 2, t + 2))
            moveTo(Offset(l + 0.05f * iw, t + 0.05f * ih))
            moveTo(Offset(l + 0.1f * iw, t + 0.1f * ih))
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage(File(outDir, "zuschnitt_lupe.png").path)
        compose.onNodeWithTag("zuschnitt_editor").performTouchInput { up() }
        compose.onNode(hasText("Übernehmen") and hasClickAction()).performClick()
        val dragged = nn(applied.last())
        near(dragged.points[0].x, 0.1, 0.01)
        near(dragged.points[0].y, 0.1, 0.01)
        assertEquals(Quad.FULL.points.drop(1), dragged.points.drop(1))

        // Linke obere Ecke über die rechte untere hinaus: Linien kreuzen sich
        compose.onNodeWithTag("zuschnitt_editor").performTouchInput {
            val (l, t, iw, ih) = imageRect(width.toFloat(), height.toFloat(), inset.toPx())
            down(Offset(l + 0.1f * iw, t + 0.1f * ih))
            moveTo(Offset(l + 0.5f * iw, t + 0.5f * ih))
            moveTo(Offset(l + 0.98f * iw, t + 0.98f * ih))
            up()
        }
        compose.onNodeWithText("Die Ecken müssen ein Viereck ohne überkreuzte Linien bilden.").assertIsDisplayed()
        compose.onNode(hasText("Übernehmen") and hasClickAction()).assertIsNotEnabled()
        compose.onNode(hasText("Ganzes Foto") and hasClickAction()).performClick()
        compose.onNode(hasText("Übernehmen") and hasClickAction()).assertIsEnabled()
    }

    @Test
    fun `Zuschneiden - Foto laesst sich nicht laden, verstaendliche Meldung statt Absturz`() {
        compose.setContent {
            PasstInsPortalTheme {
                CropScreen(page(1), 1, loadSource = { null }, detect = { null }, onApply = {}, onCancel = {})
            }
        }
        compose.onAllNodes(hasText("Dieses Foto lässt sich zum Zuschneiden nicht öffnen.")).fetchSemanticsNodes().let { assertTrue(it.isNotEmpty()) }
        compose.onNode(hasText("Übernehmen") and hasClickAction()).assertIsNotEnabled()
    }

    @Test
    fun `Seitenliste - Vorschaubild oeffnet den Zuschnitt, auch per TalkBack, zugeschnittene Seite ist markiert`() {
        val opened = mutableListOf<Int>()
        var autoCrop = 0
        compose.setContent {
            PasstInsPortalTheme {
                PagesScreen(
                    listOf(page(1), page(2, Quad.of(0.1, 0.1, 0.9, 0.1, 0.9, 0.9, 0.1, 0.9))), false,
                    loadThumbnail = { null }, snackbarHostState = SnackbarHostState(),
                    onAddPhotos = {}, onMove = { _, _ -> }, onRotate = {}, onRemove = {}, onStartOver = {}, onNext = {},
                    onCrop = { opened += it }, onAutoCropAll = { autoCrop++ },
                )
            }
        }
        compose.onNodeWithTag("zuschnitt_1").performClick()
        compose.onNodeWithText("Hochformat · Zugeschnitten").assertIsDisplayed()
        val card = compose.onNodeWithContentDescription("Seite 1 von 2", substring = true).fetchSemanticsNode()
        val action = card.config.getOrNull(SemanticsActions.CustomActions)!!.first { it.label == "Seite 1 zuschneiden" }
        compose.runOnIdle { action.action() }
        assertEquals(listOf(0, 0), opened)
        assertTrue(compose.onNodeWithContentDescription("Seite 2 von 2", substring = true).fetchSemanticsNode()
            .config[SemanticsProperties.ContentDescription].single().endsWith("Zugeschnitten"))
        compose.onNodeWithContentDescription("Weitere Optionen").performClick()
        compose.onNodeWithText("Alle Seiten automatisch zuschneiden").performClick()
        assertEquals(1, autoCrop)
    }

    @Test
    fun `Limit-Seite - Seitenformat A4, US Letter oder wie das Foto`() {
        var format = PageFormat.A4
        val chosen = mutableListOf<PageFormat>()
        compose.setContent {
            PasstInsPortalTheme {
                SettingsScreen(3, SizeLimit.DEFAULT, false, "", false, "Unterlagen", {}, {}, {}, {}, {}, {},
                    pageFormat = format, onPageFormat = { chosen += it })
            }
        }
        compose.onNode(hasText("A4") and hasClickAction()).performScrollTo().assertIsSelected()
        compose.onNode(hasText("US Letter") and hasClickAction()).performScrollTo().performClick()
        compose.onNode(hasText("Wie das Foto (ohne Rand)") and hasClickAction()).performScrollTo().performClick()
        assertEquals(listOf(PageFormat.LETTER, PageFormat.FIT), chosen)
        compose.onNodeWithText("Nichts wird abgeschnitten", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `Zu gross - Aufteilen ist die Hauptaktion und haelt das gewaehlte Limit`() {
        var split = 0
        compose.setContent {
            PasstInsPortalTheme {
                TooLargeScreen(
                    ExportResult.TooLarge(
                        limit = SizeLimit.megabytes(1), minimumBytes = 1_572_733, pageCount = 10,
                        splitSuggestion = listOf(0..4, 5..9), oversizedPage = null, suggestedLimitMb = 2,
                    ),
                    onUseLimit = {}, onChangeLimit = {}, onEditPages = {}, onSplit = { split++ },
                )
            }
        }
        compose.onNodeWithText(keepUnitsTogether("Auf mehrere PDFs aufteilen, jede unter dem Limit: Seiten 1–5 und Seiten 6–10."), substring = true).assertIsDisplayed()
        compose.onNode(hasText(keepUnitsTogether("Auf 2 PDFs aufteilen, je unter 1 MB")) and hasClickAction()).performScrollTo().performClick()
        assertEquals(1, split)
    }

    private fun part(file: File, size: Long, pages: Int) = ExportResult.Success(
        file, size, pages, SizeLimit.megabytes(1), List(pages) { 0 }, List(pages) { 2480 to 3508 }, QualityLadder.DEFAULT,
    )

    @Test
    fun `Aufgeteilt - jede Datei einzeln, dazu alle teilen und alle speichern`() {
        val a = File(tmp.root, "Unterlagen (Teil 1 von 2).pdf").apply { writeBytes(ByteArray(10)) }
        val b = File(tmp.root, "Unterlagen (Teil 2 von 2).pdf").apply { writeBytes(ByteArray(10)) }
        val result = ExportResult.SplitSuccess(listOf(part(a, 890_901, 5), part(b, 888_709, 5)))
        val shared = mutableListOf<File>()
        var shareAll = 0
        var saveAll = 0
        compose.setContent {
            PasstInsPortalTheme {
                SplitResultScreen(
                    result, SnackbarHostState(), loadFirstPage = { null },
                    onPreview = {}, onShare = { shared += it.file }, onSave = {},
                    onShareAll = { shareAll++ }, onSaveAll = { saveAll++ }, onEditPages = {},
                )
            }
        }
        compose.onNodeWithText("2 PDFs sind fertig").assertIsDisplayed()
        compose.onNodeWithText(keepUnitsTogether("Jede unter 1 MB · zusammen"), substring = true).assertIsDisplayed()
        compose.onNodeWithText("Unterlagen (Teil 2 von 2).pdf").performScrollTo().assertIsDisplayed()
        compose.onRoot().captureRoboImage(File(outDir, "aufgeteilt.png").path)
        compose.onNodeWithContentDescription("Teil 2 teilen").performScrollTo().performClick()
        assertEquals(listOf(b), shared)
        compose.onNode(hasText("Alle teilen") and hasClickAction()).performScrollTo().performClick()
        compose.onNode(hasText("Alle in einen Ordner speichern") and hasClickAction()).performScrollTo().performClick()
        assertEquals(1, shareAll)
        assertEquals(1, saveAll)
    }
}
