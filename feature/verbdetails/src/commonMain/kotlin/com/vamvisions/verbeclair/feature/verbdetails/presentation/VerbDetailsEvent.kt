package com.vamvisions.verbeclair.feature.verbdetails.presentation

/** One-off happenings on Screen 2 that the screen shows once, outside [VerbDetailsState]. */
sealed interface VerbDetailsEvent {

    /** Adding or removing the favourite failed; the star stays as it was. */
    data object FavouriteUpdateFailed : VerbDetailsEvent
}
