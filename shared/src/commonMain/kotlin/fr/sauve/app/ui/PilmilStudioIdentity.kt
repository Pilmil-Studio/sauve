package fr.sauve.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.theme.LocalSauvePalette

/** Emblème « L'Îlot Hors-Ligne » de Pilmil Studio dessiné en vectoriel pur. */
@Composable
fun PilmilStudioMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val bgColor = if (darkTheme) Color(0xFF1C1B19) else Color(0xFFF9F8F6)
    val inkColor = if (darkTheme) Color(0xFFF2F0EB) else Color(0xFF141413)
    val accentColor = if (darkTheme) Color(0xFFFF6B66) else Color(0xFFB71C1C)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val s = w / 256f
        val center = Offset(w / 2f, w / 2f)

        drawCircle(color = bgColor, radius = 114f * s, center = center)
        drawCircle(
            color = inkColor,
            radius = 114f * s,
            center = center,
            style = Stroke(width = 10f * s),
        )
        drawArc(
            color = accentColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(62f * s, 80f * s),
            size = Size(132f * s, 132f * s),
            style = Stroke(width = 22f * s, cap = StrokeCap.Round),
        )
        drawLine(
            color = inkColor,
            start = Offset(56f * s, 176f * s),
            end = Offset(200f * s, 176f * s),
            strokeWidth = 14f * s,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = accentColor,
            radius = 20f * s,
            center = Offset(128f * s, 134f * s),
        )
    }
}

@Composable
fun PilmilLegalCard(modifier: Modifier = Modifier) {
    val palette = LocalSauvePalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .padding(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PilmilStudioMark(size = 36.dp, darkTheme = palette.isDark)
            Column {
                SectionLabel(tr("Mentions légales", "Legal notice"))
                Text(
                    text = "Pilmil Studio · France",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = tr(
                "Confidentialité : 100 % hors ligne, aucune permission réseau, aucun traceur, aucun compte.\n" +
                    "Licence : MPL-2.0.\n" +
                    "Contact : contact@pilmil.org · pilmil.org",
                "Privacy: 100% offline, no network permission, no trackers, no account.\n" +
                    "License: MPL-2.0.\n" +
                    "Contact: contact@pilmil.org · pilmil.org",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = palette.mutedInk,
        )
    }
}
