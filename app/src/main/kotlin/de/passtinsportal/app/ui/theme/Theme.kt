package de.passtinsportal.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Eine Akzentfarbe (Blau), sonst ruhige Neutraltöne. Erfolg: Grün, nur für das geprüfte Ergebnis. */
val Accent = Color(0xFF1D5BBF)
val SuccessGreen = Color(0xFF1E7D34)
val SuccessGreenDark = Color(0xFF7BD88F)

private val LightColors = lightColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FA),
    onPrimaryContainer = Color(0xFF0B2A5E),
    secondary = Color(0xFF4A5568),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6E9EF),
    onSecondaryContainer = Color(0xFF1B2230),
    background = Color(0xFFF8F9FB),
    onBackground = Color(0xFF15181D),
    surface = Color(0xFFF8F9FB),
    onSurface = Color(0xFF15181D),
    surfaceVariant = Color(0xFFE7EAF0),
    onSurfaceVariant = Color(0xFF424854),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F4F8),
    surfaceContainer = Color(0xFFECEFF4),
    surfaceContainerHigh = Color(0xFFE6E9EF),
    outline = Color(0xFF737A87),
    outlineVariant = Color(0xFFC6CBD4),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFAFC6FF),
    onPrimary = Color(0xFF0B2A5E),
    primaryContainer = Color(0xFF1F3F7A),
    onPrimaryContainer = Color(0xFFDCE6FA),
    secondary = Color(0xFFBEC6D4),
    secondaryContainer = Color(0xFF353C49),
    onSecondaryContainer = Color(0xFFDCE2EE),
    background = Color(0xFF111418),
    onBackground = Color(0xFFE3E6EB),
    surface = Color(0xFF111418),
    onSurface = Color(0xFFE3E6EB),
    surfaceVariant = Color(0xFF3A404B),
    onSurfaceVariant = Color(0xFFC3C8D2),
    surfaceContainerLowest = Color(0xFF0C0F12),
    surfaceContainerLow = Color(0xFF191C21),
    surfaceContainer = Color(0xFF1D2026),
    surfaceContainerHigh = Color(0xFF272A30),
    outline = Color(0xFF8C93A0),
    outlineVariant = Color(0xFF3A404B),
)

private val AppTypography = Typography().run {
    copy(
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.copy(fontSize = 17.sp, lineHeight = 24.sp),
        labelLarge = labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    )
}

/** Große Ergebniszahl („4,6 MB · unter 5 MB · 7 Seiten"). */
val ResultStyle = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)

@Composable
fun PasstInsPortalTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
