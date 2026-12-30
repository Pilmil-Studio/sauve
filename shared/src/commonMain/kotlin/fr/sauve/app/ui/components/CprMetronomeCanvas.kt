package fr.sauve.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.sauve.app.i18n.minutesSeconds
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.theme.LocalSauvePalette

/**
 * Instrument principal du massage cardiaque dessiné en Canvas (110 BPM = 1,83 Hz, < 3 Hz WCAG).
 * Affiche le compteur, l'arc de progression du cycle (30, 15 ou relais 2 min) et répond au toucher.
 */
@Composable
fun CprMetronomeCanvas(
    isRunning: Boolean,
    isBreathingPhase: Boolean,
    compressionCount: Int,
    elapsedSeconds: Long,
    continuousMode: Boolean,
    cycleLength: Int,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    val pulseProgress = remember { Animatable(0f) }

    LaunchedEffect(compressionCount, isRunning, isBreathingPhase) {
        if (isRunning && !isBreathingPhase) {
            pulseProgress.snapTo(1f)
            pulseProgress.animateTo(0f, tween(durationMillis = 280, easing = LinearEasing))
        } else {
            pulseProgress.snapTo(0f)
        }
    }

    val displayedCount = if (continuousMode) {
        compressionCount.toString()
    } else if (compressionCount == 0) {
        "0"
    } else {
        "${(compressionCount - 1) % cycleLength + 1}"
    }

    val arcSweep = when {
        isBreathingPhase -> 360f
        continuousMode -> ((elapsedSeconds % 120L).toFloat() / 120f) * 360f
        compressionCount == 0 -> 0f
        else -> (((compressionCount - 1) % cycleLength + 1).toFloat() / cycleLength.toFloat()) * 360f
    }

    val statusText = when {
        isBreathingPhase -> tr("2 insufflations", "2 breaths")
        !isRunning && compressionCount == 0 -> tr("110 BPM", "110 BPM")
        !isRunning -> tr("En pause", "Paused")
        continuousMode -> tr("Continu", "Continuous")
        else -> tr("sur $cycleLength", "of $cycleLength")
    }

    val semanticLabel = if (isBreathingPhase) {
        tr("Phase de 2 insufflations. Appuyez pour mettre en pause.", "Two rescue breaths phase. Tap to pause.")
    } else if (isRunning) {
        tr("Métronome actif à 110 par minute, $displayedCount compressions, durée ${minutesSeconds(elapsedSeconds)}. Appuyez pour mettre en pause.", "Metronome running at 110 per minute, $displayedCount compressions, elapsed ${minutesSeconds(elapsedSeconds)}. Tap to pause.")
    } else {
        tr("Métronome prêt à 110 par minute. Appuyez pour démarrer.", "Metronome ready at 110 per minute. Tap to start.")
    }

    Box(
        modifier = modifier
            .size(216.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = semanticLabel
            }
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle()
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeThin = 2.dp.toPx()
            val strokeArc = 8.dp.toPx()
            val inset = 18.dp.toPx()
            val radius = (size.minDimension / 2f) - inset
            val center = Offset(size.width / 2f, size.height / 2f)

            // Graduations cardinales (objet-outil)
            repeat(12) { idx ->
                val angleRad = (idx * 30.0) * (kotlin.math.PI / 180.0)
                val inner = radius - 6.dp.toPx()
                val outer = radius + 2.dp.toPx()
                val start = Offset(
                    x = center.x + (kotlin.math.cos(angleRad) * inner).toFloat(),
                    y = center.y + (kotlin.math.sin(angleRad) * inner).toFloat(),
                )
                val end = Offset(
                    x = center.x + (kotlin.math.cos(angleRad) * outer).toFloat(),
                    y = center.y + (kotlin.math.sin(angleRad) * outer).toFloat(),
                )
                drawLine(
                    color = palette.border,
                    start = start,
                    end = end,
                    strokeWidth = if (idx % 3 == 0) 2.dp.toPx() else 1.dp.toPx(),
                )
            }

            // Anneau fixe de référence
            drawCircle(
                color = palette.outline,
                radius = radius,
                center = center,
                style = Stroke(width = strokeThin),
            )

            // Anneau d'impulsion discret calibré sur la cadence
            if (pulseProgress.value > 0f) {
                drawCircle(
                    color = palette.accentText.copy(alpha = 0.45f * pulseProgress.value),
                    radius = radius + (10.dp.toPx() * (1f - pulseProgress.value)),
                    center = center,
                    style = Stroke(width = 3.dp.toPx()),
                )
            }

            // Arc de progression (cycle 30/15 ou relais 2 min)
            val arcSize = Size(radius * 2f, radius * 2f)
            val arcTopLeft = Offset(center.x - radius, center.y - radius)
            drawArc(
                color = if (isRunning || isBreathingPhase) palette.accentText else palette.outline,
                startAngle = -90f,
                sweepAngle = arcSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeArc, cap = StrokeCap.Butt),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isBreathingPhase) "2" else displayedCount,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 54.sp,
                lineHeight = 56.sp,
                color = if (isRunning) palette.accentText else palette.ink,
                textAlign = TextAlign.Center,
            )
            Text(
                text = statusText.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.08.sp,
                color = palette.mutedInk,
                textAlign = TextAlign.Center,
            )
            Text(
                text = minutesSeconds(elapsedSeconds),
                style = MaterialTheme.typography.labelMedium,
                color = palette.ink,
            )
        }
    }
}
