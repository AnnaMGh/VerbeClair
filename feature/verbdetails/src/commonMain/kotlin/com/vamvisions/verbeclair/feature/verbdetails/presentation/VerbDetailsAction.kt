package com.vamvisions.verbeclair.feature.verbdetails.presentation

/** User actions on Screen 2. Back, synonym taps and the test button go to the navigation callbacks instead. */
sealed interface VerbDetailsAction {

    data object OnToggleFavourite : VerbDetailsAction
}
