package com.vamvisions.verbeclair.feature.verbdetails.presentation

import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability

/** Screen 2 state (design D3). */
data class VerbDetailsState(
    val content: VerbDetailsContent = VerbDetailsContent.Loading,
    val isFavourite: Boolean = false,
    /** The last test score, in percent; null while the verb was never tested (D-15). */
    val score: Int? = null,
    /** The verb this state is for; null until the ViewModel was told which verb to open. */
    val slug: String? = null,
    /** Whether the device can say a form; the speaker icons are dimmed when it cannot (X-08). */
    val speechAvailability: SpeechAvailability = SpeechAvailability.Available,
)

/** What the screen has to show. */
sealed interface VerbDetailsContent {

    /** The verb is being read: only the background, and the app bar on a phone. */
    data object Loading : VerbDetailsContent

    /** The verb is not stored, or reading it failed (D-11). */
    data object Unavailable : VerbDetailsContent

    data class Loaded(val verb: VerbDetailsUi) : VerbDetailsContent
}
