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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import fr.sauve.app.data.VictimProfile
import fr.sauve.app.engine.CardiacProtocol
import fr.sauve.app.engine.CprProtocol
import fr.sauve.app.engine.CprTimelineSession
import fr.sauve.app.i18n.currentTimeHHmm
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.LocalSauvePlatform
import fr.sauve.app.platform.Metronome
import fr.sauve.app.platform.Speech
import fr.sauve.app.ui.components.AedGuidedSheet
import fr.sauve.app.ui.components.CprMetronomeCanvas
import fr.sauve.app.ui.components.CprTimelinePanel
import fr.sauve.app.ui.components.SauveControlShape
import fr.sauve.app.ui.components.SauveDivider
import fr.sauve.app.ui.components.SauveOutlineButton
import fr.sauve.app.ui.components.SauvePrimaryButton
import fr.sauve.app.ui.components.SauveTopBar
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.components.SpeechStatusBanner
import fr.sauve.app.ui.components.VictimProfileBar
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle

enum class CardiacStep {
    CHECK_CONSCIOUSNESS,
    RESPONDS,
    CHECK_BREATHING,
    CALL_ALERT,
    CPR_ACTIVE,
}

@Composable
fun CardiacScreen(
    metronome: Metronome,
    speechEngine: Speech,
    onBack: () -> Unit,
    onNavigateToPls: () -> Unit,
    /** Mode entraînement : directement au massage, sans appel ni étapes de bilan. */
    training: Boolean = false,
    /** Signale au navigateur qu'un massage est en cours, pour confirmer avant de quitter. */
    onRunningChange: (Boolean) -> Unit = {},
    timeline: CprTimelineSession = remember { CprTimelineSession() },
    callNumber: String = "15",
    initialStep: CardiacStep = if (training) CardiacStep.CPR_ACTIVE else CardiacStep.CHECK_CONSCIOUSNESS,
    initialProfile: VictimProfile = VictimProfile.ADULT,
) {
    val platform = LocalSauvePlatform.current
    val palette = LocalSauvePalette.current
    val speechState by speechEngine.uiState.collectAsState()

    var step by rememberSaveable(initialStep, training) { mutableStateOf(if (training) CardiacStep.CPR_ACTIVE else initialStep) }
    var profile by rememberSaveable(initialProfile) { mutableStateOf(initialProfile) }
    var isContinuousMode by rememberSaveable { mutableStateOf(true) }
    var awaitingInitialBreaths by rememberSaveable { mutableStateOf(false) }
    var beatSoundOn by rememberSaveable { mutableStateOf(true) }
    var voiceOn by rememberSaveable { mutableStateOf(true) }
    var showDaeDialog by remember { mutableStateOf(false) }
    var showConfirmNewLog by remember { mutableStateOf(false) }

    var compressionCount by rememberSaveable { mutableIntStateOf(0) }
    var isBreathingPhase by remember { mutableStateOf(false) }
    var elapsedSeconds by rememberSaveable { mutableLongStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }

    val cycleLength = CprProtocol.cycleLength(profile)

    DisposableEffect(Unit) {
        onDispose {
            metronome.stop()
            speechEngine.stop()
            onRunningChange(false)
        }
    }

    LaunchedEffect(isRunning) { onRunningChange(isRunning) }

    LaunchedEffect(beatSoundOn) { metronome.beatSoundEnabled = beatSoundOn }
    LaunchedEffect(voiceOn) {
        speechEngine.isVoiceEnabled = voiceOn
        if (!voiceOn) speechEngine.stop()
    }

    fun callEmergency() {
        if (!training) timeline.recordCallPlaced(currentTimeHHmm(), elapsedSeconds)
        platform.dial(callNumber)
    }

    fun pauseCprForAnalysisOrUser(logPause: Boolean = true) {
        if (isRunning) {
            metronome.stop()
            isRunning = false
            if (!training && logPause) timeline.recordCprPaused(currentTimeHHmm(), elapsedSeconds)
        }
    }

    fun startCprLoop(targetProfile: VictimProfile, continuous: Boolean) {
        val targetSpec = CprProtocol.specFor(targetProfile)
        val targetCycleLength = targetSpec.cycleLength
        val baseSeconds = elapsedSeconds
        awaitingInitialBreaths = false
        isRunning = true
        var lastRelayAlertIndex = baseSeconds / CprProtocol.RELAY_INTERVAL_SECONDS
        if (!training) timeline.recordCprStartOrResume(currentTimeHHmm(), baseSeconds)
        speechEngine.speak(
            tr(
                "Massez sur la moitié inférieure du sternum au rythme du son et des vibrations.",
                "Push on the lower half of the breastbone in time with the sound and vibrations.",
            ),
        )
        metronome.start(
            bpm = CprProtocol.TARGET_BPM,
            cycleLength = targetCycleLength,
            continuous = continuous,
        ) { count, breath, totalSeconds ->
            val cumulativeSeconds = baseSeconds + totalSeconds
            compressionCount = count
            isBreathingPhase = breath
            elapsedSeconds = cumulativeSeconds

            if (breath) {
                speechEngine.speak(targetSpec.breathsVoicePrompt())
            } else if (!continuous && count % targetCycleLength == 1) {
                speechEngine.speak(tr("Reprenez le massage", "Resume compressions"))
            } else if (CprProtocol.shouldSpeakCountForCycle(count, continuous, targetCycleLength)) {
                speechEngine.speak("$count")
            }

            val relayAlertIndex = cumulativeSeconds / CprProtocol.RELAY_INTERVAL_SECONDS
            if (relayAlertIndex > lastRelayAlertIndex) {
                lastRelayAlertIndex = relayAlertIndex
                if (!training) timeline.recordRelay(currentTimeHHmm(), cumulativeSeconds)
                speechEngine.speak(
                    tr(
                        "Deux minutes écoulées : relayez-vous si possible.",
                        "Two minutes passed: swap rescuers if possible.",
                    ),
                )
            }
        }
    }

    fun toggleCpr() {
        if (isRunning) {
            speechEngine.stop()
            pauseCprForAnalysisOrUser(logPause = true)
        } else {
            startCprLoop(profile, isContinuousMode)
        }
    }

    val topTitle = if (training) tr("Entraînement RCP", "CPR practice") else tr("Arrêt cardiaque", "Cardiac arrest")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        SauveTopBar(
            title = topTitle,
            onBack = onBack,
            callNumber = if (!training) callNumber else null,
            onCall = if (!training) ({ callEmergency() }) else null,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SpeechStatusBanner(speechState)

            VictimProfileBar(
                selected = profile,
                onSelect = { newProfile ->
                    profile = newProfile
                    if (isRunning) {
                        startCprLoop(newProfile, isContinuousMode)
                    }
                },
            )

            if (training) {
                Text(
                    text = tr(
                        "Entraînement sur coussin : 110 BPM, relâchement complet entre chaque compression.",
                        "Cushion practice: 110 BPM, full recoil between compressions.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            when (step) {
                CardiacStep.CHECK_CONSCIOUSNESS -> {
                    LaunchedEffect(Unit) {
                        speechEngine.speak(cardiacVoicePrompt(CardiacStep.CHECK_CONSCIOUSNESS))
                    }
                    if (!training && timeline.events.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.surface)
                                .border(1.dp, palette.border, SauveControlShape)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = tr("Bilan précédent présent", "Previous log present"),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk,
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                            )
                            SauveOutlineButton(
                                label = tr("Nouveau bilan", "New log"),
                                onClick = { showConfirmNewLog = true },
                            )
                        }
                    }
                    EmergencyStepSection(
                        title = tr("1. Conscience", "1. Responsiveness"),
                        instruction = tr("Secouez doucement les épaules et demandez fort : « M'entendez-vous ? Serrez-moi la main. »", "Gently shake the shoulders and ask loudly: “Can you hear me? Squeeze my hand.”"),
                        primaryActionLabel = tr("Inconscient", "Unresponsive"),
                        onPrimaryAction = { step = CardiacStep.CHECK_BREATHING },
                        secondaryActionLabel = tr("Réagit", "Responds"),
                        onSecondaryAction = { step = CardiacStep.RESPONDS },
                    )
                }

                CardiacStep.RESPONDS -> {
                    LaunchedEffect(Unit) {
                        speechEngine.speak(cardiacVoicePrompt(CardiacStep.RESPONDS))
                    }
                    RespondsSection(
                        callNumber = callNumber,
                        onCall = { callEmergency() },
                        onNoLongerResponds = { step = CardiacStep.CHECK_BREATHING },
                    )
                }

                CardiacStep.CHECK_BREATHING -> {
                    val breathingSpec = CprProtocol.specFor(profile)
                    LaunchedEffect(profile) {
                        speechEngine.speak(breathingSpec.airwayOpenInstruction())
                    }
                    EmergencyStepSection(
                        title = tr("2. Respiration (10 s max)", "2. Breathing (10 s max)"),
                        instruction = breathingSpec.airwayOpenInstruction(),
                        hint = tr("Un râle bruyant ou un gasp n'est pas une respiration normale.", "Noisy gasping is not normal breathing."),
                        primaryActionLabel = tr("Ne respire pas", "Not breathing"),
                        onPrimaryAction = { step = CardiacStep.CALL_ALERT },
                        secondaryActionLabel = tr("Respire", "Breathing"),
                        onSecondaryAction = onNavigateToPls,
                    )
                }

                CardiacStep.CALL_ALERT -> {
                    val callSpec = CprProtocol.specFor(profile)
                    LaunchedEffect(profile) {
                        val extra = if (callSpec.initialBreaths > 0) " " + callSpec.initialBreathsInstruction() else ""
                        speechEngine.speak(cardiacVoicePrompt(CardiacStep.CALL_ALERT) + extra)
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionLabel(tr("Alerte immédiate", "Immediate call"))
                        Text(
                            text = tr("Appelez le $callNumber en haut-parleur sans quitter la victime.", "Call $callNumber on speakerphone without leaving the person."),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.ink,
                            modifier = Modifier.asHeading(),
                        )
                        if (callSpec.initialBreaths > 0) {
                            PediatricBreathsBanner(
                                spec = callSpec,
                                onSelectRatio = {
                                    isContinuousMode = false
                                    awaitingInitialBreaths = true
                                    step = CardiacStep.CPR_ACTIVE
                                    speechEngine.speak(callSpec.initialBreathsInstruction())
                                },
                                buttonLabel = tr("5 insufflations puis ${callSpec.cycleLength} : 2", "5 breaths then ${callSpec.cycleLength}:2"),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.surface)
                                .border(1.dp, palette.border, SauveControlShape)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(tr("- Arrêt cardiaque suspecté", "- Suspected cardiac arrest"), style = MaterialTheme.typography.bodyMedium)
                            Text(tr("- Votre adresse exacte", "- Your exact address"), style = MaterialTheme.typography.bodyMedium)
                            Text(tr("- Demandez à un témoin d'apporter un DAE", "- Ask a bystander to bring an AED"), style = MaterialTheme.typography.bodyMedium)
                        }
                        SauvePrimaryButton(
                            label = tr("Appeler $callNumber", "Call $callNumber"),
                            onClick = { callEmergency() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        SauveOutlineButton(
                            label = tr("Masser", "Start CPR"),
                            onClick = {
                                step = CardiacStep.CPR_ACTIVE
                                startCprLoop(profile, isContinuousMode)
                            },
                            accessibilityLabel = tr("Démarrer le massage cardiaque", "Start chest compressions"),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                CardiacStep.CPR_ACTIVE -> {
                    val spec = CprProtocol.specFor(profile)
                    val (gesture, gestureLabel) = when (profile) {
                        VictimProfile.ADULT -> Gestures.CprAdult to tr("Schéma : adulte allongé sur le dos, bras tendus à la verticale, deux mains superposées sur la moitié inférieure du sternum.", "Diagram: adult lying on their back, straight vertical arms, both hands stacked on the lower half of the breastbone.")
                        VictimProfile.CHILD -> Gestures.CprChild to tr("Schéma : enfant allongé sur le dos, une main sur la moitié inférieure du sternum.", "Diagram: child lying on their back, one hand on the lower half of the breastbone.")
                        VictimProfile.INFANT -> Gestures.CprInfant to tr("Schéma : nourrisson vu du dessus, compressions thoraciques sur le sternum.", "Diagram: infant seen from above, chest compressions on the breastbone.")
                    }

                    if (spec.initialBreaths > 0 && (awaitingInitialBreaths || isContinuousMode)) {
                        PediatricBreathsBanner(
                            spec = spec,
                            awaitingStart = awaitingInitialBreaths,
                            onSelectRatio = {
                                isContinuousMode = false
                                if (isRunning) {
                                    startCprLoop(profile, continuous = false)
                                } else {
                                    awaitingInitialBreaths = true
                                    speechEngine.speak(spec.initialBreathsInstruction())
                                }
                            },
                            buttonLabel = tr("Passer $cycleLength : 2", "Use $cycleLength:2"),
                        )
                    }

                    CprMetronomeCanvas(
                        isRunning = isRunning,
                        isBreathingPhase = isBreathingPhase,
                        compressionCount = compressionCount,
                        elapsedSeconds = elapsedSeconds,
                        continuousMode = isContinuousMode,
                        cycleLength = cycleLength,
                        onToggle = { toggleCpr() },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SauvePrimaryButton(
                            label = if (isRunning) tr("Pause", "Pause") else tr("Masser", "Start"),
                            onClick = { toggleCpr() },
                            modifier = Modifier.weight(1f),
                        )
                        SauveOutlineButton(
                            label = tr("DAE", "AED"),
                            onClick = { showDaeDialog = true },
                            accessibilityLabel = tr("Ouvrir le guidage DAE", "Open AED guidance"),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    val largeFont = LocalDensity.current.fontScale >= 1.4f
                    val modeLabel = if (isContinuousMode) tr("Continu", "Continuous") else "$cycleLength : 2"
                    val modeDesc = if (isContinuousMode) {
                        tr("Mode continu actif, passer en $cycleLength pour 2", "Continuous mode active, switch to $cycleLength:2")
                    } else {
                        tr("Mode $cycleLength pour 2 actif, passer en continu", "$cycleLength:2 mode active, switch to continuous")
                    }
                    val toggleMode: () -> Unit = {
                        val nextContinuous = !isContinuousMode
                        isContinuousMode = nextContinuous
                        if (isRunning) startCprLoop(profile, nextContinuous)
                    }
                    val soundText = if (beatSoundOn) tr("Son ON", "Sound ON") else tr("Son OFF", "Sound OFF")
                    val soundDesc = if (beatSoundOn) tr("Son du rythme activé", "Beat sound on") else tr("Son du rythme coupé", "Beat sound off")
                    val soundState = if (beatSoundOn) tr("activé", "on") else tr("coupé", "off")
                    val voiceText = if (voiceOn) tr("Voix ON", "Voice ON") else tr("Voix OFF", "Voice OFF")
                    val voiceDesc = if (voiceOn) tr("Voix activée", "Voice on") else tr("Voix coupée", "Voice off")
                    val voiceState = if (voiceOn) tr("activée", "on") else tr("coupée", "off")

                    if (largeFont) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SauveOutlineButton(
                                label = modeLabel,
                                active = !isContinuousMode,
                                accessibilityLabel = modeDesc,
                                onClick = toggleMode,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            AudioToggleFlatButton(
                                enabled = beatSoundOn,
                                text = soundText,
                                accessibilityLabel = soundDesc,
                                stateLabel = soundState,
                                onClick = { beatSoundOn = !beatSoundOn },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            AudioToggleFlatButton(
                                enabled = voiceOn,
                                text = voiceText,
                                accessibilityLabel = voiceDesc,
                                stateLabel = voiceState,
                                onClick = { voiceOn = !voiceOn },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SauveOutlineButton(
                                label = modeLabel,
                                active = !isContinuousMode,
                                accessibilityLabel = modeDesc,
                                onClick = toggleMode,
                                modifier = Modifier.weight(1f),
                            )
                            AudioToggleFlatButton(
                                enabled = beatSoundOn,
                                text = soundText,
                                accessibilityLabel = soundDesc,
                                stateLabel = soundState,
                                onClick = { beatSoundOn = !beatSoundOn },
                                modifier = Modifier.weight(1f),
                            )
                            AudioToggleFlatButton(
                                enabled = voiceOn,
                                text = voiceText,
                                accessibilityLabel = voiceDesc,
                                stateLabel = voiceState,
                                onClick = { voiceOn = !voiceOn },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    if (!training) {
                        CprTimelinePanel(
                            timeline = timeline,
                            elapsedSeconds = elapsedSeconds,
                            onOpenAed = { showDaeDialog = true },
                            onRecordShock = {
                                val n = timeline.recordAedShock(currentTimeHHmm(), elapsedSeconds)
                                speechEngine.speak(tr("Choc $n enregistré. Reprenez le massage.", "Shock $n recorded. Resume compressions."))
                            },
                            onClear = {
                                timeline.clear()
                                elapsedSeconds = 0L
                                compressionCount = 0
                            },
                        )
                    }

                    SauveDivider()
                    GestureIllustration(gesture, gestureLabel)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = tr("Profondeur : ${spec.depthLabel()}", "Depth: ${spec.depthLabel()}"),
                            style = SauveMonoStyle,
                            color = palette.accentText,
                        )
                        Text(
                            text = spec.handsInstruction(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.ink,
                        )
                        Text(
                            text = spec.breathsNote(),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk,
                        )
                    }
                }
            }

            Text(
                text = tr(
                    "Relecture par un formateur PSC ou médecin urgentiste en attente.",
                    "Review by a certified trainer or emergency physician pending.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        val previousStep = CardiacProtocol.previousStep(step, training, isRunning)
        val nextStep = CardiacProtocol.nextStep(step)
        EmergencyCommandBar(
            onPrevious = previousStep?.let { target -> { step = target } },
            onRepeat = { speechEngine.speak(cardiacVoicePrompt(step)) },
            onNext = nextStep?.let { target ->
                {
                    step = target
                    if (target == CardiacStep.CPR_ACTIVE && !isRunning) {
                        startCprLoop(profile, isContinuousMode)
                    }
                }
            },
            accentContainerColor = palette.accentFill,
            accentContentColor = palette.onAccentFill,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }

    if (showDaeDialog) {
        AedGuidedSheet(
            profile = profile,
            onPadsPlaced = {
                if (!training) timeline.recordAedPadsPlaced(currentTimeHHmm(), elapsedSeconds)
            },
            onBeginAnalysis = {
                pauseCprForAnalysisOrUser(logPause = true)
                speechEngine.speak(
                    tr(
                        "Ne touchez pas la victime pendant l'analyse.",
                        "Do not touch the person during analysis.",
                    ),
                )
            },
            onShockDelivered = {
                if (!training) timeline.recordAedShock(currentTimeHHmm(), elapsedSeconds)
            },
            onNoShock = {
                if (!training) timeline.recordAedNoShock(currentTimeHHmm(), elapsedSeconds)
            },
            onPromptResume = {
                speechEngine.speak(
                    tr(
                        "Reprenez le massage tout de suite.",
                        "Restart compressions straight away.",
                    ),
                )
            },
            onResumeCpr = {
                if (!isRunning) startCprLoop(profile, isContinuousMode)
            },
            onDismissAfterAnalysis = {
                speechEngine.speak(
                    tr(
                        "Reprenez le massage dès que possible.",
                        "Resume compressions as soon as possible.",
                    ),
                )
            },
            onDismiss = { showDaeDialog = false },
        )
    }

    if (showConfirmNewLog) {
        AlertDialog(
            onDismissRequest = { showConfirmNewLog = false },
            shape = SauveControlShape,
            tonalElevation = 0.dp,
            containerColor = palette.background,
            titleContentColor = palette.ink,
            textContentColor = palette.ink,
            title = { Text(tr("Nouveau bilan ?", "Start a new log?"), style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(tr("Les horaires de l'intervention précédente seront effacés.", "Timestamps from the previous intervention will be cleared."))
            },
            confirmButton = {
                SauvePrimaryButton(
                    label = tr("Effacer", "Clear"),
                    onClick = {
                        showConfirmNewLog = false
                        timeline.clear()
                        elapsedSeconds = 0L
                        compressionCount = 0
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showConfirmNewLog = false }) {
                    Text(tr("Annuler", "Cancel"), color = palette.mutedInk)
                }
            },
        )
    }
}

@Composable
private fun PediatricBreathsBanner(
    spec: fr.sauve.app.engine.CprProfileSpec,
    buttonLabel: String,
    awaitingStart: Boolean = false,
    onSelectRatio: () -> Unit,
) {
    val palette = LocalSauvePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surface)
            .border(1.dp, palette.accentText, SauveControlShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionLabel(tr("Protocole pédiatrique", "Paediatric protocol"))
        Text(
            text = spec.initialBreathsInstruction(),
            style = MaterialTheme.typography.bodySmall,
            color = palette.ink,
        )
        if (awaitingStart) {
            Text(
                text = tr(
                    "Appuyez sur Masser une fois les ${spec.initialBreaths} insufflations faites (mode ${spec.cycleLength} : 2 prêt).",
                    "Tap Start once the ${spec.initialBreaths} breaths are done (${spec.cycleLength}:2 mode ready).",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.accentText,
            )
        } else {
            SauveOutlineButton(
                label = buttonLabel,
                onClick = onSelectRatio,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AudioToggleFlatButton(
    enabled: Boolean,
    text: String,
    accessibilityLabel: String,
    stateLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SauveOutlineButton(
        label = text,
        active = enabled,
        accessibilityLabel = accessibilityLabel,
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .semantics {
                role = Role.Switch
                contentDescription = accessibilityLabel
                stateDescription = stateLabel
            },
    )
}

@Composable
private fun EmergencyStepSection(
    title: String,
    instruction: String,
    hint: String? = null,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    secondaryActionLabel: String,
    onSecondaryAction: () -> Unit,
) {
    val palette = LocalSauvePalette.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = palette.ink,
            modifier = Modifier.asHeading(),
        )
        Text(
            text = instruction,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.ink,
        )
        hint?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.accentText,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        SauvePrimaryButton(
            label = primaryActionLabel,
            onClick = onPrimaryAction,
            modifier = Modifier.fillMaxWidth(),
        )
        SauveOutlineButton(
            label = secondaryActionLabel,
            onClick = onSecondaryAction,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun RespondsSection(
    callNumber: String,
    onCall: () -> Unit,
    onNoLongerResponds: () -> Unit,
) {
    val palette = LocalSauvePalette.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionLabel(tr("Pas de massage", "No compressions"))
        Text(
            text = tr("La personne réagit", "The person responds"),
            style = MaterialTheme.typography.headlineSmall,
            color = palette.ink,
            modifier = Modifier.asHeading(),
        )
        Text(
            text = tr("Après un choc ou une chute : ne la déplacez pas. Appelez les secours.", "After a blow or fall: do not move them. Call emergency services."),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.accentText,
        )
        listOf(
            tr("1. Installez-la au repos : allongée, ou assise si gêne respiratoire.", "1. Let them rest: lying down, or sitting if breathing is difficult."),
            tr("2. Notez l'âge, l'heure de début, les antécédents et traitements.", "2. Note age, onset time, medical history and medications."),
            tr("3. En cas de signe d'alerte (douleur thoracique, visage déformé, bras faible, trouble parole/vue, gêne respiratoire), appelez le $callNumber.", "3. For any warning sign (chest pain, drooping face, weak arm, speech/vision trouble, breathing difficulty), call $callNumber."),
            tr("4. Protégez du froid ou de la chaleur et surveillez.", "4. Shield from cold or heat and keep monitoring."),
        ).forEach { rule ->
            Text(rule, style = MaterialTheme.typography.bodyMedium, color = palette.ink)
        }
        SauvePrimaryButton(
            label = tr("Appeler $callNumber", "Call $callNumber"),
            onClick = onCall,
            modifier = Modifier.fillMaxWidth(),
        )
        SauveOutlineButton(
            label = tr("Inconscient", "Unresponsive"),
            accessibilityLabel = tr("La personne ne réagit plus : vérifier la respiration", "Person no longer responds: check breathing"),
            onClick = onNoLongerResponds,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun cardiacVoicePrompt(step: CardiacStep): String = when (step) {
    CardiacStep.CHECK_CONSCIOUSNESS -> tr("Secouez doucement les épaules. Demandez : m'entendez-vous ?", "Gently shake the shoulders. Ask: can you hear me?")
    CardiacStep.RESPONDS -> tr("Après un choc ou une chute, ne la déplacez pas. Sinon, mettez-la au repos. En cas de signe inquiétant ou de doute, appelez le 15.", "After a blow or a fall, do not move them. Otherwise, let them rest. If a sign worries you, or in doubt, call 15.")
    CardiacStep.CHECK_BREATHING -> tr("Basculez prudemment la tête en arrière. Regardez si la poitrine se soulève pendant dix secondes.", "Gently tilt the head back. Look whether the chest rises for ten seconds.")
    CardiacStep.CALL_ALERT -> tr("Alertez immédiatement les secours. Demandez un défibrillateur !", "Call emergency services now. Ask for a defibrillator!")
    CardiacStep.CPR_ACTIVE -> tr("Massez sur la moitié inférieure du sternum au rythme du son et des vibrations.", "Push on the lower half of the breastbone in time with the sound and vibrations.")
}
