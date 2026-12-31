package fr.sauve.app.engine

import fr.sauve.app.data.VictimProfile
import fr.sauve.app.i18n.tr

/** Spécifications RCP et DAE par profil d'âge (ERC 2025 / PSC juillet 2026 ; à relire par un formateur PSC). */
data class CprProfileSpec(
    val profile: VictimProfile,
    val cycleLength: Int,
    val initialBreaths: Int,
    val ageFr: String,
    val ageEn: String,
    val depthFr: String,
    val depthEn: String,
    val handsFr: String,
    val handsEn: String,
    val aedPadsFr: String,
    val aedPadsEn: String,
    val breathsNoteFr: String,
    val breathsNoteEn: String,
    val airwayOpenFr: String,
    val airwayOpenEn: String,
    val breathsVoiceFr: String,
    val breathsVoiceEn: String,
    val initialBreathsInstructionFr: String = "",
    val initialBreathsInstructionEn: String = "",
) {
    fun ageLabel(): String = tr(ageFr, ageEn)
    fun depthLabel(): String = tr(depthFr, depthEn)
    fun handsInstruction(): String = tr(handsFr, handsEn)
    fun aedPadsInstruction(): String = tr(aedPadsFr, aedPadsEn)
    fun breathsNote(): String = tr(breathsNoteFr, breathsNoteEn)
    fun airwayOpenInstruction(): String = tr(airwayOpenFr, airwayOpenEn)
    fun breathsVoicePrompt(): String = tr(breathsVoiceFr, breathsVoiceEn)
    fun initialBreathsInstruction(): String = tr(initialBreathsInstructionFr, initialBreathsInstructionEn)
}

/** Spécifications désobstruction des voies aériennes par profil d'âge. */
data class ChokingProfileSpec(
    val profile: VictimProfile,
    val thrustTitleFr: String,
    val thrustTitleEn: String,
    val backBlowInstructionFr: String,
    val backBlowInstructionEn: String,
    val thrustInstructionFr: String,
    val thrustInstructionEn: String,
    val specialNoteFr: String,
    val specialNoteEn: String,
) {
    fun thrustTitle(): String = tr(thrustTitleFr, thrustTitleEn)
    fun backBlowInstruction(): String = tr(backBlowInstructionFr, backBlowInstructionEn)
    fun thrustInstruction(): String = tr(thrustInstructionFr, thrustInstructionEn)
    fun specialNote(): String = tr(specialNoteFr, specialNoteEn)
}

object CprProtocol {
    const val TARGET_BPM = 110
    const val RELAY_INTERVAL_SECONDS = 120L

    private val ADULT_SPEC = CprProfileSpec(
        profile = VictimProfile.ADULT,
        cycleLength = 30,
        initialBreaths = 0,
        ageFr = "> 8 ans",
        ageEn = "> 8 years",
        depthFr = "5 à 6 cm",
        depthEn = "5 to 6 cm",
        handsFr = "Talon d'une main sur la moitié inférieure du sternum, seconde main dessus, bras tendus, relâchement complet.",
        handsEn = "Heel of one hand on the lower half of the breastbone, other hand on top, arms straight, full recoil.",
        aedPadsFr = "Électrodes adulte sur poitrine nue et sèche : une sous la clavicule droite, l'autre sur le flanc gauche sous l'aisselle.",
        aedPadsEn = "Adult pads on a bare, dry chest: one below the right collarbone, the other on the left side below the armpit.",
        breathsNoteFr = "Mode continu recommandé si vous n'êtes pas formé. Sinon cycle 30 : 2.",
        breathsNoteEn = "Continuous compressions if untrained. Otherwise 30:2 cycle.",
        airwayOpenFr = "Basculez prudemment la tête en arrière. Regardez si la poitrine se soulève normalement.",
        airwayOpenEn = "Gently tilt the head back. Watch whether the chest rises normally.",
        breathsVoiceFr = "2 insufflations : tête en arrière, nez pincé. Sinon continuez à masser.",
        breathsVoiceEn = "2 rescue breaths: head back, pinch the nose. Otherwise keep compressing.",
    )

