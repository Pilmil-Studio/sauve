package fr.sauve.app.feedback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewPromptTest {
    @Test
    fun nextCountIncrementsOnlyOnNewDayUpToMinDays() {
        assertEquals(1, ReviewPrompt.nextCount(0, Long.MIN_VALUE, 100L))
        assertEquals(1, ReviewPrompt.nextCount(1, 100L, 100L))
        assertEquals(2, ReviewPrompt.nextCount(1, 100L, 101L))
        assertEquals(5, ReviewPrompt.nextCount(5, 104L, 105L))
    }

    @Test
    fun eligibleBlocksEmergencyAndRequiresPlayStoreDaysAndCalmPractice() {
        assertTrue(
            ReviewPrompt.eligible(
                days = 5,
                calmPracticeCompleted = true,
                done = false,
                play = true,
                inEmergency = false,
            ),
        )
        assertFalse(
            ReviewPrompt.eligible(
                days = 5,
                calmPracticeCompleted = true,
                done = false,
                play = true,
                inEmergency = true,
            ),
        )
        assertFalse(
            ReviewPrompt.eligible(
                days = 4,
                calmPracticeCompleted = true,
                done = false,
                play = true,
                inEmergency = false,
            ),
        )
        assertFalse(
            ReviewPrompt.eligible(
                days = 5,
                calmPracticeCompleted = false,
                done = false,
                play = true,
                inEmergency = false,
            ),
        )
        assertFalse(
            ReviewPrompt.eligible(
                days = 5,
                calmPracticeCompleted = true,
                done = true,
                play = true,
                inEmergency = false,
            ),
        )
        assertFalse(
            ReviewPrompt.eligible(
                days = 5,
                calmPracticeCompleted = true,
                done = false,
                play = false,
                inEmergency = false,
            ),
        )
    }
}
