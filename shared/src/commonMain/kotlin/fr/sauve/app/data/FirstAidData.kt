package fr.sauve.app.data

import fr.sauve.app.i18n.tr

/**
 * Catégories des 4 urgences vitales majeures traitées par Sauve.
 */
enum class EmergencyCategory(
    val title: String,
    val subtitle: String,
    val actionVerb: String,
    val colorHex: Long,
) {
    CARDIAC_ARREST(
        title = tr("Arrêt Cardiaque", "Cardiac arrest"),
        subtitle = tr("Inconscient & ne respire pas", "Unconscious & not breathing"),
        actionVerb = tr("Masser", "Compress"),
        colorHex = 0xFFE53935,
    ),
    CHOKING(
        title = tr("Étouffement", "Choking"),
        subtitle = tr("Voies respiratoires bouchées", "Airway blocked"),
        actionVerb = tr("Désobstruer", "Clear airway"),
        colorHex = 0xFFF57C00,
    ),
    BLEEDING(
        title = tr("Hémorragie Grave", "Severe bleeding"),
        subtitle = tr("Saignement abondant continu", "Heavy, continuous bleeding"),
        actionVerb = tr("Comprimer", "Press"),
        colorHex = 0xFFC2185B,
    ),
    RECOVERY_AND_BURNS(
        title = tr("Inconscient (PLS) & Brûlure", "Unconscious (recovery position) & burns"),
        subtitle = tr("Respire normalement ou brûlure", "Breathing normally, or burn"),
        actionVerb = tr("Protéger", "Protect"),
        colorHex = 0xFF1976D2,
    ),
}

/**
 * Profil de la victime adapté aux recommandations médicales.
 */
enum class VictimProfile(val label: String, val ageHint: String) {
    ADULT(tr("Adulte", "Adult"), tr("> 8 ans", "> 8 years")),
    CHILD(tr("Enfant", "Child"), tr("1 à 8 ans", "1 to 8 years")),
    INFANT(tr("Nourrisson", "Infant"), tr("< 1 an", "< 1 year")),
}

/**
 * Numéros d'urgence vitale reconnus en France et en Europe.
 */
data class EmergencyNumber(
    val number: String,
    val label: String,
    val description: String,
    val isSms: Boolean = false,
)

object FirstAidData {

    val EMERGENCY_NUMBERS: List<EmergencyNumber>
        get() = listOf(
            EmergencyNumber("15", tr("15 · SAMU", "15 · Medical (SAMU)"), tr("Urgences médicales vitales", "Life-threatening medical emergencies")),
            EmergencyNumber("18", tr("18 · Pompiers", "18 · Fire & rescue"), tr("Secours à personnes et incendies", "Rescue and fires")),
            EmergencyNumber("112", tr("112 · Europe", "112 · Europe"), tr("Numéro d'urgence européen (Union européenne)", "European emergency number (European Union)")),
            EmergencyNumber("114", tr("114 · SMS", "114 · SMS"), tr("Personnes sourdes, malentendantes, ou qui ne peuvent pas parler sans danger (SMS, visio, tchat)", "For people who are deaf or hard of hearing, or who cannot speak safely (SMS, video, chat)"), isSms = true),
        )

    /**
     * Fiches pratiques pour la formation continue et la révision hors crise.
     */
    data class GuideTopic(
        val id: String,
        val title: String,
        val category: String,
        val summary: String,
        val keyRules: List<String>,
        val mistakesToAvoid: List<String>,
    )

