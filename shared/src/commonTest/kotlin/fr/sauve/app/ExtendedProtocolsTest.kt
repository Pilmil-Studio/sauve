package fr.sauve.app

import fr.sauve.app.data.EmergencyProtocolId
import fr.sauve.app.data.ExtendedProtocols
import fr.sauve.app.data.ProtocolTimerMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExtendedProtocolsTest {

    @Test
    fun allExpectedErc2025AndPsc2026ProtocolsExistAndAreComplete() {
        assertEquals(EmergencyProtocolId.entries.toSet(), ExtendedProtocols.ALL.map { it.id }.toSet())
        ExtendedProtocols.ALL.forEach { spec ->
            assertTrue(spec.titleFr.isNotBlank())
            assertTrue(spec.titleEn.isNotBlank())
            assertTrue(spec.summaryFr.isNotBlank())
            assertTrue(spec.summaryEn.isNotBlank())
            assertTrue(spec.stepsFr.size >= 4)
            assertTrue(spec.stepsEn.size >= 4)
            assertTrue(spec.warningsFr.size >= 2)
            assertTrue(spec.warningsEn.size >= 2)
            assertTrue(spec.sourceRef.isNotBlank())
        }
    }

    @Test
    fun timerModesMatchClinicalWorkflow() {
        assertEquals(ProtocolTimerMode.ONSET_TIMESTAMP, ExtendedProtocols.byId(EmergencyProtocolId.STROKE_FAST).timerMode)
        assertEquals(ProtocolTimerMode.EPINEPHRINE_SECOND_DOSE_5MIN, ExtendedProtocols.byId(EmergencyProtocolId.ANAPHYLAXIS).timerMode)
        assertEquals(ProtocolTimerMode.STOPWATCH, ExtendedProtocols.byId(EmergencyProtocolId.SEIZURES).timerMode)
        assertEquals(ProtocolTimerMode.COUNTDOWN_15MIN, ExtendedProtocols.byId(EmergencyProtocolId.BURNS).timerMode)
        assertEquals(300, ExtendedProtocols.EPINEPHRINE_SECOND_DOSE_SECONDS)
    }
}
