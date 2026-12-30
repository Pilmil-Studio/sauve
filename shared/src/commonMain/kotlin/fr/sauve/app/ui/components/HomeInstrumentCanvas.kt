package fr.sauve.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle
import fr.sauve.app.ui.theme.SauveSectionLabelStyle

/**
 * Instrument de référence dessiné en Canvas sur l'accueil :
 * cadence RCP 110 BPM, mode hors ligne et accès direct au triage en un appui.
 */
@Composable
fun HomeInstrumentCanvas(
    countryLabel: String,
    primaryNumber: String,
    onStartTriage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    val desc = tr(
        "Cadran de secours hors ligne, cadence 110 par minute, numéro médical $primaryNumber ($countryLabel). Appuyer pour lancer le triage en 3 questions.",
        "Offline emergency dial, 110 per minute cadence, medical number $primaryNumber ($countryLabel). Tap to start 3-question triage.",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .border(1.dp, palette.outline, SauveControlShape)
            .minimumInteractiveComponentSize()
            .heightIn(min = 84.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = desc
            }
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onStartTriage()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(modifier = Modifier.size(60.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 4.dp.toPx()

            drawCircle(
                color = palette.outline,
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )
            // Zone cible ERC 100-120 BPM représentée sobrement sur le cadran
            drawArc(
                color = palette.accentText,
                startAngle = -140f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Butt),
            )
            // Aiguille calée sur 110 BPM
            drawLine(
                color = palette.ink,
                start = center,
                end = Offset(center.x, center.y - radius + 8.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = palette.accentFill,
                radius = 3.5.dp.toPx(),
                center = center,
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = tr("HORS LIGNE · 110 BPM", "OFFLINE · 110 BPM"),
                style = SauveSectionLabelStyle,
                color = palette.accentText,
            )
            Text(
                text = tr("Que se passe-t-il ?", "What happened?"),
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = "$countryLabel · $primaryNumber",
                style = SauveMonoStyle.copy(fontWeight = FontWeight.SemiBold),
                color = palette.mutedInk,
            )
        }
    }
}
