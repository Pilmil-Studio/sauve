package fr.sauve.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.data.FirstAidData
import fr.sauve.app.i18n.tr
import fr.sauve.app.ui.components.SauveDivider
import fr.sauve.app.ui.components.SauveOutlineButton
import fr.sauve.app.ui.components.SauveTopBar
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle

@Composable
fun GuideScreen(
    onBack: () -> Unit,
    onOpenProtocol: (EmergencyProtocolId) -> Unit = {},
) {
    val palette = LocalSauvePalette.current
    var expandedTopicId by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        SauveTopBar(
            title = tr("Guide", "Guide"),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            SectionLabel(tr("Fiches hors ligne", "Offline sheets"))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = tr(
                    "Références ERC 2025 et PSC juillet 2026. Relecture par un formateur PSC ou médecin urgentiste en attente.",
                    "Based on ERC 2025 and French PSC July 2026 guidelines. Review by a certified trainer or emergency physician pending.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk,
            )
            Spacer(modifier = Modifier.height(12.dp))
            SauveDivider()

            FirstAidData.GUIDE_TOPICS.forEach { topic ->
                val isExpanded = expandedTopicId == topic.id
                val linkedProtocol = protocolIdForTopic(topic.id)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isExpanded) palette.surface else palette.background)
                        .padding(horizontal = if (isExpanded) 10.dp else 0.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clickable {
                                expandedTopicId = if (isExpanded) null else topic.id
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = topic.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentText,
                            )
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink,
                                modifier = Modifier.asHeading(),
                            )
                        }
                        Text(
                            text = if (isExpanded) tr("Fermer", "Close") else tr("Lire", "Read"),
                            style = SauveMonoStyle,
                            color = palette.mutedInk,
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = topic.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedInk,
                    )

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SectionLabel(tr("Gestes clés", "Key steps"))
                            topic.keyRules.forEachIndexed { idx, rule ->
                                Text(
                                    text = "${idx + 1}. $rule",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.ink,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            SectionLabel(tr("À éviter", "Avoid"))
                            topic.mistakesToAvoid.forEach { mistake ->
                                Text(
                                    text = "- $mistake",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.accentText,
                                )
                            }
                            linkedProtocol?.let { pid ->
                                SauveOutlineButton(
                                    label = tr("Protocole", "Protocol"),
                                    onClick = { onOpenProtocol(pid) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
                SauveDivider()
            }
        }
    }
}

private fun protocolIdForTopic(topicId: String): EmergencyProtocolId? = when (topicId) {
    "pls" -> EmergencyProtocolId.PLS
    "brulures" -> EmergencyProtocolId.BURNS
    "avc" -> EmergencyProtocolId.STROKE_FAST
    "anaphylaxie" -> EmergencyProtocolId.ANAPHYLAXIS
    "douleur_thoracique" -> EmergencyProtocolId.CHEST_PAIN
    "convulsions" -> EmergencyProtocolId.SEIZURES
    "hypothermie" -> EmergencyProtocolId.HYPOTHERMIA
    "coup_de_chaleur" -> EmergencyProtocolId.HEATSTROKE
    "intoxication" -> EmergencyProtocolId.POISONING
    "traumatismes_plaies" -> EmergencyProtocolId.WOUNDS_TRAUMA
    else -> null
}
