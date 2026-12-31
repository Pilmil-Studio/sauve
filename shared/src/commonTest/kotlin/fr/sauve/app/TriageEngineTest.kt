package fr.sauve.app

import fr.sauve.app.engine.TriageEngine
import fr.sauve.app.engine.TriageOutcome
import fr.sauve.app.engine.TriageQuestion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TriageEngineTest {

    @Test
    fun unconsciousNotBreathingRoutesToCardiacInTwoQuestions() {
        var state = TriageEngine.start()
        assertEquals(TriageQuestion.CONSCIOUSNESS, state.currentQuestion)
        assertEquals(1, TriageEngine.stepNumber(state))

        state = TriageEngine.answer(state, yes = false)
        assertEquals(TriageQuestion.BREATHING_UNCONSCIOUS, state.currentQuestion)
        assertEquals(2, TriageEngine.stepNumber(state))

        state = TriageEngine.answer(state, yes = false)
        assertEquals(TriageOutcome.RouteToCardiac, state.outcome)
        assertNull(state.currentQuestion)
        assertEquals(2, state.history.size)
    }

    @Test
    fun unconsciousBreathingChecksBleedingThenTraumaOrUnknownBeforePls() {
        val base = TriageEngine.answer(TriageEngine.answer(TriageEngine.start(), yes = false), yes = true)
        assertEquals(TriageQuestion.BLEEDING_UNCONSCIOUS, base.currentQuestion)
        assertEquals(3, TriageEngine.stepNumber(base))

        val bleeding = TriageEngine.answer(base, yes = true)
        assertEquals(TriageOutcome.RouteToBleeding(alsoMonitorUnconscious = true), bleeding.outcome)
        assertEquals(3, bleeding.history.size)

        val noBleeding = TriageEngine.answer(base, yes = false)
        assertEquals(TriageQuestion.TRAUMA_OR_UNKNOWN_UNCONSCIOUS, noBleeding.currentQuestion)
        assertEquals(4, TriageEngine.stepNumber(noBleeding))

        val traumaOrUnknown = TriageEngine.answer(noBleeding, yes = true)
        assertEquals(TriageOutcome.RouteToBackSurveillance, traumaOrUnknown.outcome)
        assertEquals(4, traumaOrUnknown.history.size)

        val observedNonTrauma = TriageEngine.answer(noBleeding, yes = false)
        assertEquals(TriageOutcome.RouteToPls, observedNonTrauma.outcome)
        assertEquals(4, observedNonTrauma.history.size)
    }

    @Test
    fun consciousPathsFinishWithinThreeQuestionsAndBackWorks() {
        val conscious = TriageEngine.answer(TriageEngine.start(), yes = true)
        val bleeding = TriageEngine.answer(conscious, yes = true)
        assertEquals(TriageOutcome.RouteToBleeding(alsoMonitorUnconscious = false), bleeding.outcome)
        assertEquals(2, bleeding.history.size)

        val noBleeding = TriageEngine.answer(conscious, yes = false)
        assertEquals(TriageQuestion.CHOKING_CONSCIOUS, noBleeding.currentQuestion)

        val choking = TriageEngine.answer(noBleeding, yes = true)
        assertEquals(TriageOutcome.RouteToChoking, choking.outcome)
        assertEquals(3, choking.history.size)

        val others = TriageEngine.answer(noBleeding, yes = false)
        assertEquals(TriageOutcome.ShowConsciousProtocols, others.outcome)
        assertEquals(3, others.history.size)

        val back = TriageEngine.back(others)
        assertEquals(TriageQuestion.CHOKING_CONSCIOUS, back.currentQuestion)
        assertNull(back.outcome)
        assertEquals(2, back.history.size)
    }

    @Test
    fun everyQuestionHasNonBlankPromptAndHint() {
        TriageQuestion.entries.forEach { q ->
            assertTrue(TriageEngine.questionText(q).isNotBlank())
            assertNotNull(TriageEngine.questionHint(q))
        }
    }

    @Test
    fun consciousnessQuestionCoversNonVerbalChokingVictim() {
        val prompt = TriageEngine.questionText(TriageQuestion.CONSCIOUSNESS).lowercase()
        val hint = TriageEngine.questionHint(TriageQuestion.CONSCIOUSNESS).orEmpty().lowercase()
        assertTrue(prompt.contains("réagit") || prompt.contains("react"))
        assertTrue(hint.contains("étouffe") || hint.contains("choking"))
    }
}
