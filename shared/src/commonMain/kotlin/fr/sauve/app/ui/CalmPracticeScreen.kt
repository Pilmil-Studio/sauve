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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.engine.CalmPracticeEngine
import fr.sauve.app.engine.CalmPracticeState
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.components.SauveControlShape
import fr.sauve.app.ui.components.SauveDivider
import fr.sauve.app.ui.components.SauveOutlineButton
import fr.sauve.app.ui.components.SauvePrimaryButton
import fr.sauve.app.ui.components.SauveTopBar
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle

/**
 * Révisions calmes hors ligne (~3 min), sans score, sans badge ni minuteur stressant.
 */
@Composable
fun CalmPracticeScreen(
    onBack: () -> Unit,
    onOpenTraining: () -> Unit,
    onOpenProtocol: (EmergencyProtocolId) -> Unit,
) {
    val palette = LocalSauvePalette.current
    var activeState by remember { mutableStateOf<CalmPracticeState?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        SauveTopBar(
            title = tr("Révisions", "Practice"),
            onBack = {
                if (activeState != null) activeState = null else onBack()
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val state = activeState
            if (state == null) {
                SectionLabel(tr("Entraînement pratique", "Hands-on practice"))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = tr("Rythme RCP sur coussin", "CPR rhythm on cushion"),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink,
                        )
                        Text(
                            text = tr("2 min · 110 BPM", "2 min · 110 BPM"),
                            style = SauveMonoStyle,
                            color = palette.mutedInk,
                        )
                    }
                    SauvePrimaryButton(
                        label = tr("Masser", "Practise"),
                        onClick = onOpenTraining,
                    )
                }

                SauveDivider()
                SectionLabel(tr("Scénarios calmes (3 min)", "Calm scenarios (3 min)"))

                CalmPracticeEngine.SCENARIOS.forEach { scenario ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = scenario.title(),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink,
                            )
                            Text(
                                text = scenario.durationLabel,
                                style = SauveMonoStyle,
                                color = palette.mutedInk,
                            )
                        }
                        SauveOutlineButton(
                            label = tr("Ouvrir", "Open"),
                            onClick = { activeState = CalmPracticeEngine.start(scenario) },
                        )
                    }
                    SauveDivider()
                }
            } else if (state.completed) {
                SectionLabel(tr("Fin du scénario", "Scenario complete"))
                Text(
                    text = state.scenario.title(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    modifier = Modifier.asHeading(),
                )
                Text(
                    text = tr(
                        "Vous pouvez refaire ce scénario à tout moment ou consulter la fiche complète.",
                        "You can revisit this scenario any time or review the full sheet.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.mutedInk,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SauveOutlineButton(
                        label = tr("Refaire", "Repeat"),
                        onClick = { activeState = CalmPracticeEngine.restart(state) },
                        modifier = Modifier.weight(1f),
                    )
                    state.scenario.linkedProtocol?.let { pid ->
                        SauvePrimaryButton(
                            label = tr("Fiche", "Sheet"),
                            onClick = { onOpenProtocol(pid) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (state.scenario.openTraining) {
                        SauvePrimaryButton(
                            label = tr("Masser", "Practise"),
                            onClick = onOpenTraining,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                SauveOutlineButton(
                    label = tr("Liste", "Scenarios"),
                    onClick = { activeState = null },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                val step = state.currentStep ?: return@Column
                Text(
                    text = "${state.stepIndex + 1} / ${state.scenario.steps.size} · ${state.scenario.durationLabel}",
                    style = SauveMonoStyle,
                    color = palette.accentText,
                )
                Text(
                    text = state.scenario.title(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    modifier = Modifier.asHeading(),
                )
                Text(
                    text = step.situation(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.ink,
                )
                Text(
                    text = step.question(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )

                step.choices.forEachIndexed { idx, choice ->
                    SauveOutlineButton(
                        label = choice.label(),
                        active = state.selectedChoiceIndex == idx,
                        onClick = { activeState = CalmPracticeEngine.selectChoice(state, idx) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                state.selectedChoiceIndex?.let { chosenIdx ->
                    val chosen = step.choices[chosenIdx]
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surface)
                            .border(1.dp, if (chosen.isRecommended) palette.accentText else palette.outline, SauveControlShape)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SectionLabel(
                            if (chosen.isRecommended) tr("Réflexe adapté", "Recommended step") else tr("Point d'attention", "Key reminder"),
                        )
                        Text(
                            text = chosen.feedback(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.ink,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    SauvePrimaryButton(
                        label = tr("Continuer", "Continue"),
                        onClick = { activeState = CalmPracticeEngine.next(state) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
