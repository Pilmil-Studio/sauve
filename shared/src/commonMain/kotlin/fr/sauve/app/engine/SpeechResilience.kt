package fr.sauve.app.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** État observable de la synthèse vocale hors ligne pour afficher un bandeau de repli visuel fiable. */
enum class SpeechStatus {
    INITIALIZING,
    READY,
    MUTED,
    UNAVAILABLE,
    AUDIO_FOCUS_LOST,
    SLOW_FALLBACK,
}

data class SpeechUiState(
    val status: SpeechStatus = SpeechStatus.INITIALIZING,
    val lastPrompt: String? = null,
    val isVoiceEnabled: Boolean = true,
) {
    /** Vrai dès qu'une consigne a été demandée et ne peut pas être lue tout de suite à l'oral. */
    val showVisualFallback: Boolean
        get() = lastPrompt != null && status != SpeechStatus.READY
}

/**
 * Orchestrateur pur de résilience TTS (testable sans Android/iOS) :
 * - conserve toujours la dernière consigne pour l'indicateur visuel ;
 * - met en attente pendant l'initialisation lente ou normale ;
 * - coupe l'audio proprement si le moteur manque, est muet ou perd le focus audio,
 *   sans abandonner l'écouteur afin de reprendre dès que le focus est à nouveau disponible.
 */
class SpeechResilienceController(
    private val pending: PendingSpeech = PendingSpeech(),
    private val onSpeakNow: (text: String, flush: Boolean) -> Unit,
    private val onStopNow: () -> Unit,
    private val onPauseForFocusLoss: () -> Unit = onStopNow,
    private val onTryAcquireFocus: () -> Boolean = { true },
) {
    private var engineReady = false
    private var engineUnavailable = false
    private var hasAudioFocus = true
    private var voiceEnabled = true
    private var slowTimedOut = false

    private val _uiState = MutableStateFlow(SpeechUiState())
    val uiState: StateFlow<SpeechUiState> = _uiState.asStateFlow()

    val isVoiceEnabled: Boolean get() = voiceEnabled

    fun setVoiceEnabled(enabled: Boolean) {
        voiceEnabled = enabled
        if (!enabled) {
            pending.clear()
            onStopNow()
        }
        publish()
        if (enabled && engineReady && !engineUnavailable) {
            if (!hasAudioFocus) {
                hasAudioFocus = onTryAcquireFocus()
                publish()
            }
            if (hasAudioFocus) {
                drainPending()
            }
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (text.isBlank()) return
        _uiState.value = _uiState.value.copy(lastPrompt = text)
        if (!voiceEnabled || engineUnavailable) {
            publish()
            return
        }
        if (!engineReady) {
            pending.add(text, flush)
            publish()
            return
        }
        if (!hasAudioFocus) {
            hasAudioFocus = onTryAcquireFocus()
            if (!hasAudioFocus) {
                publish()
                return
            }
        }
        publish()
        onSpeakNow(text, flush)
    }

    fun onInitSuccess() {
        engineReady = true
        engineUnavailable = false
        slowTimedOut = false
        publish()
        if (voiceEnabled && hasAudioFocus) {
            drainPending()
        } else if (voiceEnabled && onTryAcquireFocus()) {
            hasAudioFocus = true
            publish()
            drainPending()
        } else {
            pending.clear()
        }
    }

    fun onInitFailed() {
        engineReady = false
        engineUnavailable = true
        slowTimedOut = false
        pending.clear()
        publish()
    }

    fun onInitSlowTimeout() {
        if (!engineReady && !engineUnavailable) {
            slowTimedOut = true
            publish()
        }
    }

    fun onAudioFocusLost() {
        hasAudioFocus = false
        onPauseForFocusLoss()
        publish()
    }

    fun onAudioFocusGained() {
        hasAudioFocus = true
        publish()
        if (engineReady && voiceEnabled && !engineUnavailable) {
            drainPending()
        }
    }

    fun stop() {
        pending.clear()
        onStopNow()
    }

    fun resetLastPrompt() {
        _uiState.value = _uiState.value.copy(lastPrompt = null)
    }

    private fun drainPending() {
        val waiting = pending.drain()
        waiting.forEachIndexed { index, text -> onSpeakNow(text, index == 0) }
    }

    private fun computeStatus(): SpeechStatus = when {
        engineUnavailable -> SpeechStatus.UNAVAILABLE
        !voiceEnabled -> SpeechStatus.MUTED
        !hasAudioFocus -> SpeechStatus.AUDIO_FOCUS_LOST
        engineReady -> SpeechStatus.READY
        slowTimedOut -> SpeechStatus.SLOW_FALLBACK
        else -> SpeechStatus.INITIALIZING
    }

    private fun publish() {
        _uiState.value = _uiState.value.copy(
            status = computeStatus(),
            isVoiceEnabled = voiceEnabled,
        )
    }
}
