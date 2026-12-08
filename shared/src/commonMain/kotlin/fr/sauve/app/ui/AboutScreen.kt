package fr.sauve.app.ui

import fr.sauve.app.platform.LocalSauvePlatform
import fr.sauve.app.i18n.tr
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.sauve.app.ui.theme.EmergencyGreen
import fr.sauve.app.ui.theme.EmergencyGreenText
import fr.sauve.app.ui.theme.EmergencyRed
import fr.sauve.app.ui.theme.EmergencyRedText

@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    val platform = LocalSauvePlatform.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text(tr("← Accueil", "← Home"), color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
            }
            Text(tr("À propos", "About"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp, modifier = Modifier.asHeading())
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Sauve",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.asHeading(),
                    fontWeight = FontWeight.Black,
                    color = EmergencyRedText,
                )
                Text(
                    tr("Premiers secours anti-panique • Version ${platform.versionName}", "Anti-panic first aid • Version ${platform.versionName}"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    tr("Conçue pour guider les gestes de secours sans panique ni hésitation. Fonctionne 100 % hors-ligne, sans inscription, sans publicité, et ne collecte strictement aucune donnée personnelle.", "Designed to guide first aid without panic or hesitation. Works 100% offline, with no sign-up and no ads, and collects no personal data at all."),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(tr("• Aucune connexion réseau : rien ne quitte le téléphone", "• No network connection: nothing leaves the phone"), fontWeight = FontWeight.Bold, color = EmergencyGreenText, fontSize = 13.sp)
                    Text(tr("• Démarrage immédiat sans compte ni écran de veille", "• Starts instantly, no account, no splash screen"), fontSize = 13.sp)
                    Text(tr("• Métronome sonore et haptique à 110 bpm", "• Sound and haptic metronome at 110 bpm"), fontSize = 13.sp)
                    Text(tr("• Synthèse vocale pas-à-pas mains-libres", "• Hands-free, step-by-step voice guidance"), fontSize = 13.sp)
                    Text(tr("• Aide-mémoire inspiré des recommandations PSC : ne remplace ni une formation aux premiers secours ni l'appel aux secours", "• A memory aid based on French PSC recommendations: it replaces neither first-aid training nor calling for help"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                val uriHandler = LocalUriHandler.current
                TextButton(
                    onClick = {
                        runCatching { uriHandler.openUri("mailto:contact@pilmil.org?subject=Sauve") }
                    },
                ) {
                    Text(
                        tr("Contact : contact@pilmil.org", "Contact: contact@pilmil.org"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        PilmilLegalCard()
    }
}
