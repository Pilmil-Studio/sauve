package fr.sauve.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.sauve.app.data.VictimProfile
import fr.sauve.app.engine.CprProtocol
import fr.sauve.app.engine.SpeechStatus
import fr.sauve.app.engine.SpeechUiState
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.asHeading
import fr.sauve.app.ui.politeLiveRegion
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle
import fr.sauve.app.ui.theme.SauveSectionLabelStyle

val SauveControlShape = RoundedCornerShape(4.dp)

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSauvePalette.current
    Text(
        text = text.uppercase(),
        style = SauveSectionLabelStyle,
        color = palette.mutedInk,
        modifier = modifier.asHeading(),
    )
}

@Composable
fun SauveDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = LocalSauvePalette.current.border,
    )
}

@Composable
fun SauveTopBar(
    title: String,
    onBack: () -> Unit,
    callNumber: String? = null,
    onCall: (() -> Unit)? = null,
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    val largeFont = LocalDensity.current.fontScale >= 1.4f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background),
    ) {
        if (largeFont) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TopBarBackButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBack()
                    },
                )
                if (callNumber != null && onCall != null) {
                    TopBarCallButton(callNumber = callNumber, onCall = onCall)
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .asHeading(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                TopBarBackButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBack()
                    },
                    modifier = Modifier.align(Alignment.CenterStart),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 84.dp)
                        .asHeading(),
                )
                if (callNumber != null && onCall != null) {
                    TopBarCallButton(
                        callNumber = callNumber,
                        onCall = onCall,
                        modifier = Modifier.align(Alignment.CenterEnd),
                    )
                } else {
                    Spacer(modifier = Modifier.width(48.dp).align(Alignment.CenterEnd))
                }
            }
        }
        SauveDivider()
    }
}

@Composable
private fun TopBarBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSauvePalette.current
    TextButton(
        onClick = onClick,
        shape = SauveControlShape,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = tr("Retour", "Back"),
            style = MaterialTheme.typography.labelLarge,
            color = palette.ink,
        )
    }
}

@Composable
private fun TopBarCallButton(
    callNumber: String,
    onCall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    val callDesc = tr("Appeler le $callNumber", "Call $callNumber")
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onCall()
        },
        shape = SauveControlShape,
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.accentFill,
            contentColor = palette.onAccentFill,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .semantics { contentDescription = callDesc },
    ) {
        Text(
            text = callNumber,
            style = SauveMonoStyle.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccentFill,
        )
    }
}

@Composable
fun SauvePrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accessibilityLabel: String? = null,
    enabled: Boolean = true,
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = SauveControlShape,
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.accentFill,
            contentColor = palette.onAccentFill,
            disabledContainerColor = palette.surface,
            disabledContentColor = palette.mutedInk,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 52.dp)
            .semantics {
                if (accessibilityLabel != null) contentDescription = accessibilityLabel
            },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SauveOutlineButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    accessibilityLabel: String? = null,
    enabled: Boolean = true,
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    OutlinedButton(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = SauveControlShape,
        border = BorderStroke(
            width = if (active) 2.dp else 1.dp,
            color = if (active) palette.accentText else palette.outline,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (active) palette.surface else palette.background,
            contentColor = if (active) palette.accentText else palette.ink,
            disabledContentColor = palette.mutedInk,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .semantics {
                if (accessibilityLabel != null) contentDescription = accessibilityLabel
            },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                !enabled -> palette.mutedInk
                active -> palette.accentText
                else -> palette.ink
            },
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Sélecteur explicite Adulte / Enfant / Nourrisson avec tranche d'âge en Mono.
 * Conserve sa lisibilité à grande police (fontScale = 2.0) sans troncature.
 */
@Composable
fun VictimProfileBar(
    selected: VictimProfile,
    onSelect: (VictimProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    val largeFont = LocalDensity.current.fontScale >= 1.4f
    Column(modifier = modifier.fillMaxWidth()) {
        SectionLabel(tr("Profil victime", "Victim profile"))
        Spacer(modifier = Modifier.height(6.dp))
        if (largeFont) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VictimProfile.entries.forEach { profile ->
                    val isSelected = selected == profile
                    val spec = CprProtocol.specFor(profile)
                    val label = profileShortLabel(profile)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 52.dp)
                            .background(
                                color = if (isSelected) palette.accentFill else palette.surface,
                                shape = SauveControlShape,
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) palette.accentFill else palette.outline,
                                shape = SauveControlShape,
                            )
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(profile)
                                },
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) palette.onAccentFill else palette.ink,
                        )
                        Text(
                            text = spec.ageLabel(),
                            style = SauveMonoStyle,
                            color = if (isSelected) palette.onAccentFill else palette.mutedInk,
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VictimProfile.entries.forEach { profile ->
                    val isSelected = selected == profile
                    val spec = CprProtocol.specFor(profile)
                    val label = profileShortLabel(profile)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 52.dp)
                            .background(
                                color = if (isSelected) palette.accentFill else palette.surface,
                                shape = SauveControlShape,
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) palette.accentFill else palette.outline,
                                shape = SauveControlShape,
                            )
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(profile)
                                },
                            )
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) palette.onAccentFill else palette.ink,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = spec.ageLabel(),
                            style = SauveMonoStyle,
                            color = if (isSelected) palette.onAccentFill else palette.mutedInk,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

private fun profileShortLabel(profile: VictimProfile): String = when (profile) {
    VictimProfile.ADULT -> tr("Adulte", "Adult")
    VictimProfile.CHILD -> tr("Enfant", "Child")
    VictimProfile.INFANT -> tr("Nourrisson", "Infant")
}

/** Bandeau de repli visuel lorsque la synthèse vocale est absente, muette, lente ou coupée par un appel. */
@Composable
fun SpeechStatusBanner(
    state: SpeechUiState,
    modifier: Modifier = Modifier,
) {
    if (!state.showVisualFallback) return
    val palette = LocalSauvePalette.current
    val statusText = when (state.status) {
        SpeechStatus.UNAVAILABLE -> tr("Voix indisponible", "Voice unavailable")
        SpeechStatus.MUTED -> tr("Voix coupée", "Voice muted")
        SpeechStatus.AUDIO_FOCUS_LOST -> tr("Audio interrompu", "Audio interrupted")
        SpeechStatus.SLOW_FALLBACK -> tr("Voix en attente", "Voice loading slowly")
        SpeechStatus.INITIALIZING -> tr("Initialisation voix", "Starting voice")
        SpeechStatus.READY -> ""
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .border(1.dp, palette.outline, SauveControlShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .politeLiveRegion(),
    ) {
        Text(
            text = statusText.uppercase(),
            style = SauveSectionLabelStyle,
            color = palette.accentText,
        )
        state.lastPrompt?.let { prompt ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = prompt,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.ink,
            )
        }
    }
}
