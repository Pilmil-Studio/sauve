package fr.sauve.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Tokens « Carnet de terrain × Objet-Outil » de Sauve (clair et sombre).
 * Un seul accent fonctionnel (cramoisi urgence), aucune ombre, surfaces continues.
 */
@Immutable
data class SauvePalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val ink: Color,
    val mutedInk: Color,
    val border: Color,
    val outline: Color,
    val accentFill: Color,
    val onAccentFill: Color,
    val accentText: Color,
    val onAccentText: Color,
)

val SauveLightPalette = SauvePalette(
    isDark = false,
    background = Color(0xFFF9F8F6),
    surface = Color(0xFFEFECE6),
    ink = Color(0xFF141413),
    mutedInk = Color(0xFF52504B),
    border = Color(0xFFD6D3CD),
    outline = Color(0xFF767470),
    accentFill = Color(0xFFB71C1C),
    onAccentFill = Color.White,
    accentText = Color(0xFFB71C1C),
    onAccentText = Color.White,
)

val SauveDarkPalette = SauvePalette(
    isDark = true,
    background = Color(0xFF111110),
    surface = Color(0xFF1C1B19),
    ink = Color(0xFFF2F0EB),
    mutedInk = Color(0xFFADA9A2),
    border = Color(0xFF353430),
    outline = Color(0xFF7D7B74),
    accentFill = Color(0xFFB71C1C),
    onAccentFill = Color.White,
    accentText = Color(0xFFFF6B66),
    onAccentText = Color(0xFF111110),
)

val LocalSauvePalette = staticCompositionLocalOf { SauveDarkPalette }

val SauveMonoStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 18.sp,
)

val SauveSectionLabelStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.08.em,
)

val SauveTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = SauveSectionLabelStyle,
)

private fun SauvePalette.toColorScheme() = if (isDark) {
    darkColorScheme(
        primary = accentText,
        onPrimary = onAccentText,
        primaryContainer = accentFill,
        onPrimaryContainer = onAccentFill,
        secondary = accentText,
        onSecondary = onAccentText,
        secondaryContainer = surface,
        onSecondaryContainer = ink,
        tertiary = ink,
        onTertiary = background,
        background = background,
        onBackground = ink,
        surface = background,
        onSurface = ink,
        surfaceVariant = surface,
        onSurfaceVariant = mutedInk,
        surfaceContainerLowest = background,
        surfaceContainerLow = background,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface,
        outline = outline,
        outlineVariant = border,
    )
} else {
    lightColorScheme(
        primary = accentFill,
        onPrimary = onAccentFill,
        primaryContainer = surface,
        onPrimaryContainer = accentText,
        secondary = accentFill,
        onSecondary = onAccentFill,
        secondaryContainer = surface,
        onSecondaryContainer = ink,
        tertiary = ink,
        onTertiary = background,
        background = background,
        onBackground = ink,
        surface = background,
        onSurface = ink,
        surfaceVariant = surface,
        onSurfaceVariant = mutedInk,
        surfaceContainerLowest = background,
        surfaceContainerLow = background,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface,
        outline = outline,
        outlineVariant = border,
    )
}

@Composable
fun SauveFieldTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) SauveDarkPalette else SauveLightPalette
    CompositionLocalProvider(LocalSauvePalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            typography = SauveTypography,
            content = content,
        )
    }
}
