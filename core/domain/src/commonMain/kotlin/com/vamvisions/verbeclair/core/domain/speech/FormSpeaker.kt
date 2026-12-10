package com.vamvisions.verbeclair.core.domain.speech

/** The device's French voice (D-13). It works offline. */
interface FormSpeaker {

    /** Says [text] from its start, stopping whatever is being said. */
    fun speak(text: String)

    fun stop()
}
