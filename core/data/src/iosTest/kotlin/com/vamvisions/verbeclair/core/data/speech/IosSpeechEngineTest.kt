package com.vamvisions.verbeclair.core.data.speech

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import kotlin.test.Test

class IosSpeechEngineTest {
    private val calls = mutableListOf<String>()
    private var end: (() -> Unit)? = null

    private val synthesizer =
        object : Synthesizer {
            override var hasFrenchVoice = true

            override fun speak(text: String, onEnd: () -> Unit) {
                calls += "speak $text"
                end = onEnd
            }

            override fun stop() {
                calls += "stop"
            }
        }

    private val audioSession =
        object : SpeechAudioSession {
            override fun activate() {
                calls += "activate"
            }

            override fun deactivate() {
                calls += "deactivate"
            }
        }

    private val engine = IosSpeechEngine(synthesizer, audioSession)

    @Test
    fun speakingOpensTheAudioSessionThenSaysTheText() {
        engine.speak("je termine")

        assertThat(calls).containsExactly("activate", "speak je termine")
    }

    @Test
    fun theAudioSessionIsClosedWhenTheFormHasEnded() {
        engine.speak("je termine")

        end?.invoke()

        assertThat(calls).containsExactly("activate", "speak je termine", "deactivate")
    }

    @Test
    fun stoppingStopsTheSynthesizer() {
        engine.stop()

        assertThat(calls).containsExactly("stop")
    }

    @Test
    fun speakingAgainSaysTheNewTextFromItsStart() {
        engine.speak("je termine")
        engine.speak("tu termines")

        assertThat(calls).containsExactly("activate", "speak je termine", "activate", "speak tu termines")
    }

    @Test
    fun noEngineWithoutAFrenchVoice() {
        synthesizer.hasFrenchVoice = false

        assertThat(iosSpeechEngineOrNull(synthesizer, audioSession)).isNull()
        assertThat(calls).isEmpty()
    }

    @Test
    fun anEngineWithAFrenchVoice() {
        assertThat(iosSpeechEngineOrNull(synthesizer, audioSession)).isNotNull()
    }
}
