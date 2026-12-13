package de.passtinsportal.app

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.passtinsportal.app.data.DraftPage
import de.passtinsportal.app.testing.TestApp
import de.passtinsportal.app.ui.screens.ErrorScreen
import de.passtinsportal.app.ui.screens.PagesScreen
import de.passtinsportal.app.ui.screens.ResultScreen
import de.passtinsportal.app.ui.screens.SettingsScreen
import de.passtinsportal.app.ui.screens.StartScreen
import de.passtinsportal.app.ui.screens.TooLargeScreen
import de.passtinsportal.app.ui.screens.keepUnitsTogether
import de.passtinsportal.app.ui.theme.PasstInsPortalTheme
import de.passtinsportal.core.ExportError
import de.passtinsportal.core.ExportResult
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.QualityLadder
import de.passtinsportal.core.SizeLimit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Einzelne Bildschirme: Inhalte, Bedienbarkeit, TalkBack-Aktionen, Zielgrößen. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, qualifiers = "w393dp-h852dp-xxhdpi")
class ScreensTest {

    @get:Rule val compose = createComposeRule()

    private fun page(n: Int, landscape: Boolean = false) = DraftPage(
        id = "p$n", fileName = "p$n.jpeg", displayName = "IMG_000$n.jpg", rotation = 0, format = ImageFormat.JPEG,
        uprightWidth = if (landscape) 4032 else 3024, uprightHeight = if (landscape) 3024 else 4032,
    )

    @Test
    fun `Start zeigt die Hauptaktion und den Datenschutzhinweis`() {
        var clicks = 0
        compose.setContent { PasstInsPortalTheme { StartScreen(importing = false, onAddPhotos = { clicks++ }) } }
        compose.onNodeWithText("Fotos hinzufügen").assertIsDisplayed().assertHeightIsAtLeast(56.dp).performClick()
        assertEquals(1, clicks)
        compose.onNodeWithText("Die App hat keinen Internetzugriff", substring = true).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w411dp-h1400dp-xxhdpi")
    fun `Seitenliste - hoch, runter, drehen, entfernen per Knopf und per TalkBack-Aktion`() {
        var pages by mutableStateOf(listOf(page(1), page(2, landscape = true), page(3)))
        val removed = mutableListOf<Int>()
        compose.setContent {
            PasstInsPortalTheme {
                PagesScreen(
                    pages = pages,
                    importing = false,
                    loadThumbnail = { null },
                    snackbarHostState = SnackbarHostState(),
                    onAddPhotos = {},
                    onMove = { i, d -> pages = pages.toMutableList().apply { add(i + d, removeAt(i)) } },
                    onRotate = { i -> pages = pages.mapIndexed { j, p -> if (j == i) p.copy(rotation = (p.rotation + 90) % 360) else p } },
                    onRemove = { i -> removed += i; pages = pages.filterIndexed { j, _ -> j != i } },
                    onStartOver = {},
                    onNext = {},
                )
            }
        }
        compose.onNodeWithText("3 Seiten").assertIsDisplayed()
        // Erste Seite kann nicht nach oben, letzte nicht nach unten
        compose.onNodeWithContentDescription("Seite 1 nach oben").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Seite 3 nach unten").performScrollTo().assertIsNotEnabled()
        // Berührungsfläche der kleinen Knöpfe: mindestens 48 × 48 dp (sichtbar 40 dp, Material-Standard)
        for (label in listOf("Seite 1 drehen", "Seite 1 entfernen", "Seite 2 nach oben", "Seite 2 nach unten")) {
            val touch = compose.onNodeWithContentDescription(label).fetchSemanticsNode().touchBoundsInRoot
            with(compose.density) {
                assertTrue("$label: ${touch.width.toDp()}", touch.width.toDp() >= 47.5.dp)
                assertTrue("$label: ${touch.height.toDp()}", touch.height.toDp() >= 47.5.dp)
            }
        }

        // Seite 2 (quer) nach oben
        compose.onNodeWithContentDescription("Seite 2 nach oben").performScrollTo().assertIsEnabled().performClick()
        assertEquals(listOf("p2", "p1", "p3"), pages.map { it.id })
        compose.onNodeWithContentDescription("Seite 1 von 3, Querformat").assertExists()

        // Drehen per Knopf: Seite 1 (quer) wird hochkant
        compose.onNodeWithContentDescription("Seite 1 drehen").performClick()
        assertEquals(90, pages[0].rotation)
        compose.onNodeWithContentDescription("Seite 1 von 3, Hochformat").assertExists()

        // TalkBack: benutzerdefinierte Aktionen auf der Seitenkarte
        val card = compose.onNodeWithContentDescription("Seite 2 von 3, Hochformat")
        val actions = card.fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()
        assertEquals(listOf("Seite 2 nach oben", "Seite 2 nach unten", "Seite 2 drehen", "Seite 2 entfernen"), actions.map { it.label })
        compose.runOnUiThread { actions.first { it.label == "Seite 2 nach unten" }.action() }
        assertEquals(listOf("p2", "p3", "p1"), pages.map { it.id })
        val first = compose.onNodeWithContentDescription("Seite 1 von 3, Hochformat").fetchSemanticsNode()
            .config.getOrNull(SemanticsActions.CustomActions).orEmpty().map { it.label }
        assertEquals("Erste Seite ohne 'nach oben'", listOf("Seite 1 nach unten", "Seite 1 drehen", "Seite 1 entfernen"), first)

        // Entfernen per Knopf
        compose.onNodeWithContentDescription("Seite 3 entfernen").performScrollTo().performClick()
        assertEquals(listOf(2), removed)
        compose.onNodeWithText("2 Seiten").assertIsDisplayed()
    }

    @Test
    fun `Limit - 5 MB ist vorausgewaehlt, 2 und 10 MB und eigenes Limit waehlbar`() {
        var limit by mutableStateOf(SizeLimit.DEFAULT)
        var custom by mutableStateOf(false)
        var created = 0
        compose.setContent {
            PasstInsPortalTheme {
                SettingsScreen(
                    pageCount = 7, limit = limit, customSelected = custom, customText = "", customError = false,
                    fileBaseName = "Unterlagen", onBack = {}, onPreset = { limit = SizeLimit.megabytes(it); custom = false },
                    onCustom = { custom = true }, onCustomText = {}, onFileName = {}, onCreate = { created++ },
                )
            }
        }
        compose.onNode(hasText("5 MB") and hasClickAction()).assertIsSelected()
        compose.onNode(hasText("2 MB") and hasClickAction()).assertIsNotSelected()
        compose.onNode(hasText("10 MB") and hasClickAction()).assertIsNotSelected()
        compose.onNodeWithText("7 Seiten · höchstens 5 MB").assertIsDisplayed()
        compose.onNode(hasText("Unterlagen") and SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)).assertExists()

        compose.onNode(hasText("10 MB") and hasClickAction()).performClick()
        assertEquals(10_000_000L, limit.limitBytes)
        compose.onNodeWithText("7 Seiten · höchstens 10 MB").assertIsDisplayed()

        compose.onNode(hasText("Eigenes Limit") and hasClickAction()).performClick()
        compose.onNodeWithText("Limit in MB").assertExists()
        compose.onNode(hasText("PDF erstellen") and hasClickAction()).assertHeightIsAtLeast(56.dp).performClick()
        assertEquals(1, created)
    }

