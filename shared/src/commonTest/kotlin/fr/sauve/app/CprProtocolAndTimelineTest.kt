package fr.sauve.app

import fr.sauve.app.data.VictimProfile
import fr.sauve.app.engine.ChokingProfileRules
import fr.sauve.app.engine.CprEventKind
import fr.sauve.app.engine.CprProtocol
import fr.sauve.app.engine.CprTimelineSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CprProtocolAndTimelineTest {

    @Test
    fun cprCycleAndInitialBreathsMatchAgeProfile() {
        assertEquals(30, CprProtocol.cycleLength(VictimProfile.ADULT))
        assertEquals(0, CprProtocol.specFor(VictimProfile.ADULT).initialBreaths)

        assertEquals(15, CprProtocol.cycleLength(VictimProfile.CHILD))
        assertEquals(5, CprProtocol.specFor(VictimProfile.CHILD).initialBreaths)

        assertEquals(15, CprProtocol.cycleLength(VictimProfile.INFANT))
        assertEquals(5, CprProtocol.specFor(VictimProfile.INFANT).initialBreaths)

        VictimProfile.entries.forEach { profile ->
            val spec = CprProtocol.specFor(profile)
            assertTrue(spec.depthLabel().isNotBlank())
            assertTrue(spec.handsInstruction().isNotBlank())
            assertTrue(spec.aedPadsInstruction().isNotBlank())
            assertTrue(spec.breathsNote().isNotBlank())
            assertTrue(spec.airwayOpenInstruction().isNotBlank())
            assertTrue(spec.breathsVoicePrompt().isNotBlank())
        }

        val infantSpec = CprProtocol.specFor(VictimProfile.INFANT)
        assertTrue(infantSpec.airwayOpenFr.contains("neutre"))
        assertTrue(infantSpec.breathsVoiceFr.contains("bouche et nez"))
        assertFalse(infantSpec.breathsVoiceFr.contains("nez pincé"))
        assertTrue(infantSpec.initialBreathsInstructionFr.contains("5 insufflations"))
        assertFalse(infantSpec.initialBreathsInstructionFr.contains("Sinon continuez"))
        assertTrue(CprProtocol.specFor(VictimProfile.CHILD).initialBreathsInstructionFr.contains("5 insufflations"))
    }

    @Test
    fun countVoiceRespectsCycleLength() {
        assertTrue(CprProtocol.shouldSpeakCountForCycle(10, continuous = true, cycleLength = 30))
        assertTrue(CprProtocol.shouldSpeakCountForCycle(30, continuous = true, cycleLength = 30))
        assertFalse(CprProtocol.shouldSpeakCountForCycle(30, continuous = false, cycleLength = 30))
        assertFalse(CprProtocol.shouldSpeakCountForCycle(30, continuous = false, cycleLength = 15))
        assertTrue(CprProtocol.shouldSpeakCountForCycle(10, continuous = false, cycleLength = 15))
        assertTrue(CprProtocol.shouldSpeakCountForCycle(20, continuous = false, cycleLength = 15))
        assertFalse(CprProtocol.shouldSpeakCountForCycle(0, continuous = true, cycleLength = 30))
    }

    @Test
    fun chokingRulesDifferentiateAdultChildInfant() {
        val adult = ChokingProfileRules.specFor(VictimProfile.ADULT)
        val child = ChokingProfileRules.specFor(VictimProfile.CHILD)
        val infant = ChokingProfileRules.specFor(VictimProfile.INFANT)

        assertTrue(adult.specialNoteFr.contains("enceinte"))
        assertTrue(child.specialNoteFr.contains("15 : 2"))
        assertTrue(infant.thrustTitleFr.contains("thoraciques"))
        assertTrue(infant.thrustInstructionFr.contains("Jamais sur le ventre"))
    }

    @Test
    fun timelineRecordsHandoverEventsAndRoundTripsSerialization() {
        val timeline = CprTimelineSession()
        assertNull(timeline.startedAtTime)
        assertEquals(0, timeline.shockCount)

        timeline.recordCprStartOrResume("14:32", 0L)
        timeline.recordCallPlaced("14:33", 45L)
        timeline.recordAedPadsPlaced("14:35", 180L)
        timeline.recordAedPadsPlaced("14:36", 200L) // idempotent
        assertEquals(1, timeline.events.count { it.kind == CprEventKind.AED_PADS_PLACED })

        assertEquals(1, timeline.recordAedShock("14:36", 220L))
        assertEquals(2, timeline.recordAedShock("14:38", 340L))
        timeline.recordCprPaused("14:39", 400L)
        timeline.recordCprStartOrResume("14:39", 405L)
        assertEquals(CprEventKind.CPR_RESUMED, timeline.events.last().kind)

        val summary = timeline.handoverSummary(405L)
        assertTrue(summary.contains("14:32"))
        assertTrue(summary.contains("14:35"))
        assertTrue(summary.contains("2"))
        assertTrue(summary.contains("06:45"))

        val serialized = timeline.serialize()
        val restored = CprTimelineSession()
        restored.restoreFrom(serialized)
        assertEquals(timeline.events, restored.events)
        assertEquals(2, restored.shockCount)
        assertTrue(restored.aedPadsPlaced)
        assertEquals("14:32", restored.startedAtTime)
        assertEquals("14:35", restored.aedPlacedAtTime)

        restored.clear()
        assertTrue(restored.events.isEmpty())
        assertFalse(restored.aedPadsPlaced)
        assertEquals(0, restored.shockCount)
    }
}
