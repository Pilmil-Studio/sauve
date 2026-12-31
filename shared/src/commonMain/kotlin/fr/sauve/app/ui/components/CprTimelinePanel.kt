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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
 * L'effacement demande confirmation pour éviter toute perte accidentelle sous stress.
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
    var showConfirmClear by remember { mutableStateOf(false) }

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
                    onClick = { showConfirmClear = true },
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

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            shape = SauveControlShape,
            tonalElevation = 0.dp,
            containerColor = palette.background,
            titleContentColor = palette.ink,
            textContentColor = palette.ink,
            title = { Text(tr("Effacer le bilan ?", "Clear handover log?"), style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(tr("Les horaires de début RCP, pose DAE et chocs seront supprimés.", "The CPR start, AED pads and shock timestamps will be deleted."))
            },
            confirmButton = {
                SauvePrimaryButton(
                    label = tr("Effacer", "Clear"),
                    onClick = {
                        showConfirmClear = false
                        onClear()
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) {
                    Text(tr("Annuler", "Cancel"), color = palette.mutedInk)
                }
            },
        )
    }
}
