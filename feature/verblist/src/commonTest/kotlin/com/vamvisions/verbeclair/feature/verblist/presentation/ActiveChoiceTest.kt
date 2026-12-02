package com.vamvisions.verbeclair.feature.verblist.presentation

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.domain.verb.AuxiliaryFilter
import com.vamvisions.verbeclair.core.domain.verb.ListChoices
import com.vamvisions.verbeclair.core.domain.verb.ListFilters
import kotlin.test.Test

/** The active choices row (L-6): the order of its chips and what removing one of them leaves. */
class ActiveChoiceTest {
    private val bothReflexiveValues = ListChoices(filters = ListFilters(reflexive = setOf(false, true)))

    @Test
    fun bothReflexiveValuesComeInTheOrderOfTheSheet() {
        assertThat(bothReflexiveValues.activeChoices())
            .containsExactly(ActiveChoice.Reflexive(true), ActiveChoice.Reflexive(false))
    }

    @Test
    fun removingAReflexiveChoiceLeavesTheOtherValue() {
        val left = bothReflexiveValues.without(ActiveChoice.Reflexive(true))

        assertThat(left.filters.reflexive).isEqualTo(setOf(false))
    }

    @Test
    fun removingAnAuxiliaryChoiceLeavesTheOtherAuxiliary() {
        val choices =
            ListChoices(filters = ListFilters(auxiliaries = setOf(AuxiliaryFilter.AVOIR, AuxiliaryFilter.ETRE)))

        val left = choices.without(ActiveChoice.Auxiliary(AuxiliaryFilter.AVOIR))

        assertThat(left.filters.auxiliaries).isEqualTo(setOf(AuxiliaryFilter.ETRE))
    }
}
