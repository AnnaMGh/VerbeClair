package com.vamvisions.verbeclair.core.domain.speech

import kotlinx.coroutines.flow.StateFlow

/** Whether the device can say a form (D-13, X-08). */
enum class SpeechAvailability {
    Available,

    /** The speech engine works but the device has no French voice. */
    NoFrenchVoice,

    /** The speech engine itself could not start. */
    Unavailable,
}

/** The device's French voice (D-13). It works offline. */
interface FormSpeaker {

    /** Starts as [SpeechAvailability.Available] until [refreshAvailability] has looked at the device. */
    val availability: StateFlow<SpeechAvailability>

    /** Whether [installVoice] can offer the user a French voice: Android can, iOS cannot. */
    val canInstallVoice: Boolean

    /** Looks at the device again, so a voice installed meanwhile is found. Updates [availability]. */
    fun refreshAvailability()

    /** Opens the system's voice installation. Does nothing when [canInstallVoice] is false. */
    fun installVoice()

    /**
     * Says [text] from its start, stopping whatever is being said. When the device turns out to have no French voice,
     * which may only be known once the engine has started, nothing is said and [onNoFrenchVoice] is called, after
     * [availability] says so. A request replaced by a newer one or by [stop] before it is handled reports nothing.
     */
    fun speak(text: String, onNoFrenchVoice: () -> Unit)

    fun stop()
}
