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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.sauve.app.engine.BleedingProtocol
import fr.sauve.app.engine.BleedingSession
import fr.sauve.app.i18n.currentTimeHHmm
import fr.sauve.app.i18n.currentTimeMillis
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.LocalSauvePlatform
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

@Composable
fun BleedingScreen(
    speechEngine: Speech,
    session: BleedingSession,
    onBack: () -> Unit,
    callNumber: String = "15",
    alsoMonitorUnconscious: Boolean = false,
    onOpenCardiac: () -> Unit = {},
) {
    val platform = LocalSauvePlatform.current
    val palette = LocalSauvePalette.current
    val speechState by speechEngine.uiState.collectAsState()

    var now by remember { mutableLongStateOf(currentTimeMillis()) }
    var showForeignBodyDialog by remember { mutableStateOf(false) }
    var showTourniquetDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        now = currentTimeMillis()
        session.start(now, currentTimeHHmm())
        speechEngine.speak(
            tr(
                "Appuyez très fort sur la plaie avec la paume. Ne relâchez jamais.",
                "Press very hard on the wound with your palm. Never let go.",
            ),
        )
        while (true) {
            delay(1000L)
            now = currentTimeMillis()
        }
    }

    DisposableEffect(Unit) {
        onDispose { speechEngine.stop() }
    }

    val timerStr = BleedingProtocol.formatCompressionDuration(session.elapsedSeconds(now))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        SauveTopBar(
            title = tr("Hémorragie", "Severe bleeding"),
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

            if (alsoMonitorUnconscious) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface)
                        .border(1.dp, palette.accentText, SauveControlShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SectionLabel(tr("Victime inconsciente", "Unconscious victim"))
                    Text(
                        text = tr(
                            "Surveillez la respiration en continu pendant la compression. Si elle cesse ou devient anormale, commencez la RCP.",
                            "Monitor breathing continuously while holding pressure. If breathing stops or turns abnormal, start CPR.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink,
                    )
                    SauveOutlineButton(
                        label = tr("Arrêt cardiaque", "Cardiac arrest"),
                        onClick = onOpenCardiac,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            SectionLabel(tr("Compression directe", "Direct pressure"), modifier = Modifier.fillMaxWidth())

            Text(
                text = tr(
                    "Appuyez très fort avec la paume ou un linge propre sur la plaie. Ne relâchez jamais.",
                    "Press very hard with your palm or a clean cloth directly on the wound. Never let go.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.ink,
                modifier = Modifier.fillMaxWidth(),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .border(1.dp, palette.outline, SauveControlShape)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SectionLabel(tr("Temps de maintien", "Time held"))
                Text(
                    text = timerStr,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    color = palette.ink,
                )
                session.startedAtTime?.let { time ->
                    Text(
                        text = tr("Depuis $time", "Since $time"),
                        style = SauveMonoStyle,
                        color = palette.mutedInk,
                    )
                }
                session.tourniquetTime?.let { time ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tr("Garrot posé : $time", "Tourniquet at: $time"),
                        style = SauveMonoStyle.copy(fontWeight = FontWeight.Bold),
                        color = palette.accentText,
                    )
                }
            }

            SauvePrimaryButton(
                label = tr("Appeler $callNumber", "Call $callNumber"),
                onClick = { platform.dial(callNumber) },
                modifier = Modifier.fillMaxWidth(),
            )

            GestureIllustration(
                Gestures.BleedingPressure,
                tr(
                    "Schéma : une main à plat avec un linge appuie fort sur un avant-bras, flèche vers le bas.",
                    "Diagram: a flat hand with a cloth pressing hard on a forearm, arrow pointing down.",
                ),
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(tr("1. Allongez la victime pour éviter le malaise.", "1. Lay the person down to prevent shock."), style = MaterialTheme.typography.bodyMedium, color = palette.ink)
                Text(tr("2. Couvrez-la pour prévenir l'hypothermie.", "2. Cover them to prevent hypothermia."), style = MaterialTheme.typography.bodyMedium, color = palette.ink)
                Text(tr("3. Ne donnez rien à boire ni à manger.", "3. Give nothing to eat or drink."), style = MaterialTheme.typography.bodyMedium, color = palette.ink)
            }

            SauveDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SauveOutlineButton(
                    label = tr("Objet planté", "Embedded"),
                    onClick = { showForeignBodyDialog = true },
                    modifier = Modifier.weight(1f),
                )
                SauveOutlineButton(
                    label = tr("Garrot", "Tourniquet"),
                    onClick = { showTourniquetDialog = true },
                    modifier = Modifier.weight(1f),
                )
            }

            SauveOutlineButton(
                label = tr("Effacer chrono", "Clear timer"),
                onClick = { showClearDialog = true },
                modifier = Modifier.fillMaxWidth(),
            )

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
    }

    if (showForeignBodyDialog) {
        AlertDialog(
            onDismissRequest = { showForeignBodyDialog = false },
            shape = SauveControlShape,
            tonalElevation = 0.dp,
            containerColor = palette.background,
            titleContentColor = palette.ink,
            textContentColor = palette.ink,
            title = { Text(tr("Objet planté", "Embedded object"), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("- Ne retirez jamais l'objet de la plaie.", "- Never remove the object from the wound."))
                    Text(tr("- Comprimez fermement de part et d'autre sans appuyer dessus.", "- Press firmly on both sides without pressing on it."))
                    Text(tr("- Appelez le $callNumber immédiatement.", "- Call $callNumber immediately."))
                }
            },
            confirmButton = {
                SauvePrimaryButton(label = tr("Compris", "Got it"), onClick = { showForeignBodyDialog = false })
            },
        )
    }

    if (showTourniquetDialog) {
        AlertDialog(
            onDismissRequest = { showTourniquetDialog = false },
            shape = SauveControlShape,
            tonalElevation = 0.dp,
            containerColor = palette.background,
            titleContentColor = palette.ink,
            textContentColor = palette.ink,
            title = { Text(tr("Garrot d'urgence", "Emergency tourniquet"), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("1. Placez un lien large (bande 3 à 5 cm, barre rigide si improvisé) 5 à 7 cm au-dessus de la plaie, jamais sur une articulation.", "1. Place a wide strap 5 to 7 cm above the wound, never over a joint (use a rigid windlass if improvised)."))
                    Text(tr("2. Serrez jusqu'à l'arrêt du saignement.", "2. Tighten until bleeding stops."))
                    Text(tr("3. Ne desserrez jamais le garrot.", "3. Never loosen the tourniquet."))
                    Text(tr("4. Notez l'heure exacte et laissez-le visible.", "4. Record the exact time and keep it visible."))
                }
            },
            confirmButton = {
                SauvePrimaryButton(
                    label = tr("Noter l'heure", "Log time"),
                    onClick = {
                        val time = currentTimeHHmm()
                        session.tourniquetTime = time
                        speechEngine.speak(tr("Garrot noté à $time. Ne le desserrez pas.", "Tourniquet logged at $time. Do not loosen it."))
                        showTourniquetDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showTourniquetDialog = false }) {
                    Text(tr("Annuler", "Cancel"), color = palette.mutedInk)
                }
            },
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            shape = SauveControlShape,
            tonalElevation = 0.dp,
            containerColor = palette.background,
            titleContentColor = palette.ink,
            textContentColor = palette.ink,
            title = { Text(tr("Effacer le chrono ?", "Clear the timer?"), style = MaterialTheme.typography.titleLarge) },
            text = { Text(tr("Le temps de compression et l'heure du garrot seront effacés.", "The compression timer and tourniquet time will be cleared.")) },
            confirmButton = {
                SauvePrimaryButton(
                    label = tr("Effacer", "Clear"),
                    onClick = {
                        showClearDialog = false
                        session.clear()
                        speechEngine.stop()
                        onBack()
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(tr("Annuler", "Cancel"), color = palette.mutedInk)
                }
            },
        )
    }
}
