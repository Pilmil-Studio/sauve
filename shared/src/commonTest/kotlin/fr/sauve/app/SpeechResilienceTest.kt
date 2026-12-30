package fr.sauve.app

import fr.sauve.app.engine.SpeechResilienceController
import fr.sauve.app.engine.SpeechStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SpeechResilienceTest {

    @Test
    fun missingEngineEnablesVisualFallbackWithoutSpeaking() {
        val spoken = mutableListOf<String>()
        val controller = SpeechResilienceController(
            onSpeakNow = { text, _ -> spoken += text },
            onStopNow = {},
        )

        controller.onInitFailed()
        controller.speak("Massez maintenant")

        assertEquals(SpeechStatus.UNAVAILABLE, controller.uiState.value.status)
        assertTrue(controller.uiState.value.showVisualFallback)
        assertEquals("Massez maintenant", controller.uiState.value.lastPrompt)
        assertTrue(spoken.isEmpty())
    }

    @Test
    fun mutedVoiceShowsVisualFallbackAndStopsPlayback() {
        var stops = 0
        val spoken = mutableListOf<String>()
        val controller = SpeechResilienceController(
            onSpeakNow = { text, _ -> spoken += text },
            onStopNow = { stops++ },
            onTryAcquireFocus = { false },
        )

        controller.onInitSuccess()
        controller.setVoiceEnabled(false)
        controller.speak("Comprimez la plaie")

        assertEquals(SpeechStatus.MUTED, controller.uiState.value.status)
        assertTrue(controller.uiState.value.showVisualFallback)
        assertTrue(spoken.isEmpty())
        assertEquals(1, stops)

        controller.setVoiceEnabled(true)
        assertEquals(SpeechStatus.READY, controller.uiState.value.status)
        assertFalse(controller.uiState.value.showVisualFallback)
    }

    @Test
    fun slowInitializationFallsBackVisuallyThenFlushesWhenReady() {
        val spoken = mutableListOf<String>()
        val controller = SpeechResilienceController(
            onSpeakNow = { text, _ -> spoken += text },
            onStopNow = {},
        )

        controller.speak("Appelez les secours")
        controller.onInitSlowTimeout()

        assertEquals(SpeechStatus.SLOW_FALLBACK, controller.uiState.value.status)
        assertTrue(controller.uiState.value.showVisualFallback)
        assertTrue(spoken.isEmpty())

        controller.onInitSuccess()
        assertEquals(SpeechStatus.READY, controller.uiState.value.status)
        assertEquals(listOf("Appelez les secours"), spoken)
        assertFalse(controller.uiState.value.showVisualFallback)
    }

    @Test
    fun audioFocusLossInterruptsAndRestoresCleanly() {
        var stops = 0
        val spoken = mutableListOf<String>()
        val controller = SpeechResilienceController(
            onSpeakNow = { text, _ -> spoken += text },
            onStopNow = { stops++ },
            onTryAcquireFocus = { false },
        )

        controller.onInitSuccess()
        controller.onAudioFocusLost()
        controller.speak("Ne touchez pas la victime")

        assertEquals(SpeechStatus.AUDIO_FOCUS_LOST, controller.uiState.value.status)
        assertTrue(controller.uiState.value.showVisualFallback)
        assertEquals(1, stops)
        assertTrue(spoken.isEmpty())

        controller.onAudioFocusGained()
        assertEquals(SpeechStatus.READY, controller.uiState.value.status)
        controller.speak("Reprenez le massage")
        assertEquals(listOf("Reprenez le massage"), spoken)
    }

    @Test
    fun speakReacquiresFocusAfterLossWithoutCallbackAndHandlesDenial() {
        var pauseCalls = 0
        var stopCalls = 0
        var focusAvailable = false
        val spoken = mutableListOf<String>()
        val controller = SpeechResilienceController(
            onSpeakNow = { text, _ -> spoken += text },
            onStopNow = { stopCalls++ },
            onPauseForFocusLoss = { pauseCalls++ },
            onTryAcquireFocus = { focusAvailable },
        )

        controller.onInitSuccess()
        controller.onAudioFocusLost()
        assertEquals(1, pauseCalls)
        assertEquals(0, stopCalls)

        // Focus toujours refusé : aucune lecture audio mais bandeau visuel maintenu.
        controller.speak("Ne touchez pas")
        assertEquals(SpeechStatus.AUDIO_FOCUS_LOST, controller.uiState.value.status)
        assertTrue(controller.uiState.value.showVisualFallback)
        assertTrue(spoken.isEmpty())

        // Sans AUDIOFOCUS_GAIN explicite, le prochain speak retente la demande et réussit.
        focusAvailable = true
        controller.speak("Reprenez le massage")
        assertEquals(SpeechStatus.READY, controller.uiState.value.status)
        assertEquals(listOf("Reprenez le massage"), spoken)
        assertFalse(controller.uiState.value.showVisualFallback)

        // resetLastPrompt efface le bandeau lors d'un changement d'écran.
        controller.onAudioFocusLost()
        controller.resetLastPrompt()
        assertFalse(controller.uiState.value.showVisualFallback)
    }
}