    val GUIDE_TOPICS: List<GuideTopic>
        get() = listOf(
            GuideTopic(
                id = "acr_dae",
                title = tr("Arrêt cardiaque & DAE", "Cardiac arrest & AED"),
                category = tr("Urgence absolue", "Absolute emergency"),
                summary = tr("Chaque minute compte : commencez le massage sans attendre pour oxygéner le cerveau.", "Every minute counts: start compressions without delay to keep oxygen reaching the brain."),
                keyRules = listOf(
                    tr("Appeler immédiatement les secours en haut-parleur dès l'absence de respiration normale.", "Call emergency services on speakerphone as soon as breathing is absent or abnormal."),
                    tr("Talon d'une main sur la moitié inférieure du sternum, seconde main dessus (adulte : 5 à 6 cm).", "Heel of one hand on the lower half of the breastbone, second hand on top (adult: 5 to 6 cm)."),
                    tr("Rythme : 100 à 120 compressions par minute, relâchement complet entre chaque compression.", "Rate: 100 to 120 compressions per minute with full recoil between compressions."),
                    tr("Enfant (1 à 8 ans) et nourrisson (< 1 an) : 5 insufflations initiales si formé puis 15 : 2, sinon continu.", "Child (1 to 8 y) and infant (< 1 y): 5 initial breaths if trained then 15:2, otherwise continuous."),
                    tr("Allumer le DAE dès son arrivée sans interrompre le massage, électrodes adaptées à l'âge.", "Switch on the AED immediately without stopping compressions, using age-appropriate pads."),
                    tr("Après le choc ou l'absence de choc indiqué, reprendre immédiatement le massage.", "After a shock or no-shock advice, restart compressions immediately."),
                ),
                mistakesToAvoid = listOf(
                    tr("Ne pas retarder les compressions par peur de casser une côte.", "Do not delay compressions for fear of breaking a rib."),
                    tr("Ne pas toucher la victime quand le DAE analyse ou délivre le choc.", "Do not touch the person while the AED analyses or delivers a shock."),
                ),
            ),
            GuideTopic(
                id = "etouffement",
                title = tr("Étouffement (Obstruction)", "Choking (airway obstruction)"),
                category = tr("Voies aériennes", "Airway"),
                summary = tr("Distinguer l'obstruction partielle (tousse ou parle) de l'obstruction totale (aucun son).", "Tell partial obstruction (coughs or speaks) apart from complete obstruction (no sound)."),
                keyRules = listOf(
                    tr("Obstruction partielle : ne rien faire, encourager à tousser et surveiller.", "Partial obstruction: do nothing, encourage coughing and monitor."),
                    tr("Obstruction totale : jusqu'à 5 claques sèches entre les omoplates puis jusqu'à 5 compressions.", "Complete obstruction: up to 5 sharp back blows between shoulder blades, then up to 5 thrusts."),
                    tr("Femme enceinte ou personne obèse : compressions sur le milieu du sternum.", "Pregnant or obese person: chest thrusts on the middle of the breastbone."),
                    tr("Nourrisson (< 1 an) : avant-bras tête basse, 5 claques dos puis 5 compressions thoraciques avec les 2 pouces (thorax entouré).", "Infant (< 1 y): forearm head lower, 5 back blows then 5 two-thumb encircling chest thrusts."),
                    tr("Consulter un médecin si des compressions abdominales ont été réalisées.", "Have a doctor examine anyone after abdominal thrusts."),
                ),
                mistakesToAvoid = listOf(
                    tr("Ne jamais taper dans le dos d'une personne qui tousse encore.", "Never hit the back of someone who is still coughing."),
                    tr("Ne pas enfoncer les doigts à l'aveugle dans la gorge.", "Do not blindly sweep fingers down the throat."),
                ),
            ),
            GuideTopic(
                id = "hemorragie",
                title = tr("Hémorragie externe grave", "Severe external bleeding"),
                category = tr("Circulation", "Circulation"),
                summary = tr("Arrêter immédiatement tout saignement abondant continu par compression directe.", "Stop heavy, continuous bleeding immediately with direct pressure."),
                keyRules = listOf(
                    tr("Comprimer directement et fortement la plaie avec la paume ou un linge propre.", "Press directly and firmly on the wound with your palm or a clean cloth."),
                    tr("Si la pression échoue sur un membre ou ne peut être maintenue : garrot 5 à 7 cm au-dessus de la plaie.", "If pressure fails on a limb or cannot be sustained: tourniquet 5 to 7 cm above the wound."),
                    tr("Noter l'heure exacte de pose du garrot et le laisser visible.", "Record the exact tourniquet time and keep it visible."),
                    tr("Allonger la victime, la couvrir et surveiller jusqu'à l'arrivée des secours.", "Lay the person down, cover them and monitor until responders arrive."),
                    tr("Corps étranger planté : ne jamais le retirer, comprimer de part et d'autre.", "Embedded object: never remove it, press on both sides."),
                ),
                mistakesToAvoid = listOf(
                    tr("Ne jamais relâcher la pression pour vérifier si ça saigne encore.", "Never release pressure to check whether it still bleeds."),
                    tr("Ne jamais desserrer un garrot ni donner à boire.", "Never loosen a tourniquet or give fluids."),
                ),
            ),
            GuideTopic(
                id = "pls",
                title = tr("Position Latérale de Sécurité (PLS)", "Recovery position"),
                category = tr("Perte de connaissance", "Loss of consciousness"),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.PLS).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.PLS).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.PLS).warnings(),
            ),
            GuideTopic(
                id = "brulures",
                title = tr("Brûlures thermiques, chimiques et électriques", "Thermal, chemical and electrical burns"),
                category = tr("Lésions & Plaies", "Wounds & injuries"),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.BURNS).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.BURNS).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.BURNS).warnings(),
            ),
            GuideTopic(
                id = "avc",
                title = tr("Malaise & AVC (FAST / VITE)", "Stroke (FAST / VITE)"),
                category = tr("Urgences neuro-vasculaires", "Neurovascular emergencies"),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.STROKE_FAST).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.STROKE_FAST).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.STROKE_FAST).warnings(),
            ),
            GuideTopic(
                id = "anaphylaxie",
                title = ExtendedProtocols.byId(EmergencyProtocolId.ANAPHYLAXIS).title(),
                category = ExtendedProtocols.byId(EmergencyProtocolId.ANAPHYLAXIS).category(),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.ANAPHYLAXIS).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.ANAPHYLAXIS).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.ANAPHYLAXIS).warnings(),
            ),
            GuideTopic(
                id = "douleur_thoracique",
                title = ExtendedProtocols.byId(EmergencyProtocolId.CHEST_PAIN).title(),
                category = ExtendedProtocols.byId(EmergencyProtocolId.CHEST_PAIN).category(),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.CHEST_PAIN).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.CHEST_PAIN).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.CHEST_PAIN).warnings(),
            ),
            GuideTopic(
                id = "convulsions",
                title = ExtendedProtocols.byId(EmergencyProtocolId.SEIZURES).title(),
                category = ExtendedProtocols.byId(EmergencyProtocolId.SEIZURES).category(),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.SEIZURES).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.SEIZURES).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.SEIZURES).warnings(),
            ),
            GuideTopic(
                id = "hypothermie",
                title = ExtendedProtocols.byId(EmergencyProtocolId.HYPOTHERMIA).title(),
                category = ExtendedProtocols.byId(EmergencyProtocolId.HYPOTHERMIA).category(),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.HYPOTHERMIA).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.HYPOTHERMIA).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.HYPOTHERMIA).warnings(),
            ),
            GuideTopic(
                id = "coup_de_chaleur",
                title = ExtendedProtocols.byId(EmergencyProtocolId.HEATSTROKE).title(),
                category = ExtendedProtocols.byId(EmergencyProtocolId.HEATSTROKE).category(),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.HEATSTROKE).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.HEATSTROKE).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.HEATSTROKE).warnings(),
            ),
            GuideTopic(
                id = "intoxication",
                title = ExtendedProtocols.byId(EmergencyProtocolId.POISONING).title(),
                category = ExtendedProtocols.byId(EmergencyProtocolId.POISONING).category(),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.POISONING).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.POISONING).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.POISONING).warnings(),
            ),
            GuideTopic(
                id = "traumatismes_plaies",
                title = ExtendedProtocols.byId(EmergencyProtocolId.WOUNDS_TRAUMA).title(),
                category = ExtendedProtocols.byId(EmergencyProtocolId.WOUNDS_TRAUMA).category(),
                summary = ExtendedProtocols.byId(EmergencyProtocolId.WOUNDS_TRAUMA).summary(),
                keyRules = ExtendedProtocols.byId(EmergencyProtocolId.WOUNDS_TRAUMA).steps(),
                mistakesToAvoid = ExtendedProtocols.byId(EmergencyProtocolId.WOUNDS_TRAUMA).warnings(),
            ),
        )
}
