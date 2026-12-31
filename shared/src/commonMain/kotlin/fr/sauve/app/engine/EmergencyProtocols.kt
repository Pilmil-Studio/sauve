package fr.sauve.app.engine

import fr.sauve.app.data.VictimProfile
import fr.sauve.app.i18n.minutesSeconds
import fr.sauve.app.ui.CardiacStep
import fr.sauve.app.ui.ChokingPhase

/** Navigation pure entre étapes du parcours arrêt cardiaque (commandes fixes Précédent / Suivant). */
object CardiacProtocol {
    fun previousStep(step: CardiacStep, training: Boolean, isRunning: Boolean = false): CardiacStep? {
        if (training) return null
        return when (step) {
            CardiacStep.CHECK_CONSCIOUSNESS -> null
            CardiacStep.RESPONDS -> CardiacStep.CHECK_CONSCIOUSNESS
            CardiacStep.CHECK_BREATHING -> CardiacStep.CHECK_CONSCIOUSNESS
            CardiacStep.CALL_ALERT -> CardiacStep.CHECK_BREATHING
            CardiacStep.CPR_ACTIVE -> if (isRunning) null else CardiacStep.CALL_ALERT
        }
    }

    /** Progression linéaire uniquement : jamais de réponse implicite à une question de diagnostic. */
    fun nextStep(step: CardiacStep): CardiacStep? = when (step) {
        CardiacStep.CALL_ALERT -> CardiacStep.CPR_ACTIVE
        CardiacStep.CHECK_CONSCIOUSNESS,
        CardiacStep.RESPONDS,
        CardiacStep.CHECK_BREATHING,
        CardiacStep.CPR_ACTIVE,
        -> null
    }
}

/** Règles pures des parcours d'urgence (étouffement, hémorragie, brûlures / PLS), testables sans interface. */
object ChokingProtocol {
    const val MAX_CYCLIC_ACTIONS = 5

    /** Alerte de perte de connaissance visible uniquement pendant les gestes de désobstruction active. */
    fun canCollapse(phase: ChokingPhase): Boolean =
        phase != ChokingPhase.DIAGNOSIS &&
            phase != ChokingPhase.PARTIAL_OBSTRUCTION &&
            phase != ChokingPhase.SUCCESS_RESOLVED

    /** Le nourrisson (< 1 an) suit un protocole spécifique (avant-bras + 2 pouces encerclants, jamais Heimlich). */
    fun usesInfantProtocol(profile: VictimProfile): Boolean = profile == VictimProfile.INFANT

    /** Passe au geste suivant dans le cycle 5 claques dans le dos <-> 5 compressions. */
    fun nextAction(phase: ChokingPhase, currentCount: Int): Pair<ChokingPhase, Int> = when (phase) {
        ChokingPhase.BACK_BLOWS -> if (currentCount < MAX_CYCLIC_ACTIONS) {
            ChokingPhase.BACK_BLOWS to (currentCount + 1)
        } else {
            ChokingPhase.ABDOMINAL_THRUSTS to 1
        }
        ChokingPhase.ABDOMINAL_THRUSTS -> if (currentCount < MAX_CYCLIC_ACTIONS) {
            ChokingPhase.ABDOMINAL_THRUSTS to (currentCount + 1)
        } else {
            ChokingPhase.BACK_BLOWS to 1
        }
        else -> phase to currentCount
    }

    /** Revient au geste ou à la phase précédente (sans altérer le cycle 5 claques <-> 5 compressions). */
    fun previousAction(phase: ChokingPhase, currentCount: Int): Pair<ChokingPhase, Int>? = when (phase) {
        ChokingPhase.DIAGNOSIS -> null
        ChokingPhase.PARTIAL_OBSTRUCTION -> ChokingPhase.DIAGNOSIS to 1
        ChokingPhase.BACK_BLOWS -> if (currentCount > 1) {
            ChokingPhase.BACK_BLOWS to (currentCount - 1)
        } else {
            ChokingPhase.DIAGNOSIS to 1
        }
        ChokingPhase.ABDOMINAL_THRUSTS -> if (currentCount > 1) {
            ChokingPhase.ABDOMINAL_THRUSTS to (currentCount - 1)
        } else {
            ChokingPhase.BACK_BLOWS to MAX_CYCLIC_ACTIONS
        }
        ChokingPhase.SUCCESS_RESOLVED -> ChokingPhase.DIAGNOSIS to 1
    }

    /** Progression linéaire uniquement (cycle actif) : jamais de réponse implicite aux phases de diagnostic. */
    fun advanceFrom(phase: ChokingPhase, currentCount: Int): Pair<ChokingPhase, Int>? = when (phase) {
        ChokingPhase.BACK_BLOWS, ChokingPhase.ABDOMINAL_THRUSTS -> nextAction(phase, currentCount)
        ChokingPhase.DIAGNOSIS,
        ChokingPhase.PARTIAL_OBSTRUCTION,
        ChokingPhase.SUCCESS_RESOLVED,
        -> null
    }
}

object BleedingProtocol {
    fun formatCompressionDuration(seconds: Long): String = minutesSeconds(seconds.coerceAtLeast(0L))

    fun isValidTourniquetTime(hhmm: String): Boolean {
        val parts = hhmm.split(":")
        if (parts.size != 2 || parts[0].length != 2 || parts[1].length != 2) return false
        val hours = parts[0].toIntOrNull() ?: return false
        val minutes = parts[1].toIntOrNull() ?: return false
        return hours in 0..23 && minutes in 0..59
    }
}

object RecoveryProtocol {
    /** Durée cible d'arrosage d'une brûlure thermique : 15 minutes (900 s). */
    const val BURN_COOLING_SECONDS = 900

    fun tickBurnTimer(secondsRemaining: Int): Int = (secondsRemaining - 1).coerceAtLeast(0)

    fun formatBurnRemaining(secondsRemaining: Int): String =
        minutesSeconds(secondsRemaining.coerceAtLeast(0).toLong())
}
