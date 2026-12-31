package fr.sauve.app

import fr.sauve.app.data.EmergencyCategory
import fr.sauve.app.data.FirstAidData
import fr.sauve.app.data.VictimProfile
import fr.sauve.app.i18n.isFrench
import fr.sauve.app.i18n.systemLanguage
import fr.sauve.app.i18n.tr
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FirstAidDataCommonTest {

    @Test
    fun trMatchesSystemLanguage() {
        val french = isFrench()
        assertEquals(systemLanguage() == "fr", french)
        assertEquals(if (french) "Français" else "English", tr("Français", "English"))
    }

    @Test
    fun emergencyCategoriesHaveCompleteNonBlankFieldsAndUniqueColors() {
        val categories = EmergencyCategory.entries
        assertEquals(4, categories.size)
        assertEquals(categories.size, categories.map { it.colorHex }.toSet().size)
        categories.forEach { cat ->
            assertTrue(cat.title.isNotBlank())
            assertTrue(cat.subtitle.isNotBlank())
            assertTrue(cat.actionVerb.isNotBlank())
            assertTrue(cat.colorHex != 0L)
        }
    }

    @Test
    fun victimProfilesHaveCompleteNonBlankFields() {
        assertEquals(3, VictimProfile.entries.size)
        VictimProfile.entries.forEach { profile ->
            assertTrue(profile.label.isNotBlank())
            assertTrue(profile.ageHint.isNotBlank())
        }
    }

    @Test
    fun emergencyNumbersContainRequiredFrenchAndEuropeanNumbers() {
        val numbers = FirstAidData.EMERGENCY_NUMBERS
        assertEquals(numbers.size, numbers.map { it.number }.toSet().size)

        val byNumber = numbers.associateBy { it.number }
        assertTrue(setOf("15", "18", "112", "114").all { it in byNumber })
        assertFalse(byNumber.getValue("15").isSms)
        assertFalse(byNumber.getValue("18").isSms)
        assertFalse(byNumber.getValue("112").isSms)
        assertTrue(byNumber.getValue("114").isSms)

        numbers.forEach { item ->
            assertTrue(item.number.isNotBlank())
            assertTrue(item.label.isNotBlank())
            assertTrue(item.description.isNotBlank())
        }
    }

    @Test
    fun guideTopicsHaveUniqueExpectedIdsAndValidContent() {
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
            assertTrue(guide.title.isNotBlank())
            assertTrue(guide.category.isNotBlank())
            assertTrue(guide.summary.isNotBlank())
            assertTrue(guide.keyRules.size >= 2)
            assertTrue(guide.mistakesToAvoid.isNotEmpty())
            assertTrue(guide.keyRules.all { it.isNotBlank() })
            assertTrue(guide.mistakesToAvoid.all { it.isNotBlank() })
        }
    }
}
