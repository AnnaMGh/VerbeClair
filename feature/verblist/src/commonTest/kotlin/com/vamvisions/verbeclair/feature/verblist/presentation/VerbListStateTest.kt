package com.vamvisions.verbeclair.feature.verblist.presentation

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

/** The first steps card rules the state knows (OB-1). */
class VerbListStateTest {
    private val ready = VerbListState(firstStepsClosed = false, hasAnyAttempt = false)

    @Test
    fun theCardShowsWhenEveryRuleHolds() {
        assertThat(ready.showFirstSteps).isTrue()
    }

    @Test
    fun anEmptyDatabaseHidesTheCard() {
        assertThat(ready.copy(isEmptyDatabase = true).showFirstSteps).isFalse()
    }
}
