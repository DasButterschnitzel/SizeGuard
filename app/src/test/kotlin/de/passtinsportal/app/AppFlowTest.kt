package de.passtinsportal.app

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.MainViewModel
import de.passtinsportal.app.ui.Screen
import de.passtinsportal.app.ui.screens.keepUnitsTogether
import de.passtinsportal.app.ui.screens.resultLine
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.SizeFormat
import de.passtinsportal.testdata.PdfInspect
import de.passtinsportal.testdata.TestDataSet
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
import java.io.FileOutputStream

/**
 * Ganzer Ablauf über die echte MainActivity (Robolectric): Systemauswahl → Seitenliste → Limit →
 * Erstellen → Ergebnis → Teilen/Speichern/Vorschau. Die Ergebnisse von Picker und Speicherdialog
 * werden simuliert (es gibt unter Robolectric keine System-Apps); geprüft wird, was die App
 * anfordert und was sie mit der Antwort macht.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "w411dp-h914dp-xxhdpi")
class AppFlowTest {

    @get:Rule val tmp = TemporaryFolder()

    /** Leerer App-Speicher vor dem Start der Activity (Absicherung, falls Datenordner wiederverwendet werden). */
    private val freshAppData = object : ExternalResource() {
        override fun before() {
            val app = ApplicationProvider.getApplicationContext<PasstInsPortalApp>()
            listOf(app.files.draftDir, app.files.workDir, app.files.exportRoot).forEach { dir ->
                dir.listFiles()?.forEach { it.deleteRecursively() }
            }
        }
    }
    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule val chain: RuleChain = RuleChain.outerRule(freshAppData).around(composeRule)
    private val compose get() = composeRule

    private val activity get() = compose.activity
    private val vm: MainViewModel get() = ViewModelProvider(activity, MainViewModel.Factory)[MainViewModel::class.java]
    private val files get() = (activity.application as PasstInsPortalApp).files

    private fun clickButton(text: String) {
        val node = compose.onNode(hasText(text) and hasClickAction())
        try { node.performScrollTo() } catch (e: AssertionError) { /* nicht in einem scrollbaren Bereich */ }
        node.performClick()
    }

    private fun waitForText(text: String, timeoutMs: Long = 60_000) = compose.waitUntil(timeoutMs) {
        compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    /** Beantwortet den zuletzt gestarteten Foto-Picker so, wie es die Systemauswahl tut (ClipData mit content-/file-URIs). */
    private fun answerPicker(names: List<String>) {
        val started = assertNotNull(shadowOf(activity).nextStartedActivityForResult, "Kein Picker gestartet")
        assertEquals("Systemeigene Fotoauswahl", MediaStore.ACTION_PICK_IMAGES, started.intent.action)
        val uris = names.map { Uri.fromFile(TestDataSet.file(it).copyTo(File(tmp.root, "galerie/$it"), overwrite = true)) }
        val data = Intent().apply {
            clipData = ClipData.newRawUri(null, uris[0]).apply { uris.drop(1).forEach { addItem(ClipData.Item(it)) } }
        }
        shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, data)
    }

    private fun <T> assertNotNull(value: T?, message: String): T {
        assertNotNull(message, value)
        return value!!
    }

    private fun exportPdfs() = files.exportRoot.walkTopDown().filter { it.isFile }.toList()
    private fun workFiles() = files.workDir.listFiles().orEmpty().toList()

    @Test
    fun `drei Fotos - ordnen, drehen, entfernen und rueckgaengig, PDF erstellen, teilen, speichern, Vorschau`() {
        val names = listOf("foto1_entgelt_exif6.jpg", "foto2_kontoauszug_quer.jpg", "foto3_miete_exif3.jpg")
        clickButton("Fotos hinzufügen")
        answerPicker(names)
        waitForText("3 Seiten")
        compose.onNodeWithContentDescription("Seite 2 von 3, Querformat").assertExists()

        // Reihenfolge: Querformat-Kontoauszug nach vorn
        compose.onNodeWithContentDescription("Seite 2 nach oben").performClick()
        compose.onNodeWithContentDescription("Seite 1 von 3, Querformat").assertExists()
        // Drehen: Seite 3 (hochkant) wird quer
        compose.onNodeWithContentDescription("Seite 3 drehen").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Seite 3 von 3, Querformat").assertExists()

        // Entfernen und über die Snackbar rückgängig machen
        compose.onNodeWithContentDescription("Seite 2 entfernen").performScrollTo().performClick()
        waitForText("2 Seiten")
        waitForText("Seite 2 entfernt")
        compose.onNode(hasText("Rückgängig") and hasClickAction()).performClick()
        waitForText("3 Seiten")
        assertEquals(listOf("foto2_kontoauszug_quer.jpg", "foto1_entgelt_exif6.jpg", "foto3_miete_exif3.jpg"), vm.state.value.pages.map { it.displayName })
        assertEquals(listOf(0, 0, 90), vm.state.value.pages.map { it.rotation })

        // Limit: 5 MB vorausgewählt; ungültige eigene Eingabe wird abgefangen, ohne zu exportieren
        clickButton("Weiter")
        compose.onNode(hasText("5 MB") and hasClickAction()).assertIsSelected()
        clickButton("Eigenes Limit")
        compose.onNode(hasText("Limit in MB", substring = true) and SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText))
            .performTextReplacement("1.000")
        clickButton("PDF erstellen")
        compose.onNodeWithText("Bitte eine Zahl zwischen 0,1 und 100 eingeben", substring = true).assertExists()
        assertEquals(Screen.SETTINGS, vm.state.value.screen)
        assertTrue(exportPdfs().isEmpty())
        clickButton("5 MB")
        clickButton("PDF erstellen")
        waitForText("PDF ist fertig")

        val result = vm.state.value.result as ExportResult.Success
        val file = result.file
        compose.onNodeWithText(resultLine(result.sizeBytes, result.limit, 3)).assertIsDisplayed()
        compose.onNodeWithText(keepUnitsTogether("unter 5 MB · 3 Seiten"), substring = true).assertIsDisplayed()
        assertEquals(file.length(), result.sizeBytes)
        assertTrue(result.sizeBytes <= 4_900_000)
        assertEquals("Unterlagen.pdf", file.name)
        assertEquals(3, PdfInspect.verifier.countPages(file))
        // Seitenformate folgen Reihenfolge und Drehung: quer, hoch, quer
        val sizes = PdfInspect.pageSizes(file)
        assertEquals(listOf(true, false, true), sizes.map { (w, h) -> w > h })

        // Teilen: Sharesheet mit genau dieser Datei, nur Lesezugriff
        clickButton("Teilen")
        val chooser = assertNotNull(shadowOf(activity).nextStartedActivity, "Kein Sharesheet")
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val send = assertNotNull(chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT), "Kein Teilen-Intent")
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals("application/pdf", send.type)
        assertTrue(send.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertFalse(send.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0)
        @Suppress("DEPRECATION")
        val uri = assertNotNull(send.getParcelableExtra<Uri>(Intent.EXTRA_STREAM), "Keine Datei im Intent")
        assertEquals("content", uri.scheme)
        assertEquals("${activity.packageName}.dateien", uri.authority)
        val sharedBytes = activity.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        assertArrayEquals(file.readBytes(), sharedBytes)

        // Speichern: Systemdialog „Dokument erstellen", danach Kopie + Kontrolle durch Zurücklesen
        clickButton("Speichern")
        val create = assertNotNull(shadowOf(activity).nextStartedActivityForResult, "Kein Speichern-Dialog")
        assertEquals(Intent.ACTION_CREATE_DOCUMENT, create.intent.action)
        assertEquals("application/pdf", create.intent.type)
        assertEquals("Unterlagen.pdf", create.intent.getStringExtra(Intent.EXTRA_TITLE))
        val target = File(tmp.root, "gespeichert/Unterlagen.pdf").apply { parentFile!!.mkdirs() }
        val targetUri = Uri.fromFile(target)
        // Robolectric schreibt über ContentResolver nicht selbst in Dateien – Zielstrom wie ein Dokumentanbieter bereitstellen
        shadowOf(activity.contentResolver).registerOutputStreamSupplier(targetUri) { FileOutputStream(target) }
        shadowOf(activity).receiveResult(create.intent, Activity.RESULT_OK, Intent().setData(targetUri))
        compose.waitUntil(20_000) { target.length() == file.length() }
        assertArrayEquals(file.readBytes(), target.readBytes())
        waitForText("Gespeichert: Unterlagen.pdf")

        // Vorschau mit Zoom und Blättern
        compose.onNode(hasText("Vorschau öffnen") and hasClickAction() and !hasContentDescription("Vorschau öffnen")).performScrollTo().performClick()
        waitForText("Seite 1 von 3")
        compose.waitUntil(30_000) {
            compose.onAllNodes(hasContentDescription("Seite 1 von 3")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Vergrößerung 100 %").assertExists()
        compose.onNodeWithContentDescription("Vergrößern").performClick()
        compose.onNodeWithText("Vergrößerung 150 %").assertExists()
        compose.onNodeWithContentDescription("Nächste Seite").performClick()
        waitForText("Seite 2 von 3")
        compose.onNodeWithText("Vergrößerung 100 %").assertExists()
        compose.onNodeWithContentDescription("Zurück").performClick()
        waitForText("PDF ist fertig")
    }

    @Test
    fun `defekte Datei wird einzeln gemeldet, zu kleines Limit ergibt keinen gruenen Haken`() {
        clickButton("Fotos hinzufügen")
        answerPicker(listOf("foto1_entgelt_exif6.jpg", "kaputt_abgeschnitten.jpg", "foto3_miete_exif3.jpg"))
        waitForText("1 Datei nicht hinzugefügt")
        compose.onNodeWithText("kaputt_abgeschnitten.jpg").assertIsDisplayed()
        compose.onNodeWithText("Die Datei ist beschädigt oder unvollständig.").assertIsDisplayed()
        compose.onNodeWithText("Alle anderen Fotos wurden hinzugefügt.").assertIsDisplayed()
        clickButton("OK")
        waitForText("2 Seiten")

        clickButton("Weiter")
        clickButton("Eigenes Limit")
        compose.onNode(hasText("Limit in MB", substring = true) and SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText))
            .performTextReplacement("0,1")
        clickButton("PDF erstellen")
        waitForText("Erlaubt sind höchstens 0,1 MB")
        compose.onNode(hasText("Teilen")).assertDoesNotExist()
        compose.onNode(hasText("Speichern")).assertDoesNotExist()
        compose.onNode(hasText("PDF ist fertig")).assertDoesNotExist()
        assertTrue("Keine PDF darf liegen bleiben", exportPdfs().isEmpty())
        assertTrue(workFiles().isEmpty())

        val tooLarge = vm.state.value.result as ExportResult.TooLarge
        assertEquals(1, tooLarge.suggestedLimitMb)
        clickButton("Wenn das Portal mehr erlaubt: mit 1 MB erstellen")
        waitForText("PDF ist fertig")
        compose.onNodeWithText(keepUnitsTogether("unter 1 MB · 2 Seiten"), substring = true).assertIsDisplayed()
        val ok = vm.state.value.result as ExportResult.Success
        assertTrue(ok.sizeBytes <= ok.limit.targetBytes)
    }

    @Test
    fun `Abbrechen waehrend der Erstellung raeumt auf, danach klappt ein neuer Versuch`() {
        clickButton("Fotos hinzufügen")
        answerPicker(TestDataSet.bildlastig)
        waitForText("10 Seiten", timeoutMs = 120_000)
        clickButton("Weiter")
        clickButton("PDF erstellen")
        waitForText("PDF wird erstellt")
        compose.waitUntil(30_000) { workFiles().isNotEmpty() }
        clickButton("Abbrechen")
        compose.onNodeWithText("Wie groß darf die Datei höchstens sein?").assertIsDisplayed()
        compose.waitUntil(60_000) { workFiles().isEmpty() && exportPdfs().isEmpty() }
        assertEquals(null, vm.state.value.result)

        clickButton("PDF erstellen")
        waitForText("PDF ist fertig", timeoutMs = 180_000)
        compose.onNodeWithText(keepUnitsTogether("unter 5 MB · 10 Seiten"), substring = true).assertIsDisplayed()
        val ok = vm.state.value.result as ExportResult.Success
        assertEquals(listOf(ok.file), exportPdfs())
        assertTrue(workFiles().isEmpty())
    }

    @Test
    fun `keine Internet- oder Galerieberechtigung, kein Backup, Entwurf uebersteht Neustart`() {
        val info = activity.packageManager.getPackageInfo(activity.packageName, PackageManager.GET_PERMISSIONS)
        val requested = info.requestedPermissions.orEmpty().toSet()
        val forbidden = setOf(
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
        )
        assertEquals("Verbotene Berechtigungen: ${requested intersect forbidden}", emptySet<String>(), requested intersect forbidden)
        assertEquals(0, activity.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)

        clickButton("Fotos hinzufügen")
        answerPicker(listOf("foto1_entgelt_exif6.jpg", "screenshot_transparent.png"))
        waitForText("2 Seiten")
        assertTrue(files.draftDir.path.contains("no_backup"))
        compose.waitUntil(10_000) { File(files.draftDir, "entwurf.json").let { it.exists() && it.readText().contains("screenshot_transparent.png") } }

        // Neuer Prozess ≙ neuer ViewModel, der den Entwurf von der Platte lädt
        val restored = MainViewModel(activity.application)
        assertEquals(Screen.PAGES, restored.state.value.screen)
        assertEquals(listOf("foto1_entgelt_exif6.jpg", "screenshot_transparent.png"), restored.state.value.pages.map { it.displayName })
    }
}
