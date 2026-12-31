package fr.sauve.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.sauve.app.data.VictimProfile
import fr.sauve.app.engine.ChokingProfileRules
import fr.sauve.app.engine.ChokingProtocol
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.LocalSauvePlatform
import fr.sauve.app.platform.Metronome
import fr.sauve.app.platform.Speech
import fr.sauve.app.ui.components.SauveDivider
import fr.sauve.app.ui.components.SauveOutlineButton
import fr.sauve.app.ui.components.SauvePrimaryButton
import fr.sauve.app.ui.components.SauveTopBar
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.components.SpeechStatusBanner
import fr.sauve.app.ui.components.VictimProfileBar
import fr.sauve.app.ui.theme.LocalSauvePalette

enum class ChokingPhase {
    DIAGNOSIS,
    PARTIAL_OBSTRUCTION,
    BACK_BLOWS,
    ABDOMINAL_THRUSTS,
    SUCCESS_RESOLVED,
}

@Composable
fun ChokingScreen(
    metronome: Metronome,
    speechEngine: Speech,
    onBack: () -> Unit,
    onVictimUnconscious: (VictimProfile) -> Unit,
    callNumber: String = "15",
    initialProfile: VictimProfile = VictimProfile.ADULT,
) {
    val platform = LocalSauvePlatform.current
    val palette = LocalSauvePalette.current
    val speechState by speechEngine.uiState.collectAsState()

    var profile by rememberSaveable(initialProfile) { mutableStateOf(initialProfile) }
    var phase by rememberSaveable { mutableStateOf(ChokingPhase.DIAGNOSIS) }
    var currentActionCount by rememberSaveable { mutableIntStateOf(1) }

    val spec = ChokingProfileRules.specFor(profile)

    DisposableEffect(Unit) {
        onDispose { speechEngine.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        SauveTopBar(
            title = tr("Étouffement", "Choking"),
            onBack = {
                speechEngine.stop()
                onBack()
            },
            callNumber = callNumber,
            onCall = { platform.dial(callNumber) },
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
                onSelect = { profile = it },
            )

            if (ChokingProtocol.canCollapse(phase)) {
                SauvePrimaryButton(
                    label = tr("Perte de connaissance", "Unconscious"),
                    accessibilityLabel = tr("La victime perd connaissance : passer au massage cardiaque", "Person loses consciousness: start CPR"),
                    onClick = { onVictimUnconscious(profile) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            when (phase) {
                ChokingPhase.DIAGNOSIS -> {
                    LaunchedEffect(Unit) {
                        speechEngine.speak(chokingVoicePrompt(ChokingPhase.DIAGNOSIS, currentActionCount))
                    }
                    SectionLabel(tr("Évaluation", "Assessment"))
                    Text(
                        text = tr("La personne peut-elle parler, crier ou tousser fort ?", "Can the person speak, shout or cough strongly?"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.ink,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth().asHeading(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SauvePrimaryButton(
                            label = tr("Non", "No"),
                            accessibilityLabel = tr("Non, aucun son émis", "No, no sound"),
                            onClick = {
                                phase = ChokingPhase.BACK_BLOWS
                                currentActionCount = 1
                                metronome.pulse()
                            },
                            modifier = Modifier.weight(1f),
                        )
                        SauveOutlineButton(
                            label = tr("Oui", "Yes"),
                            accessibilityLabel = tr("Oui, elle tousse ou parle", "Yes, coughing or speaking"),
                            onClick = { phase = ChokingPhase.PARTIAL_OBSTRUCTION },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                ChokingPhase.PARTIAL_OBSTRUCTION -> {
                    LaunchedEffect(Unit) {
                        speechEngine.speak(chokingVoicePrompt(ChokingPhase.PARTIAL_OBSTRUCTION, currentActionCount))
                    }
                    SectionLabel(tr("Obstruction partielle", "Partial obstruction"))
                    Text(
                        text = tr("Ne donnez pas de claques dans le dos.", "Do not give back blows."),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.accentText,
                        modifier = Modifier.fillMaxWidth().asHeading(),
                    )
                    Text(
                        text = tr("Encouragez la victime à continuer de tousser et surveillez sa respiration.", "Encourage the person to keep coughing and monitor breathing."),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.ink,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SauvePrimaryButton(
                        label = tr("Objet sorti", "Cleared"),
                        onClick = { phase = ChokingPhase.SUCCESS_RESOLVED },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SauveOutlineButton(
                        label = tr("S'aggrave", "Worsening"),
                        onClick = {
                            phase = ChokingPhase.BACK_BLOWS
                            currentActionCount = 1
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                ChokingPhase.BACK_BLOWS -> {
                    LaunchedEffect(currentActionCount, profile) {
                        speechEngine.speak(chokingVoicePrompt(ChokingPhase.BACK_BLOWS, currentActionCount))
                    }
                    SectionLabel(tr("Étape 1 · 5 claques dos", "Step 1 · 5 back blows"))
                    if (profile == VictimProfile.INFANT) {
                        GestureIllustration(Gestures.ChokingInfant, tr("Schéma : nourrisson à plat ventre sur l'avant-bras, tête basse, claques entre les omoplates.", "Diagram: baby face down on forearm, head lower, back blows between shoulder blades."))
                    } else {
                        GestureIllustration(Gestures.ChokingBackBlows, tr("Schéma : personne penchée en avant soutenue au thorax, claque entre les omoplates.", "Diagram: person leaning forward supported at chest, blow between shoulder blades."))
                    }
                    Text(
                        text = "$currentActionCount / 5",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        color = palette.accentText,
                    )
                    Text(
                        text = spec.backBlowInstruction(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.ink,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SauvePrimaryButton(
                            label = if (currentActionCount < 5) tr("Suivante", "Next") else tr("Compressions", "Thrusts"),
                            onClick = {
                                metronome.pulse()
                                val (nextPhase, nextCount) = ChokingProtocol.nextAction(phase, currentActionCount)
                                phase = nextPhase
                                currentActionCount = nextCount
                            },
                            modifier = Modifier.weight(1f),
                        )
                        SauveOutlineButton(
                            label = tr("Expulsé", "Cleared"),
                            onClick = { phase = ChokingPhase.SUCCESS_RESOLVED },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    SauveDivider()
                    Text(
                        text = spec.specialNote(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                ChokingPhase.ABDOMINAL_THRUSTS -> {
                    LaunchedEffect(currentActionCount, profile) {
                        speechEngine.speak(chokingVoicePrompt(ChokingPhase.ABDOMINAL_THRUSTS, currentActionCount))
                    }
                    SectionLabel(tr("Étape 2 · ${spec.thrustTitle()}", "Step 2 · ${spec.thrustTitle()}"))
                    if (profile == VictimProfile.INFANT) {
                        GestureIllustration(Gestures.ChokingInfantChest, tr("Schéma : nourrisson sur le dos, tête basse, deux pouces encerclant le thorax sur le sternum.", "Diagram: baby on back, head lower, two thumbs encircling the chest on the breastbone."))
                    } else {
                        GestureIllustration(Gestures.ChokingHeimlich, tr("Schéma : sauveteur derrière la victime debout, poing au-dessus du nombril.", "Diagram: rescuer behind standing person, fist above navel."))
                    }
                    Text(
                        text = "$currentActionCount / 5",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        color = palette.accentText,
                    )
                    Text(
                        text = spec.thrustInstruction(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.ink,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SauvePrimaryButton(
                            label = if (currentActionCount < 5) tr("Suivante", "Next") else tr("Claques dos", "Back blows"),
                            onClick = {
                                metronome.pulse()
                                val (nextPhase, nextCount) = ChokingProtocol.nextAction(phase, currentActionCount)
                                phase = nextPhase
                                currentActionCount = nextCount
                            },
                            modifier = Modifier.weight(1f),
                        )
                        SauveOutlineButton(
                            label = tr("Expulsé", "Cleared"),
                            onClick = { phase = ChokingPhase.SUCCESS_RESOLVED },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    SauveDivider()
                    Text(
                        text = spec.specialNote(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                ChokingPhase.SUCCESS_RESOLVED -> {
                    LaunchedEffect(Unit) {
                        speechEngine.speak(chokingVoicePrompt(ChokingPhase.SUCCESS_RESOLVED, currentActionCount))
                    }
                    SectionLabel(tr("Voies libérées", "Airway cleared"))
                    Text(
                        text = tr("Surveiller au repos", "Monitor at rest"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.ink,
                        modifier = Modifier.fillMaxWidth().asHeading(),
                    )
                    Text(
                        text = tr(
                            "Si des compressions abdominales ont été réalisées, faites examiner la personne par un médecin.",
                            "If abdominal thrusts were given, have the person examined by a doctor.",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.mutedInk,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SauvePrimaryButton(
                        label = tr("Accueil", "Home"),
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth(),
                    )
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

        val previousAction = ChokingProtocol.previousAction(phase, currentActionCount)
        val nextAction = ChokingProtocol.advanceFrom(phase, currentActionCount)
        EmergencyCommandBar(
            onPrevious = previousAction?.let { (prevPhase, prevCount) ->
                {
                    phase = prevPhase
                    currentActionCount = prevCount
                }
            },
            onRepeat = { speechEngine.speak(chokingVoicePrompt(phase, currentActionCount)) },
            onNext = nextAction?.let { (targetPhase, targetCount) ->
                {
                    if (targetPhase == ChokingPhase.BACK_BLOWS || targetPhase == ChokingPhase.ABDOMINAL_THRUSTS) {
                        metronome.pulse()
                    }
                    phase = targetPhase
                    currentActionCount = targetCount
                }
            },
            accentContainerColor = palette.accentFill,
            accentContentColor = palette.onAccentFill,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

private fun chokingVoicePrompt(phase: ChokingPhase, currentActionCount: Int): String = when (phase) {
    ChokingPhase.DIAGNOSIS -> tr("La victime peut-elle parler ou tousser ?", "Can the person speak or cough?")
    ChokingPhase.PARTIAL_OBSTRUCTION -> tr("Ne tapez pas dans le dos ! Encouragez la victime à continuer de tousser.", "Do not hit their back! Encourage them to keep coughing.")
    ChokingPhase.BACK_BLOWS -> tr("Tape $currentActionCount dans le dos", "Back blow $currentActionCount")
    ChokingPhase.ABDOMINAL_THRUSTS -> tr("Compression $currentActionCount", "Thrust $currentActionCount")
    ChokingPhase.SUCCESS_RESOLVED -> tr("Bravo. Laissez la victime se reposer et surveillez sa respiration.", "Well done. Let the person rest and keep watching their breathing.")
}
