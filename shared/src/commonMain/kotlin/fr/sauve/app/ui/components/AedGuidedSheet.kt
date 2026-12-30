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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import fr.sauve.app.data.VictimProfile
import fr.sauve.app.engine.CprProtocol
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle

/**
 * Guidage pas-à-pas du DAE (parité Staying Alive), adapté au profil Adulte / Enfant / Nourrisson.
 * Arrête immédiatement le métronome pendant l'analyse/choc afin de ne pas contredire « Ne touchez pas ».
 */
@Composable
fun AedGuidedSheet(
    profile: VictimProfile,
    onPadsPlaced: () -> Unit,
    onBeginAnalysis: () -> Unit = {},
    onShockDelivered: () -> Unit,
    onNoShock: () -> Unit,
    onPromptResume: () -> Unit = {},
    onResumeCpr: () -> Unit,
    onDismiss: () -> Unit,
    onDismissAfterAnalysis: () -> Unit = {},
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    var step by remember { mutableIntStateOf(1) }
    val spec = CprProtocol.specFor(profile)

    val handleDismiss: () -> Unit = {
        if (step == 3) onDismissAfterAnalysis()
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = handleDismiss,
        properties = DialogProperties(dismissOnClickOutside = step != 2),
        shape = SauveControlShape,
        tonalElevation = 0.dp,
        containerColor = palette.background,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = {
            Column {
                Text(
                    text = tr("DAE · ÉTAPE $step/3", "AED · STEP $step/3"),
                    style = SauveMonoStyle,
                    color = palette.accentText,
                )
                Text(
                    text = tr("Défibrillateur", "Defibrillator"),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (step) {
                    1 -> {
                        Text(
                            text = tr("Allumez le DAE sans arrêter le massage. Suivez ses consignes vocales.", "Switch on the AED without stopping compressions. Follow its voice prompts."),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.surface)
                                .border(1.dp, palette.border, SauveControlShape)
                                .padding(10.dp),
                        ) {
                            SectionLabel(profile.label + " · " + spec.ageLabel())
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = spec.aedPadsInstruction(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.ink,
                            )
                        }
                    }
                    2 -> {
                        Text(
                            text = tr("Analyse et choc en cours.", "Analysis and shock in progress."),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.accentText,
                        )
                        Text(
                            text = tr("Massage mis en pause. Ne touchez pas la victime pendant l'analyse et avant tout choc. Écartez toute personne autour.", "Compressions paused. Do not touch the person during analysis or before any shock. Keep bystanders clear."),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    else -> {
                        Text(
                            text = tr("Reprenez les compressions immédiatement.", "Restart compressions immediately."),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.accentText,
                        )
                        Text(
                            text = tr("Ne retirez pas les électrodes. Le DAE réanalysera le rythme toutes les 2 minutes.", "Leave the pads attached. The AED will reanalyse the rhythm every 2 minutes."),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (step) {
                1 -> SauvePrimaryButton(
                    label = tr("DAE posé", "Pads placed"),
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPadsPlaced()
                        onBeginAnalysis()
                        step = 2
                    },
                )
                2 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SauveOutlineButton(
                        label = tr("Aucun choc", "No shock"),
                        onClick = {
                            onNoShock()
                            onPromptResume()
                            step = 3
                        },
                    )
                    SauvePrimaryButton(
                        label = tr("Choc donné", "Shock given"),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onShockDelivered()
                            onPromptResume()
                            step = 3
                        },
                    )
                }
                else -> SauvePrimaryButton(
                    label = tr("Masser", "Compress"),
                    onClick = {
                        onResumeCpr()
                        onDismiss()
                    },
                )
            }
        },
        dismissButton = {
            TextButton(onClick = handleDismiss) {
                Text(tr("Fermer", "Close"), color = palette.mutedInk)
            }
        },
    )
}
