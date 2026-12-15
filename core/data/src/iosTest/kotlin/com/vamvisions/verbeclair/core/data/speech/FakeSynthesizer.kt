package com.vamvisions.verbeclair.core.data.speech

/**
 * A [Synthesizer] that records what it was asked to do. Pass the same [events] list to the fakes of one test to
 * assert the order of calls across them.
 */
internal class FakeSynthesizer(private val events: MutableList<String> = mutableListOf()) : Synthesizer {
    override var hasFrenchVoice = true

    val spoken = mutableListOf<String>()
    var stopCount = 0
        private set

    private var onEnd: (() -> Unit)? = null

    override fun speak(text: String, onEnd: () -> Unit) {
        events += "speak $text"
        spoken += text
        this.onEnd = onEnd
    }

    override fun stop() {
        events += "stop"
        stopCount++
    }

    fun finishSpeaking() {
        onEnd?.invoke()
    }
}