    @Test
    fun `Limit - ungueltige eigene Eingabe wird verstaendlich gemeldet, Dateiname wird bereinigt angezeigt`() {
        compose.setContent {
            PasstInsPortalTheme {
                SettingsScreen(
                    pageCount = 3, limit = SizeLimit.DEFAULT, customSelected = true, customText = "1.000", customError = true,
                    fileBaseName = "Lohn/Juni: 2026", onBack = {}, onPreset = {}, onCustom = {}, onCustomText = {},
                    onFileName = {}, onCreate = {},
                )
            }
        }
        compose.onNodeWithText("Bitte eine Zahl zwischen 0,1 und 100 eingeben", substring = true).assertExists()
        compose.onNodeWithText("3 Seiten · höchstens –").assertIsDisplayed()
        compose.onNodeWithText("Wird gespeichert als: Lohn-Juni- 2026.pdf").performScrollTo().assertIsDisplayed()
    }

    private fun success(sizeBytes: Long, pages: Int, limitMb: Int, levels: List<Int> = List(pages) { 0 }) = ExportResult.Success(
        file = File("Unterlagen.pdf"), sizeBytes = sizeBytes, pageCount = pages, limit = SizeLimit.megabytes(limitMb),
        pageLevels = levels, pagePixels = List(pages) { 2250 to 3000 }, ladder = QualityLadder.DEFAULT,
    )

