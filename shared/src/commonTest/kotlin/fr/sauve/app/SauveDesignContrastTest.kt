package fr.sauve.app

import androidx.compose.ui.graphics.Color
import fr.sauve.app.ui.theme.SauveDarkPalette
import fr.sauve.app.ui.theme.SauveLightPalette
import fr.sauve.app.ui.theme.SauvePalette
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertTrue

/** Vérifie WCAG 2.2 AA (4,5:1 texte, 3,0:1 contours/graphiques) en thèmes clair et sombre. */
class SauveDesignContrastTest {

    private fun channel(v: Float): Double {
        val c = v.toDouble()
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(c: Color): Double =
        0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    private fun ratio(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun assertPaletteAccessible(name: String, p: SauvePalette) {
        val textPairs = listOf(
            "ink/bg" to (p.ink to p.background),
            "ink/surface" to (p.ink to p.surface),
            "mutedInk/bg" to (p.mutedInk to p.background),
            "mutedInk/surface" to (p.mutedInk to p.surface),
            "accentText/bg" to (p.accentText to p.background),
            "accentText/surface" to (p.accentText to p.surface),
            "onAccentFill/accentFill" to (p.onAccentFill to p.accentFill),
            "onAccentText/accentText" to (p.onAccentText to p.accentText),
        )
        val failuresText = textPairs.filter { (_, pair) -> ratio(pair.first, pair.second) < 4.5 }
            .map { (label, pair) -> "$name $label=${ratio(pair.first, pair.second)}" }
        assertTrue(failuresText.isEmpty(), "Contrastes texte < 4.5:1 : $failuresText")

        val graphicPairs = listOf(
            "outline/bg" to (p.outline to p.background),
            "outline/surface" to (p.outline to p.surface),
        )
        val failuresGraphic = graphicPairs.filter { (_, pair) -> ratio(pair.first, pair.second) < 3.0 }
            .map { (label, pair) -> "$name $label=${ratio(pair.first, pair.second)}" }
        assertTrue(failuresGraphic.isEmpty(), "Contrastes graphiques < 3.0:1 : $failuresGraphic")
    }

    @Test
    fun lightPaletteMeetsWcagAA() {
        assertPaletteAccessible("light", SauveLightPalette)
    }

    @Test
    fun darkPaletteMeetsWcagAA() {
        assertPaletteAccessible("dark", SauveDarkPalette)
    }
}
