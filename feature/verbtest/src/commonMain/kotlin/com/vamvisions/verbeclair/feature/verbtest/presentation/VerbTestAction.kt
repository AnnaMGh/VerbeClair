package com.vamvisions.verbeclair.feature.verbtest.presentation

import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode

sealed interface VerbTestAction {

    /** The test of [slug] is shown. Sent again after a rotation, which keeps what was chosen. */
    data class OnOpen(val slug: String) : VerbTestAction

    /** The test is left: the next one starts afresh. */
    data object OnClose : VerbTestAction

    data class OnToggleMood(val mood: VerbMoodCode) : VerbTestAction

    data class OnToggleExpanded(val mood: VerbMoodCode) : VerbTestAction

    data class OnToggleTense(val mood: VerbMoodCode, val tense: VerbTenseCode) : VerbTestAction
}
