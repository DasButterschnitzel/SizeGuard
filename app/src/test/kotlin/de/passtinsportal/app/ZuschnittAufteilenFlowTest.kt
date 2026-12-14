package de.passtinsportal.app

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.passtinsportal.app.data.DraftStore
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.MainViewModel
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.PageFormat
import de.passtinsportal.core.Quad
import de.passtinsportal.testdata.PdfInspect
import de.passtinsportal.testdata.TestDataSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
 * Die drei neuen Funktionen im ganzen Ablauf über die echte MainActivity (Robolectric):
 * Zuschneiden mit Kantensuche → Seitenformat „wie das Foto" → PDF; zu groß → aufteilen → mehrere PDFs.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "de-rDE-w411dp-h914dp-xxhdpi")
class ZuschnittAufteilenFlowTest {

    @get:Rule val tmp = TemporaryFolder()

    private val freshAppData = object : ExternalResource() {
        override fun before() {
            val app = ApplicationProvider.getApplicationContext<PasstInsPortalApp>()
            listOf(app.files.draftDir, app.files.workDir, app.files.libraryRoot).forEach { dir ->
                dir.listFiles()?.forEach { it.deleteRecursively() }
            }
            FileProvider::class.java.getDeclaredField("sCache").apply { isAccessible = true }
                .let { (it.get(null) as MutableMap<*, *>).clear() }
        }
    }
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule val chain: RuleChain = RuleChain.outerRule(freshAppData).around(compose)

    private val activity get() = compose.activity
    private val vm: MainViewModel get() = ViewModelProvider(activity, MainViewModel.Factory)[MainViewModel::class.java]
    private val files get() = (activity.application as PasstInsPortalApp).files

    private fun clickButton(text: String) {
        val node = compose.onNode(hasText(text) and hasClickAction())
        try { node.performScrollTo() } catch (e: AssertionError) { /* nicht scrollbar */ }
        node.performClick()
    }

