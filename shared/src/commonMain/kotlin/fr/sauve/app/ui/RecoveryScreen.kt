package fr.sauve.app.ui

import fr.sauve.app.i18n.minutesSeconds
import fr.sauve.app.platform.LocalSauvePlatform
import fr.sauve.app.i18n.tr
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.sauve.app.engine.RecoveryProtocol
import fr.sauve.app.platform.Metronome
import fr.sauve.app.platform.Speech
import fr.sauve.app.ui.theme.EmergencyRedDark
import fr.sauve.app.ui.theme.EmergencyBlue
import fr.sauve.app.ui.theme.EmergencyBlueText
import fr.sauve.app.ui.theme.EmergencyGreen
import fr.sauve.app.ui.theme.EmergencyOrange
import fr.sauve.app.ui.theme.EmergencyRed
import kotlinx.coroutines.delay

enum class RecoverySubTopic {
    PLS,
    BURNS,
    STROKE_FAST,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecoveryScreen(
    metronome: Metronome,
    speechEngine: Speech,
    onBack: () -> Unit,
) {
    val platform = LocalSauvePlatform.current
    var topic by rememberSaveable { mutableStateOf(RecoverySubTopic.PLS) }

    // Minuteur brûlure (15 minutes = 900 secondes)
    var burnSecondsRemaining by rememberSaveable { mutableIntStateOf(RecoveryProtocol.BURN_COOLING_SECONDS) }
    var isBurnTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isBurnTimerRunning, burnSecondsRemaining) {
        if (isBurnTimerRunning && burnSecondsRemaining > 0) {
            delay(1000L)
            burnSecondsRemaining--
            if (burnSecondsRemaining == 0) {
                isBurnTimerRunning = false
                metronome.pulse()
                speechEngine.speak(tr("Quinze minutes écoulées. Si la douleur persiste, continuez à arroser. Sinon, protégez la brûlure avec un linge propre.", "Fifteen minutes gone. If it still hurts, keep cooling. Otherwise, protect the burn with a clean cloth."))
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            speechEngine.stop()
        }
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(topic) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = {
                speechEngine.stop()
                onBack()
            }) {
                Text(tr("← Accueil", "← Home"), color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
            }
            Text(tr("Protéger & Surveiller", "Protect & monitor"), color = EmergencyBlueText, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.asHeading())
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Onglets du module
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterChip(
                selected = topic == RecoverySubTopic.PLS,
                onClick = {
                    topic = RecoverySubTopic.PLS
                    speechEngine.speak(tr("Position Latérale de Sécurité. La victime est inconsciente mais respire.", "Recovery position. The person is unconscious but breathing."))
                },
                label = { Text(tr("PLS (Inconscient)", "Recovery position (unconscious)"), fontSize = 12.sp) },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmergencyBlue, selectedLabelColor = Color.White),
            )
            FilterChip(
                selected = topic == RecoverySubTopic.BURNS,
                onClick = {
                    topic = RecoverySubTopic.BURNS
                    speechEngine.speak(tr("Arrosez la brûlure à l'eau courante tempérée, dix minutes au moins, idéalement vingt.", "Cool the burn under lukewarm running water for at least ten minutes, ideally twenty."))
                },
                label = { Text(tr("Brûlures", "Burns"), fontSize = 12.sp) },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmergencyBlue, selectedLabelColor = Color.White),
            )
            FilterChip(
                selected = topic == RecoverySubTopic.STROKE_FAST,
                onClick = {
                    topic = RecoverySubTopic.STROKE_FAST
                    speechEngine.speak(tr("Test rapide de l'AVC : Visage, Bras, Parole, Temps.", "Quick stroke test: Face, Arms, Speech, Time."))
                },
                label = { Text(tr("Malaise / AVC", "Feeling unwell / stroke"), fontSize = 12.sp) },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmergencyBlue, selectedLabelColor = Color.White),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (topic) {
            RecoverySubTopic.PLS -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(2.dp, EmergencyBlue),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            tr("Position Latérale de Sécurité (PLS)", "Recovery position"),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.asHeading(),
                            fontWeight = FontWeight.Bold,
                            color = EmergencyBlueText,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            tr("Pour toute personne inconsciente qui respire normalement, sans suspicion de traumatisme. Appelez le 15. Évite l'étouffement par la langue ou les vomissements.", "For anyone unconscious who is breathing normally, with no suspected injury. Call 15. Prevents choking on the tongue or on vomit."),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        GestureIllustration(
                            Gestures.RecoveryPosition,
                            tr("Schéma en 4 étapes : bras le plus proche à angle droit, dos de l'autre main contre la joue, genou opposé relevé pour faire rouler la victime vers soi, victime sur le côté la bouche vers le sol.", "Four-step diagram: nearest arm at a right angle, back of the other hand against the cheek, far knee raised to roll the person towards you, person on their side with the mouth facing the ground."),
                            aspectRatio = 3.2f,
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Étapes claires
                        PlsStepItem(tr("1. Bras en angle droit", "1. Arm at a right angle"), tr("Placez le bras le plus proche de vous à angle droit (90°) paume vers le haut.", "Place the arm nearest to you at a right angle (90°), palm up."))
                        PlsStepItem(tr("2. Main contre la joue", "2. Hand against the cheek"), tr("Amenez le dos de l'autre main contre l'oreille et la joue opposée de la victime.", "Bring the back of the other hand against the person's opposite ear and cheek."))
                        PlsStepItem(tr("3. Pivoter le genou", "3. Roll at the knee"), tr("Saisissez la jambe opposée derrière le genou et tirez doucement pour faire rouler la victime vers vous. Laissez cette jambe fléchie à angle droit pour stabiliser.", "Take the far leg behind the knee and pull gently to roll the person towards you. Leave that leg bent at a right angle to keep them stable."))
                        PlsStepItem(tr("4. Ouvrir la bouche", "4. Open the mouth"), tr("Ouvrez la bouche vers le sol, couvrez la personne et vérifiez la respiration en continu.", "Open the mouth facing the ground, cover the person and keep checking their breathing."))

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                platform.dial("15")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyBlue, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp),
                        ) {
                            Text(tr("Alerter le 15 (SAMU)", "Call 15 (Medical)"), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            RecoverySubTopic.BURNS -> {
                val mins = burnSecondsRemaining / 60
                val secs = burnSecondsRemaining % 60
                val timerStr = minutesSeconds((mins * 60 + secs).toLong())

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(2.dp, EmergencyBlue),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            tr("Refroidir à l'eau : 10 à 20 minutes", "Cool with water: 10 to 20 minutes"),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.asHeading(),
                            fontWeight = FontWeight.Bold,
                            color = EmergencyBlueText,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            tr("Arrosez à l'eau courante tempérée, à faible débit, 10 minutes au moins, idéalement 20. Continuez tant que la douleur persiste.", "Cool under lukewarm, gently running water for at least 10 minutes, ideally 20. Keep going while it still hurts."),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Compteur
                        Text(
                            timerStr,
                            fontSize = 50.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isBurnTimerRunning) EmergencyBlueText else MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { isBurnTimerRunning = !isBurnTimerRunning },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyBlue, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                        ) {
                            Text(if (isBurnTimerRunning) tr("Mettre en pause", "Pause") else tr("Démarrer les 15 minutes", "Start the 15 minutes"), fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(tr("• Ne jamais mettre de glaçons (risque de gelure).", "• Never use ice (risk of frostbite)."), color = EmergencyOrange, fontWeight = FontWeight.Bold)
                            Text(tr("• Ne mettre ni beurre, ni huile, ni dentifrice.", "• No butter, oil or toothpaste."), color = EmergencyOrange, fontWeight = FontWeight.Bold)
                            Text(tr("• Ne percez jamais les cloques.", "• Never burst blisters."), color = EmergencyOrange, fontWeight = FontWeight.Bold)
                            Text(tr("• Retirez bijoux et vêtements qui n'adhèrent pas à la peau, sans interrompre l'arrosage.", "• Remove jewellery and clothing that is not stuck to the skin, without stopping the cooling."))
                                Text(tr("• Appelez le 15 si : cloque plus grande qu'une demi-paume, peau blanche ou noire, visage, cou, mains, articulations, brûlure chimique ou électrique, ou si la victime est un enfant.", "• Call 15 if: a blister bigger than half a palm, white or black skin, face, neck, hands, joints, chemical or electrical burn, or the person is a child."), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            RecoverySubTopic.STROKE_FAST -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(2.dp, EmergencyBlue),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            tr("Signes d'un AVC (Méthode FAST)", "Signs of a stroke (FAST)"),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.asHeading(),
                            fontWeight = FontWeight.Bold,
                            color = EmergencyBlueText,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        PlsStepItem(tr("F (Visage / Face)", "F (Face)"), tr("Demandez de sourire : un côté de la bouche retombe-t-il ?", "Ask them to smile: does one side of the mouth droop?"))
                        PlsStepItem(tr("A (Bras / Arms)", "A (Arms)"), tr("Demandez de lever les deux bras : l'un retombe-t-il immédiatement ?", "Ask them to raise both arms: does one drop straight away?"))
                        PlsStepItem(tr("S (Parole / Speech)", "S (Speech)"), tr("Faites répéter une phrase simple : la parole est-elle confuse ou pâteuse ?", "Ask them to repeat a simple sentence: is their speech confused or slurred?"))
                        PlsStepItem(tr("T (Temps / Time)", "T (Time)"), tr("Si un seul signe est présent, notez l'heure exacte et appelez le 15 immédiatement, même si le signe disparaît. Autres signes : perte de vision brutale, mal de tête violent, perte d'équilibre.", "If even one sign is present, note the exact time and call 15 immediately, even if the sign fades. Other signs: sudden loss of vision, severe headache, loss of balance."))

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                platform.dial("15")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRedDark, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp),
                        ) {
                            Text(tr("Appeler le 15 (SAMU)", "Call 15 (Medical)"), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlsStepItem(title: String, desc: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
            .padding(12.dp),
    ) {
        Text(title, fontWeight = FontWeight.Bold, color = EmergencyBlueText, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
