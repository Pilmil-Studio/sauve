package fr.sauve.app

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.sauve.app.data.EmergencyCategory
import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.data.VictimProfile
import fr.sauve.app.engine.BleedingSession
import fr.sauve.app.engine.CprTimelineSession
import fr.sauve.app.engine.EmergencyDirectory
import fr.sauve.app.i18n.systemCountryCode
import fr.sauve.app.i18n.tr
import fr.sauve.app.platform.LocalSauvePlatform
import fr.sauve.app.platform.SauvePlatform
import fr.sauve.app.ui.AboutScreen
import fr.sauve.app.ui.BleedingScreen
import fr.sauve.app.ui.CalmPracticeScreen
import fr.sauve.app.ui.CardiacScreen
import fr.sauve.app.ui.CardiacStep
import fr.sauve.app.ui.ChokingScreen
import fr.sauve.app.ui.EmergencyDirectoryScreen
import fr.sauve.app.ui.GuideScreen
import fr.sauve.app.ui.HomeScreen
import fr.sauve.app.ui.ProtocolDetailScreen
import fr.sauve.app.ui.RecoveryScreen
import fr.sauve.app.ui.TriageScreen
import fr.sauve.app.ui.components.SauveControlShape
import fr.sauve.app.ui.components.SauvePrimaryButton
import fr.sauve.app.ui.theme.LocalSauvePalette
import fr.sauve.app.ui.theme.SauveFieldTheme

enum class Screen {
    HOME,
    TRIAGE,
    CARDIAC,
    CHOKING,
    BLEEDING,
    RECOVERY,
    PROTOCOL,
    DIRECTORY,
    PRACTICE,
    GUIDE,
    ABOUT,

    /** Massage cardiaque à blanc, sur un coussin : réviser le rythme sans urgence. */
    TRAINING,
    ;

    companion object {
        /** Extra des raccourcis d'appli, du widget et du rappel de révision (Android). */
        const val EXTRA = "fr.sauve.SCREEN"

        fun fromName(name: String?): Screen? = entries.firstOrNull { it.name == name }
    }
}

