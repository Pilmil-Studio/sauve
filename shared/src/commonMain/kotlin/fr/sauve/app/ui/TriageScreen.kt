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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.data.ExtendedProtocols
import fr.sauve.app.data.VictimProfile
import fr.sauve.app.engine.TriageEngine
import fr.sauve.app.engine.TriageOutcome
import fr.sauve.app.engine.TriageState
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.Speech
import fr.sauve.app.ui.components.SauveDivider
import fr.sauve.app.ui.components.SauveOutlineButton
import fr.sauve.app.ui.components.SauvePrimaryButton
import fr.sauve.app.ui.components.SauveTopBar
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.components.SpeechStatusBanner
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle

/**
 * Triage rapide hors ligne en 3 questions binaires maximum (conscience -> respiration -> hémorragie / étouffement).
 */
@Composable
fun TriageScreen(
    speechEngine: Speech,
    callNumber: String,
    onCall: () -> Unit,
    onBack: () -> Unit,
    onRouteCardiac: (VictimProfile) -> Unit,
    onRouteChoking: (VictimProfile) -> Unit,
    onRouteBleeding: (alsoMonitorUnconscious: Boolean) -> Unit,
    onRoutePls: () -> Unit,
    onRouteBackSurveillance: () -> Unit = onRoutePls,
    onOpenProtocol: (EmergencyProtocolId) -> Unit,
) {
    val palette = LocalSauvePalette.current
    val speechState by speechEngine.uiState.collectAsState()
    var profile by rememberSaveable { mutableStateOf(VictimProfile.ADULT) }
    var encodedAnswers by rememberSaveable { mutableStateOf("") }
    val state: TriageState = encodedAnswers
        .split(',')
        .filter { it == "1" || it == "0" }
        .fold(TriageEngine.start()) { acc, token -> TriageEngine.answer(acc, yes = token == "1") }

    val question = state.currentQuestion
    val outcome = state.outcome

    LaunchedEffect(question) {
        if (question != null) {
            speechEngine.speak(TriageEngine.questionText(question))
        }
    }

    LaunchedEffect(outcome) {
        when (outcome) {
            TriageOutcome.RouteToCardiac -> onRouteCardiac(profile)
            TriageOutcome.RouteToChoking -> onRouteChoking(profile)
            is TriageOutcome.RouteToBleeding -> onRouteBleeding(outcome.alsoMonitorUnconscious)
            TriageOutcome.RouteToPls -> onRoutePls()
            TriageOutcome.RouteToBackSurveillance -> onRouteBackSurveillance()
            TriageOutcome.ShowConsciousProtocols -> Unit
            null -> Unit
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
            title = tr("Triage", "Triage"),
            onBack = {
                if (state.history.isNotEmpty()) {
                    encodedAnswers = encodedAnswers.substringBeforeLast(',', missingDelimiterValue = "")
                } else {
                    onBack()
                }
            },
            callNumber = callNumber,
            onCall = onCall,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SpeechStatusBanner(speechState)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VictimProfile.entries.forEach { entry ->
                    val label = when (entry) {
                        VictimProfile.ADULT -> tr("Adulte", "Adult")
                        VictimProfile.CHILD -> tr("Enfant", "Child")
                        VictimProfile.INFANT -> tr("Nourrisson", "Infant")
                    }
                    SauveOutlineButton(
                        label = label,
                        active = profile == entry,
                        onClick = { profile = entry },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (question != null) {
                Text(
                    text = tr(
                        "QUESTION ${TriageEngine.stepNumber(state)} / ${TriageEngine.MAX_STEPS}",
                        "QUESTION ${TriageEngine.stepNumber(state)} / ${TriageEngine.MAX_STEPS}",
                    ),
                    style = SauveMonoStyle,
                    color = palette.accentText,
                )

                Text(
                    text = TriageEngine.questionText(question),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    modifier = Modifier.asHeading(),
                )

                TriageEngine.questionHint(question)?.let { hint ->
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.mutedInk,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SauvePrimaryButton(
                        label = tr("Non", "No"),
                        onClick = {
                            encodedAnswers = if (encodedAnswers.isEmpty()) "0" else "$encodedAnswers,0"
                        },
                        modifier = Modifier.weight(1f),
                    )
                    SauveOutlineButton(
                        label = tr("Oui", "Yes"),
                        onClick = {
                            encodedAnswers = if (encodedAnswers.isEmpty()) "1" else "$encodedAnswers,1"
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                if (state.history.isNotEmpty()) {
                    SauveOutlineButton(
                        label = tr("Précédent", "Previous"),
                        onClick = {
                            encodedAnswers = encodedAnswers.substringBeforeLast(',', missingDelimiterValue = "")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else if (outcome == TriageOutcome.ShowConsciousProtocols) {
                SectionLabel(tr("Protocoles conscients", "Conscious protocols"))
                Text(
                    text = tr("Choisir la situation", "Select situation"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    modifier = Modifier.asHeading(),
                )
                SauveDivider()
                ExtendedProtocols.ALL.filter { it.id != EmergencyProtocolId.PLS }.forEach { spec ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                Text(
                                    text = spec.category().uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mutedInk,
                                )
                                Text(
                                    text = spec.title(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.ink,
                                )
                            }
                            SauveOutlineButton(
                                label = tr("Ouvrir", "Open"),
                                onClick = { onOpenProtocol(spec.id) },
                            )
                        }
                        SauveDivider()
                    }
                }
                SauveOutlineButton(
                    label = tr("Recommencer", "Restart"),
                    onClick = { encodedAnswers = "" },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
