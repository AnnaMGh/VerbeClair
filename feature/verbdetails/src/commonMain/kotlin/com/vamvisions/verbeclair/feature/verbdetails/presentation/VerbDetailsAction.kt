package com.vamvisions.verbeclair.feature.verbdetails.presentation

/** User actions on Screen 2. Back, synonym taps and the test button go to the navigation callbacks instead. */
sealed interface VerbDetailsAction {

    /** The pane shows [slug] from now on: sent when the screen is first shown and whenever its verb changes. */
    data class OnOpenVerb(val slug: String) : VerbDetailsAction

    data object OnToggleFavourite : VerbDetailsAction
}