/** État de navigation et sessions actives, conservés si le système ferme l'appli pendant un appel. */
class SauveNavigator(
    initial: Screen,
    val bleeding: BleedingSession = BleedingSession(),
    val cprTimeline: CprTimelineSession = CprTimelineSession(),
    initialCountryIso: String? = null,
    initialProtocolId: EmergencyProtocolId = EmergencyProtocolId.STROKE_FAST,
    initialProfile: VictimProfile = VictimProfile.ADULT,
    initialCardiacStep: CardiacStep = CardiacStep.CHECK_CONSCIOUSNESS,
    initialBleedingUnconscious: Boolean = false,
    initialRecoveryLeaveOnBack: Boolean = false,
) {
    var current by mutableStateOf(initial)
        private set

    var activeCountryIso by mutableStateOf(initialCountryIso)
        private set

    var selectedProtocolId by mutableStateOf(initialProtocolId)
        private set

    var activeVictimProfile by mutableStateOf(initialProfile)
        private set

    var cardiacInitialStep by mutableStateOf(initialCardiacStep)
        private set

    var bleedingUnconsciousWarning by mutableStateOf(initialBleedingUnconscious)
        private set

    var recoveryLeaveOnBack by mutableStateOf(initialRecoveryLeaveOnBack)
        private set

    /** Vrai tant qu'un massage est en cours (métronome lancé) sur l'écran courant. */
    var massageRunning by mutableStateOf(false)

    /** Écran demandé pendant un massage : on attend la confirmation avant de quitter. */
    var pendingScreen by mutableStateOf<Screen?>(null)
        private set

    fun selectCountry(isoCode: String?, platform: SauvePlatform) {
        val normalized = isoCode?.trim()?.uppercase()?.takeIf { EmergencyDirectory.findByIso(it) != null }
        activeCountryIso = normalized
        platform.saveCountryCode(normalized)
    }

    fun openProtocol(protocolId: EmergencyProtocolId, platform: SauvePlatform) {
        selectedProtocolId = protocolId
        go(Screen.PROTOCOL, platform)
    }

    fun openCardiacFromTriage(
        platform: SauvePlatform,
        profile: VictimProfile = VictimProfile.ADULT,
    ) {
        activeVictimProfile = profile
        cardiacInitialStep = CardiacStep.CALL_ALERT
        goInternal(Screen.CARDIAC, platform)
    }

    fun openChokingFromTriage(
        platform: SauvePlatform,
        profile: VictimProfile = VictimProfile.ADULT,
    ) {
        activeVictimProfile = profile
        goInternal(Screen.CHOKING, platform)
    }

    fun openCardiacFromChoking(profile: VictimProfile, platform: SauvePlatform) {
        activeVictimProfile = profile
        cardiacInitialStep = CardiacStep.CALL_ALERT
        goInternal(Screen.CARDIAC, platform)
    }

    fun openBleedingFromTriage(alsoMonitorUnconscious: Boolean, platform: SauvePlatform) {
        bleedingUnconsciousWarning = alsoMonitorUnconscious
        goInternal(Screen.BLEEDING, platform)
    }

    fun openRecoveryFromTriage(leaveOnBack: Boolean, platform: SauvePlatform) {
        recoveryLeaveOnBack = leaveOnBack
        goInternal(Screen.RECOVERY, platform)
    }

    fun go(screen: Screen, platform: SauvePlatform) {
        if (screen == Screen.CARDIAC && screen != current) {
            activeVictimProfile = VictimProfile.ADULT
            cardiacInitialStep = CardiacStep.CHECK_CONSCIOUSNESS
        }
        if (screen == Screen.CHOKING && screen != current) {
            activeVictimProfile = VictimProfile.ADULT
        }
        if (screen == Screen.BLEEDING && screen != current) {
            bleedingUnconsciousWarning = false
        }
        if (screen == Screen.RECOVERY && screen != current) {
            recoveryLeaveOnBack = false
        }
        goInternal(screen, platform)
    }

    private fun goInternal(screen: Screen, platform: SauvePlatform) {
        if (screen == current) {
            pendingScreen = null
            return
        }
        if (shouldConfirmLeaving(current, massageRunning, screen)) {
            pendingScreen = screen
            return
        }
        leave(screen, platform)
    }

    /** L'utilisateur confirme : le massage s'arrête et l'écran demandé s'ouvre. */
    fun confirmPending(platform: SauvePlatform) {
        val screen = pendingScreen ?: return
        leave(screen, platform)
    }

    fun cancelPending() {
        pendingScreen = null
    }

    private fun leave(screen: Screen, platform: SauvePlatform) {
        platform.metronome.stop()
        platform.speech.stop()
        platform.speech.clearPrompt()
        massageRunning = false
        pendingScreen = null
        current = screen
    }
}

/** Quitter pendant un massage en cours demande confirmation ; ailleurs, jamais. */
fun shouldConfirmLeaving(current: Screen, massageRunning: Boolean, target: Screen): Boolean =
    massageRunning && (current == Screen.CARDIAC || current == Screen.TRAINING) && target != current

/** État à conserver, en chaînes seulement ; une valeur absente est une chaîne vide. */
fun saveNavigator(navigator: SauveNavigator): List<String> = listOf(
    navigator.current.name,
    navigator.bleeding.startedAtMillis?.toString().orEmpty(),
    navigator.bleeding.startedAtTime.orEmpty(),
    navigator.bleeding.tourniquetTime.orEmpty(),
    navigator.activeCountryIso.orEmpty(),
    navigator.selectedProtocolId.name,
    navigator.cprTimeline.serialize(),
    navigator.activeVictimProfile.name,
    navigator.cardiacInitialStep.name,
    if (navigator.bleedingUnconsciousWarning) "1" else "0",
    if (navigator.recoveryLeaveOnBack) "1" else "0",
)

