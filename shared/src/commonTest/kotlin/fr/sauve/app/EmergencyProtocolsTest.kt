package fr.sauve.app

import fr.sauve.app.data.VictimProfile
import fr.sauve.app.engine.BleedingProtocol
import fr.sauve.app.engine.CardiacProtocol
import fr.sauve.app.engine.ChokingProtocol
import fr.sauve.app.engine.RecoveryProtocol
import fr.sauve.app.ui.CardiacStep
import fr.sauve.app.ui.ChokingPhase
import fr.sauve.app.ui.EMERGENCY_COMMAND_MIN_HEIGHT_DP
import fr.sauve.app.ui.RecoverySubTopic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EmergencyProtocolsTest {

    @Test
    fun chokingProfilesFollowDistinctProtocols() {
        assertFalse(ChokingProtocol.usesInfantProtocol(VictimProfile.ADULT))
        assertFalse(ChokingProtocol.usesInfantProtocol(VictimProfile.CHILD))
        assertTrue(ChokingProtocol.usesInfantProtocol(VictimProfile.INFANT))
    }

    @Test
    fun chokingCollapseAlertVisibleOnlyDuringActiveObstruction() {
        assertFalse(ChokingProtocol.canCollapse(ChokingPhase.DIAGNOSIS))
        assertFalse(ChokingProtocol.canCollapse(ChokingPhase.PARTIAL_OBSTRUCTION))
        assertTrue(ChokingProtocol.canCollapse(ChokingPhase.BACK_BLOWS))
        assertTrue(ChokingProtocol.canCollapse(ChokingPhase.ABDOMINAL_THRUSTS))
        assertFalse(ChokingProtocol.canCollapse(ChokingPhase.SUCCESS_RESOLVED))
    }

    @Test
    fun chokingAlternatesFiveBackBlowsAndFiveThrusts() {
        var phase = ChokingPhase.BACK_BLOWS
        var count = 1

        // 1 -> 2 -> 3 -> 4 -> 5 -> (ABDOMINAL_THRUSTS, 1)
        repeat(4) { expectedStep ->
            val next = ChokingProtocol.nextAction(phase, count)
            phase = next.first
            count = next.second
            assertEquals(ChokingPhase.BACK_BLOWS, phase)
            assertEquals(expectedStep + 2, count)
        }
        val toThrusts = ChokingProtocol.nextAction(phase, count)
        assertEquals(ChokingPhase.ABDOMINAL_THRUSTS to 1, toThrusts)
        phase = toThrusts.first
        count = toThrusts.second

        // 1 -> 2 -> 3 -> 4 -> 5 -> (BACK_BLOWS, 1)
        repeat(4) { expectedStep ->
            val next = ChokingProtocol.nextAction(phase, count)
            phase = next.first
            count = next.second
            assertEquals(ChokingPhase.ABDOMINAL_THRUSTS, phase)
            assertEquals(expectedStep + 2, count)
        }
        val backToBlows = ChokingProtocol.nextAction(phase, count)
        assertEquals(ChokingPhase.BACK_BLOWS to 1, backToBlows)
    }

    @Test
    fun chokingNonCyclicPhasesDoNotAdvance() {
        listOf(
            ChokingPhase.DIAGNOSIS,
            ChokingPhase.PARTIAL_OBSTRUCTION,
            ChokingPhase.SUCCESS_RESOLVED,
        ).forEach { phase ->
            assertEquals(phase to 1, ChokingProtocol.nextAction(phase, 1))
        }
    }

    @Test
    fun bleedingTimerAndTourniquetValidation() {
        assertEquals("00:00", BleedingProtocol.formatCompressionDuration(-5L))
        assertEquals("00:00", BleedingProtocol.formatCompressionDuration(0L))
        assertEquals("01:05", BleedingProtocol.formatCompressionDuration(65L))
        assertEquals("15:00", BleedingProtocol.formatCompressionDuration(900L))

        assertTrue(BleedingProtocol.isValidTourniquetTime("00:00"))
        assertTrue(BleedingProtocol.isValidTourniquetTime("09:45"))
        assertTrue(BleedingProtocol.isValidTourniquetTime("23:59"))

        assertFalse(BleedingProtocol.isValidTourniquetTime(""))
        assertFalse(BleedingProtocol.isValidTourniquetTime("9:45"))
        assertFalse(BleedingProtocol.isValidTourniquetTime("24:00"))
        assertFalse(BleedingProtocol.isValidTourniquetTime("12:60"))
        assertFalse(BleedingProtocol.isValidTourniquetTime("ab:cd"))
        assertFalse(BleedingProtocol.isValidTourniquetTime("12:34:56"))
    }

    @Test
    fun recoveryTopicsAndBurnCoolingTimer() {
        assertEquals(
            setOf(RecoverySubTopic.PLS, RecoverySubTopic.BURNS, RecoverySubTopic.STROKE_FAST),
            RecoverySubTopic.entries.toSet(),
        )
        assertEquals(900, RecoveryProtocol.BURN_COOLING_SECONDS)
        assertEquals("15:00", RecoveryProtocol.formatBurnRemaining(RecoveryProtocol.BURN_COOLING_SECONDS))
        assertEquals(899, RecoveryProtocol.tickBurnTimer(900))
        assertEquals(0, RecoveryProtocol.tickBurnTimer(1))
        assertEquals(0, RecoveryProtocol.tickBurnTimer(0))
        assertEquals("00:00", RecoveryProtocol.formatBurnRemaining(-10))
    }

    @Test
    fun cardiacFixedCommandNavigationRespectsEmergencyAndTrainingModes() {
        assertNull(CardiacProtocol.previousStep(CardiacStep.CHECK_CONSCIOUSNESS, training = false))
        assertEquals(CardiacStep.CHECK_CONSCIOUSNESS, CardiacProtocol.previousStep(CardiacStep.RESPONDS, training = false))
        assertEquals(CardiacStep.CHECK_CONSCIOUSNESS, CardiacProtocol.previousStep(CardiacStep.CHECK_BREATHING, training = false))
        assertEquals(CardiacStep.CHECK_BREATHING, CardiacProtocol.previousStep(CardiacStep.CALL_ALERT, training = false))
        assertEquals(CardiacStep.CALL_ALERT, CardiacProtocol.previousStep(CardiacStep.CPR_ACTIVE, training = false, isRunning = false))
        assertNull(CardiacProtocol.previousStep(CardiacStep.CPR_ACTIVE, training = false, isRunning = true))

        CardiacStep.entries.forEach { step ->
            assertNull(CardiacProtocol.previousStep(step, training = true))
        }

        // Aucune réponse implicite aux étapes de diagnostic binaire.
        assertNull(CardiacProtocol.nextStep(CardiacStep.CHECK_CONSCIOUSNESS))
        assertNull(CardiacProtocol.nextStep(CardiacStep.RESPONDS))
        assertNull(CardiacProtocol.nextStep(CardiacStep.CHECK_BREATHING))
        assertEquals(CardiacStep.CPR_ACTIVE, CardiacProtocol.nextStep(CardiacStep.CALL_ALERT))
        assertNull(CardiacProtocol.nextStep(CardiacStep.CPR_ACTIVE))
    }

    @Test
    fun chokingFixedCommandNavigationRewindsAndAdvancesCleanly() {
        assertNull(ChokingProtocol.previousAction(ChokingPhase.DIAGNOSIS, 1))
        assertEquals(ChokingPhase.DIAGNOSIS to 1, ChokingProtocol.previousAction(ChokingPhase.PARTIAL_OBSTRUCTION, 1))
        assertEquals(ChokingPhase.DIAGNOSIS to 1, ChokingProtocol.previousAction(ChokingPhase.BACK_BLOWS, 1))
        assertEquals(ChokingPhase.BACK_BLOWS to 2, ChokingProtocol.previousAction(ChokingPhase.BACK_BLOWS, 3))
        assertEquals(ChokingPhase.BACK_BLOWS to 5, ChokingProtocol.previousAction(ChokingPhase.ABDOMINAL_THRUSTS, 1))
        assertEquals(ChokingPhase.ABDOMINAL_THRUSTS to 4, ChokingProtocol.previousAction(ChokingPhase.ABDOMINAL_THRUSTS, 5))
        assertEquals(ChokingPhase.DIAGNOSIS to 1, ChokingProtocol.previousAction(ChokingPhase.SUCCESS_RESOLVED, 1))

        // Aucune réponse implicite sur le diagnostic ou l'obstruction partielle.
        assertNull(ChokingProtocol.advanceFrom(ChokingPhase.DIAGNOSIS, 1))
        assertNull(ChokingProtocol.advanceFrom(ChokingPhase.PARTIAL_OBSTRUCTION, 1))
        assertEquals(ChokingPhase.BACK_BLOWS to 2, ChokingProtocol.advanceFrom(ChokingPhase.BACK_BLOWS, 1))
        assertEquals(ChokingPhase.ABDOMINAL_THRUSTS to 1, ChokingProtocol.advanceFrom(ChokingPhase.BACK_BLOWS, 5))
        assertEquals(ChokingPhase.BACK_BLOWS to 1, ChokingProtocol.advanceFrom(ChokingPhase.ABDOMINAL_THRUSTS, 5))
        assertNull(ChokingProtocol.advanceFrom(ChokingPhase.SUCCESS_RESOLVED, 1))
    }

    @Test
    fun emergencyCommandBarTargetMeetsMinimumSize() {
        assertTrue(EMERGENCY_COMMAND_MIN_HEIGHT_DP >= 56)
    }
}
