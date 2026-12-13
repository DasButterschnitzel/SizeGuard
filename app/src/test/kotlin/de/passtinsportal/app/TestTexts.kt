package de.passtinsportal.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.passtinsportal.app.ui.Texts
import java.util.Locale

/**
 * Wie die App Zahl und Einheit verbindet: mit geschütztem Leerzeichen (siehe values/strings.xml).
 * Nur für erwartete Texte in Tests.
 */
fun keepUnitsTogether(text: String): String = UNIT_AFTER_NUMBER.replace(text, "$1\u00A0$2")

private val UNIT_AFTER_NUMBER = Regex("""(\d) (MB|KB|Bytes?|Seiten?)\b""")

/** Formatierung wie in der App, Deutsch (die Robolectric-Tests laufen mit de-rDE). */
fun germanTexts(): Texts = Texts(ApplicationProvider.getApplicationContext<Context>().resources, Locale.GERMANY)