fun restoreNavigator(saved: List<String>, fallback: Screen): SauveNavigator {
    fun value(index: Int) = saved.getOrNull(index)?.takeIf { it.isNotEmpty() }
    val protocolId = value(5)?.let { name ->
        EmergencyProtocolId.entries.firstOrNull { it.name == name }
    } ?: EmergencyProtocolId.STROKE_FAST
    val profile = value(7)?.let { name ->
        VictimProfile.entries.firstOrNull { it.name == name }
    } ?: VictimProfile.ADULT
    val cardiacStep = value(8)?.let { name ->
        CardiacStep.entries.firstOrNull { it.name == name }
    } ?: CardiacStep.CHECK_CONSCIOUSNESS
    val bleedingUnconscious = value(9) == "1"
    val recoveryLeaveOnBack = value(10) == "1"
    return SauveNavigator(
        initial = Screen.fromName(value(0)) ?: fallback,
        bleeding = BleedingSession(
            startedAtMillis = value(1)?.toLongOrNull(),
            startedAtTime = value(2),
            tourniquetTime = value(3),
        ),
        cprTimeline = CprTimelineSession(CprTimelineSession.deserialize(value(6))),
        initialCountryIso = value(4),
        initialProtocolId = protocolId,
        initialProfile = profile,
        initialCardiacStep = cardiacStep,
        initialBleedingUnconscious = bleedingUnconscious,
        initialRecoveryLeaveOnBack = recoveryLeaveOnBack,
    )
}

@Composable
fun rememberSauveNavigator(
    initial: Screen = Screen.HOME,
    initialCountryIso: String? = null,
): SauveNavigator = rememberSaveable(
    saver = listSaver(save = { saveNavigator(it) }, restore = { restoreNavigator(it, initial) }),
) {
    SauveNavigator(
        initial = initial,
        initialCountryIso = initialCountryIso,
    )
}