    private val CHILD_SPEC = CprProfileSpec(
        profile = VictimProfile.CHILD,
        cycleLength = 15,
        initialBreaths = 5,
        ageFr = "1 à 8 ans",
        ageEn = "1 to 8 years",
        depthFr = "Environ 5 cm (1/3 du thorax)",
        depthEn = "About 5 cm (1/3 of chest)",
        handsFr = "Une main (ou deux si besoin) sur la moitié inférieure du sternum, bras tendu, relâchement complet.",
        handsEn = "One hand (or two if needed) on the lower half of the breastbone, arm straight, full recoil.",
        aedPadsFr = "Électrodes pédiatriques si disponibles. Sinon électrodes adulte : une sur le thorax, une dans le dos sans se toucher.",
        aedPadsEn = "Paediatric pads if available. Otherwise adult pads: one on the chest and one on the back without touching.",
        breathsNoteFr = "Si vous êtes formé : 5 insufflations initiales puis cycle 15 : 2. Sinon massez sans arrêt.",
        breathsNoteEn = "If trained: 5 initial rescue breaths then 15:2 cycle. Otherwise keep compressing continuously.",
        airwayOpenFr = "Basculez prudemment la tête en arrière. Regardez si la poitrine se soulève normalement.",
        airwayOpenEn = "Gently tilt the head back. Watch whether the chest rises normally.",
        breathsVoiceFr = "2 insufflations douces : tête en arrière, nez pincé. Sinon continuez à masser.",
        breathsVoiceEn = "2 gentle rescue breaths: head back, pinch the nose. Otherwise keep compressing.",
        initialBreathsInstructionFr = "Si formé : commencez par 5 insufflations douces (tête en arrière, nez pincé), puis alternez 15 compressions et 2 insufflations.",
        initialBreathsInstructionEn = "If trained: start with 5 gentle rescue breaths (head back, pinch the nose), then alternate 15 compressions and 2 breaths.",
    )

    private val INFANT_SPEC = CprProfileSpec(
        profile = VictimProfile.INFANT,
        cycleLength = 15,
        initialBreaths = 5,
        ageFr = "< 1 an",
        ageEn = "< 1 year",
        depthFr = "Environ 4 cm (1/3 du thorax)",
        depthEn = "About 4 cm (1/3 of chest)",
        handsFr = "Deux pouces l'un sur l'autre, thorax entouré par les mains, sur la moitié inférieure du sternum (PSC juillet 2026 / ERC 2025), relâchement complet.",
        handsEn = "Two thumbs placed one over the other, hands encircling the chest, on the lower half of the breastbone (PSC July 2026 / ERC 2025), full recoil.",
        aedPadsFr = "Électrodes pédiatriques si disponibles. Sinon électrodes adulte : une sur le thorax, une dans le dos sans se toucher.",
        aedPadsEn = "Paediatric pads if available. Otherwise adult pads: one on the chest and one on the back without touching.",
        breathsNoteFr = "Si vous êtes formé : 5 insufflations initiales puis cycle 15 : 2. Sinon massez sans arrêt.",
        breathsNoteEn = "If trained: 5 initial rescue breaths then 15:2 cycle. Otherwise keep compressing continuously.",
        airwayOpenFr = "Gardez la tête en position neutre (sans bascule en arrière). Regardez si le thorax se soulève normalement.",
        airwayOpenEn = "Keep the head in a neutral position (do not tilt back). Watch whether the chest rises normally.",
        breathsVoiceFr = "2 insufflations douces : tête neutre, couvrez bouche et nez. Sinon continuez à masser.",
        breathsVoiceEn = "2 gentle rescue breaths: neutral head, cover mouth and nose. Otherwise keep compressing.",
        initialBreathsInstructionFr = "Si formé : commencez par 5 insufflations douces (tête neutre, bouche et nez couverts), puis alternez 15 compressions et 2 insufflations.",
        initialBreathsInstructionEn = "If trained: start with 5 gentle rescue breaths (neutral head, cover mouth and nose), then alternate 15 compressions and 2 breaths.",
    )

    fun specFor(profile: VictimProfile): CprProfileSpec = when (profile) {
        VictimProfile.ADULT -> ADULT_SPEC
        VictimProfile.CHILD -> CHILD_SPEC
        VictimProfile.INFANT -> INFANT_SPEC
    }

    fun cycleLength(profile: VictimProfile): Int = specFor(profile).cycleLength

    /** Dit un nombre sur dix en continu ; évite la collision avec la consigne d'insufflations en fin de cycle alterné. */
    fun shouldSpeakCountForCycle(count: Int, continuous: Boolean, cycleLength: Int): Boolean {
        if (count <= 0 || count % 10 != 0) return false
        return continuous || cycleLength <= 0 || count % cycleLength != 0
    }
}