    @Test
    fun `Ergebnis zeigt gemessene Groesse, Limit, Seitenzahl, Teilen und Speichern`() {
        var shared = 0
        var saved = 0
        compose.setContent {
            PasstInsPortalTheme {
                ResultScreen(
                    result = success(4_612_345, 7, 5), snackbarHostState = SnackbarHostState(), loadFirstPage = { null },
                    onShare = { shared++ }, onSave = { saved++ }, onPreview = {}, onEditPages = {},
                )
            }
        }
        compose.onNodeWithText(keepUnitsTogether("4,6 MB · unter 5 MB · 7 Seiten")).assertIsDisplayed()
        compose.onNodeWithText("Genau 4.612.345 Bytes · Unterlagen.pdf").assertIsDisplayed()
        compose.onNodeWithText("Damit die Datei unter das Limit passt", substring = true).assertDoesNotExist()
        compose.onNode(hasText("Teilen") and hasClickAction()).performScrollTo().performClick()
        compose.onNode(hasText("Speichern") and hasClickAction()).performScrollTo().performClick()
        assertEquals(1, shared)
        assertEquals(1, saved)
        compose.onNodeWithText("Ob ein Portal die Datei annimmt, entscheidet das Portal.", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `Ergebnis mit starker Kompression zeigt den Pruefhinweis`() {
        compose.setContent {
            PasstInsPortalTheme {
                ResultScreen(
                    result = success(1_952_774, 10, 2, levels = listOf(6, 6, 5, 6, 6, 5, 6, 5, 6, 6)),
                    snackbarHostState = SnackbarHostState(), loadFirstPage = { null },
                    onShare = {}, onSave = {}, onPreview = {}, onEditPages = {},
                )
            }
        }
        compose.onNodeWithText(keepUnitsTogether("1,9 MB · unter 2 MB · 10 Seiten")).assertIsDisplayed()
        compose.onNodeWithText("Bitte prüfe kleine Schrift in der Vorschau.", substring = true).assertIsDisplayed()
    }

    @Test
    fun `Zu gross - kein Teilen, kein Speichern, konkrete Vorschlaege`() {
        var used = -1
        compose.setContent {
            PasstInsPortalTheme {
                TooLargeScreen(
                    ExportResult.TooLarge(
                        limit = SizeLimit.megabytes(1), minimumBytes = 1_572_733, pageCount = 10,
                        splitSuggestion = listOf(0..5, 6..9), oversizedPage = null, suggestedLimitMb = 2,
                    ),
                    onUseLimit = { used = it }, onChangeLimit = {}, onEditPages = {},
                )
            }
        }
        compose.onNodeWithText("mindestens 1,5 MB groß. Erlaubt sind höchstens 1 MB.", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Seiten 1–6 und Seiten 7–10", substring = true).assertIsDisplayed()
        compose.onNode(hasText("Teilen")).assertDoesNotExist()
        compose.onNode(hasText("Speichern")).assertDoesNotExist()
        compose.onNode(hasText("PDF ist fertig")).assertDoesNotExist()
        compose.onNode(hasText("Wenn das Portal mehr erlaubt: mit 2 MB erstellen") and hasClickAction()).performScrollTo().performClick()
        assertEquals(2, used)
    }

    @Test
    fun `Fehler - wenig Speicher wird verstaendlich gemeldet, kein Teilen`() {
        var retries = 0
        compose.setContent {
            PasstInsPortalTheme {
                ErrorScreen(ExportResult.Failed(ExportError.NotEnoughStorage(1_000_000)), onRetry = { retries++ }, onEditPages = {})
            }
        }
        compose.onNodeWithText("Auf dem Gerät ist zu wenig Speicher frei", substring = true).assertIsDisplayed()
        compose.onNode(hasText("Teilen")).assertDoesNotExist()
        compose.onNode(hasText("Erneut versuchen") and hasClickAction()).performClick()
        assertEquals(1, retries)
    }

    @Test
    @Config(fontScale = 2.0f, qualifiers = "w360dp-h640dp-xhdpi")
    fun `Grosse Systemschrift - Hauptaktionen bleiben erreichbar`() {
        compose.setContent {
            PasstInsPortalTheme {
                SettingsScreen(
                    pageCount = 7, limit = SizeLimit.DEFAULT, customSelected = false, customText = "", customError = false,
                    fileBaseName = "Unterlagen", onBack = {}, onPreset = {}, onCustom = {}, onCustomText = {},
                    onFileName = {}, onCreate = {},
                )
            }
        }
        compose.onNode(hasText("PDF erstellen") and hasClickAction()).assertIsDisplayed()
        compose.onNode(hasText("Eigenes Limit") and hasClickAction()).performScrollTo().assertIsDisplayed()
        compose.onNode(hasText("Unterlagen") and SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)).performScrollTo().assertIsDisplayed()
    }
}