/** L'appli entière, identique sur Android et sur iPhone. */
@Composable
fun SauveApp(
    platform: SauvePlatform,
    navigator: SauveNavigator,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val metronome = platform.metronome
    val speech = platform.speech
    val resolvedNumbers = EmergencyDirectory.resolve(navigator.activeCountryIso, systemCountryCode())
    fun go(screen: Screen) = navigator.go(screen, platform)

    CompositionLocalProvider(LocalSauvePlatform provides platform) {
        SauveFieldTheme(darkTheme = darkTheme) {
            val palette = LocalSauvePalette.current
            Box(
                Modifier
                    .fillMaxSize()
                    .background(palette.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                when (navigator.current) {
                    Screen.HOME -> HomeScreen(
                        resolvedNumbers = resolvedNumbers,
                        onSelectCategory = { category ->
                            go(
                                when (category) {
                                    EmergencyCategory.CARDIAC_ARREST -> Screen.CARDIAC
                                    EmergencyCategory.CHOKING -> Screen.CHOKING
                                    EmergencyCategory.BLEEDING -> Screen.BLEEDING
                                    EmergencyCategory.RECOVERY_AND_BURNS -> Screen.RECOVERY
                                },
                            )
                        },
                        onStartTriage = { go(Screen.TRIAGE) },
                        onOpenProtocol = { id -> navigator.openProtocol(id, platform) },
                        onOpenDirectory = { go(Screen.DIRECTORY) },
                        onOpenPractice = { go(Screen.PRACTICE) },
                        onOpenGuide = { go(Screen.GUIDE) },
                        onOpenAbout = { go(Screen.ABOUT) },
                        onOpenTraining = { go(Screen.TRAINING) },
                    )
                    Screen.TRIAGE -> TriageScreen(
                        speechEngine = speech,
                        callNumber = resolvedNumbers.primaryMedical,
                        onCall = { platform.dial(resolvedNumbers.primaryMedical) },
                        onBack = { go(Screen.HOME) },
                        onRouteCardiac = { profile -> navigator.openCardiacFromTriage(platform, profile) },
                        onRouteChoking = { profile -> navigator.openChokingFromTriage(platform, profile) },
                        onRouteBleeding = { unconscious -> navigator.openBleedingFromTriage(alsoMonitorUnconscious = unconscious, platform) },
                        onRoutePls = { navigator.openRecoveryFromTriage(leaveOnBack = false, platform) },
                        onRouteBackSurveillance = { navigator.openRecoveryFromTriage(leaveOnBack = true, platform) },
                        onOpenProtocol = { id -> navigator.openProtocol(id, platform) },
                    )
                    Screen.CARDIAC -> CardiacScreen(
                        metronome = metronome,
                        speechEngine = speech,
                        timeline = navigator.cprTimeline,
                        callNumber = resolvedNumbers.primaryMedical,
                        initialStep = navigator.cardiacInitialStep,
                        initialProfile = navigator.activeVictimProfile,
                        onRunningChange = { navigator.massageRunning = it },
                        onBack = { go(Screen.HOME) },
                        onNavigateToPls = { go(Screen.RECOVERY) },
                    )
                    Screen.TRAINING -> CardiacScreen(
                        metronome = metronome,
                        speechEngine = speech,
                        timeline = navigator.cprTimeline,
                        callNumber = resolvedNumbers.primaryMedical,
                        onRunningChange = { navigator.massageRunning = it },
                        onBack = { go(Screen.HOME) },
                        onNavigateToPls = { go(Screen.RECOVERY) },
                        training = true,
                    )
                    Screen.CHOKING -> ChokingScreen(
                        metronome = metronome,
                        speechEngine = speech,
                        callNumber = resolvedNumbers.primaryMedical,
                        initialProfile = navigator.activeVictimProfile,
                        onBack = { go(Screen.HOME) },
                        onVictimUnconscious = { profile -> navigator.openCardiacFromChoking(profile, platform) },
                    )
                    Screen.BLEEDING -> BleedingScreen(
                        speechEngine = speech,
                        session = navigator.bleeding,
                        callNumber = resolvedNumbers.primaryMedical,
                        alsoMonitorUnconscious = navigator.bleedingUnconsciousWarning,
                        onOpenCardiac = { navigator.openCardiacFromTriage(platform) },
                        onBack = { go(Screen.HOME) },
                    )
                    Screen.RECOVERY -> RecoveryScreen(
                        metronome = metronome,
                        speechEngine = speech,
                        callNumber = resolvedNumbers.primaryMedical,
                        initialLeaveOnBack = navigator.recoveryLeaveOnBack,
                        onBack = { go(Screen.HOME) },
                        onOpenProtocol = { id -> navigator.openProtocol(id, platform) },
                    )
                    Screen.PROTOCOL -> ProtocolDetailScreen(
                        protocolId = navigator.selectedProtocolId,
                        metronome = metronome,
                        speechEngine = speech,
                        callNumber = resolvedNumbers.primaryMedical,
                        onCall = { platform.dial(resolvedNumbers.primaryMedical) },
                        onBack = { go(Screen.HOME) },
                        onOpenCardiac = { go(Screen.CARDIAC) },
                    )
                    Screen.DIRECTORY -> EmergencyDirectoryScreen(
                        activeCountryIso = navigator.activeCountryIso,
                        onSelectCountry = { iso -> navigator.selectCountry(iso, platform) },
                        onDial = { number -> platform.dial(number) },
                        onSms = { number -> platform.sms(number) },
                        onBack = { go(Screen.HOME) },
                    )
                    Screen.PRACTICE -> CalmPracticeScreen(
                        onBack = { go(Screen.HOME) },
                        onOpenTraining = { go(Screen.TRAINING) },
                        onOpenProtocol = { id -> navigator.openProtocol(id, platform) },
                    )
                    Screen.GUIDE -> GuideScreen(
                        onBack = { go(Screen.HOME) },
                        onOpenProtocol = { id -> navigator.openProtocol(id, platform) },
                    )
                    Screen.ABOUT -> AboutScreen(
                        onBack = { go(Screen.HOME) },
                        onOpenDirectory = { go(Screen.DIRECTORY) },
                    )
                }
                if (navigator.pendingScreen != null) {
                    AlertDialog(
                        onDismissRequest = { navigator.cancelPending() },
                        shape = SauveControlShape,
                        tonalElevation = 0.dp,
                        containerColor = palette.background,
                        titleContentColor = palette.ink,
                        textContentColor = palette.ink,
                        title = { Text(tr("Arrêter le massage ?", "Stop the compressions?"), style = MaterialTheme.typography.titleLarge) },
                        text = { Text(tr("Le métronome et la voix seront coupés.", "The metronome and the voice will stop.")) },
                        confirmButton = {
                            SauvePrimaryButton(
                                label = tr("Continuer", "Keep going"),
                                onClick = { navigator.cancelPending() },
                            )
                        },
                        dismissButton = {
                            TextButton(onClick = { navigator.confirmPending(platform) }) {
                                Text(tr("Quitter", "Leave"), color = palette.mutedInk)
                            }
                        },
                    )
                }
            }
        }
    }
}
