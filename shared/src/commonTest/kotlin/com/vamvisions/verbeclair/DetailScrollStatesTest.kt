package com.vamvisions.verbeclair

import androidx.compose.runtime.saveable.SaverScope
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ScrollAnchor
import kotlin.test.Test

/** The scroll positions of the verb details survive recreation (design D6): what is saved is what comes back. */
class DetailScrollStatesTest {
    private fun DetailScrollStates.saved() = with(DetailScrollStates.Saver) { SaverScope { true }.save(this@saved) }

    @Test
    fun everyPositionAndTheAnchorOfAVerbSurviveASaveAndARestore() {
        val saved = listOf(listOf<Any>("terminer", 3, 40, 120, "INDICATIF", "PRESENT", "columns"))

        val restored = checkNotNull(DetailScrollStates.Saver.restore(saved))

        assertThat(restored.list("terminer").firstVisibleItemIndex).isEqualTo(3)
        assertThat(restored.list("terminer").firstVisibleItemScrollOffset).isEqualTo(40)
        assertThat(restored.header("terminer").value).isEqualTo(120)
        assertThat(restored.anchor("terminer").anchor).isEqualTo(ScrollAnchor(VerbMoodCode.INDICATIF, VerbTenseCode.PRESENT))
        assertThat(restored.anchor("terminer").signature).isEqualTo("columns")
        assertThat(restored.saved()).isEqualTo(saved)
    }

    @Test
    fun aVerbWithoutAnAnchorKeepsNoAnchorAndAMoodTitleKeepsNoTense() {
        val saved =
            listOf(
                listOf<Any>("finir", 0, 0, 0, "", "", ""),
                listOf<Any>("aller", 5, 0, 0, "INDICATIF", "", "pair"),
            )

        val restored = checkNotNull(DetailScrollStates.Saver.restore(saved))

        assertThat(restored.anchor("finir").anchor).isNull()
        assertThat(restored.anchor("aller").anchor).isEqualTo(ScrollAnchor(VerbMoodCode.INDICATIF, tenseCode = null))
        assertThat(restored.saved()?.toSet()).isEqualTo(saved.toSet())
    }

    @Test
    fun aVerbOnlyScrolledInItsHeaderOrAnchoredIsSavedToo() {
        val states = DetailScrollStates()

        states.header("finir")
        states.anchor("aller").anchor = ScrollAnchor(VerbMoodCode.INDICATIF, tenseCode = null)

        assertThat(states.saved()?.map { it.first() }?.toSet()).isEqualTo(setOf("finir", "aller"))
    }

    @Test
    fun aVerbKeepsTheSameStatesUntilItIsRestored() {
        val states = DetailScrollStates()

        assertThat(states.list("terminer")).isSameInstanceAs(states.list("terminer"))
        assertThat(states.header("terminer")).isSameInstanceAs(states.header("terminer"))
        assertThat(states.anchor("terminer")).isSameInstanceAs(states.anchor("terminer"))
    }
}
