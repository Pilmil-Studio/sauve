package fr.sauve.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.sauve.app.engine.CountryEmergencyNumbers
import fr.sauve.app.engine.EmergencyDirectory
import fr.sauve.app.engine.EmergencyRegion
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
 * Annuaire hors ligne des numéros d'urgence de 70 pays, sélectionnable en 1 appui sans permission réseau ni GPS.
 */
@Composable
fun EmergencyDirectoryScreen(
    activeCountryIso: String?,
    onSelectCountry: (String?) -> Unit,
    onDial: (String) -> Unit,
    onSms: (String) -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalSauvePalette.current
    var query by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf<EmergencyRegion?>(null) }

    val filtered = remember(query, selectedRegion) {
        EmergencyDirectory.search(query, selectedRegion)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        SauveTopBar(
            title = tr("Urgences monde", "World numbers"),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionLabel(tr("${EmergencyDirectory.COUNTRIES.size} pays hors ligne", "${EmergencyDirectory.COUNTRIES.size} countries offline"))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                shape = SauveControlShape,
                label = { Text(tr("Rechercher un pays", "Search country")) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accentText,
                    unfocusedBorderColor = palette.outline,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink,
                    focusedLabelColor = palette.accentText,
                    unfocusedLabelColor = palette.mutedInk,
                    cursorColor = palette.accentText,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SauveOutlineButton(
                    label = tr("Tous", "All"),
                    active = selectedRegion == null,
                    onClick = { selectedRegion = null },
                )
                EmergencyRegion.entries.forEach { region ->
                    SauveOutlineButton(
                        label = region.label(),
                        active = selectedRegion == region,
                        onClick = { selectedRegion = region },
                    )
                }
            }

            if (activeCountryIso != null) {
                SauveOutlineButton(
                    label = tr("Réinitialiser", "Reset"),
                    onClick = { onSelectCountry(null) },
                    accessibilityLabel = tr("Revenir au pays système", "Use system country"),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            SauveDivider()

            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = tr("Aucun pays trouvé pour cette recherche.", "No country matches this search."),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.mutedInk,
                    )
                    SauveOutlineButton(
                        label = tr("Tout afficher", "Show all"),
                        onClick = {
                            query = ""
                            selectedRegion = null
                        },
                    )
                }
            } else {
                filtered.forEach { country ->
                    CountryDirectoryRow(
                        country = country,
                        isSelected = country.isoCode == activeCountryIso,
                        onSelect = { onSelectCountry(country.isoCode) },
                        onDial = onDial,
                        onSms = onSms,
                    )
                    SauveDivider()
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = tr(
                    "Sources : Your Europe / EENA (112 UE), ITU-T E.129 et autorités nationales. Vérifiez les numéros locaux avant un départ.",
                    "Sources: Your Europe / EENA (EU 112), ITU-T E.129 and national authorities. Verify local numbers before travelling.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk,
            )
        }
    }
}

@Composable
private fun CountryDirectoryRow(
    country: CountryEmergencyNumbers,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDial: (String) -> Unit,
    onSms: (String) -> Unit,
) {
    val palette = LocalSauvePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) palette.surface else palette.background)
            .padding(vertical = 10.dp, horizontal = if (isSelected) 10.dp else 0.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .semantics {
                    role = Role.Button
                    contentDescription = tr("Choisir ${country.displayName()}", "Select ${country.displayName()}")
                }
                .clickable(onClick = onSelect),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = country.displayName(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )
                Text(
                    text = "${country.isoCode} · ${country.verifiedDate}",
                    style = SauveMonoStyle,
                    color = palette.mutedInk,
                )
            }
            Text(
                text = if (isSelected) tr("ACTIF", "ACTIVE") else tr("CHOISIR", "SELECT"),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) palette.accentText else palette.mutedInk,
                modifier = Modifier
                    .border(1.dp, if (isSelected) palette.accentText else palette.outline, SauveControlShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SauvePrimaryButton(
                label = "${country.medical}",
                accessibilityLabel = tr("Appeler secours médicaux ${country.medical}", "Call medical ${country.medical}"),
                onClick = { onDial(country.medical) },
                modifier = Modifier.weight(1f),
            )
            country.fire?.takeIf { it != country.medical }?.let { fire ->
                SauveOutlineButton(
                    label = fire,
                    accessibilityLabel = tr("Appeler pompiers $fire", "Call fire $fire"),
                    onClick = { onDial(fire) },
                    modifier = Modifier.weight(1f),
                )
            }
            country.general?.takeIf { it != country.medical && it != country.fire }?.let { general ->
                SauveOutlineButton(
                    label = general,
                    accessibilityLabel = tr("Appeler numéro général $general", "Call general $general"),
                    onClick = { onDial(general) },
                    modifier = Modifier.weight(1f),
                )
            }
            country.smsNumber?.let { sms ->
                SauveOutlineButton(
                    label = "SMS $sms",
                    accessibilityLabel = tr("Envoyer SMS au $sms", "Send SMS to $sms"),
                    onClick = { onSms(sms) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
