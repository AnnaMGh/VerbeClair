package com.vamvisions.verbeclair.feature.verbtest.presentation

import androidx.compose.runtime.Immutable
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode

/** Test setup (TS-1). Until the verb is read there is no infinitive and no mood. */
@Immutable
data class VerbTestState(
    /** The verb this state is for; null while the test is closed. */
    val slug: String? = null,
    val infinitive: String? = null,
    /** The last test score, in percent; null while the verb was never tested. */
    val score: Int? = null,
    val moods: List<MoodUi> = emptyList(),
)

@Immutable
data class MoodUi(
    val code: VerbMoodCode,
    val name: String,
    val expanded: Boolean,
    val tenses: List<TenseUi>,
) {

    val checked: Boolean get() = tenses.any { it.selected }
}

data class TenseUi(
    val code: VerbTenseCode,
    val name: String,
    val selected: Boolean,
)
