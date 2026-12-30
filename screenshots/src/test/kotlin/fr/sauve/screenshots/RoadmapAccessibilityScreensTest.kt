package fr.sauve.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import fr.sauve.app.SauveApp
import fr.sauve.app.SauveNavigator
import fr.sauve.app.Screen
import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.engine.CprTimelineSession
import fr.sauve.app.engine.SpeechStatus
import fr.sauve.app.engine.SpeechUiState
import fr.sauve.app.platform.Metronome
import fr.sauve.app.platform.ReviewReminderPort
import fr.sauve.app.platform.SauvePlatform
import fr.sauve.app.platform.Speech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test
import java.util.Locale

private fun installComposeResourcesContext(context: android.content.Context) {
    val fournisseur = Class.forName("org.jetbrains.compose.resources.AndroidContextProvider")
    val companion = fournisseur.getField("Companion").get(null)
    companion.javaClass.getMethod("setANDROID_CONTEXT", android.content.Context::class.java)
        .invoke(companion, context)
}

private class UnavailableSpeechPlatform : SauvePlatform {
    override val metronome = object : Metronome {
        override fun start(bpm: Int, cycleLength: Int, continuous: Boolean, onTick: (Int, Boolean, Long) -> Unit) = Unit
        override fun stop() = Unit
        override var beatSoundEnabled = true
        override fun pulse() = Unit
    }
    override val speech = object : Speech {
        override var isVoiceEnabled = true
        override val uiState: StateFlow<SpeechUiState> = MutableStateFlow(
            SpeechUiState(
                status = SpeechStatus.UNAVAILABLE,
                lastPrompt = "Secouez doucement les épaules.",
                isVoiceEnabled = true,
            ),
        )
        override fun speak(text: String, flush: Boolean) = Unit
        override fun stop() = Unit
    }
    override val reviewReminder: ReviewReminderPort? = null
    override val versionName = "1.0.0"
    override fun dial(number: String) = Unit
    override fun sms(number: String) = Unit
    override val canOpenStore = false
    override fun openStore(appId: String) = Unit
}

abstract class AccessibilityMatrixScreens(
    private val locale: Locale,
    private val darkTheme: Boolean,
    fontScale: Float,
) {
    init {
        Locale.setDefault(locale)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = locale.language, fontScale = fontScale),
        maxPercentDifference = 0.2,
    )

    private fun render(
        name: String,
        navigator: SauveNavigator,
        platform: SauvePlatform = FakeScreenshotPlatform,
    ) {
        installComposeResourcesContext(paparazzi.context)
        paparazzi.snapshot(name) {
            SauveApp(platform, navigator, darkTheme = darkTheme)
        }
    }

    @Test
    fun captureRoadmapScreens() {
        render("accueil", SauveNavigator(Screen.HOME))
        render("triage", SauveNavigator(Screen.TRIAGE), UnavailableSpeechPlatform())

        val timeline = CprTimelineSession().apply {
            recordCprStartOrResume("14:32", 0L)
            recordAedPadsPlaced("14:35", 180L)
            recordAedShock("14:36", 220L)
        }
        render(
            "rcp_dae",
            SauveNavigator(Screen.TRAINING, cprTimeline = timeline),
        )
        render(
            "arret_cardiaque_bilan",
            SauveNavigator(
                Screen.CARDIAC,
                cprTimeline = timeline,
                initialCardiacStep = fr.sauve.app.ui.CardiacStep.CPR_ACTIVE,
            ),
        )
        render("etouffement", SauveNavigator(Screen.CHOKING))
        render(
            "protocole_anaphylaxie",
            SauveNavigator(Screen.PROTOCOL, initialProtocolId = EmergencyProtocolId.ANAPHYLAXIS),
        )
        render("annuaire", SauveNavigator(Screen.DIRECTORY, initialCountryIso = "FR"))
        render("revisions", SauveNavigator(Screen.PRACTICE))
    }
}

class FrDark100Test : AccessibilityMatrixScreens(Locale.FRENCH, darkTheme = true, fontScale = 1.0f)

class FrLight100Test : AccessibilityMatrixScreens(Locale.FRENCH, darkTheme = false, fontScale = 1.0f)

class FrDark200Test : AccessibilityMatrixScreens(Locale.FRENCH, darkTheme = true, fontScale = 2.0f)

class EnLight100Test : AccessibilityMatrixScreens(Locale.ENGLISH, darkTheme = false, fontScale = 1.0f)

class EnDark200Test : AccessibilityMatrixScreens(Locale.ENGLISH, darkTheme = true, fontScale = 2.0f)
