package fr.sauve.app

import fr.sauve.app.data.EmergencyCategory
import fr.sauve.app.data.FirstAidData
import fr.sauve.app.data.VictimProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.util.Locale

class FirstAidTest {

    companion object {
        /** Les contenus vérifiés ici sont les textes français : la JVM de test peut être en anglais. */
        @JvmStatic
        @BeforeClass
        fun frenchLocale() {
            Locale.setDefault(Locale.FRENCH)
        }
    }

    @Test
    fun metronomeIntervalCalculations() {
        fun computeInterval(bpm: Int): Long = (60_000L / bpm.coerceIn(80, 140))

        // 110 bpm est le tempo idéal de l'ERC
        assertEquals(545L, computeInterval(110))
        assertEquals(600L, computeInterval(100))
        assertEquals(500L, computeInterval(120))

        // Borne de sécurité
        assertEquals(750L, computeInterval(50)) // bridé à 80 bpm (60_000 / 80 = 750)
        assertEquals(428L, computeInterval(200)) // bridé à 140 bpm (60_000 / 140 = 428)
    }

    @Test
    fun emergencyNumbersCompleteness() {
        val numbers = FirstAidData.EMERGENCY_NUMBERS
        assertTrue("Les numéros d'urgence doivent être au moins 4 (15, 18, 112, 114)", numbers.size >= 4)

        val map = numbers.associateBy { it.number }
        assertNotNull(map["15"])
        assertNotNull(map["18"])
        assertNotNull(map["112"])
        assertNotNull(map["114"])

        assertTrue(map["114"]!!.isSms)
    }

    @Test
    fun emergencyCategoriesIntegrity() {
        val categories = EmergencyCategory.entries
        assertEquals(4, categories.size)

        categories.forEach { cat ->
            assertTrue("Titre non vide", cat.title.isNotBlank())
            assertTrue("Sous-titre non vide", cat.subtitle.isNotBlank())
            assertTrue("Verbe d'action non vide", cat.actionVerb.isNotBlank())
        }
    }

    @Test
    fun guideTopicsValidity() {
        val guides = FirstAidData.GUIDE_TOPICS
        assertTrue(guides.isNotEmpty())

        guides.forEach { guide ->
            assertTrue(guide.title.isNotBlank())
            assertTrue("Chaque guide doit avoir au moins 2 règles clés", guide.keyRules.size >= 2)
            assertTrue("Chaque guide doit avoir au moins 1 erreur à éviter", guide.mistakesToAvoid.isNotEmpty())
        }
    }

    @Test
    fun victimProfileDistinction() {
        val adult = VictimProfile.ADULT
        val child = VictimProfile.CHILD
        val infant = VictimProfile.INFANT

        assertEquals("Adulte", adult.label)
        assertEquals("Enfant", child.label)
        assertEquals("Nourrisson", infant.label)
        assertEquals("< 1 an", infant.ageHint)
    }

    @Test
    fun victimProfilesHaveNonBlankAgeHints() {
        VictimProfile.entries.forEach { profile ->
            assertTrue("ageHint vide pour ${profile.name}", profile.ageHint.isNotBlank())
        }
    }

    @Test
    fun emergencyCategoriesHaveDistinctNonZeroColors() {
        val colors = EmergencyCategory.entries.map { it.colorHex }
        assertEquals(EmergencyCategory.entries.size, colors.toSet().size)
        assertTrue(colors.all { it != 0L })
    }

    @Test
    fun emergencyNumbersHaveUniqueNumbersAndValidSmsFlags() {
        val numbers = FirstAidData.EMERGENCY_NUMBERS
        assertEquals(numbers.size, numbers.map { it.number }.toSet().size)

        numbers.forEach { item ->
            assertTrue(item.number.isNotBlank())
            assertTrue(item.label.isNotBlank())
            assertTrue(item.description.isNotBlank())
        }

        val byNumber = numbers.associateBy { it.number }
        assertFalse(byNumber.getValue("15").isSms)
        assertFalse(byNumber.getValue("18").isSms)
        assertFalse(byNumber.getValue("112").isSms)
        assertTrue(byNumber.getValue("114").isSms)
    }

    @Test
    fun guideTopicsHaveUniqueIdsAndCompleteNonBlankContent() {
        val guides = FirstAidData.GUIDE_TOPICS
        val ids = guides.map { it.id }
        assertEquals(guides.size, ids.toSet().size)
        assertEquals(
            setOf(
                "acr_dae",
                "etouffement",
                "hemorragie",
                "pls",
                "brulures",
                "avc",
                "anaphylaxie",
                "douleur_thoracique",
                "convulsions",
                "hypothermie",
                "coup_de_chaleur",
                "intoxication",
                "traumatismes_plaies",
            ),
            ids.toSet(),
        )

        guides.forEach { guide ->
            assertTrue("id vide", guide.id.isNotBlank())
            assertTrue("category vide pour ${guide.id}", guide.category.isNotBlank())
            assertTrue("summary vide pour ${guide.id}", guide.summary.isNotBlank())
            assertTrue("Règle vide dans ${guide.id}", guide.keyRules.all { it.isNotBlank() })
            assertTrue("Erreur à éviter vide dans ${guide.id}", guide.mistakesToAvoid.all { it.isNotBlank() })
        }
    }
}
