package fr.sauve.app.platform

import androidx.compose.runtime.staticCompositionLocalOf
import fr.sauve.app.engine.SpeechUiState
import kotlinx.coroutines.flow.StateFlow

/** Métronome du massage cardiaque : cadence, vibration, clic sonore, phases d'insufflation. */
interface Metronome {
    fun start(
        bpm: Int = 110,
        cycleLength: Int = 30,
        continuous: Boolean = false,
        onTick: (compressionIndex: Int, isBreathPhase: Boolean, totalElapsedSeconds: Long) -> Unit,
    )

    fun stop()

    /** Clic sonore à chaque compression, en plus de la vibration ; activé par défaut. */
    var beatSoundEnabled: Boolean

    /** Une vibration brève, pour confirmer un geste. */
    fun pulse()
}

/** Guidage vocal hors-ligne. */
interface Speech {
    /** Voix coupée : [speak] ne dit plus rien ; activée par défaut. */
    var isVoiceEnabled: Boolean

    /** État observable de la synthèse vocale pour afficher un bandeau de repli visuel fiable. */
    val uiState: StateFlow<SpeechUiState>

    fun speak(text: String, flush: Boolean = true)
    fun stop()

    /** Efface la dernière consigne affichée dans le bandeau de repli visuel (ex. changement d'écran). */
    fun clearPrompt() = Unit
}

/** Rappel de révision tous les 3 mois, facultatif. */
interface ReviewReminderPort {
    fun isEnabled(): Boolean

    /** Active ou coupe le rappel ; demande l'autorisation de notifier si besoin. [onResult] reçoit l'état final. */
    fun setEnabled(enabled: Boolean, onResult: (Boolean) -> Unit)
}

/** Tout ce que les écrans communs demandent au système, sur Android comme sur iPhone. */
interface SauvePlatform {
    val metronome: Metronome
    val speech: Speech
    val reviewReminder: ReviewReminderPort?
    val versionName: String

    /** Choix manuel du pays d'urgence (code ISO-2), mémorisé localement sans permission. */
    fun savedCountryCode(): String? = null
    fun saveCountryCode(isoCode: String?) = Unit

    /** Ouvre le composeur avec le numéro, sans appeler à la place de la personne. */
    fun dial(number: String)

    /** Ouvre un SMS vers le numéro (114 pour les personnes sourdes ou malentendantes). */
    fun sms(number: String)

    /** Fiche d'une appli de la suite dans le magasin du système, si la plateforme en a une. */
    val canOpenStore: Boolean
    fun openStore(appId: String)
}

val LocalSauvePlatform = staticCompositionLocalOf<SauvePlatform> { error("SauvePlatform non fourni") }
