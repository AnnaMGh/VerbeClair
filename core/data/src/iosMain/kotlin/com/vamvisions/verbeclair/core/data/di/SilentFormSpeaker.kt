package com.vamvisions.verbeclair.core.data.di

import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker

/** Says nothing: listening on iOS is not built yet (change `add-form-speaker`, slice 3). */
internal class SilentFormSpeaker : FormSpeaker {

    override fun speak(text: String) = Unit

    override fun stop() = Unit
}
