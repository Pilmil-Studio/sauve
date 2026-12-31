package fr.sauve.app.engine

import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.i18n.tr

data class CalmChoice(
    val labelFr: String,
    val labelEn: String,
    val isRecommended: Boolean,
    val feedbackFr: String,
    val feedbackEn: String,
) {
    fun label(): String = tr(labelFr, labelEn)
    fun feedback(): String = tr(feedbackFr, feedbackEn)
}

data class CalmStep(
    val situationFr: String,
    val situationEn: String,
    val questionFr: String,
    val questionEn: String,
    val choices: List<CalmChoice>,
) {
    fun situation(): String = tr(situationFr, situationEn)
    fun question(): String = tr(questionFr, questionEn)
}

/**
 * Scénario calme de 3 minutes hors ligne.
 * Aucune gamification : pas de score, pas de série, pas de chronomètre stressant, pas de badge.
 */
data class CalmScenario(
    val id: String,
    val titleFr: String,
    val titleEn: String,
    val durationLabel: String,
    val linkedProtocol: EmergencyProtocolId? = null,
    val openTraining: Boolean = false,
    val steps: List<CalmStep>,
) {
    fun title(): String = tr(titleFr, titleEn)
}

data class CalmPracticeState(
    val scenario: CalmScenario,
    val stepIndex: Int = 0,
    val selectedChoiceIndex: Int? = null,
    val completed: Boolean = false,
) {
    val currentStep: CalmStep?
        get() = if (completed) null else scenario.steps.getOrNull(stepIndex)
}

