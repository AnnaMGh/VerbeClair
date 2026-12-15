package com.vamvisions.verbeclair.core.data.speech

/** A [SpeechAudioSession] that records whether it is open. See [FakeSynthesizer] for the shared [events] list. */
internal class FakeSpeechAudioSession(private val events: MutableList<String> = mutableListOf()) : SpeechAudioSession {
    var isActive = false
        private set

    override fun activate() {
        events += "activate"
        isActive = true
    }

    override fun deactivate() {
        events += "deactivate"
        isActive = false
    }
}
