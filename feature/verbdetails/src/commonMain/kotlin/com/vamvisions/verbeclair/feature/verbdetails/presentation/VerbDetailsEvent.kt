package com.vamvisions.verbeclair.feature.verbdetails.presentation

/** One-off happenings on Screen 2 that the screen shows once, outside [VerbDetailsState]. */
sealed interface VerbDetailsEvent {

    /** Adding or removing the favourite failed; the star stays as it was. */
    data object FavouriteUpdateFailed : VerbDetailsEvent

    /** A speaker icon was tapped on a device with no French voice (X-08). [canInstall] says whether to offer "Install". */
    data class NoFrenchVoice(val canInstall: Boolean) : VerbDetailsEvent

    /** A speaker icon was tapped but the speech engine could not start: the user is told to restart the app. */
    data object SpeechUnavailable : VerbDetailsEvent
}
