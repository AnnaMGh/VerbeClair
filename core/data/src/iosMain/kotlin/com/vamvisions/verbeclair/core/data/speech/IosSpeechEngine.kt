package com.vamvisions.verbeclair.core.data.speech

/** The synthesizer behind [IosSpeechEngine]: `AVSpeechSynthesizer` in the app, a fake in tests. */
internal interface Synthesizer {

    /** Whether the device has a French (`fr-FR`) voice. */
    val hasFrenchVoice: Boolean

    /** Says [text], dropping what is being said. [onEnd] is called once [text] has ended or was cut off. */
    fun speak(text: String, onEnd: () -> Unit)

    fun stop()
}

/** The audio session around speech: playing with the silent switch on, other audio lowered (design D8). */
internal interface SpeechAudioSession {

    fun activate()

    fun deactivate()
}

/**
 * The iOS voice in `fr-FR` (D-13). The audio session is active only while a form is being said, so music comes back
 * at full volume afterwards.
 */
internal class IosSpeechEngine(private val synthesizer: Synthesizer, private val audioSession: SpeechAudioSession) :
    SpeechEngine {

    override fun speak(text: String) {
        audioSession.activate()
        synthesizer.speak(text, onEnd = audioSession::deactivate)
    }

    override fun stop() {
        synthesizer.stop()
    }

    override fun shutdown() {
        synthesizer.stop()
    }
}

/** The engine for [synthesizer], or null when the device has no French voice, so the next tap looks again. */
internal fun iosSpeechEngineOrNull(synthesizer: Synthesizer, audioSession: SpeechAudioSession): SpeechEngine? =
    if (synthesizer.hasFrenchVoice) IosSpeechEngine(synthesizer, audioSession) else null
