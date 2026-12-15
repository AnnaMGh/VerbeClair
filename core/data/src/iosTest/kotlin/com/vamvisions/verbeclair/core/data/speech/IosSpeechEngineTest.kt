package com.vamvisions.verbeclair.core.data.speech

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import kotlin.test.Test

class IosSpeechEngineTest {
    private val events = mutableListOf<String>()
    private val synthesizer = FakeSynthesizer(events)
    private val audioSession = FakeSpeechAudioSession(events)
    private val engine = IosSpeechEngine(synthesizer, audioSession)

    @Test
    fun speakingOpensTheAudioSessionThenSaysTheText() {
        engine.speak("je termine")

        assertThat(events).containsExactly("activate", "speak je termine")
    }

    @Test
    fun theAudioSessionIsClosedWhenTheFormHasEnded() {
        engine.speak("je termine")

        synthesizer.finishSpeaking()

        assertThat(events).containsExactly("activate", "speak je termine", "deactivate")
    }

    @Test
    fun stoppingStopsTheSynthesizer() {
        engine.stop()

        assertThat(synthesizer.stopCount).isEqualTo(1)
    }

    @Test
    fun speakingAgainSaysTheNewTextFromItsStart() {
        engine.speak("je termine")
        engine.speak("tu termines")

        assertThat(synthesizer.spoken).containsExactly("je termine", "tu termines")
    }

    @Test
    fun noEngineWithoutAFrenchVoice() {
        synthesizer.hasFrenchVoice = false

        assertThat(iosSpeechEngineOrNull(synthesizer, audioSession)).isNull()
        assertThat(events).isEmpty()
    }

    @Test
    fun anEngineWithAFrenchVoice() {
        assertThat(iosSpeechEngineOrNull(synthesizer, audioSession)).isNotNull()
    }
}
