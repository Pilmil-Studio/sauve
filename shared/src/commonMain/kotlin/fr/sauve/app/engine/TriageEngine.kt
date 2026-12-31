package fr.sauve.app.engine

import fr.sauve.app.i18n.tr

/** Questions binaires (Oui / Non) du triage rapide : au plus 4 questions avant orientation. */
enum class TriageQuestion {
    CONSCIOUSNESS,
    BREATHING_UNCONSCIOUS,
    BLEEDING_UNCONSCIOUS,
    TRAUMA_OR_UNKNOWN_UNCONSCIOUS,
    BLEEDING_CONSCIOUS,
    CHOKING_CONSCIOUS,
}

sealed interface TriageOutcome {
    data object RouteToCardiac : TriageOutcome
    data class RouteToBleeding(val alsoMonitorUnconscious: Boolean) : TriageOutcome
    data object RouteToPls : TriageOutcome
    data object RouteToBackSurveillance : TriageOutcome
    data object RouteToChoking : TriageOutcome
    data object ShowConsciousProtocols : TriageOutcome
}

data class TriageState(
    val currentQuestion: TriageQuestion? = TriageQuestion.CONSCIOUSNESS,
    val outcome: TriageOutcome? = null,
    val history: List<Pair<TriageQuestion, Boolean>> = emptyList(),
)

/**
 * Arbre de triage vital en 4 questions binaires maximum :
 * conscience -> respiration / hémorragie -> traumatisme ou origine inconnue (PLS vs dos) / étouffement.
 */
object TriageEngine {
    const val MAX_STEPS = 4

    fun start(): TriageState = TriageState()

    fun stepNumber(state: TriageState): Int = (state.history.size + 1).coerceIn(1, MAX_STEPS)

    fun answer(state: TriageState, yes: Boolean): TriageState {
        val question = state.currentQuestion ?: return state
        val newHistory = state.history + (question to yes)
        return when (question) {
            TriageQuestion.CONSCIOUSNESS -> if (yes) {
                TriageState(TriageQuestion.BLEEDING_CONSCIOUS, null, newHistory)
            } else {
                TriageState(TriageQuestion.BREATHING_UNCONSCIOUS, null, newHistory)
            }

            TriageQuestion.BREATHING_UNCONSCIOUS -> if (yes) {
                TriageState(TriageQuestion.BLEEDING_UNCONSCIOUS, null, newHistory)
            } else {
                TriageState(null, TriageOutcome.RouteToCardiac, newHistory)
            }

            TriageQuestion.BLEEDING_UNCONSCIOUS -> if (yes) {
                TriageState(null, TriageOutcome.RouteToBleeding(alsoMonitorUnconscious = true), newHistory)
            } else {
                TriageState(TriageQuestion.TRAUMA_OR_UNKNOWN_UNCONSCIOUS, null, newHistory)
            }

            TriageQuestion.TRAUMA_OR_UNKNOWN_UNCONSCIOUS -> if (yes) {
                TriageState(null, TriageOutcome.RouteToBackSurveillance, newHistory)
            } else {
                TriageState(null, TriageOutcome.RouteToPls, newHistory)
            }

            TriageQuestion.BLEEDING_CONSCIOUS -> if (yes) {
                TriageState(null, TriageOutcome.RouteToBleeding(alsoMonitorUnconscious = false), newHistory)
            } else {
                TriageState(TriageQuestion.CHOKING_CONSCIOUS, null, newHistory)
            }

            TriageQuestion.CHOKING_CONSCIOUS -> if (yes) {
                TriageState(null, TriageOutcome.RouteToChoking, newHistory)
            } else {
                TriageState(null, TriageOutcome.ShowConsciousProtocols, newHistory)
            }
        }
    }

    fun back(state: TriageState): TriageState {
        val last = state.history.lastOrNull() ?: return state
        return TriageState(
            currentQuestion = last.first,
            outcome = null,
            history = state.history.dropLast(1),
        )
    }

    fun questionText(question: TriageQuestion): String = when (question) {
        TriageQuestion.CONSCIOUSNESS -> tr(
            "La personne réagit-elle (regarde, bouge, serre la main) ?",
            "Does the person react (looks at you, moves, squeezes your hand)?",
        )
        TriageQuestion.BREATHING_UNCONSCIOUS -> tr(
            "Respire-t-elle normalement ?",
            "Are they breathing normally?",
        )
        TriageQuestion.BLEEDING_UNCONSCIOUS,
        TriageQuestion.BLEEDING_CONSCIOUS,
        -> tr(
            "Y a-t-il un saignement abondant continu ?",
            "Is there heavy, continuous bleeding?",
        )
        TriageQuestion.TRAUMA_OR_UNKNOWN_UNCONSCIOUS -> tr(
            "Y a-t-il eu un choc ou une chute, ou l'origine est-elle inconnue ?",
            "Was there an impact or fall, or is the cause unknown?",
        )
        TriageQuestion.CHOKING_CONSCIOUS -> tr(
            "S'étouffe-t-elle sans pouvoir parler ni tousser ?",
            "Are they choking and unable to speak or cough?",
        )
    }

    fun questionHint(question: TriageQuestion): String? = when (question) {
        TriageQuestion.CONSCIOUSNESS -> tr(
            "Secouez doucement les épaules et demandez fort. Une personne qui s'étouffe peut réagir sans pouvoir parler.",
            "Gently shake the shoulders and ask loudly. A choking person may react without being able to speak.",
        )
        TriageQuestion.BREATHING_UNCONSCIOUS -> tr(
            "Observez 10 s max. Un râle ou un gasp n'est pas normal.",
            "Watch for up to 10 s. Noisy gasping is not normal.",
        )
        TriageQuestion.BLEEDING_UNCONSCIOUS,
        TriageQuestion.BLEEDING_CONSCIOUS,
        -> tr(
            "Sang qui coule en jet ou imbibe rapidement un linge.",
            "Blood spurting or rapidly soaking through a cloth.",
        )
        TriageQuestion.TRAUMA_OR_UNKNOWN_UNCONSCIOUS -> tr(
            "Si vous avez trouvé la personne déjà inconsciente ou après un traumatisme, répondez Oui pour la laisser sur le dos (PSC 02PR04).",
            "If you found the person already unconscious or after an injury, answer Yes to keep them on their back (PSC 02PR04).",
        )
        TriageQuestion.CHOKING_CONSCIOUS -> tr(
            "Si elle tousse encore, encouragez-la sans taper dans le dos.",
            "If they can still cough, encourage coughing without back blows.",
        )
    }
}
