package fr.sauve.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.theme.DarkBorder

/** Hauteur tactile minimale des commandes d'urgence fixes (en dp) : utilisable sous stress et d'une main. */
const val EMERGENCY_COMMAND_MIN_HEIGHT_DP = 56

/**
 * Zone de commandes fixes en bas d'écran (Précédent / Répéter / Suivant).
 * Reste ancrée au même endroit quelle que soit la longueur du texte ou la taille de police.
 */
@Composable
fun EmergencyCommandBar(
    onPrevious: (() -> Unit)?,
    onRepeat: () -> Unit,
    onNext: (() -> Unit)?,
    accentContainerColor: Color,
    accentContentColor: Color,
    modifier: Modifier = Modifier,
) {
    val previousEnabled = onPrevious != null
    val nextEnabled = onNext != null
    val commandPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
    val commandShape = RoundedCornerShape(4.dp)

    val haptics = LocalHapticFeedback.current
    fun withHaptic(action: (() -> Unit)?) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        action?.invoke()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { withHaptic(onPrevious) },
                enabled = previousEnabled,
                shape = commandShape,
                contentPadding = commandPadding,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                ),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (previousEnabled) MaterialTheme.colorScheme.outline else DarkBorder,
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = EMERGENCY_COMMAND_MIN_HEIGHT_DP.dp),
            ) {
                FitText(tr("Précédent", "Previous"), FontWeight.SemiBold)
            }

            val repeatDescription = tr("Répéter la consigne vocale", "Repeat voice instruction")
            OutlinedButton(
                onClick = { withHaptic(onRepeat) },
                shape = commandShape,
                contentPadding = commandPadding,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onBackground,
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = EMERGENCY_COMMAND_MIN_HEIGHT_DP.dp)
                    .semantics { contentDescription = repeatDescription },
            ) {
                FitText(tr("Répéter", "Repeat"), FontWeight.Bold)
            }

            Button(
                onClick = { withHaptic(onNext) },
                enabled = nextEnabled,
                shape = commandShape,
                contentPadding = commandPadding,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentContainerColor,
                    contentColor = accentContentColor,
                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = EMERGENCY_COMMAND_MIN_HEIGHT_DP.dp),
            ) {
                FitText(tr("Suivant", "Next"), FontWeight.Bold)
            }
        }
    }
}

/** Libellé lisible sous stress : plancher à 11 sp et deux lignes max plutôt qu'un texte minuscule. */
@Composable
internal fun FitText(text: String, fontWeight: FontWeight = FontWeight.Medium) {
    val color = LocalContentColor.current
    BasicText(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        style = TextStyle(fontWeight = fontWeight, textAlign = TextAlign.Center),
        color = { color },
        maxLines = 2,
        autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 14.sp),
    )
}
