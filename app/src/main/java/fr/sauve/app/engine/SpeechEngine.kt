package fr.sauve.app.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import fr.sauve.app.i18n.isFrench
import fr.sauve.app.platform.Speech
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

/**
 * Moteur de synthèse vocale locale pour guider les secours mains-libres.
 * Gère le repli visuel (moteur absent, langue manquante, initialisation lente, perte de focus audio).
 */
class SpeechEngine(context: Context) : TextToSpeech.OnInitListener, Speech {

    private val voiceLocale: Locale = if (isFrench()) Locale.FRENCH else Locale.ENGLISH
    private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val slowInitRunnable = Runnable { controller.onInitSlowTimeout() }

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK,
            -> controller.onAudioFocusLost()
            AudioManager.AUDIOFOCUS_GAIN -> controller.onAudioFocusGained()
        }
    }

    private val focusRequest: AudioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(audioAttributes)
        .setOnAudioFocusChangeListener(focusChangeListener)
        .build()

    private var hasInitialized = false

    private val controller = SpeechResilienceController(
        onSpeakNow = { text, flush -> playWithFocus(text, flush) },
        onStopNow = {
            if (hasInitialized) {
                tts?.stop()
            }
            abandonFocus()
        },
        onPauseForFocusLoss = {
            if (hasInitialized) {
                tts?.stop()
            }
        },
        onTryAcquireFocus = {
            val focusGranted = audioManager?.requestAudioFocus(focusRequest) ?: AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            focusGranted == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        },
    )

    override var isVoiceEnabled: Boolean
        get() = controller.isVoiceEnabled
        set(value) {
            controller.setVoiceEnabled(value)
        }

    override val uiState: StateFlow<SpeechUiState> = controller.uiState

    // En dernier : sans moteur vocal, TextToSpeech peut appeler onInit avant son retour.
    private var tts: TextToSpeech? = run {
        mainHandler.postDelayed(slowInitRunnable, SLOW_INIT_TIMEOUT_MS)
        TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        mainHandler.removeCallbacks(slowInitRunnable)
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(voiceLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                val fallback = tts?.setLanguage(Locale.getDefault())
                if (fallback == TextToSpeech.LANG_MISSING_DATA || fallback == TextToSpeech.LANG_NOT_SUPPORTED) {
                    hasInitialized = false
                    controller.onInitFailed()
                    return
                }
            }

            tts?.setAudioAttributes(audioAttributes)
            selectBestNaturalVoice()
            tts?.setSpeechRate(0.98f)
            tts?.setPitch(1.0f)
            hasInitialized = true
            controller.onInitSuccess()
        } else {
            hasInitialized = false
            controller.onInitFailed()
        }
    }

    private fun selectBestNaturalVoice() {
        try {
            val voices = tts?.voices ?: return
            val matchingVoices = voices.filter { voice ->
                voice.locale.language == voiceLocale.language && !voice.isNetworkConnectionRequired
            }
            if (matchingVoices.isNotEmpty()) {
                val bestVoice = matchingVoices.maxWithOrNull(
                    compareBy<Voice> { it.quality }
                        .thenBy { if (it.name.contains("neural", ignoreCase = true) || it.name.contains("natural", ignoreCase = true)) 1 else 0 }
                        .thenByDescending { !it.name.contains("low", ignoreCase = true) },
                )
                bestVoice?.let { tts?.voice = it }
            }
        } catch (_: Exception) {
            // Repli transparent sur la voix locale par défaut.
        }
    }

    override fun speak(text: String, flush: Boolean) {
        controller.speak(text, flush)
    }

    private fun playWithFocus(text: String, flush: Boolean) {
        val engine = tts ?: return
        val focusGranted = audioManager?.requestAudioFocus(focusRequest) ?: AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        if (focusGranted != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            controller.onAudioFocusLost()
            return
        }
        val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        engine.speak(text, mode, null, text.hashCode().toString())
    }

    override fun stop() {
        controller.stop()
    }

    override fun clearPrompt() {
        controller.resetLastPrompt()
    }

    fun release() {
        mainHandler.removeCallbacks(slowInitRunnable)
        controller.stop()
        tts?.stop()
        tts?.shutdown()
        tts = null
        hasInitialized = false
        abandonFocus()
    }

    private fun abandonFocus() {
        audioManager?.abandonAudioFocusRequest(focusRequest)
    }

    private companion object {
        const val SLOW_INIT_TIMEOUT_MS = 2_500L
    }
}
