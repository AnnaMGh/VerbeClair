package com.vamvisions.verbeclair.core.data.speech

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker
import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QueuedFormSpeakerTest {
    private val engine = FakeSpeechEngine()

    /** One entry for each start of the engine; completing it ends that start. */
    private val starts = mutableListOf<CompletableDeferred<SpeechEngine?>>()

    private var installs = 0

    private fun TestScope.speaker(canInstallVoice: Boolean = false) =
        QueuedFormSpeaker(
            startEngine = { CompletableDeferred<SpeechEngine?>().also { starts += it }.await() },
            scope = backgroundScope,
            canInstallVoice = canInstallVoice,
            openVoiceInstallation = { installs++ },
        )

    /** A tap whose outcome the test does not look at. */
    private fun FormSpeaker.speak(text: String) = speak(text, onNoFrenchVoice = {})

    private fun runSpeakerTest(block: suspend TestScope.() -> Unit) = runTest(UnconfinedTestDispatcher(), testBody = block)

    @Test
    fun noEngineIsStartedBeforeTheFirstTap() =
        runSpeakerTest {
            speaker().stop()

            assertThat(starts).isEmpty()
        }

    @Test
    fun aTapBeforeTheEngineIsReadyIsSpokenOnceItIs() =
        runSpeakerTest {
            speaker().speak("je termine")
            assertThat(engine.calls).isEmpty()

            starts.single().complete(engine)

            assertThat(engine.calls).containsExactly("speak je termine")
        }

    @Test
    fun onlyTheLastTapBeforeTheEngineIsReadyIsSpoken() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.speak("je termine")
            speaker.speak("tu termines")
            speaker.speak("il termine")

            starts.single().complete(engine)

            assertThat(engine.calls).containsExactly("speak il termine")
        }

    @Test
    fun aReadyEngineSpeaksAtOnceAndIsReused() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.speak("je termine")
            starts.single().complete(engine)

            speaker.speak("je termine")

            assertThat(starts).hasSize(1)
            assertThat(engine.calls).containsExactly("speak je termine", "speak je termine")
        }

    @Test
    fun stopStopsTheEngine() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.speak("je termine")
            starts.single().complete(engine)

            speaker.stop()

            assertThat(engine.calls).containsExactly("speak je termine", "stop")
        }

    @Test
    fun stopForgetsATapThatIsStillWaiting() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.speak("je termine")
            speaker.stop()

            starts.single().complete(engine)

            assertThat(engine.calls).containsExactly("stop")
        }

    @Test
    fun aFailedStartIsRetriedOnTheNextTap() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.speak("je termine")
            starts.single().complete(null)

            speaker.speak("tu termines")
            starts.last().complete(engine)

            assertThat(starts).hasSize(2)
            assertThat(engine.calls).containsExactly("speak tu termines")
        }

    @Test
    fun aTapMadeDuringAFailedStartIsDroppedWithIt() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.speak("je termine")
            speaker.speak("tu termines")

            starts.single().complete(null)

            assertThat(starts).hasSize(1)
        }

    @Test
    fun theSpeakerIsAvailableUntilTheDeviceWasLookedAt() =
        runSpeakerTest {
            assertThat(speaker().availability.value).isEqualTo(SpeechAvailability.Available)
        }

    @Test
    fun refreshingStartsTheEngineAndReportsAFrenchVoice() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.refreshAvailability()
            starts.single().complete(engine)

            assertThat(speaker.availability.value).isEqualTo(SpeechAvailability.Available)
            assertThat(engine.calls).isEmpty()
        }

    @Test
    fun refreshingReportsNoFrenchVoice() =
        runSpeakerTest {
            val speaker = speaker()
            engine.hasFrenchVoice = false
            speaker.refreshAvailability()
            starts.single().complete(engine)

            assertThat(speaker.availability.value).isEqualTo(SpeechAvailability.NoFrenchVoice)
        }

    @Test
    fun aVoiceInstalledMeanwhileIsFoundByTheNextRefresh() =
        runSpeakerTest {
            val speaker = speaker()
            engine.hasFrenchVoice = false
            speaker.refreshAvailability()
            starts.single().complete(engine)

            engine.hasFrenchVoice = true
            speaker.refreshAvailability()

            assertThat(starts).hasSize(1)
            assertThat(speaker.availability.value).isEqualTo(SpeechAvailability.Available)
        }

    @Test
    fun anEngineThatCannotStartIsUnavailableAndRetriedOnTheNextRefresh() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.refreshAvailability()
            starts.single().complete(null)
            assertThat(speaker.availability.value).isEqualTo(SpeechAvailability.Unavailable)

            speaker.refreshAvailability()
            starts.last().complete(engine)

            assertThat(starts).hasSize(2)
            assertThat(speaker.availability.value).isEqualTo(SpeechAvailability.Available)
        }

    @Test
    fun nothingIsSpokenWithoutAFrenchVoice() =
        runSpeakerTest {
            val speaker = speaker()
            engine.hasFrenchVoice = false
            speaker.speak("je termine")
            starts.single().complete(engine)

            assertThat(engine.calls).isEmpty()
            assertThat(speaker.availability.value).isEqualTo(SpeechAvailability.NoFrenchVoice)
        }

    @Test
    fun aTapMadeWhileTheEngineStartsReportsThatThereIsNoFrenchVoice() =
        runSpeakerTest {
            val speaker = speaker()
            val reports = mutableListOf<SpeechAvailability>()
            engine.hasFrenchVoice = false
            speaker.speak("je termine", onNoFrenchVoice = { reports += speaker.availability.value })
            assertThat(reports).isEmpty()

            starts.single().complete(engine)

            assertThat(reports).containsExactly(SpeechAvailability.NoFrenchVoice)
        }

    @Test
    fun onlyTheLastTapReportsThatThereIsNoFrenchVoice() =
        runSpeakerTest {
            val speaker = speaker()
            val reports = mutableListOf<String>()
            engine.hasFrenchVoice = false
            speaker.speak("je termine", onNoFrenchVoice = { reports += "je termine" })
            speaker.speak("tu termines", onNoFrenchVoice = { reports += "tu termines" })

            starts.single().complete(engine)

            assertThat(reports).containsExactly("tu termines")
        }

    @Test
    fun aTapOnAReadyEngineThatLostItsFrenchVoiceReportsIt() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.refreshAvailability()
            starts.single().complete(engine)
            var reports = 0

            engine.hasFrenchVoice = false
            speaker.speak("je termine", onNoFrenchVoice = { reports++ })

            assertThat(reports).isEqualTo(1)
        }

    @Test
    fun aTapThatIsSpokenReportsNothing() =
        runSpeakerTest {
            var reports = 0
            speaker().speak("je termine", onNoFrenchVoice = { reports++ })

            starts.single().complete(engine)

            assertThat(reports).isEqualTo(0)
        }

    @Test
    fun aTapStoppedBeforeTheEngineIsReadyReportsNothing() =
        runSpeakerTest {
            val speaker = speaker()
            var reports = 0
            engine.hasFrenchVoice = false
            speaker.speak("je termine", onNoFrenchVoice = { reports++ })
            speaker.stop()

            starts.single().complete(engine)

            assertThat(reports).isEqualTo(0)
        }

    @Test
    fun aRefreshDoesNotDropATapThatIsStillWaiting() =
        runSpeakerTest {
            val speaker = speaker()
            speaker.speak("je termine")
            speaker.refreshAvailability()

            starts.single().complete(engine)

            assertThat(engine.calls).containsExactly("speak je termine")
        }

    @Test
    fun theInstallationOpensOnlyWhereItCanBeOffered() =
        runSpeakerTest {
            val android = speaker(canInstallVoice = true)
            val ios = speaker(canInstallVoice = false)

            android.installVoice()
            ios.installVoice()

            assertThat(android.canInstallVoice).isTrue()
            assertThat(ios.canInstallVoice).isFalse()
            assertThat(installs).isEqualTo(1)
        }
}

internal class FakeSpeechEngine : SpeechEngine {
    val calls = mutableListOf<String>()

    var hasFrenchVoice = true

    override fun hasFrenchVoice(): Boolean = hasFrenchVoice

    override fun speak(text: String) {
        calls += "speak $text"
    }

    override fun stop() {
        calls += "stop"
    }

    override fun shutdown() {
        calls += "shutdown"
    }
}