object CalmPracticeEngine {
    val SCENARIOS: List<CalmScenario> = listOf(
        CalmScenario(
            id = "arret_travail",
            titleFr = "Arrêt cardiaque au travail",
            titleEn = "Cardiac arrest at work",
            durationLabel = "3 min",
            openTraining = true,
            steps = listOf(
                CalmStep(
                    situationFr = "Un collègue s'effondre et ne répond pas. Il émet quelques râles bruyants et espacés.",
                    situationEn = "A colleague collapses and does not respond. They make occasional noisy gasps.",
                    questionFr = "Considérez-vous cette respiration comme normale ?",
                    questionEn = "Do you treat this breathing as normal?",
                    choices = listOf(
                        CalmChoice(
                            "Non, commencer la RCP",
                            "No, start CPR",
                            true,
                            "Des gasps ou râles espacés ne sont pas une respiration normale. Alertez en haut-parleur et commencez les compressions.",
                            "Gasps are not normal breathing. Call on speakerphone and begin compressions immediately.",
                        ),
                        CalmChoice(
                            "Oui, mettre en PLS",
                            "Yes, recovery position",
                            false,
                            "Attendre en PLS devant des gasps fait perdre de précieuses minutes. Il faut traiter comme un arrêt cardiaque.",
                            "Placing someone with gasps in the recovery position loses critical time. Treat it as cardiac arrest.",
                        ),
                    ),
                ),
                CalmStep(
                    situationFr = "Un témoin arrive avec un défibrillateur (DAE) pendant que vous massez à 110 par minute.",
                    situationEn = "A bystander brings an AED while you compress at 110 per minute.",
                    questionFr = "Quelle priorité suivez-vous ?",
                    questionEn = "What priority do you follow?",
                    choices = listOf(
                        CalmChoice(
                            "Poser sans arrêter",
                            "Attach without delay",
                            true,
                            "Allumez le DAE, suivez ses consignes, posez les électrodes sur poitrine nue et sèche, puis ne touchez pas pendant l'analyse.",
                            "Switch the AED on, follow prompts, place pads on a bare dry chest, then stand clear during analysis.",
                        ),
                        CalmChoice(
                            "Attendre les secours",
                            "Wait for responders",
                            false,
                            "Le DAE grand public est fait pour être posé tout de suite, avant l'arrivée des secours.",
                            "Public AEDs are designed to be applied right away, before responders arrive.",
                        ),
                    ),
                ),
            ),
        ),
        CalmScenario(
            id = "etouffement_nourrisson",
            titleFr = "Étouffement d'un nourrisson",
            titleEn = "Choking infant",
            durationLabel = "3 min",
            steps = listOf(
                CalmStep(
                    situationFr = "Un bébé de 8 mois n'émet aucun son, devient rouge puis bleuté pendant le repas.",
                    situationEn = "An 8-month-old baby makes no sound and turns red then dusky during a meal.",
                    questionFr = "Quel geste réalisez-vous d'abord ?",
                    questionEn = "Which action do you perform first?",
                    choices = listOf(
                        CalmChoice(
                            "5 claques dos",
                            "5 back blows",
                            true,
                            "Allongez le bébé à plat ventre sur l'avant-bras, tête plus basse, mâchoire soutenue, et donnez jusqu'à 5 claques entre les omoplates.",
                            "Lay the baby face down on your forearm, head lower, jaw supported, and give up to 5 back blows between the shoulder blades.",
                        ),
                        CalmChoice(
                            "Appui abdominal",
                            "Abdominal thrusts",
                            false,
                            "Chez le nourrisson (< 1 an), les compressions abdominales sont interdites. Utilisez des compressions thoraciques après les claques.",
                            "Abdominal thrusts are prohibited in infants (< 1 year). Use chest thrusts after back blows.",
                        ),
                    ),
                ),
                CalmStep(
                    situationFr = "Après 5 claques, l'objet n'est toujours pas sorti et le bébé reste conscient.",
                    situationEn = "After 5 back blows, the object is still stuck and the baby remains awake.",
                    questionFr = "Quelle étape suit ?",
                    questionEn = "What comes next?",
                    choices = listOf(
                        CalmChoice(
                            "5 compressions thorax",
                            "5 chest thrusts",
                            true,
                            "Retournez le bébé sur le dos, tête basse soutenue, et effectuez jusqu'à 5 compressions thoraciques avec les 2 pouces placés l'un sur l'autre, mains entourant le thorax, sur la moitié inférieure du sternum.",
                            "Turn the baby onto their back, head low and supported, and give up to 5 chest thrusts with both thumbs placed one on top of the other, hands encircling the chest, on the lower half of the breastbone.",
                        ),
                        CalmChoice(
                            "Doigts dans la gorge",
                            "Blind finger sweep",
                            false,
                            "N'enfoncez jamais les doigts à l'aveugle : cela risque de pousser l'objet plus profondément.",
                            "Never sweep blindly with a finger: it may push the object further down.",
                        ),
                    ),
                ),
            ),
        ),
        CalmScenario(
            id = "hemorragie_atelier",
            titleFr = "Hémorragie à l'atelier",
            titleEn = "Severe bleeding in workshop",
            durationLabel = "3 min",
            steps = listOf(
                CalmStep(
                    situationFr = "Une coupure à l'avant-bras saigne abondamment, sans objet resté dans la plaie.",
                    situationEn = "A forearm cut bleeds heavily, with no object left in the wound.",
                    questionFr = "Quel est le premier réflexe ?",
                    questionEn = "What is the first action?",
                    choices = listOf(
                        CalmChoice(
                            "Compression directe",
                            "Direct pressure",
                            true,
                            "Appuyez fermement et sans relâcher sur la plaie avec la paume ou un linge propre, puis allongez la victime et alertez.",
                            "Press firmly and continuously on the wound with a palm or clean cloth, lay the person down and call emergency services.",
                        ),
                        CalmChoice(
                            "Rincer et attendre",
                            "Rinse and wait",
                            false,
                            "Un saignement abondant continu met la vie en danger : la priorité est d'arrêter l'écoulement.",
                            "Heavy continuous bleeding is life-threatening: stopping the blood loss comes first.",
                        ),
                    ),
                ),
                CalmStep(
                    situationFr = "Un garrot a dû être posé au-dessus de la plaie pour arrêter le saignement.",
                    situationEn = "A tourniquet had to be placed above the wound to stop the bleeding.",
                    questionFr = "Quelle consigne respectez-vous ensuite ?",
                    questionEn = "Which rule must you follow afterwards?",
                    choices = listOf(
                        CalmChoice(
                            "Noter l'heure, visible",
                            "Log time, visible",
                            true,
                            "Notez l'heure exacte de pose, laissez le garrot visible et ne le desserrez jamais avant l'équipe médicale.",
                            "Record the exact time applied, leave it visible and never loosen it before medical teams arrive.",
                        ),
                        CalmChoice(
                            "Desserrer 5 min",
                            "Loosen every 5 min",
                            false,
                            "Ne desserrez jamais un garrot : seul un professionnel de santé peut le retirer.",
                            "Never loosen a tourniquet: only a healthcare professional may remove it.",
                        ),
                    ),
                ),
            ),
        ),
        CalmScenario(
            id = "signes_avc",
            titleFr = "Signes d'AVC transitoires",
            titleEn = "Transient stroke signs",
            durationLabel = "3 min",
            linkedProtocol = EmergencyProtocolId.STROKE_FAST,
            steps = listOf(
                CalmStep(
                    situationFr = "Un proche présente la bouche de travers et des mots confus pendant 4 minutes, puis tout semble revenir normal.",
                    situationEn = "A relative has a drooping mouth and slurred speech for 4 minutes, then seems back to normal.",
                    questionFr = "Que faites-vous ?",
                    questionEn = "What do you do?",
                    choices = listOf(
                        CalmChoice(
                            "Appeler et noter heure",
                            "Call and log time",
                            true,
                            "Même si les signes disparaissent, appelez immédiatement les secours en précisant l'heure exacte de début.",
                            "Even when signs disappear, call emergency services immediately and give the exact onset time.",
                        ),
                        CalmChoice(
                            "Donner aspirine",
                            "Give aspirin",
                            false,
                            "Ne donnez aucun médicament avant l'avis médical : seul l'examen permet d'écarter une hémorragie cérébrale.",
                            "Give no medication before medical assessment: only imaging distinguishes ischaemic from haemorrhagic stroke.",
                        ),
                    ),
                ),
            ),
        ),
        CalmScenario(
            id = "anaphylaxie_repas",
            titleFr = "Réaction allergique grave",
            titleEn = "Severe allergic reaction",
            durationLabel = "3 min",
            linkedProtocol = EmergencyProtocolId.ANAPHYLAXIS,
            steps = listOf(
                CalmStep(
                    situationFr = "Après un repas, la personne a la gorge qui gonfle et peine à respirer. Elle porte son stylo d'adrénaline.",
                    situationEn = "After a meal, someone develops throat swelling and breathing difficulty. They carry an adrenaline pen.",
                    questionFr = "Où applique-t-on le stylo auto-injecteur ?",
                    questionEn = "Where should the auto-injector be pressed?",
                    choices = listOf(
                        CalmChoice(
                            "Cuisse externe",
                            "Outer thigh",
                            true,
                            "Appuyez fermement sur la face externe de la cuisse (même à travers un vêtement fin), maintenez selon la notice et appelez les secours.",
                            "Press firmly into the outer mid-thigh (even through light clothing), hold as directed and call emergency services.",
                        ),
                        CalmChoice(
                            "Avant-bras",
                            "Forearm",
                            false,
                            "Le stylo auto-injecteur s'administre en intramusculaire dans la face externe de la cuisse.",
                            "Auto-injectors must be administered intramuscularly into the outer mid-thigh.",
                        ),
                    ),
                ),
            ),
        ),
        CalmScenario(
            id = "convulsions_rue",
            titleFr = "Crise convulsive",
            titleEn = "Seizure episode",
            durationLabel = "3 min",
            linkedProtocol = EmergencyProtocolId.SEIZURES,
            steps = listOf(
                CalmStep(
                    situationFr = "Une personne chute et présente des secousses généralisées des membres.",
                    situationEn = "A person falls and experiences generalised limb shaking.",
                    questionFr = "Quelle attitude est sûre ?",
                    questionEn = "Which action is safe?",
                    choices = listOf(
                        CalmChoice(
                            "Écarter obstacles",
                            "Clear hazards",
                            true,
                            "Écartez les objets durs, protégez la tête, chronométrez la crise et ne mettez rien dans la bouche.",
                            "Move hard objects away, cushion the head, time the seizure and put nothing in the mouth.",
                        ),
                        CalmChoice(
                            "Tenir les bras",
                            "Hold arms still",
                            false,
                            "Ne bloquez jamais les mouvements et n'introduisez aucun objet entre les dents.",
                            "Never restrain the limbs or place anything between the teeth.",
                        ),
                    ),
                ),
            ),
        ),
    )

    fun start(scenario: CalmScenario): CalmPracticeState = CalmPracticeState(scenario = scenario)

    fun selectChoice(state: CalmPracticeState, choiceIndex: Int): CalmPracticeState {
        val step = state.currentStep ?: return state
        if (choiceIndex !in step.choices.indices) return state
        return state.copy(selectedChoiceIndex = choiceIndex)
    }

    fun next(state: CalmPracticeState): CalmPracticeState {
        if (state.completed) return state
        val nextIndex = state.stepIndex + 1
        return if (nextIndex >= state.scenario.steps.size) {
            state.copy(stepIndex = nextIndex, selectedChoiceIndex = null, completed = true)
        } else {
            state.copy(stepIndex = nextIndex, selectedChoiceIndex = null)
        }
    }

    fun restart(state: CalmPracticeState): CalmPracticeState = start(state.scenario)
}
