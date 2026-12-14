package de.passtinsportal.app

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.passtinsportal.app.support.CrashHandler
import de.passtinsportal.app.support.CrashStore
import de.passtinsportal.app.support.Redactor
import de.passtinsportal.app.support.SessionLog
import de.passtinsportal.app.support.SupportContact
import de.passtinsportal.app.testing.TestApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TemporaryFolder
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * „Problem melden": Die App schickt selbst nichts. Sie öffnet die Mail-App mit einer vorbereiteten E-Mail; die
 * technischen Angaben sieht die Person vorher und kann sie abwählen. Nach einem Absturz fragt sie einmal nach.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "de-rDE-w411dp-h914dp-xxhdpi")
class SupportTest {

    @get:Rule val tmp = TemporaryFolder()

    /** Vor jedem Test: kein Fehlerbericht; für die Absturz-Tests (Name enthält „Absturz") liegt einer bereit. */
    private val crashSetup = TestRule { base, description ->
        object : Statement() {
            override fun evaluate() {
                val app = ApplicationProvider.getApplicationContext<PasstInsPortalApp>()
                listOf(app.files.draftDir, app.files.workDir, app.files.libraryRoot).forEach { dir ->
                    dir.listFiles()?.forEach { it.deleteRecursively() }
                }
                app.crashStore.clear()
                if (description.methodName.contains("Absturz")) app.crashStore.save(SAMPLE_CRASH)
                base.evaluate()
            }
        }
    }
    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule val chain: RuleChain = RuleChain.outerRule(crashSetup).around(composeRule)
    private val compose get() = composeRule
    private val activity get() = compose.activity
    private val app get() = activity.application as PasstInsPortalApp

    private fun clickButton(text: String) {
        val node = compose.onNode(hasText(text) and hasClickAction())
        try { node.performScrollTo() } catch (e: AssertionError) { }
        node.performClick()
    }

