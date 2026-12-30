package fr.sauve.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.sauve.app.engine.CprTimelineSession
import fr.sauve.app.i18n.minutesSeconds
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle

/**
 * Chronologie horodatée RCP / DAE lisible d'un coup d'œil pour la transmission aux secours (SAMU / 15 / 112).
 */
@Composable
fun CprTimelinePanel(
    timeline: CprTimelineSession,
    elapsedSeconds: Long,
    onOpenAed: () -> Unit,
    onRecordShock: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSauvePalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .border(1.dp, palette.border, SauveControlShape)
            .padding(12.dp),
    ) {
        SectionLabel(tr("Bilan secours", "Handover log"))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = timeline.handoverSummary(elapsedSeconds),
            style = SauveMonoStyle,
            color = palette.ink,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SauveOutlineButton(
                label = tr("DAE", "AED"),
                onClick = onOpenAed,
                modifier = Modifier.weight(1f),
                accessibilityLabel = tr("Ouvrir le guidage DAE", "Open AED guidance"),
            )
            SauveOutlineButton(
                label = tr("+ Choc", "+ Shock"),
                onClick = onRecordShock,
                modifier = Modifier.weight(1f),
                accessibilityLabel = tr("Enregistrer un choc DAE", "Record an AED shock"),
            )
            if (timeline.events.isNotEmpty()) {
                SauveOutlineButton(
                    label = tr("Effacer", "Clear"),
                    onClick = onClear,
                    accessibilityLabel = tr("Effacer la chronologie", "Clear timeline"),
                )
            }
        }
        if (timeline.events.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            SauveDivider()
            Spacer(modifier = Modifier.height(6.dp))
            timeline.events.asReversed().take(6).forEach { event ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = CprTimelineSession.formatEventLabel(event),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${event.timeHHmm} · ${minutesSeconds(event.elapsedSeconds)}",
                        style = SauveMonoStyle,
                        color = palette.mutedInk,
                    )
                }
            }
        }
    }
}
