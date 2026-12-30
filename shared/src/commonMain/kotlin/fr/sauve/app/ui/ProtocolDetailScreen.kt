package fr.sauve.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.data.ExtendedProtocols
import fr.sauve.app.data.ProtocolTimerMode
import fr.sauve.app.i18n.currentTimeHHmm
import fr.sauve.app.i18n.minutesSeconds
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.Metronome
import fr.sauve.app.platform.Speech
import fr.sauve.app.ui.components.SauveControlShape
import fr.sauve.app.ui.components.SauveDivider
import fr.sauve.app.ui.components.SauveOutlineButton
import fr.sauve.app.ui.components.SauvePrimaryButton
import fr.sauve.app.ui.components.SauveTopBar
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.components.SpeechStatusBanner
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle
import kotlinx.coroutines.delay

/**
 * Écran interactif commun à tous les protocoles ERC 2025 / PSC juillet 2026 :
 * AVC (FAST/VITE), Anaphylaxie, Douleur thoracique, Convulsions, Hypothermie,
 * Coup de chaleur, Intoxication, Traumatismes & plaies, Brûlures et PLS.
 */
@Composable
fun ProtocolDetailScreen(
    protocolId: EmergencyProtocolId,
    metronome: Metronome,
    speechEngine: Speech,
    callNumber: String,
    onCall: () -> Unit,
    onBack: () -> Unit,
    onOpenCardiac: () -> Unit,
) {
    val palette = LocalSauvePalette.current
    val spec = remember(protocolId) { ExtendedProtocols.byId(protocolId) }
    val speechState by speechEngine.uiState.collectAsState()

    var recordedTime by rememberSaveable(protocolId) { mutableStateOf<String?>(null) }
    var doseCount by rememberSaveable(protocolId) { mutableIntStateOf(0) }
    var elapsedSeconds by rememberSaveable(protocolId) { mutableIntStateOf(0) }
    var countdownSeconds by rememberSaveable(protocolId) {
        mutableIntStateOf(
            when (spec.timerMode) {
                ProtocolTimerMode.COUNTDOWN_15MIN -> ExtendedProtocols.BURN_COOLING_SECONDS
                ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN -> ExtendedProtocols.EPINEPHRINE_SECOND_DOSE_SECONDS
                else -> 0
            },
        )
    }
    var timerRunning by remember(protocolId) { mutableStateOf(false) }

    LaunchedEffect(protocolId) {
        speechEngine.speak(spec.title() + ". " + spec.summary())
    }

    LaunchedEffect(timerRunning, spec.timerMode) {
        while (timerRunning) {
            delay(1000L)
            if (spec.timerMode == ProtocolTimerMode.STOPWATCH) {
                elapsedSeconds += 1
            } else if (countdownSeconds > 0) {
                countdownSeconds -= 1
                if (countdownSeconds == 0) {
                    timerRunning = false
                    metronome.pulse()
                    val donePrompt = when (spec.timerMode) {
                        ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN -> if (doseCount >= 2) {
                            tr(
                                "Cinq minutes écoulées depuis la seconde injection. Attendez les secours et suivez l'avis médical.",
                                "Five minutes passed since the second injection. Wait for emergency responders and follow medical advice.",
                            )
                        } else {
                            tr(
                                "Cinq minutes écoulées depuis la première injection. Suivez l'avis médical.",
                                "Five minutes passed since the first injection. Follow medical advice.",
                            )
                        }
                        else -> tr(
                            "Quinze minutes d'arrosage écoulées. Continuez si la douleur persiste.",
                            "Fifteen minutes of cooling completed. Continue if pain persists.",
                        )
                    }
                    speechEngine.speak(donePrompt)
                }
            } else {
                timerRunning = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { speechEngine.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        SauveTopBar(
            title = spec.title(),
            onBack = onBack,
            callNumber = callNumber,
            onCall = onCall,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SpeechStatusBanner(speechState)

            Text(
                text = spec.category().uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentText,
            )

            Text(
                text = spec.summary(),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.ink,
            )

            if (spec.timerMode != ProtocolTimerMode.NONE) {
                ProtocolTimerBlock(
                    mode = spec.timerMode,
                    recordedTime = recordedTime,
                    doseCount = doseCount,
                    elapsedSeconds = elapsedSeconds,
                    countdownSeconds = countdownSeconds,
                    running = timerRunning,
                    onRecordNow = {
                        recordedTime = currentTimeHHmm()
                        if (spec.timerMode == ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN) {
                            doseCount += 1
                            countdownSeconds = ExtendedProtocols.EPINEPHRINE_SECOND_DOSE_SECONDS
                            timerRunning = true
                        }
                    },
                    onToggleTimer = {
                        if (!timerRunning && recordedTime == null) recordedTime = currentTimeHHmm()
                        timerRunning = !timerRunning
                    },
                    onReset = {
                        timerRunning = false
                        elapsedSeconds = 0
                        doseCount = 0
                        recordedTime = null
                        countdownSeconds = when (spec.timerMode) {
                            ProtocolTimerMode.COUNTDOWN_15MIN -> ExtendedProtocols.BURN_COOLING_SECONDS
                            ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN -> ExtendedProtocols.EPINEPHRINE_SECOND_DOSE_SECONDS
                            else -> 0
                        }
                    },
                )
            }

            SauveDivider()
            SectionLabel(tr("Gestes à suivre", "Steps to follow"))

            spec.steps().forEachIndexed { index, step ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        style = SauveMonoStyle.copy(fontWeight = FontWeight.Bold),
                        color = palette.accentText,
                    )
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.ink,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            SauveDivider()
            SectionLabel(tr("À éviter", "Avoid"))

            spec.warnings().forEach { warning ->
                Text(
                    text = "- $warning",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.ink,
                )
            }

            SauveDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SauvePrimaryButton(
                    label = tr("Appeler $callNumber", "Call $callNumber"),
                    onClick = onCall,
                    modifier = Modifier.weight(1f),
                )
                SauveOutlineButton(
                    label = tr("Arrêt cardiaque", "Cardiac arrest"),
                    onClick = onOpenCardiac,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = tr(
                    "Référence : ${spec.sourceRef}. Relecture par un formateur PSC ou médecin urgentiste en attente.",
                    "Reference: ${spec.sourceRef}. Review by a certified trainer or emergency physician pending.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProtocolTimerBlock(
    mode: ProtocolTimerMode,
    recordedTime: String?,
    doseCount: Int,
    elapsedSeconds: Int,
    countdownSeconds: Int,
    running: Boolean,
    onRecordNow: () -> Unit,
    onToggleTimer: () -> Unit,
    onReset: () -> Unit,
) {
    val palette = LocalSauvePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surface)
            .border(1.dp, palette.outline, SauveControlShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val label = when (mode) {
            ProtocolTimerMode.ONSET_TIMESTAMP -> tr("Heure des premiers signes", "Onset timestamp")
            ProtocolTimerMode.STOPWATCH -> tr("Durée de la crise", "Elapsed duration")
            ProtocolTimerMode.COUNTDOWN_15MIN -> tr("Refroidissement 15 min", "15-min cooling timer")
            ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN -> tr("Suivi injection adrénaline", "Adrenaline injection timer")
            ProtocolTimerMode.NONE -> ""
        }
        SectionLabel(label)

        when (mode) {
            ProtocolTimerMode.ONSET_TIMESTAMP -> {
                Text(
                    text = recordedTime ?: "--:--",
                    style = SauveMonoStyle.copy(fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
                    color = palette.ink,
                )
                SauvePrimaryButton(
                    label = if (recordedTime == null) tr("Noter l'heure", "Log time") else tr("Actualiser", "Update"),
                    onClick = onRecordNow,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ProtocolTimerMode.STOPWATCH -> {
                Text(
                    text = minutesSeconds(elapsedSeconds.toLong()),
                    style = SauveMonoStyle.copy(fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
                    color = palette.ink,
                )
                recordedTime?.let {
                    Text(
                        text = tr("Début $it", "Started $it"),
                        style = SauveMonoStyle,
                        color = palette.mutedInk,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SauvePrimaryButton(
                        label = if (running) tr("Pause", "Pause") else tr("Démarrer", "Start"),
                        onClick = onToggleTimer,
                        modifier = Modifier.weight(1f),
                    )
                    SauveOutlineButton(
                        label = tr("Effacer", "Reset"),
                        onClick = onReset,
                    )
                }
            }
            ProtocolTimerMode.COUNTDOWN_15MIN,
            ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN,
            -> {
                Text(
                    text = minutesSeconds(countdownSeconds.toLong()),
                    style = SauveMonoStyle.copy(fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
                    color = if (running) palette.accentText else palette.ink,
                )
                recordedTime?.let {
                    val loggedLabel = if (mode == ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN && doseCount >= 2) {
                        tr("2 doses notées ($it) · suivez l'avis médical", "2 doses logged ($it) · follow medical advice")
                    } else if (mode == ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN && doseCount == 1) {
                        tr("Dose 1 notée à $it", "Dose 1 logged at $it")
                    } else {
                        tr("Noté à $it", "Logged at $it")
                    }
                    Text(
                        text = loggedLabel,
                        style = SauveMonoStyle,
                        color = palette.mutedInk,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val isEpi = mode == ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN
                    val canLogNextDose = isEpi && (recordedTime == null || (countdownSeconds == 0 && doseCount < 2))
                    val showPrimaryAction = !isEpi || doseCount < 2 || countdownSeconds > 0
                    if (showPrimaryAction) {
                        SauvePrimaryButton(
                            label = when {
                                running -> tr("Pause", "Pause")
                                canLogNextDose && doseCount == 0 -> tr("Noter dose", "Log dose")
                                canLogNextDose -> tr("Dose 2", "Dose 2")
                                else -> tr("Démarrer", "Start")
                            },
                            onClick = if (canLogNextDose) onRecordNow else onToggleTimer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    SauveOutlineButton(
                        label = tr("Effacer", "Reset"),
                        onClick = onReset,
                    )
                }
            }
            ProtocolTimerMode.NONE -> Unit
        }
    }
}
