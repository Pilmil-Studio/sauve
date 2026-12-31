package fr.sauve.app

import fr.sauve.app.engine.BleedingSession
import fr.sauve.app.engine.SpeechUiState
import fr.sauve.app.platform.Metronome
import fr.sauve.app.platform.ReviewReminderPort
import fr.sauve.app.platform.SauvePlatform
import fr.sauve.app.platform.Speech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SauveNavigatorTest {

    private class FakePlatform : SauvePlatform {
        var metronomeStops = 0
        var speechStops = 0

        override val metronome: Metronome = object : Metronome {
            override fun start(
                bpm: Int,
                cycleLength: Int,
                continuous: Boolean,
                onTick: (compressionIndex: Int, isBreathPhase: Boolean, totalElapsedSeconds: Long) -> Unit,
            ) {}

            override fun stop() {
                metronomeStops++
            }

            override var beatSoundEnabled: Boolean = true
            override fun pulse() {}
        }

        override val speech: Speech = object : Speech {
            override var isVoiceEnabled: Boolean = true
            override val uiState: StateFlow<SpeechUiState> = MutableStateFlow(SpeechUiState())
            override fun speak(text: String, flush: Boolean) {}
            override fun stop() {
                speechStops++
            }
        }

        override val reviewReminder: ReviewReminderPort? = null
        override val versionName: String = "1.0.0-test"
        override fun dial(number: String) {}
        override fun sms(number: String) {}
        override val canOpenStore: Boolean = false
        override fun openStore(appId: String) {}
    }

    @Test
    fun screenFromNameResolvesAllEntriesAndRejectsInvalid() {
        assertEquals(12, Screen.entries.size)
        Screen.entries.forEach { screen ->
            assertEquals(screen, Screen.fromName(screen.name))
        }
        assertNull(Screen.fromName(null))
        assertNull(Screen.fromName(""))
        assertNull(Screen.fromName("UNKNOWN"))
        assertNull(Screen.fromName("home"))
    }

    @Test
    fun screenExtraConstantMatchesExpectedKey() {
        assertEquals("fr.sauve.SCREEN", Screen.EXTRA)
    }

    @Test
    fun navigatorStartsAtInitialScreen() {
        assertEquals(Screen.HOME, SauveNavigator(Screen.HOME).current)
        assertEquals(Screen.CARDIAC, SauveNavigator(Screen.CARDIAC).current)
        assertEquals(Screen.TRAINING, SauveNavigator(Screen.TRAINING).current)
    }

    @Test
    fun navigatorGoStopsMetronomeAndSpeechAndUpdatesCurrent() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.HOME)

        navigator.go(Screen.CARDIAC, platform)
        assertEquals(Screen.CARDIAC, navigator.current)
        assertEquals(1, platform.metronomeStops)
        assertEquals(1, platform.speechStops)

        navigator.go(Screen.RECOVERY, platform)
        assertEquals(Screen.RECOVERY, navigator.current)
        assertEquals(2, platform.metronomeStops)
        assertEquals(2, platform.speechStops)

        navigator.go(Screen.HOME, platform)
        assertEquals(Screen.HOME, navigator.current)
        assertEquals(3, platform.metronomeStops)
        assertEquals(3, platform.speechStops)
    }

    @Test
    fun confirmationOnlyWhenMassageRunningAndLeaving() {
        for (current in Screen.entries) {
            for (target in Screen.entries) {
                assertFalse(shouldConfirmLeaving(current, false, target))
                val expectedWhenRunning =
                    (current == Screen.CARDIAC || current == Screen.TRAINING) && target != current
                assertEquals(expectedWhenRunning, shouldConfirmLeaving(current, true, target))
            }
        }
    }

    @Test
    fun confirmPendingWithoutPendingIsNoOp() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.HOME)
        navigator.confirmPending(platform)
        assertEquals(Screen.HOME, navigator.current)
        assertEquals(0, platform.metronomeStops)
        assertEquals(0, platform.speechStops)
    }

    @Test
    fun voiceAndSoundTogglesPersistAndLeavingStopsBoth() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.CARDIAC)

        platform.metronome.beatSoundEnabled = false
        platform.speech.isVoiceEnabled = false
        assertFalse(platform.metronome.beatSoundEnabled)
        assertFalse(platform.speech.isVoiceEnabled)

        navigator.massageRunning = true
        navigator.go(Screen.RECOVERY, platform)
        assertEquals(Screen.RECOVERY, navigator.pendingScreen)
        assertEquals(0, platform.metronomeStops)
        assertEquals(0, platform.speechStops)

        navigator.confirmPending(platform)
        assertEquals(Screen.RECOVERY, navigator.current)
        assertFalse(navigator.massageRunning)
        assertEquals(1, platform.metronomeStops)
        assertEquals(1, platform.speechStops)
    }

    @Test
    fun goDuringMassageWaitsForConfirmation() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.CARDIAC)
        navigator.massageRunning = true

        navigator.go(Screen.HOME, platform)
        assertEquals(Screen.CARDIAC, navigator.current)
        assertEquals(Screen.HOME, navigator.pendingScreen)
        assertEquals(0, platform.metronomeStops)

        navigator.cancelPending()
        assertNull(navigator.pendingScreen)
        assertEquals(Screen.CARDIAC, navigator.current)

        navigator.go(Screen.HOME, platform)
        navigator.confirmPending(platform)
        assertEquals(Screen.HOME, navigator.current)
        assertNull(navigator.pendingScreen)
        assertFalse(navigator.massageRunning)
        assertEquals(1, platform.metronomeStops)
    }

    @Test
    fun bleedingSessionSurvivesLeavingAndReopening() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.BLEEDING)
        navigator.bleeding.start(1_000L, "10:00")
        navigator.bleeding.tourniquetTime = "10:02"

        navigator.go(Screen.HOME, platform)
        navigator.go(Screen.BLEEDING, platform)

        assertEquals(1_000L, navigator.bleeding.startedAtMillis)
        assertEquals("10:00", navigator.bleeding.startedAtTime)
        assertEquals("10:02", navigator.bleeding.tourniquetTime)
    }

    @Test
    fun bleedingSessionStartIsIdempotent() {
        val session = BleedingSession()
        session.start(1_000L, "10:00")
        session.start(90_000L, "10:01")

        assertEquals(1_000L, session.startedAtMillis)
        assertEquals("10:00", session.startedAtTime)
    }

    @Test
    fun bleedingSessionClearForgetsEverythingAndAllowsRestart() {
        val session = BleedingSession(1_000L, "10:00", "10:02")
        session.clear()

        assertNull(session.startedAtMillis)
        assertNull(session.startedAtTime)
        assertNull(session.tourniquetTime)

        session.start(5_000L, "11:00")
        assertEquals(5_000L, session.startedAtMillis)
    }

    @Test
    fun bleedingElapsedSecondsNeverNegative() {
        val session = BleedingSession()
        assertEquals(0L, session.elapsedSeconds(50_000L))

        session.start(10_000L, "10:00")
        assertEquals(0L, session.elapsedSeconds(10_999L))
        assertEquals(75L, session.elapsedSeconds(85_500L))
        assertEquals(0L, session.elapsedSeconds(2_000L))
    }

    @Test
    fun savedNavigatorRestoresScreenAndBleedingSession() {
        val navigator = SauveNavigator(Screen.BLEEDING, BleedingSession(1_000L, "10:00", "10:02"))

        val restored = restoreNavigator(saveNavigator(navigator), Screen.HOME)

        assertEquals(Screen.BLEEDING, restored.current)
        assertEquals(1_000L, restored.bleeding.startedAtMillis)
        assertEquals("10:00", restored.bleeding.startedAtTime)
        assertEquals("10:02", restored.bleeding.tourniquetTime)
    }

    @Test
    fun savedNavigatorKeepsAbsentValuesAbsent() {
        val restored = restoreNavigator(saveNavigator(SauveNavigator(Screen.GUIDE)), Screen.HOME)

        assertEquals(Screen.GUIDE, restored.current)
        assertNull(restored.bleeding.startedAtMillis)
        assertNull(restored.bleeding.startedAtTime)
        assertNull(restored.bleeding.tourniquetTime)
    }

    @Test
    fun restoreFallsBackOnUnknownScreen() {
        assertEquals(Screen.CARDIAC, restoreNavigator(emptyList(), Screen.CARDIAC).current)
        assertEquals(Screen.CARDIAC, restoreNavigator(listOf("UNKNOWN"), Screen.CARDIAC).current)
    }

    @Test
    fun goToCurrentScreenDuringMassageKeepsMetronomeAndSpeechRunning() {
        listOf(Screen.CARDIAC, Screen.TRAINING).forEach { screen ->
            val platform = FakePlatform()
            val navigator = SauveNavigator(screen)
            navigator.massageRunning = true

            navigator.go(screen, platform)

            assertEquals(screen, navigator.current)
            assertTrue(navigator.massageRunning)
            assertNull(navigator.pendingScreen)
            assertEquals(0, platform.metronomeStops)
            assertEquals(0, platform.speechStops)
        }
    }

    @Test
    fun goToCurrentScreenCancelsPendingLeaveWithoutStopping() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.CARDIAC)
        navigator.massageRunning = true

        navigator.go(Screen.HOME, platform)
        assertEquals(Screen.HOME, navigator.pendingScreen)

        navigator.go(Screen.CARDIAC, platform)
        assertEquals(Screen.CARDIAC, navigator.current)
        assertTrue(navigator.massageRunning)
        assertNull(navigator.pendingScreen)
        assertEquals(0, platform.metronomeStops)
        assertEquals(0, platform.speechStops)
    }

    @Test
    fun goToCurrentScreenOnOtherScreenDoesNotStopSpeechOrMetronome() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.BLEEDING)

        navigator.go(Screen.BLEEDING, platform)

        assertEquals(Screen.BLEEDING, navigator.current)
        assertEquals(0, platform.metronomeStops)
        assertEquals(0, platform.speechStops)
    }

    @Test
    fun genericNavigationResetsStaleProfileCardiacStepAndBleedingWarning() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.CHOKING)

        navigator.openCardiacFromChoking(fr.sauve.app.data.VictimProfile.INFANT, platform)
        assertEquals(fr.sauve.app.data.VictimProfile.INFANT, navigator.activeVictimProfile)
        assertEquals(fr.sauve.app.ui.CardiacStep.CALL_ALERT, navigator.cardiacInitialStep)

        navigator.go(Screen.PROTOCOL, platform)
        navigator.go(Screen.CARDIAC, platform)
        assertEquals(fr.sauve.app.data.VictimProfile.ADULT, navigator.activeVictimProfile)
        assertEquals(fr.sauve.app.ui.CardiacStep.CHECK_CONSCIOUSNESS, navigator.cardiacInitialStep)

        navigator.openCardiacFromChoking(fr.sauve.app.data.VictimProfile.CHILD, platform)
        navigator.go(Screen.TRIAGE, platform)
        navigator.openCardiacFromTriage(platform)
        assertEquals(fr.sauve.app.data.VictimProfile.ADULT, navigator.activeVictimProfile)
        assertEquals(fr.sauve.app.ui.CardiacStep.CALL_ALERT, navigator.cardiacInitialStep)

        navigator.openBleedingFromTriage(alsoMonitorUnconscious = true, platform)
        assertTrue(navigator.bleedingUnconsciousWarning)
        navigator.go(Screen.GUIDE, platform)
        navigator.go(Screen.BLEEDING, platform)
        assertFalse(navigator.bleedingUnconsciousWarning)
    }

    @Test
    fun infantProfileFlowsFromTriageToChokingAndFromChokingToCardiacAndResetsOnDirectOpen() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.TRIAGE)

        navigator.openChokingFromTriage(platform, fr.sauve.app.data.VictimProfile.INFANT)
        assertEquals(Screen.CHOKING, navigator.current)
        assertEquals(fr.sauve.app.data.VictimProfile.INFANT, navigator.activeVictimProfile)

        val restoredChoking = restoreNavigator(saveNavigator(navigator), Screen.HOME)
        assertEquals(Screen.CHOKING, restoredChoking.current)
        assertEquals(fr.sauve.app.data.VictimProfile.INFANT, restoredChoking.activeVictimProfile)

        navigator.openCardiacFromChoking(navigator.activeVictimProfile, platform)
        assertEquals(Screen.CARDIAC, navigator.current)
        assertEquals(fr.sauve.app.data.VictimProfile.INFANT, navigator.activeVictimProfile)
        assertEquals(fr.sauve.app.ui.CardiacStep.CALL_ALERT, navigator.cardiacInitialStep)

        navigator.go(Screen.HOME, platform)
        navigator.go(Screen.CHOKING, platform)
        assertEquals(fr.sauve.app.data.VictimProfile.ADULT, navigator.activeVictimProfile)
    }

    @Test
    fun recoveryBackSurveillanceFromTriagePersistsAndResetsOnDirectOpen() {
        val platform = FakePlatform()
        val navigator = SauveNavigator(Screen.TRIAGE)

        navigator.openRecoveryFromTriage(leaveOnBack = true, platform)
        assertEquals(Screen.RECOVERY, navigator.current)
        assertTrue(navigator.recoveryLeaveOnBack)

        val restored = restoreNavigator(saveNavigator(navigator), Screen.HOME)
        assertEquals(Screen.RECOVERY, restored.current)
        assertTrue(restored.recoveryLeaveOnBack)

        navigator.go(Screen.HOME, platform)
        navigator.go(Screen.RECOVERY, platform)
        assertFalse(navigator.recoveryLeaveOnBack)
    }
}
