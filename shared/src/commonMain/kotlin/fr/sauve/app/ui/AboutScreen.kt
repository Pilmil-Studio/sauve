package fr.sauve.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.LocalSauvePlatform
import fr.sauve.app.ui.components.SauveDivider
import fr.sauve.app.ui.components.SauveOutlineButton
import fr.sauve.app.ui.components.SauveTopBar
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenDirectory: () -> Unit = {},
) {
    val platform = LocalSauvePlatform.current
    val palette = LocalSauvePalette.current
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        SauveTopBar(
            title = tr("À propos", "About"),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Sauve",
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.ink,
                    modifier = Modifier.asHeading(),
                )
                Text(
                    text = "v${platform.versionName}",
                    style = SauveMonoStyle,
                    color = palette.mutedInk,
                )
            }

            Text(
                text = tr(
                    "Aide-mémoire de premiers secours fonctionnant intégralement hors ligne, sans inscription, sans traceur et sans publicité.",
                    "First-aid memory aid working fully offline, with no account, no trackers and no ads.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.ink,
            )

            SauveDivider()
            SectionLabel(tr("Principes", "Principles"))

            listOf(
                tr("- Aucune permission réseau : rien ne quitte le téléphone.", "- No network permission: nothing leaves the phone."),
                tr("- Métronome visuel, sonore et haptique calibré à 110 BPM.", "- Visual, sound and haptic metronome calibrated to 110 BPM."),
                tr("- Guidage vocal hors ligne avec bandeau de repli visuel.", "- Offline voice guidance with visual fallback banner."),
                tr("- Annuaire hors ligne de 70 pays sans géolocalisation.", "- Offline directory of 70 countries without geolocation."),
                tr("- Ne remplace ni une formation aux premiers secours ni l'appel aux secours.", "- Replaces neither first-aid training nor calling emergency services."),
            ).forEach { line ->
                Text(line, style = MaterialTheme.typography.bodyMedium, color = palette.ink)
            }

            SauveDivider()

            SauveOutlineButton(
                label = tr("Urgences monde", "World numbers"),
                onClick = onOpenDirectory,
                modifier = Modifier.fillMaxWidth(),
            )
            SauveOutlineButton(
                label = tr("Contacter", "Contact"),
                accessibilityLabel = tr("Écrire à contact@pilmil.org", "Email contact@pilmil.org"),
                onClick = { runCatching { uriHandler.openUri("mailto:contact@pilmil.org?subject=Sauve") } },
                modifier = Modifier.fillMaxWidth(),
            )

            SauveDivider()
            PilmilLegalCard()
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
