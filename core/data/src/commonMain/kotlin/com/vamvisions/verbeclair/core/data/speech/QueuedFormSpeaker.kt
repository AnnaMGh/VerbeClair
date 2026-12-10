package com.vamvisions.verbeclair.core.data.speech

import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker

/** A platform voice that is not ready until it has called back. */
internal interface SpeechEngine {

    /** Says [text], dropping whatever is being said. */
    fun speak(text: String)

    fun stop()

    fun shutdown()
}

/**
 * [FormSpeaker] over an engine that starts asynchronously (design D7). The engine is created on the first tap and
 * kept. A tap made while it is starting waits for it, and only the last one is spoken. An engine that could not
 * start is dropped, so the next tap tries again. Used from the main thread only.
 */
internal class QueuedFormSpeaker(private val createEngine: (onInit: (success: Boolean) -> Unit) -> SpeechEngine) :
    FormSpeaker {

    private var engine: SpeechEngine? = null

    /** Null while the engine has not reported yet. */
    private var started: Boolean? = null
    private var pending: String? = null

    override fun speak(text: String) {
        pending = text
        if (engine == null) {
            engine =
                createEngine { success ->
                    started = success
                    flush()
                }
        }
        flush()
    }

    override fun stop() {
        pending = null
        engine?.stop()
    }

    /** Does nothing while [createEngine] is still running; [speak] calls it again afterwards. */
    private fun flush() {
        val current = engine ?: return
        when (started) {
            true -> {
                pending?.let(current::speak)
                pending = null
            }

            false -> {
                current.shutdown()
                engine = null
                started = null
                pending = null
            }

            null -> {
                // Still starting.
            }
        }
    }
}
