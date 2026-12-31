package fr.sauve.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.data.ExtendedProtocols
import fr.sauve.app.engine.RecoveryProtocol
import fr.sauve.app.i18n.minutesSeconds
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.LocalSauvePlatform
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
import kotlinx.coroutines.delay

enum class RecoverySubTopic {
    PLS,
    BURNS,
    STROKE_FAST,
}

@Composable
fun RecoveryScreen(
    metronome: Metronome,
    speechEngine: Speech,
    onBack: () -> Unit,
    callNumber: String = "15",
    initialLeaveOnBack: Boolean = false,
    onOpenProtocol: (EmergencyProtocolId) -> Unit = {},
) {
    val platform = LocalSauvePlatform.current
    val palette = LocalSauvePalette.current
    val speechState by speechEngine.uiState.collectAsState()
    var topic by rememberSaveable { mutableStateOf(RecoverySubTopic.PLS) }
    var leaveOnBack by rememberSaveable(initialLeaveOnBack) { mutableStateOf(initialLeaveOnBack) }

    var burnSecondsRemaining by rememberSaveable { mutableIntStateOf(RecoveryProtocol.BURN_COOLING_SECONDS) }
    var isBurnTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isBurnTimerRunning, burnSecondsRemaining) {
        if (isBurnTimerRunning && burnSecondsRemaining > 0) {
            delay(1000L)
            burnSecondsRemaining = RecoveryProtocol.tickBurnTimer(burnSecondsRemaining)
            if (burnSecondsRemaining == 0) {
                isBurnTimerRunning = false
                metronome.pulse()
                speechEngine.speak(
                    tr(
                        "Quinze minutes écoulées. Continuez si la douleur persiste.",
                        "Fifteen minutes elapsed. Keep cooling if pain persists.",
                    ),
                )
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
            title = tr("Protéger", "Protect"),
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SpeechStatusBanner(speechState)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SauveOutlineButton(
                    label = tr("PLS", "Recovery"),
                    active = topic == RecoverySubTopic.PLS,
                    onClick = {
                        topic = RecoverySubTopic.PLS
                        speechEngine.speak(tr("Position latérale de sécurité.", "Recovery position."))
                    },
                    modifier = Modifier.weight(1f),
                )
                SauveOutlineButton(
                    label = tr("Brûlures", "Burns"),
                    active = topic == RecoverySubTopic.BURNS,
                    onClick = {
                        topic = RecoverySubTopic.BURNS
                        speechEngine.speak(tr("Arrosez à l'eau tempérée 10 à 20 minutes.", "Cool under lukewarm water for 10 to 20 minutes."))
                    },
                    modifier = Modifier.weight(1f),
                )
                SauveOutlineButton(
                    label = tr("AVC", "Stroke"),
                    active = topic == RecoverySubTopic.STROKE_FAST,
                    onClick = {
                        topic = RecoverySubTopic.STROKE_FAST
                        speechEngine.speak(tr("Test AVC : Visage, Bras, Parole, Temps.", "Stroke test: Face, Arms, Speech, Time."))
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            SauveDivider()

            when (topic) {
                RecoverySubTopic.PLS -> {
                    val pls = ExtendedProtocols.byId(EmergencyProtocolId.PLS)
                    SectionLabel(pls.category())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SauveOutlineButton(
                            label = tr("PLS", "Recovery"),
                            active = !leaveOnBack,
                            onClick = { leaveOnBack = false },
                            modifier = Modifier.weight(1f),
                        )
                        SauveOutlineButton(
                            label = tr("Sur dos", "On back"),
                            active = leaveOnBack,
                            onClick = { leaveOnBack = true },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (leaveOnBack) {
                        Text(
                            text = tr("Maintien sur le dos", "Keep on their back"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.ink,
                            modifier = Modifier.asHeading(),
                        )
                        Text(
                            text = tr(
                                "Suspicion de traumatisme ou événement d'origine inconnue : ne retournez pas la victime sur le côté sauf danger vital immédiat (PSC juillet 2026, fiche 02PR04 p. 37).",
                                "Suspected trauma or event of unknown origin: do not roll the person onto their side unless in immediate danger (PSC July 2026, sheet 02PR04 p. 37).",
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.mutedInk,
                        )
                        val backSteps = listOf(
                            tr(
                                "Laissez la personne allongée sur le dos sans mobiliser la tête, le cou ni le tronc.",
                                "Leave the person lying on their back without moving the head, neck or trunk.",
                            ),
                            tr(
                                "Appelez immédiatement les secours en mode haut-parleur et suivez leurs consignes.",
                                "Call emergency services immediately on speakerphone and follow their instructions.",
                            ),
                            tr(
                                "Libérez prudemment les voies aériennes et surveillez les mouvements de la poitrine et du ventre en continu.",
                                "Keep the airway clear and watch chest and abdominal breathing continuously.",
                            ),
                            tr(
                                "Couvrez la victime. En cas de vomissement ou de régurgitation, tournez-la sur le côté en maintenant si possible l'axe tête-cou-tronc et en demandant de l'aide si nécessaire.",
                                "Cover the person. In case of vomiting or regurgitation, turn them onto their side while keeping the head, neck and trunk aligned if possible, asking for help if needed.",
                            ),
                        )
                        backSteps.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium, color = palette.ink)
                        }
                    } else {
                        Text(
                            text = pls.title(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.ink,
                            modifier = Modifier.asHeading(),
                        )
                        Text(
                            text = pls.summary(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.mutedInk,
                        )
                        GestureIllustration(
                            Gestures.RecoveryPosition,
                            tr(
                                "Schéma en 4 étapes : bras proche à angle droit, dos de l'autre main contre la joue, genou opposé relevé, victime sur le côté bouche vers le sol.",
                                "Four-step diagram: nearest arm at right angle, far hand on cheek, far knee raised, person on side with mouth facing ground.",
                            ),
                            aspectRatio = 3.2f,
                        )
                        pls.steps().forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium, color = palette.ink)
                        }
                    }
                    SauveDivider()
                    SectionLabel(tr("Précautions", "Warnings"))
                    pls.warnings().forEach { warning ->
                        Text("• $warning", style = MaterialTheme.typography.bodySmall, color = palette.mutedInk)
                    }
                    SauvePrimaryButton(
                        label = tr("Appeler $callNumber", "Call $callNumber"),
                        onClick = { platform.dial(callNumber) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                RecoverySubTopic.BURNS -> {
                    val burns = ExtendedProtocols.byId(EmergencyProtocolId.BURNS)
                    SectionLabel(tr("Refroidir 10 à 20 min", "Cool 10 to 20 min"))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surface)
                            .border(1.dp, palette.outline, SauveControlShape)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = minutesSeconds(burnSecondsRemaining.toLong()),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp,
                            color = if (isBurnTimerRunning) palette.accentText else palette.ink,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SauvePrimaryButton(
                                label = if (isBurnTimerRunning) tr("Pause", "Pause") else tr("Démarrer", "Start"),
                                onClick = { isBurnTimerRunning = !isBurnTimerRunning },
                                modifier = Modifier.weight(1f),
                            )
                            SauveOutlineButton(
                                label = tr("Effacer", "Reset"),
                                onClick = {
                                    isBurnTimerRunning = false
                                    burnSecondsRemaining = RecoveryProtocol.BURN_COOLING_SECONDS
                                },
                            )
                        }
                    }
                    burns.steps().forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium, color = palette.ink)
                    }
                    SauveDivider()
                    burns.warnings().forEach { warning ->
                        Text("- $warning", style = MaterialTheme.typography.bodyMedium, color = palette.accentText)
                    }
                }

                RecoverySubTopic.STROKE_FAST -> {
                    val stroke = ExtendedProtocols.byId(EmergencyProtocolId.STROKE_FAST)
                    SectionLabel(tr("FAST / VITE", "FAST / VITE"))
                    Text(
                        text = stroke.title(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.ink,
                        modifier = Modifier.asHeading(),
                    )
                    stroke.steps().forEach { step ->
                        Text(step, style = MaterialTheme.typography.bodyMedium, color = palette.ink)
                    }
                    SauvePrimaryButton(
                        label = tr("Appeler $callNumber", "Call $callNumber"),
                        onClick = { platform.dial(callNumber) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SauveOutlineButton(
                        label = tr("Chrono AVC", "Stroke log"),
                        onClick = { onOpenProtocol(EmergencyProtocolId.STROKE_FAST) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
