package com.vamvisions.verbeclair.feature.verbdetails.presentation

/** User actions on Screen 2. Back, synonym taps and the test button go to the navigation callbacks instead. */
sealed interface VerbDetailsAction {

    /** The pane shows [slug] from now on: sent when the screen is first shown and whenever its verb changes. */
    data class OnOpenVerb(val slug: String) : VerbDetailsAction

    data object OnToggleFavourite : VerbDetailsAction

    /** A form's speaker button (D-13). [spokenText] is what the voice says for it. */
    data class OnListen(val spokenText: String) : VerbDetailsAction

    /** The screen stopped being shown, or the app went to the background: the voice stops. */
    data object OnStop : VerbDetailsAction

    /** The screen is in front again: the device is looked at once more, as a French voice may have been installed. */
    data object OnResume : VerbDetailsAction

    /** "Install" on the no-French-voice snackbar (X-08): the system's voice installation opens. */
    data object OnInstallVoice : VerbDetailsAction

    /** The no-French-voice snackbar is gone, however it went: the next tap may show it again. */
    data object OnNoFrenchVoiceMessageGone : VerbDetailsAction

    /** The "speech isn't working" snackbar is gone, however it went: the next tap may show it again. */
    data object OnSpeechUnavailableMessageGone : VerbDetailsAction
}
