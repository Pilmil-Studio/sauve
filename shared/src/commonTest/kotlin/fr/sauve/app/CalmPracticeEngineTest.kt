package fr.sauve.app

import fr.sauve.app.engine.CalmPracticeEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalmPracticeEngineTest {

    @Test
    fun scenariosAreCalmAndHaveNoGamificationVocabulary() {
        val scenarios = CalmPracticeEngine.SCENARIOS
        assertEquals(6, scenarios.size)
        assertEquals(scenarios.size, scenarios.map { it.id }.toSet().size)

        val forbidden = listOf("score", "xp", "badge", "streak", "points", "!")
        scenarios.forEach { scenario ->
            assertTrue(scenario.titleFr.isNotBlank())
            assertTrue(scenario.titleEn.isNotBlank())
            assertTrue(scenario.steps.isNotEmpty())
            scenario.steps.forEach { step ->
                assertTrue(step.choices.size == 2)
                assertEquals(1, step.choices.count { it.isRecommended })
                val combined = (step.situationFr + step.questionFr + step.choices.joinToString { it.feedbackFr }).lowercase()
                forbidden.forEach { word ->
                    assertFalse(combined.contains(word), "Terme gamifié interdit '$word' dans ${scenario.id}")
                }
            }
        }
    }

    @Test
    fun practiceProgressesAndRestartsCleanly() {
        val scenario = CalmPracticeEngine.SCENARIOS.first()
        var state = CalmPracticeEngine.start(scenario)
        assertFalse(state.completed)
        assertNull(state.selectedChoiceIndex)

        state = CalmPracticeEngine.selectChoice(state, 0)
        assertEquals(0, state.selectedChoiceIndex)

        state = CalmPracticeEngine.next(state)
        assertEquals(1, state.stepIndex)
        assertNull(state.selectedChoiceIndex)

        state = CalmPracticeEngine.next(state)
        assertTrue(state.completed)
        assertNull(state.currentStep)

        val restarted = CalmPracticeEngine.restart(state)
        assertFalse(restarted.completed)
        assertEquals(0, restarted.stepIndex)
    }
}