object ChokingProfileRules {
    private val ADULT_SPEC = ChokingProfileSpec(
        profile = VictimProfile.ADULT,
        thrustTitleFr = "Compressions abdominales",
        thrustTitleEn = "Abdominal thrusts",
        backBlowInstructionFr = "Penchez la victime en avant en soutenant sa poitrine. Donnez jusqu'à 5 claques sèches entre les omoplates avec le talon de la main.",
        backBlowInstructionEn = "Lean the person forward while supporting the chest. Give up to 5 sharp back blows between the shoulder blades with the heel of your hand.",
        thrustInstructionFr = "Placez votre poing au-dessus du nombril, sous les côtes. Tirez d'un coup sec vers l'intérieur et vers le haut (jusqu'à 5 fois).",
        thrustInstructionEn = "Place your fist above the navel, below the ribs. Pull sharply inwards and upwards (up to 5 times).",
        specialNoteFr = "Femme enceinte ou personne obèse : remplacer par des compressions au milieu du sternum. Consulter un médecin après des compressions abdominales.",
        specialNoteEn = "Pregnant or obese person: use thrusts on the middle of the breastbone instead. Have a doctor check anyone after abdominal thrusts.",
    )

    private val CHILD_SPEC = ChokingProfileSpec(
        profile = VictimProfile.CHILD,
        thrustTitleFr = "Compressions abdominales",
        thrustTitleEn = "Abdominal thrusts",
        backBlowInstructionFr = "Mettez-vous à la hauteur de l'enfant, penchez-le en avant. Donnez jusqu'à 5 claques adaptées entre les omoplates.",
        backBlowInstructionEn = "Kneel to the child's level and lean them forward. Give up to 5 firm, age-appropriate back blows between the shoulder blades.",
        thrustInstructionFr = "Agenouillé derrière l'enfant, placez le poing au-dessus du nombril. Tirez fermement vers l'intérieur et vers le haut sans soulever l'enfant.",
        thrustInstructionEn = "Kneeling behind the child, place your fist above the navel. Pull firmly inwards and upwards without lifting the child.",
        specialNoteFr = "Si l'enfant perd connaissance : appeler les secours, débuter la RCP (5 insufflations initiales si formé, puis 15 : 2). Avis médical après compressions.",
        specialNoteEn = "If the child loses consciousness: call emergency services, start CPR (5 initial breaths if trained, then 15:2). Seek medical advice after thrusts.",
    )

    private val INFANT_SPEC = ChokingProfileSpec(
        profile = VictimProfile.INFANT,
        thrustTitleFr = "Compressions thoraciques",
        thrustTitleEn = "Chest thrusts",
        backBlowInstructionFr = "Placez le nourrisson à plat ventre sur votre avant-bras, tête plus basse que le tronc, mâchoire soutenue. Jusqu'à 5 claques avec le talon de la main entre les omoplates.",
        backBlowInstructionEn = "Lay the baby face down along your forearm, head lower than the body, jaw supported. Up to 5 firm back blows with the heel of your hand between the shoulder blades.",
        thrustInstructionFr = "Retournez le nourrisson sur le dos, tête basse soutenue. Jusqu'à 5 compressions thoraciques avec la pulpe des deux pouces placés l'un sur l'autre, mains entourant le thorax (PSC juillet 2026, p. 25 / ERC 2025), sur la moitié inférieure du sternum. Jamais sur le ventre.",
        thrustInstructionEn = "Turn the baby onto their back with head lower and supported. Up to 5 chest thrusts with both thumbs placed one on top of the other, hands encircling the chest (PSC July 2026, p. 25 / ERC 2025), on the lower half of the breastbone. Never press the belly.",
        specialNoteFr = "Jamais de compression abdominale chez le nourrisson (< 1 an). Arrêtez dès que l'objet sort ou que le bébé crie/respire.",
        specialNoteEn = "Never give abdominal thrusts to an infant (< 1 year). Stop as soon as the object comes out or the baby cries/breathes.",
    )

    fun specFor(profile: VictimProfile): ChokingProfileSpec = when (profile) {
        VictimProfile.ADULT -> ADULT_SPEC
        VictimProfile.CHILD -> CHILD_SPEC
        VictimProfile.INFANT -> INFANT_SPEC
    }
}
