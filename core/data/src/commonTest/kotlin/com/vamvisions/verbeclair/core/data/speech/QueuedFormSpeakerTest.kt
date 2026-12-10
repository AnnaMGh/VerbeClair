package com.vamvisions.verbeclair.core.data.speech

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import kotlin.test.Test

class QueuedFormSpeakerTest {
    private val engines = mutableListOf<FakeSpeechEngine>()
    private val speaker =
        QueuedFormSpeaker { onInit -> FakeSpeechEngine(onInit).also { engines += it } }

    private class FakeSpeechEngine(val onInit: (Boolean) -> Unit) : SpeechEngine {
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

    @Test
    fun noEngineIsCreatedBeforeTheFirstTap() {
        speaker.stop()

        assertThat(engines).isEmpty()
    }

    @Test
    fun aTapBeforeTheEngineIsReadyIsSpokenOnceItIs() {
        speaker.speak("je termine")
        assertThat(engines.single().calls).isEmpty()

        engines.single().onInit(true)

        assertThat(engines.single().calls).containsExactly("speak je termine")
    }

    @Test
    fun onlyTheLastTapBeforeTheEngineIsReadyIsSpoken() {
        speaker.speak("je termine")
        speaker.speak("tu termines")

        engines.single().onInit(true)

        assertThat(engines.single().calls).containsExactly("speak tu termines")
    }

    @Test
    fun aReadyEngineSpeaksAtOnceAndIsReused() {
        speaker.speak("je termine")
        engines.single().onInit(true)

        speaker.speak("je termine")

        assertThat(engines.single().calls).containsExactly("speak je termine", "speak je termine")
    }

    @Test
    fun stopStopsTheEngine() {
        speaker.speak("je termine")
        engines.single().onInit(true)

        speaker.stop()

        assertThat(engines.single().calls).containsExactly("speak je termine", "stop")
    }

    @Test
    fun stopForgetsATapThatIsStillWaiting() {
        speaker.speak("je termine")
        speaker.stop()

        engines.single().onInit(true)

        assertThat(engines.single().calls).containsExactly("stop")
    }

    @Test
    fun aFailedStartIsRetriedOnTheNextTap() {
        speaker.speak("je termine")
        engines.single().onInit(false)

        speaker.speak("tu termines")
        engines.last().onInit(true)

        assertThat(engines.size).isEqualTo(2)
        assertThat(engines.first().calls).containsExactly("shutdown")
        assertThat(engines.last().calls).containsExactly("speak tu termines")
    }

    /** `TextToSpeech` may report a failure from inside its constructor. */
    @Test
    fun aStartThatFailsAtOnceIsAlsoShutDown() {
        val failed = mutableListOf<FakeSpeechEngine>()
        val failing =
            QueuedFormSpeaker { onInit ->
                FakeSpeechEngine(onInit).also {
                    failed += it
                    onInit(false)
                }
            }

        failing.speak("je termine")
        failing.speak("je termine")

        assertThat(failed.size).isEqualTo(2)
        assertThat(failed.first().calls).containsExactly("shutdown")
    }
}