    private fun waitForText(text: String, timeoutMs: Long = 60_000) = compose.waitUntil(timeoutMs) {
        compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun answerPicker(names: List<String>) {
        val started = nn(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(MediaStore.ACTION_PICK_IMAGES, started.intent.action)
        val uris = names.map { Uri.fromFile(TestDataSet.file(it).copyTo(File(tmp.root, "galerie/$it"), overwrite = true)) }
        val data = Intent().apply {
            clipData = ClipData.newRawUri(null, uris[0]).apply { uris.drop(1).forEach { addItem(ClipData.Item(it)) } }
        }
        shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, data)
    }

    private fun <T> nn(value: T?): T {
        assertNotNull(value)
        return value!!
    }

    private fun exportPdfs() = files.libraryRoot.walkTopDown().filter { it.isFile && it.extension == "pdf" }.toList()

    private fun near(a: Double, b: Double, tol: Double) = assertTrue("$a ≠ $b (±$tol)", abs(a - b) <= tol)

    @Test
    fun `Zuschneiden mit Kantensuche, Drehen dreht mit, Format wie das Foto ergibt Seite im Zuschnitt-Format`() {
        clickButton("Fotos hinzufügen")
        answerPicker(listOf("foto6_miete_exif1.jpg"))
        waitForText(keepUnitsTogether("1 Seite"))

        compose.onNodeWithTag("zuschnitt_1").performClick()
        waitForText("Papierkanten gefunden. Prüfe die Ecken.", timeoutMs = 30_000)
        clickButton("Übernehmen")
        waitForText("Hochformat · Zugeschnitten")
        val crop = nn(vm.state.value.pages.single().crop)
        assertTrue(crop.isValid() && !crop.isFull())

        // Drehen: Zuschnitt dreht mit; viermal gedreht ist er wieder wie vorher
        compose.onNodeWithContentDescription("Seite 1 drehen").performClick()
        compose.waitForIdle()
        assertEquals(crop.rotatedClockwise(), vm.state.value.pages.single().crop)
        repeat(3) { compose.onNodeWithContentDescription("Seite 1 drehen").performClick() }
        compose.waitForIdle()
        val back = nn(vm.state.value.pages.single().crop)
        crop.points.zip(back.points).forEach { (a, b) -> near(a.x, b.x, 1e-9); near(a.y, b.y, 1e-9) }

        clickButton("Weiter")
        clickButton("Wie das Foto (ohne Rand)")
        assertEquals(PageFormat.FIT, vm.state.value.draft.pageFormat)
        // Entwurf liegt mit Zuschnitt und Format auf dem Gerät (übersteht einen Neustart)
        compose.waitUntil(10_000) { DraftStore(files).load().pageFormat == PageFormat.FIT }
        val stored = DraftStore(files).load()
        assertEquals(back, stored.pages.single().crop)

        clickButton("PDF erstellen")
        waitForText("PDF ist fertig", timeoutMs = 120_000)
        val ok = vm.state.value.result as ExportResult.Success
        val (pw, ph) = PdfInspect.pageSizes(ok.file).single()
        val page = vm.state.value.pages.single()
        val (cw, ch) = back.outputSize(page.displayWidth, page.displayHeight)
        near(pw.toDouble() / ph, cw.toDouble() / ch, 0.01)
        near(maxOf(pw, ph).toDouble(), 841.89, 0.5)
        // Pixel der Seite haben dasselbe Seitenverhältnis wie der Zuschnitt
        val (iw, ih) = ok.pagePixels.single()
        near(iw.toDouble() / ih, cw.toDouble() / ch, 0.01)
    }

    @Test
    fun `Zu gross fuer 1 MB - Aufteilen ergibt mehrere PDFs, jede unter dem Limit, alle teilen und speichern`() {
        clickButton("Fotos hinzufügen")
        answerPicker(TestDataSet.bildlastig)
        waitForText(keepUnitsTogether("10 Seiten"), timeoutMs = 120_000)
        clickButton("Weiter")
        clickButton("Eigenes Limit")
        compose.onNode(hasText("Limit in MB", substring = true) and SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText))
            .performTextReplacement("1")
        clickButton("PDF erstellen")
        waitForText("Datei ist zu groß", timeoutMs = 240_000)
        val tooLarge = vm.state.value.result as ExportResult.TooLarge
        val parts = nn(tooLarge.splitSuggestion)
        assertTrue("Vorschlag $parts", parts.size >= 2)

        clickButton(keepUnitsTogether("Auf ${parts.size} PDFs aufteilen, je unter 1 MB"))
        waitForText("${parts.size} PDFs sind fertig", timeoutMs = 300_000)
        val split = vm.state.value.result as ExportResult.SplitSuccess
        assertEquals(parts.size, split.parts.size)
        assertEquals(10, split.pageCount)
        split.parts.forEachIndexed { i, p ->
            assertTrue("Teil ${i + 1}: ${p.sizeBytes}", p.sizeBytes <= p.limit.targetBytes)
            assertEquals(p.file.length(), p.sizeBytes)
            assertEquals(parts[i].count(), p.pageCount)
            assertEquals(p.pageCount, PdfInspect.verifier.countPages(p.file))
            assertEquals("Unterlagen (Teil ${i + 1} von ${parts.size}).pdf", p.file.name)
        }
        assertEquals(split.parts.map { it.file }.toSet(), exportPdfs().toSet())
        compose.waitUntil(10_000) { vm.state.value.library.size == parts.size }
        assertEquals(split.parts.map { it.file.name }, vm.state.value.library.map { it.file.name })
        assertTrue(files.workDir.listFiles().orEmpty().isEmpty())

        clickButton("Alle teilen")
        val chooser = nn(shadowOf(activity).nextStartedActivity)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val send = nn(chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT))
        assertEquals(Intent.ACTION_SEND_MULTIPLE, send.action)
        assertTrue(send.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        @Suppress("DEPRECATION")
        val uris = nn(send.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM))
        assertEquals(parts.size, uris.size)
        uris.zip(split.parts).forEach { (uri, p) ->
            assertEquals("${activity.packageName}.dateien", uri.authority)
            assertEquals(p.sizeBytes, activity.contentResolver.openInputStream(uri)!!.use { it.readBytes().size.toLong() })
        }

        clickButton("Alle in einen Ordner speichern")
        val picker = nn(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(Intent.ACTION_OPEN_DOCUMENT_TREE, picker.intent.action)
    }
}
