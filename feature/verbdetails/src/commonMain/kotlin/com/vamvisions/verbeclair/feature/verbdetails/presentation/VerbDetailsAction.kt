package com.vamvisions.verbeclair.feature.verbdetails.presentation

/** User actions on Screen 2. Back and synonym taps go to the navigation callbacks instead. */
sealed interface VerbDetailsAction {

    data object OnToggleFavourite : VerbDetailsAction

    data object OnTestClick : VerbDetailsAction
}