    private fun waitForText(text: String, timeoutMs: Long = 30_000) = compose.waitUntil(timeoutMs) {
        compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun gone(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isEmpty()

    /** Die zuletzt gestartete Activity muss eine vorbereitete E-Mail an den Support sein. */
    private fun sentMail(): Intent {
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull("Keine Mail-App geöffnet", intent)
        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals(Intent.ACTION_SENDTO, intent.selector?.action)
        assertEquals("mailto", intent.selector?.data?.scheme)
        assertEquals(listOf(SupportContact.address), intent.getStringArrayExtra(Intent.EXTRA_EMAIL)?.toList())
        return intent
    }

    @Test
    fun `Adresse ist richtig zusammengesetzt`() {
        assertEquals("sizeguard" + "@" + "butterweich" + "." + "media", SupportContact.address)
    }

    @Test
    fun `Redactor entfernt Adressen, Pfade und Dateinamen, Klassennamen bleiben`() {
        val raw = """
            java.io.FileNotFoundException: /data/user/0/media.butterweich.sizeguard/files/ablage/1/Lohn Juli.pdf (No such file)
            	at android.graphics.pdf.PdfRenderer.<init>(PdfRenderer.java:10)
            	at org.apache.pdfbox.Loader.loadPDF(Loader.java:42)
            Caused by: java.lang.SecurityException: Permission Denial: content://com.android.providers.media.documents/document/image%3A123
            beim Lesen von IMG_20261201_091502.jpg und Scan 3.HEIC, Rückfrage an max.mustermann@example.org
        """.trimIndent()
        val clean = Redactor.redact(raw)
        listOf("Lohn", "Juli", "IMG_2026", "image%3A123", "Scan 3.HEIC", "3.HEIC", "max.mustermann", "example.org", "/data/user").forEach {
            assertFalse("„$it“ steht noch im Text:\n$clean", clean.contains(it))
        }
        listOf("android.graphics.pdf.PdfRenderer.<init>(PdfRenderer.java:10)", "org.apache.pdfbox.Loader.loadPDF", "content://…", "[Datei]", "[E-Mail]")
            .forEach { assertTrue("„$it“ fehlt:\n$clean", clean.contains(it)) }
    }

    @Test
    fun `Protokoll behaelt nur die letzten Schritte, mit Zeit seit dem Start`() {
        var now = 1_000L
        val log = SessionLog(capacity = 3) { now }
        repeat(5) { i ->
            now += 13_000
            log.add("schritt $i mit foto.jpg")
        }
        val lines = log.snapshot()
        assertEquals(3, lines.size)
        assertEquals("0:39 schritt 2 mit [Datei]", lines[0])
        assertEquals("1:05 schritt 4 mit [Datei]", lines[2])
    }

    @Test
    fun `Absturzbericht wird gespeichert und der bisherige Handler laeuft weiter`() {
        val store = CrashStore(File(tmp.root, "support"))
        val log = SessionLog().apply { add("export ok: pages=3 bytes=1000") }
        var previousCalled = false
        val handler = CrashHandler(store, { "App: Sizeguard test" }, log) { _, _ -> previousCalled = true }
        handler.uncaughtException(Thread("aufraeumen"), IllegalStateException("kaputt bei content://x/y/IMG_1.jpg"))
        assertTrue(previousCalled)
        val report = store.load()!!
        listOf("App: Sizeguard test", "Thread: aufraeumen", "export ok: pages=3", "IllegalStateException", "kaputt bei content://…")
            .forEach { assertTrue("„$it“ fehlt:\n$report", report.contains(it)) }
        assertFalse(report.contains("IMG_1"))

        // Nach 30 Tagen ist er weg.
        assertNull(store.load(now = System.currentTimeMillis() + CrashStore.MAX_AGE_MS + 60_000))
        assertNull(store.load())
    }

    @Test
    fun `Handler wird nicht verkettet, wenn die App mehrmals startet`() {
        val original = Thread.getDefaultUncaughtExceptionHandler()
        try {
            val store = CrashStore(File(tmp.root, "support"))
            CrashHandler.install(store, SessionLog()) { "" }
            CrashHandler.install(store, SessionLog()) { "" }
            val installed = Thread.getDefaultUncaughtExceptionHandler() as CrashHandler
            assertFalse(installed.previous is CrashHandler)
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(original)
        }
    }

    @Test
    fun `Nach einem Absturz fragt die App und schickt den Bericht ueber die Mail-App`() {
        waitForText("Sizeguard wurde unerwartet beendet")
        clickButton("Ansehen")
        waitForText("Der Fehlerbericht vom letzten Absturz ist dabei.")
        compose.onNodeWithText("Crash report:", substring = true).assertExists()
        compose.onNodeWithText("IllegalStateException", substring = true).assertExists()
        clickButton("E-Mail schreiben")
        compose.waitForIdle()

        val mail = sentMail()
        assertTrue(mail.getStringExtra(Intent.EXTRA_SUBJECT)!!.endsWith(": Absturz"))
        val body = mail.getStringExtra(Intent.EXTRA_TEXT)!!
        listOf("Was ist passiert", "Technische Angaben (von der App eingefügt):", "App: Sizeguard", "Android:", "Crash report:", "IllegalStateException")
            .forEach { assertTrue("„$it“ fehlt:\n$body", body.contains(it)) }
        // Kein Signatur-Trenner „-- “: Manche Mail-Apps blenden alles darunter aus.
        assertTrue(body.lines().none { it == "-- " })
        // Der Bericht steht jetzt in der E-Mail und ist in der App gelöscht; zurück auf dem Startbildschirm.
        assertNull(app.crashStore.load())
        waitForText("Fotos hinzufügen")
        assertTrue(gone("unerwartet beendet"))
    }

    @Test
    fun `Absturz-Bericht verwerfen loescht ihn`() {
        waitForText("Sizeguard wurde unerwartet beendet")
        clickButton("Nicht senden")
        compose.waitForIdle()
        assertNull(app.crashStore.load())
        assertTrue(gone("unerwartet beendet"))
        assertNull(shadowOf(activity).nextStartedActivity)
    }

    @Test
    fun `Problem melden aus Info, technische Angaben abwaehlbar`() {
        clickButton("Datenschutz & Info")
        waitForText("Hilfe")
        clickButton("Problem melden")
        waitForText("Technische Angaben anhängen")
        compose.onNodeWithText("App: Sizeguard", substring = true).assertExists()
        compose.onNodeWithText("Android:", substring = true).assertExists()
        // Abwählen blendet die Angaben aus, und sie stehen dann auch nicht in der E-Mail.
        compose.onNode(hasText("Technische Angaben anhängen") and hasClickAction()).performClick()
        compose.waitForIdle()
        assertTrue(gone("App: Sizeguard"))
        clickButton("E-Mail schreiben")
        compose.waitForIdle()
        val mail = sentMail()
        assertTrue(mail.getStringExtra(Intent.EXTRA_SUBJECT)!!.endsWith(": Problem"))
        val body = mail.getStringExtra(Intent.EXTRA_TEXT)!!
        assertTrue(body.contains("Was ist passiert"))
        assertFalse(body.contains("App: Sizeguard"))
        assertFalse(body.contains("Technische Angaben"))
    }

    @Test
    fun `Ohne Mail-App zeigt die App die Adresse und kopiert sie mit den Angaben`() {
        val shadowApp = shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>())
        shadowApp.checkActivities(true)
        try {
            clickButton("Datenschutz & Info")
            waitForText("Hilfe")
            clickButton("Problem melden")
            waitForText("Technische Angaben anhängen")
            clickButton("E-Mail schreiben")
            waitForText("Keine Mail-App gefunden")
            compose.onNodeWithText(SupportContact.address).assertExists()
            clickButton("Kopieren")
            waitForText("Adresse und Angaben kopiert")
            val clip = (activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip!!
            val text = clip.getItemAt(0).text.toString()
            assertTrue(text.startsWith(SupportContact.address))
            assertTrue(text.contains("App: Sizeguard"))
        } finally {
            shadowApp.checkActivities(false)
        }
    }

    @Test
    fun `Datenschutztext nennt Problem melden`() {
        clickButton("Datenschutz & Info")
        waitForText("Hilfe")
        compose.onNodeWithText("überträgt selbst nichts", substring = true).assertExists()
        compose.onNodeWithText("Nur wenn du „Problem melden“ nutzt", substring = true).performScrollTo().assertExists()
    }

    companion object {
        val SAMPLE_CRASH = """
            App: Sizeguard 1.0.0 (3, test)
            Thread: main
            Stack trace:
            java.lang.IllegalStateException: Testabsturz
            	at de.passtinsportal.app.ui.MainViewModel.createPdf(MainViewModel.kt:1)
        """.trimIndent()
    }
}
