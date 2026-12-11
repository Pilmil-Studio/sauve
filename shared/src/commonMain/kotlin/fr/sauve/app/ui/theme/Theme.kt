package fr.sauve.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import fr.sauve.app.resources.Res
import fr.sauve.app.resources.atkinson_bold
import fr.sauve.app.resources.atkinson_extrabold
import fr.sauve.app.resources.atkinson_regular
import fr.sauve.app.resources.atkinson_semibold
import org.jetbrains.compose.resources.Font

// Palette Urgence & Anti-Panique (contraste élevé, accessible sous stress)
val DarkGround = Color(0xFF0F1216)
val DarkSurface = Color(0xFF181C22)
val DarkSurfaceVariant = Color(0xFF222830)
val DarkBorder = Color(0xFF2E3642)
val LightText = Color(0xFFF2F4F7)
val MutedText = Color(0xFF98A2B3)

/** Contour des boutons et des cartes : 3:1 au moins sur les trois fonds sombres. */
val DarkOutline = Color(0xFF6B7788)

// Couleurs thématiques des 4 urgences vitales
val EmergencyRed = Color(0xFFE53935)
val EmergencyRedDark = Color(0xFFB71C1C)
val EmergencyOrange = Color(0xFFF57C00)
val EmergencyOrangeDark = Color(0xFFE65100)
val EmergencyCrimson = Color(0xFFC2185B)
val EmergencyCrimsonDark = Color(0xFF880E4F)
val EmergencyBlue = Color(0xFF1976D2)
val EmergencyBlueDark = Color(0xFF0D47A1)
val EmergencyGreen = Color(0xFF388E3C)
val EmergencyGreenDark = Color(0xFF2E7D32)

// Variantes claires pour le texte coloré sur fond sombre (4,5:1 au moins sur les trois fonds).
val EmergencyRedText = Color(0xFFFF6B66)
val EmergencyCrimsonText = Color(0xFFF06292)
val EmergencyBlueText = Color(0xFF64B5F6)
val EmergencyGreenText = Color(0xFF66BB6A)

/** Texte sur fond orange : le blanc n'y atteint que 2,7:1, le noir 7,8:1. */
val OnEmergencyOrange = Color.Black

internal val DarkColors = darkColorScheme(
    // « primary » sert aussi de couleur de texte (boutons à contour) : variante claire, texte noir dessus.
    primary = EmergencyRedText,
    onPrimary = Color.Black,
    primaryContainer = EmergencyRedDark,
    onPrimaryContainer = Color.White,
    secondary = EmergencyOrange,
    onSecondary = OnEmergencyOrange,
    secondaryContainer = EmergencyOrangeDark,
    onSecondaryContainer = OnEmergencyOrange,
    tertiary = EmergencyBlue,
    onTertiary = Color.White,
    background = DarkGround,
    onBackground = LightText,
    surface = DarkSurface,
    onSurface = LightText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedText,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceVariant,
    outline = DarkOutline,
)

private val LightColors = lightColorScheme(
    primary = EmergencyRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEBEE),
    onPrimaryContainer = EmergencyRedDark,
    secondary = EmergencyOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF3E0),
    onSecondaryContainer = EmergencyOrangeDark,
    tertiary = EmergencyBlue,
    onTertiary = Color.White,
    background = Color(0xFFFBFBFB),
    onBackground = Color(0xFF1A1C1E),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFF0F2F5),
    onSurfaceVariant = Color(0xFF495057),
    outline = Color(0xFFD0D5DD),
)

@Composable
private fun atkinsonFontFamily(): FontFamily = FontFamily(
    Font(Res.font.atkinson_regular, FontWeight.Normal),
    Font(Res.font.atkinson_semibold, FontWeight.SemiBold),
    Font(Res.font.atkinson_bold, FontWeight.Bold),
    Font(Res.font.atkinson_extrabold, FontWeight.ExtraBold),
)

private fun sauveTypography(family: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = family),
        displayMedium = base.displayMedium.copy(fontFamily = family),
        displaySmall = base.displaySmall.copy(fontFamily = family),
        headlineLarge = base.headlineLarge.copy(fontFamily = family),
        headlineMedium = base.headlineMedium.copy(fontFamily = family),
        headlineSmall = base.headlineSmall.copy(fontFamily = family),
        titleLarge = base.titleLarge.copy(fontFamily = family),
        titleMedium = base.titleMedium.copy(fontFamily = family),
        titleSmall = base.titleSmall.copy(fontFamily = family),
        bodyLarge = base.bodyLarge.copy(fontFamily = family),
        bodyMedium = base.bodyMedium.copy(fontFamily = family),
        bodySmall = base.bodySmall.copy(fontFamily = family),
        labelLarge = base.labelLarge.copy(fontFamily = family),
        labelMedium = base.labelMedium.copy(fontFamily = family),
        labelSmall = base.labelSmall.copy(fontFamily = family),
    )
}

@Composable
fun SauveTheme(
    darkTheme: Boolean = true, // Par défaut sombre pour contraste maximal & économie batterie OLED
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val family = atkinsonFontFamily()
    val typography = remember(family) { sauveTypography(family) }
    MaterialTheme(
        colorScheme = colors,
        typography = typography,
        content = content,
    )
}
