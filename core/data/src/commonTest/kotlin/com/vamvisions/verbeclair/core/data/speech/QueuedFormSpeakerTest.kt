package com.vamvisions.verbeclair.core.data.speech

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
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

    private fun TestScope.speaker() =
        QueuedFormSpeaker(
            startEngine = { CompletableDeferred<SpeechEngine?>().also { starts += it }.await() },
            scope = backgroundScope,
        )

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
}

internal class FakeSpeechEngine : SpeechEngine {
    val calls = mutableListOf<String>()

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
