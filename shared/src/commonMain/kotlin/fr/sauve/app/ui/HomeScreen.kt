package fr.sauve.app.ui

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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.sauve.app.data.EmergencyCategory
import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.data.ExtendedProtocols
import fr.sauve.app.engine.EmergencyDirectory
import fr.sauve.app.engine.ResolvedEmergencyNumbers
import fr.sauve.app.i18n.systemCountryCode
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.LocalSauvePlatform
import fr.sauve.app.ui.components.HomeInstrumentCanvas
import fr.sauve.app.ui.components.SauveDivider
import fr.sauve.app.ui.components.SauveOutlineButton
import fr.sauve.app.ui.components.SauvePrimaryButton
import fr.sauve.app.ui.components.SectionLabel
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveMonoStyle

@Composable
fun HomeScreen(
    resolvedNumbers: ResolvedEmergencyNumbers = EmergencyDirectory.resolve(null, systemCountryCode()),
    onSelectCategory: (EmergencyCategory) -> Unit,
    onStartTriage: () -> Unit = {},
    onOpenProtocol: (EmergencyProtocolId) -> Unit = {},
    onOpenDirectory: () -> Unit = {},
    onOpenPractice: () -> Unit = {},
    onOpenGuide: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenTraining: () -> Unit = {},
) {
    val platform = LocalSauvePlatform.current
    val palette = LocalSauvePalette.current
    val reviewReminder = platform.reviewReminder
    var reviewOn by remember { mutableStateOf(reviewReminder?.isEnabled() == true) }
    val countryLabel = resolvedNumbers.country?.displayName() ?: tr("Union européenne", "European Union")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // En-tête sobre : titre Serif seul (aucun sous-titre superflu) + accès annuaire pays.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Sauve",
                style = MaterialTheme.typography.displaySmall,
                color = palette.ink,
                modifier = Modifier.asHeading(),
            )
            SauveOutlineButton(
                label = resolvedNumbers.country?.isoCode ?: tr("Pays", "Country"),
                accessibilityLabel = tr("Choisir le pays des numéros d'urgence", "Choose emergency country"),
                onClick = onOpenDirectory,
            )
        }

        // Instrument principal Canvas : cadence 110 BPM, hors ligne, lance le triage en 3 questions.
        HomeInstrumentCanvas(
            countryLabel = countryLabel,
            primaryNumber = resolvedNumbers.primaryMedical,
            onStartTriage = onStartTriage,
        )

        // Appels directs 1 appui, dynamiques selon le pays sélectionné ou détecté sans permission.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(tr("Appels directs · $countryLabel", "Direct calls · $countryLabel"))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SauvePrimaryButton(
                    label = resolvedNumbers.primaryMedical,
                    accessibilityLabel = tr("Appeler les secours médicaux au ${resolvedNumbers.primaryMedical}", "Call medical emergency ${resolvedNumbers.primaryMedical}"),
                    onClick = { platform.dial(resolvedNumbers.primaryMedical) },
                    modifier = Modifier.weight(1f),
                )
                resolvedNumbers.fire?.let { fire ->
                    SauveOutlineButton(
                        label = fire,
                        accessibilityLabel = tr("Appeler les pompiers au $fire", "Call fire service $fire"),
                        onClick = { platform.dial(fire) },
                        modifier = Modifier.weight(1f),
                    )
                }
                resolvedNumbers.primaryGeneral?.let { general ->
                    SauveOutlineButton(
                        label = general,
                        accessibilityLabel = tr("Appeler le numéro général $general", "Call general emergency $general"),
                        onClick = { platform.dial(general) },
                        modifier = Modifier.weight(1f),
                    )
                }
                resolvedNumbers.sms?.let { sms ->
                    SauveOutlineButton(
                        label = "SMS $sms",
                        accessibilityLabel = tr("Envoyer un SMS d'urgence au $sms", "Send emergency SMS to $sms"),
                        onClick = { platform.sms(sms) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (resolvedNumbers.isFallback) {
                Text(
                    text = tr(
                        "112 : numéro d'urgence européen (UE). Choisissez votre pays hors Union.",
                        "112: European emergency number (EU). Select your country outside the EU.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk,
                )
            }
        }

        SauveDivider()

        // 4 urgences vitales majeures en accès direct, surfaces continues séparées par filets.
        Column {
            SectionLabel(tr("Urgences vitales", "Life-threatening emergencies"))
            Spacer(modifier = Modifier.height(6.dp))

            EmergencyCategoryRow(
                index = "01",
                title = tr("Arrêt cardiaque", "Cardiac arrest"),
                detail = tr("Inconscient, ne respire pas", "Unconscious, not breathing"),
                action = tr("Masser", "Compress"),
                primary = true,
                onClick = { onSelectCategory(EmergencyCategory.CARDIAC_ARREST) },
            )
            SauveDivider()
            EmergencyCategoryRow(
                index = "02",
                title = tr("Étouffement", "Choking"),
                detail = tr("Aucun son, voies bloquées", "No sound, airway blocked"),
                action = tr("Agir", "Act"),
                onClick = { onSelectCategory(EmergencyCategory.CHOKING) },
            )
            SauveDivider()
            EmergencyCategoryRow(
                index = "03",
                title = tr("Hémorragie grave", "Severe bleeding"),
                detail = tr("Saignement abondant continu", "Heavy continuous bleeding"),
                action = tr("Comprimer", "Press"),
                onClick = { onSelectCategory(EmergencyCategory.BLEEDING) },
            )
            SauveDivider()
            EmergencyCategoryRow(
                index = "04",
                title = tr("PLS & brûlures", "Recovery & burns"),
                detail = tr("Respire ou lésion thermique", "Breathing or thermal burn"),
                action = tr("Protéger", "Protect"),
                onClick = { onSelectCategory(EmergencyCategory.RECOVERY_AND_BURNS) },
            )
        }

        SauveDivider()

        // Protocoles complémentaires ERC 2025 / PSC 2026 accessibles en 1 appui.
        Column {
            SectionLabel(tr("Autres protocoles", "Other protocols"))
            Spacer(modifier = Modifier.height(4.dp))
            ExtendedProtocols.ALL
                .filter { it.id != EmergencyProtocolId.PLS && it.id != EmergencyProtocolId.BURNS }
                .forEach { protocol ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 50.dp)
                            .clickable { onOpenProtocol(protocol.id) }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = protocol.title(),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink,
                            )
                            Text(
                                text = protocol.category().uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mutedInk,
                            )
                        }
                        Text(
                            text = tr("Ouvrir", "Open"),
                            style = SauveMonoStyle,
                            color = palette.accentText,
                        )
                    }
                    SauveDivider()
                }
        }

        // Hors urgence : révisions calmes (3 min), entraînement RCP (2 min), guide et rappel trimestriel.
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel(tr("Hors urgence", "Offline training"))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SauveOutlineButton(
                    label = tr("Réviser", "Practice"),
                    onClick = onOpenPractice,
                    accessibilityLabel = tr("Ouvrir les révisions calmes de 3 minutes", "Open 3-minute calm practice"),
                    modifier = Modifier.weight(1f),
                )
                SauveOutlineButton(
                    label = tr("Guide", "Guide"),
                    onClick = onOpenGuide,
                    accessibilityLabel = tr("Ouvrir le guide des gestes", "Open first-aid guide"),
                    modifier = Modifier.weight(1f),
                )
                SauveOutlineButton(
                    label = tr("Entraînement", "CPR drill"),
                    onClick = onOpenTraining,
                    accessibilityLabel = tr("S'entraîner au massage cardiaque pendant 2 minutes", "Practise chest compressions for 2 minutes"),
                    modifier = Modifier.weight(1f),
                )
            }

            if (reviewReminder != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .toggleable(value = reviewOn, role = Role.Switch) { on ->
                            reviewReminder.setEnabled(on) { reviewOn = it }
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tr("Rappel de révision (3 mois)", "Refresher reminder (3 months)"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = reviewOn,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onAccentFill,
                            checkedTrackColor = palette.accentFill,
                            uncheckedThumbColor = palette.mutedInk,
                            uncheckedTrackColor = palette.surface,
                            uncheckedBorderColor = palette.outline,
                        ),
                    )
                }
            }
        }

        SauveDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tr("100 % hors ligne", "100% offline"),
                style = SauveMonoStyle,
                color = palette.mutedInk,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SauveOutlineButton(
                    label = tr("Pays", "Countries"),
                    onClick = onOpenDirectory,
                )
                SauveOutlineButton(
                    label = tr("À propos", "About"),
                    onClick = onOpenAbout,
                )
            }
        }
    }
}

@Composable
private fun EmergencyCategoryRow(
    index: String,
    title: String,
    detail: String,
    action: String,
    primary: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = LocalSauvePalette.current
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = 68.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "$title. $detail. $action"
            }
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = index,
            style = SauveMonoStyle,
            color = if (primary) palette.accentText else palette.mutedInk,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk,
            )
        }
        if (primary) {
            SauvePrimaryButton(label = action, onClick = onClick)
        } else {
            SauveOutlineButton(label = action, onClick = onClick)
        }
    }
}
