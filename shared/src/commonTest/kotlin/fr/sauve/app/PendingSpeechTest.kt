package fr.sauve.app

import fr.sauve.app.engine.PendingSpeech
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PendingSpeechTest {

    @Test
    fun aFlushedInstructionReplacesWhatWasWaiting() {
        val pending = PendingSpeech()
        pending.add("ancienne", flush = true)
        pending.add("nouvelle", flush = true)
        assertEquals(listOf("nouvelle"), pending.drain())
    }

    @Test
    fun queuedInstructionsKeepTheirOrderAndAreCapped() {
        val pending = PendingSpeech(maxSize = 2)
        pending.add("a", flush = true)
        pending.add("b", flush = false)
        pending.add("c", flush = false)
        assertEquals(listOf("b", "c"), pending.drain())
    }

    @Test
    fun stopLeavesNothingToPlayLater() {
        val pending = PendingSpeech()
        pending.add("Appuyez sur la plaie", flush = true)
        pending.clear()
        assertTrue(pending.drain().isEmpty())
    }

    @Test
    fun drainEmptiesTheWait() {
        val pending = PendingSpeech()
        pending.add("a", flush = true)
        assertEquals(listOf("a"), pending.drain())
        assertTrue(pending.drain().isEmpty())
    }
}
