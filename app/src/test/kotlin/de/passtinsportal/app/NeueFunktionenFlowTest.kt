package de.passtinsportal.app

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.passtinsportal.app.data.ImportProblem
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.MainViewModel
import de.passtinsportal.app.ui.Screen
import de.passtinsportal.core.ColorMode
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.SizeLimit
import de.passtinsportal.testdata.PdfInspect
import de.passtinsportal.testdata.TestDataSet
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.encryption.AccessPermission
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.font.Standard14Fonts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

/**
 * Funktionen der Version 0.2 über die echte MainActivity (Robolectric): Foto aufnehmen, PDF verkleinern,
 * Seiten ergänzen, zwei Seiten auf ein Blatt, Farbmodus, WebP und gemeinsames Teilen aus „Meine PDFs".
 * Kamera-App und Dateiauswahl gibt es unter Robolectric nicht; ihre Antworten werden simuliert.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "de-rDE-w411dp-h914dp-xxhdpi")
class NeueFunktionenFlowTest {

    @get:Rule val tmp = TemporaryFolder()

    private val freshAppData = object : ExternalResource() {
        override fun before() {
            val app = ApplicationProvider.getApplicationContext<PasstInsPortalApp>()
            listOf(app.files.draftDir, app.files.workDir, app.files.libraryRoot, app.files.cameraDir).forEach { dir ->
                dir.listFiles()?.forEach { it.deleteRecursively() }
            }
            FileProvider::class.java.getDeclaredField("sCache").apply { isAccessible = true }
                .let { (it.get(null) as MutableMap<*, *>).clear() }
            // Ein Gerät mit Kamera (Robolectric meldet sonst keine).
            shadowOf(app.packageManager).setSystemFeature(PackageManager.FEATURE_CAMERA_ANY, true)
        }
    }
    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule val chain: RuleChain = RuleChain.outerRule(freshAppData).around(composeRule)
    private val compose get() = composeRule
    private val activity get() = compose.activity
    private val vm: MainViewModel get() = ViewModelProvider(activity, MainViewModel.Factory)[MainViewModel::class.java]
    private val app get() = activity.application as PasstInsPortalApp

    private fun clickButton(text: String) {
        val node = compose.onNode(hasText(text) and hasClickAction())
        try { node.performScrollTo() } catch (e: AssertionError) { }
        node.performClick()
    }

    private fun waitForText(text: String, timeoutMs: Long = 60_000) = compose.waitUntil(timeoutMs) {
        compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun waitFor(timeoutMs: Long = 60_000, condition: () -> Boolean) = compose.waitUntil(timeoutMs, condition)

    private fun reportDir() = File(System.getProperty("export.report.dir") ?: "build/reports/export").apply { mkdirs() }

    /** PDF mit [pages] A4-Seiten, Text und einem farbigen Kasten je Seite (wie ein Schreiben vom Amt). */
    private fun makePdf(name: String, pages: Int, password: String? = null): File {
        val file = File(tmp.root, name)
        PDDocument().use { doc ->
            repeat(pages) { i ->
                val page = PDPage(PDRectangle.A4)
                doc.addPage(page)
                PDPageContentStream(doc, page).use { cs ->
                    cs.setNonStrokingColor(0.1f, 0.3f, 0.8f)
                    cs.addRect(60f, 640f, 200f, 120f)
                    cs.fill()
                    cs.setNonStrokingColor(0f, 0f, 0f)
                    cs.beginText()
                    cs.setFont(PDType1Font(Standard14Fonts.FontName.HELVETICA), 18f)
                    cs.newLineAtOffset(60f, 600f)
                    cs.showText("Musterseite ${i + 1} von $pages")
                    cs.endText()
                }
            }
            if (password != null) {
                doc.protect(StandardProtectionPolicy("eigentum", password, AccessPermission()).apply { encryptionKeyLength = 128 })
            }
            doc.save(file)
        }
        return file
    }

    /** Querformatige „Karte" in einer Farbe (Platzhalter für Vorder- oder Rückseite eines Ausweises). */
    private fun card(name: String, color: Int, format: Bitmap.CompressFormat = Bitmap.CompressFormat.PNG): File {
        val bmp = Bitmap.createBitmap(1712, 1080, Bitmap.Config.ARGB_8888)
        Canvas(bmp).apply {
            drawColor(color)
            drawRect(100f, 100f, 600f, 700f, android.graphics.Paint().apply { this.color = Color.WHITE })
        }
        val file = File(tmp.root, name)
        file.outputStream().use { bmp.compress(format, 90, it) }
        return file
    }

    private fun pdfEntry(name: String, pages: Int) {
        val file = app.library.newEntryFile(name)
        makePdf("quelle-$name", pages).copyTo(file, overwrite = true)
        app.library.complete(file, pages, SizeLimit.megabytes(5).limitBytes)
    }

    @Test
    fun `Foto aufnehmen - Kamera-App schreibt in genau eine freigegebene Datei, danach ist der Cache leer`() {
        clickButton("Foto aufnehmen")
        val started = requireNotNull(shadowOf(activity).nextStartedActivityForResult) { "Keine Kamera gestartet" }
        assertEquals(MediaStore.ACTION_IMAGE_CAPTURE, started.intent.action)
        @Suppress("DEPRECATION")
        val output = requireNotNull(started.intent.getParcelableExtra<Uri>(MediaStore.EXTRA_OUTPUT)) { "Kein Ziel für das Foto" }
        assertEquals("${activity.packageName}.dateien", output.authority)

        // So schreibt die Kamera-App das Foto: über die freigegebene Adresse, nicht über einen Dateipfad.
        activity.contentResolver.openOutputStream(output)!!.use { it.write(TestDataSet.bytes("foto6_miete_exif1.jpg")) }
        shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, Intent())

        waitFor { vm.state.value.pages.size == 1 && !vm.state.value.importing }
        assertEquals(Screen.PAGES, vm.state.value.screen)
        assertTrue("Kamerafoto im Cache übrig", app.files.cameraDir.listFiles().orEmpty().isEmpty())
        assertEquals(ImageFormat.JPEG, vm.state.value.pages.single().format)
    }

    @Test
    fun `Foto aufnehmen abgebrochen - keine Seite, keine Datei`() {
        clickButton("Foto aufnehmen")
        val started = shadowOf(activity).nextStartedActivityForResult!!
        shadowOf(activity).receiveResult(started.intent, Activity.RESULT_CANCELED, null)
        compose.waitForIdle()
        assertTrue(vm.state.value.pages.isEmpty())
        assertTrue(app.files.cameraDir.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun `PDF verkleinern - Seiten einer vorhandenen PDF werden zu Seiten im Entwurf und neu erstellt`() {
        val source = makePdf("Bescheid.pdf", 3)
        clickButton("PDF verkleinern")
        val started = shadowOf(activity).nextStartedActivityForResult!!
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, started.intent.action)
        assertTrue(started.intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES).orEmpty().contains("application/pdf"))
        shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, Intent().setData(Uri.fromFile(source)))

        waitFor { vm.state.value.pages.size == 3 && !vm.state.value.importing }
        waitForText("3 Seiten aus der PDF übernommen")
        val pages = vm.state.value.pages
        assertEquals(listOf("Bescheid.pdf, Seite 1", "Bescheid.pdf, Seite 2", "Bescheid.pdf, Seite 3"), pages.map { it.displayName })
        // A4 hochkant, lange Kante wie die erste Qualitätsstufe des Exports
        pages.forEach { assertEquals(3000, it.uprightHeight); assertTrue(it.uprightWidth in 2110..2130) }
        assertTrue("Arbeitskopie der PDF übrig", app.files.workDir.listFiles().orEmpty().none { it.name.startsWith("import-") })

        vm.selectPreset(2)
        vm.goToSettings()
        clickButton("PDF erstellen")
        waitForText("PDF ist fertig", timeoutMs = 180_000)
        val ok = vm.state.value.result as ExportResult.Success
        assertEquals(3, PdfInspect.verifier.countPages(ok.file))
        assertTrue(ok.sizeBytes < SizeLimit.megabytes(2).limitBytes)
        File(reportDir(), "pdf-verkleinern.txt").writeText(
            "Quelle: ${source.length()} Bytes (Vektor-PDF, 3 Seiten) -> neu: ${ok.sizeBytes} Bytes, Stufen ${ok.pageLevels}\n",
        )
    }

    @Test
    fun `Passwortgeschuetzte PDF wird mit klarem Grund abgelehnt`() {
        val locked = makePdf("Geschuetzt.pdf", 1, password = "geheim")
        vm.onPdfPicked(Uri.fromFile(locked))
        waitFor { vm.state.value.importProblems.isNotEmpty() }
        assertEquals(ImportProblem.Reason.PDF_PROTECTED, vm.state.value.importProblems.single().reason)
        waitForText("mit einem Passwort geschützt")
        assertTrue(vm.state.value.pages.isEmpty())
    }

    @Test
    fun `Geteilte PDF aus einer anderen App wird uebernommen`() {
        val source = makePdf("Anhang.pdf", 2)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, Uri.fromFile(source))
        }
        activity.handleIncoming(intent)
        waitFor { vm.state.value.pages.size == 2 && !vm.state.value.importing }
        assertEquals("Anhang.pdf, Seite 2", vm.state.value.pages[1].displayName)
    }

    @Test
    fun `Vorder- und Rueckseite auf ein Blatt, mit Rueckgaengig`() {
        val front = card("vorne.png", Color.rgb(200, 30, 30))
        val back = card("hinten.png", Color.rgb(30, 60, 200))
        vm.onPhotosPicked(listOf(Uri.fromFile(front), Uri.fromFile(back)))
        waitFor { vm.state.value.pages.size == 2 && !vm.state.value.importing }
        val originals = vm.state.value.pages

        // Die Seitenkarten haben weiter genau vier Knöpfe; das Zusammenlegen startet am Listenende.
        compose.onAllNodesWithContentDescription("Seiten 1 und 2 auf ein Blatt legen").assertCountEquals(0)
        compose.onNodeWithText("Zwei Seiten auf ein Blatt").performScrollTo().performClick()
        waitForText("0 von 2 Seiten gewählt")
        compose.onNodeWithText("Auf ein Blatt legen").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Seite 1 von 2", substring = true).performClick()
        compose.onNodeWithContentDescription("Seite 2 von 2", substring = true).performClick()
        waitForText("2 von 2 Seiten gewählt")
        clickButton("Auf ein Blatt legen")

        waitFor { vm.state.value.pages.size == 1 && !vm.state.value.combining }
        val sheet = vm.state.value.pages.single()
        assertEquals("Zwei Fotos auf einem Blatt", sheet.displayName)
        assertTrue("Karten liegen übereinander", sheet.uprightHeight > sheet.uprightWidth)
        val bmp = BitmapFactory.decodeFile(app.files.draftFile(sheet.fileName).path)
        fun isRed(c: Int) = Color.red(c) > 150 && Color.blue(c) < 90
        fun isBlue(c: Int) = Color.blue(c) > 150 && Color.red(c) < 90
        assertTrue("oben die Vorderseite", isRed(bmp.getPixel(bmp.width * 3 / 4, bmp.height * 3 / 10)))
        assertTrue("unten die Rückseite", isBlue(bmp.getPixel(bmp.width * 3 / 4, bmp.height * 7 / 10)))
        assertEquals(Color.WHITE, bmp.getPixel(5, 5))

        waitForText("Seiten 1 und 2 liegen jetzt auf einem Blatt")
        clickButton("Rückgängig")
        waitFor { vm.state.value.pages.size == 2 }
        assertEquals(originals.map { it.id }, vm.state.value.pages.map { it.id })
    }

    @Test
    fun `Zwei Seiten, die nicht nebeneinander liegen, und Rueckgaengig legt alles zurueck`() {
        val files = listOf(
            card("a.png", Color.rgb(200, 30, 30)),
            card("b.png", Color.rgb(30, 150, 60)),
            card("c.png", Color.rgb(30, 60, 200)),
        )
        vm.onPhotosPicked(files.map { Uri.fromFile(it) })
        waitFor { vm.state.value.pages.size == 3 && !vm.state.value.importing }
        val (a, b, c) = vm.state.value.pages

        // Auswahl in umgekehrter Reihenfolge: Oben landet trotzdem die Seite, die in der Liste weiter oben steht.
        compose.onNodeWithText("Zwei Seiten auf ein Blatt").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Seite 3 von 3", substring = true).performScrollTo().performClick()
        compose.onNodeWithContentDescription("Seite 1 von 3", substring = true).performScrollTo().performClick()
        clickButton("Auf ein Blatt legen")
        waitFor { vm.state.value.pages.size == 2 && !vm.state.value.combining }
        assertEquals(b.id, vm.state.value.pages[1].id)
        val bmp = BitmapFactory.decodeFile(app.files.draftFile(vm.state.value.pages[0].fileName).path)
        assertTrue("oben Seite 1 (rot)", Color.red(bmp.getPixel(bmp.width * 3 / 4, bmp.height * 3 / 10)) > 150)
        assertTrue("unten Seite 3 (blau)", Color.blue(bmp.getPixel(bmp.width * 3 / 4, bmp.height * 7 / 10)) > 150)

        waitForText("Seiten 1 und 3 liegen jetzt auf einem Blatt")
        clickButton("Rückgängig")
        waitFor { vm.state.value.pages.size == 3 }
        assertEquals(listOf(a.id, b.id, c.id), vm.state.value.pages.map { it.id })

        // Abbrechen per Zurück: nichts ändert sich.
        compose.onNodeWithText("Zwei Seiten auf ein Blatt").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Seite 2 von 3", substring = true).performScrollTo().performClick()
        compose.runOnUiThread { activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Auf ein Blatt legen").assertDoesNotExist()
        assertEquals(3, vm.state.value.pages.size)
    }

    @Test
    fun `Graustufen und Dokument - Seiten ohne Farbe, Groessen fuer den Testbericht`() {
        val photo = TestDataSet.file("foto2_kontoauszug_quer.jpg")
        vm.onPhotosPicked(listOf(Uri.fromFile(photo)))
        waitFor { vm.state.value.pages.size == 1 && !vm.state.value.importing }
        vm.goToSettings()
        compose.onNodeWithText("Graustufen").performScrollTo().assertExists()

        val sizes = mutableMapOf<ColorMode, Long>()
        for (mode in ColorMode.entries) {
            vm.selectColorMode(mode)
            vm.createPdf()
            waitFor(180_000) { vm.state.value.result is ExportResult.Success && vm.state.value.screen == Screen.RESULT }
            val ok = vm.state.value.result as ExportResult.Success
            sizes[mode] = ok.sizeBytes
            if (mode != ColorMode.COLOR) {
                val img = PdfInspect.render(ok.file, 0, 40f)
                var maxSpread = 0
                for (y in 0 until img.height step 7) for (x in 0 until img.width step 7) {
                    val c = img.getRGB(x, y)
                    val r = (c shr 16) and 0xFF; val g = (c shr 8) and 0xFF; val b = c and 0xFF
                    maxSpread = maxOf(maxSpread, abs(r - g), abs(g - b), abs(r - b))
                }
                assertTrue("$mode: Seite hat noch Farbe (Abstand $maxSpread)", maxSpread <= 6)
            }
            vm.goToSettings()
        }
        assertTrue("Graustufen größer als Farbe: $sizes", sizes[ColorMode.GRAY]!! <= sizes[ColorMode.COLOR]!!)
        File(reportDir(), "farbmodus.txt").writeText(
            "foto2_kontoauszug_quer.jpg, Limit 5 MB, A4:\n" + sizes.entries.joinToString("\n") { "${it.key}: ${it.value} Bytes" } + "\n",
        )
    }

    @Test
    fun `WebP-Foto wird ohne Warnhinweis uebernommen`() {
        val webp = card("karte.webp", Color.rgb(20, 140, 60), Bitmap.CompressFormat.WEBP_LOSSY)
        vm.onPhotosPicked(listOf(Uri.fromFile(webp)))
        waitFor { vm.state.value.pages.size == 1 && !vm.state.value.importing }
        assertEquals(ImageFormat.WEBP, vm.state.value.pages.single().format)
        compose.onNodeWithText("bitte in der Vorschau prüfen", substring = true).assertDoesNotExist()
    }

    @Test
    fun `Meine PDFs - mehrere auswaehlen, zusammen teilen und Seiten ergaenzen`() {
        pdfEntry("Lohn Juni.pdf", 1)
        pdfEntry("Lohn Juli.pdf", 2)
        vm.openLibrary()
        waitForText("Lohn Juli.pdf")

        // Langes Drücken startet die Auswahl, ein Tippen nimmt die zweite PDF dazu.
        compose.onNode(hasClickAction() and hasText("Lohn Juli.pdf"))
            .performTouchInput { longClick() }
        waitForText("1 ausgewählt")
        compose.onNodeWithText("Lohn Juni.pdf").performClick()
        waitForText("2 ausgewählt")
        clickButton("Teilen (2)")
        val chooser = shadowOf(activity).nextStartedActivity!!
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        assertEquals(Intent.ACTION_SEND_MULTIPLE, send.action)
        @Suppress("DEPRECATION")
        assertEquals(2, send.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)!!.size)

        // Auswahl beenden, dann Seiten einer PDF in den (leeren) Entwurf holen.
        compose.onNodeWithContentDescription("Auswahl beenden").performClick()
        compose.onNodeWithContentDescription("Weitere Aktionen für Lohn Juli.pdf").performClick()
        clickButton("Seiten ergänzen")
        waitFor { vm.state.value.pages.size == 2 && !vm.state.value.importing }
        assertEquals(Screen.PAGES, vm.state.value.screen)
        assertEquals("Lohn Juli", vm.state.value.draft.fileBaseName)
    }
}
