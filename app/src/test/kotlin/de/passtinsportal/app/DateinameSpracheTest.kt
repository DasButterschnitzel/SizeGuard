package de.passtinsportal.app

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.passtinsportal.app.data.Draft
import de.passtinsportal.app.data.DraftStore
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.APP_LANGUAGE_TAGS
import de.passtinsportal.app.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.xmlpull.v1.XmlPullParser

/**
 * Der vorgeschlagene Dateiname steht in der Sprache der App: „Documents" auf Englisch, „Unterlagen" auf
 * Deutsch. Ein Entwurf merkt sich seinen Namen; wurde er auf Deutsch begonnen und die App danach auf eine
 * andere Sprache umgestellt, muss der Vorschlag mitwandern. Selbst gewählte Namen bleiben.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "en-rUS-w411dp-h914dp-xxhdpi")
class DateinameSpracheTest {

    @get:Rule val compose = createEmptyComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<PasstInsPortalApp>()

    @Before
    fun leererSpeicher() {
        listOf(app.files.draftDir, app.files.workDir, app.files.libraryRoot).forEach { dir ->
            dir.listFiles()?.forEach { it.deleteRecursively() }
        }
    }

    private fun storedName(): String = DraftStore(app.files).load().fileBaseName

    private fun withApp(block: (ActivityScenario<MainActivity>, () -> MainViewModel) -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val vm = {
                lateinit var found: MainViewModel
                scenario.onActivity { found = ViewModelProvider(it, MainViewModel.Factory)[MainViewModel::class.java] }
                found
            }
            compose.waitForIdle()
            block(scenario, vm)
        }
    }

    /** Das Eingabefeld auf dem Limit-Bildschirm zeigt genau [name]. */
    private fun assertFieldShows(vm: MainViewModel, name: String) {
        compose.runOnIdle { vm.goToSettings() }
        compose.waitForIdle()
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasSetTextAction() and hasText(name)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun `auf Deutsch begonnener Entwurf heisst auf Englisch Documents`() {
        DraftStore(app.files).save(Draft(fileBaseName = "Unterlagen"))
        withApp { _, vm ->
            assertEquals("Documents.pdf", vm().state.value.fileName)
            assertFieldShows(vm(), "Documents")
        }
    }

    @Test
    fun `selbst gewaehlter Name bleibt in jeder Sprache`() {
        DraftStore(app.files).save(Draft(fileBaseName = "Mietvertrag 2026"))
        withApp { _, vm ->
            assertEquals("Mietvertrag 2026.pdf", vm().state.value.fileName)
            assertFieldShows(vm(), "Mietvertrag 2026")
        }
        assertEquals("Mietvertrag 2026", storedName())
    }

    @Test
    @Config(qualifiers = "de-rDE-w411dp-h914dp-xxhdpi")
    fun `Sprache waehrend der Laufzeit gewechselt - Vorschlag wandert mit und wird gespeichert`() {
        withApp { scenario, vm ->
            assertEquals("Unterlagen.pdf", vm().state.value.fileName)
            // Wie Android → Apps → Sizeguard → Sprache: neue Konfiguration, Activity wird neu aufgebaut,
            // der ViewModel mit dem Entwurf bleibt.
            RuntimeEnvironment.setQualifiers("es-rES")
            scenario.recreate()
            compose.waitForIdle()
            assertEquals("Documentos.pdf", vm().state.value.fileName)
            assertFieldShows(vm(), "Documentos")
            compose.waitUntil(5_000) { storedName() == "Documentos" }

            // Eigener Name: bleibt beim nächsten Wechsel.
            compose.runOnIdle { vm().onFileNameChanged("Nebenkosten") }
            RuntimeEnvironment.setQualifiers("tr-rTR")
            scenario.recreate()
            compose.waitForIdle()
            assertEquals("Nebenkosten.pdf", vm().state.value.fileName)
            // „Neu beginnen" nimmt den Vorschlag der aktuellen Sprache.
            compose.runOnIdle { vm().startOver() }
            assertEquals("Belgeler.pdf", vm().state.value.fileName)
        }
    }

    @Test
    fun `Sprachliste im Code passt zu locales_config`() {
        val parser = app.resources.getXml(R.xml.locales_config)
        val declared = mutableListOf<String>()
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "locale") {
                declared += parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")
            }
        }
        assertEquals(declared.sorted(), APP_LANGUAGE_TAGS.sorted())
    }
}
