package com.vamvisions.verbeclair.core.presentation.verb

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.presentation.generated.resources.Res
import com.vamvisions.verbeclair.core.presentation.generated.resources.favourite_update_failed
import com.vamvisions.verbeclair.core.presentation.generated.resources.score_percent
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getString
import kotlin.test.Test

/** The labels table (Notion section 6) and the other shared verb strings, in English. */
class VerbLabelsTest {

    @Test
    fun groupLabels() =
        runTest {
            assertThat(VerbGroup.entries.map { getString(it.label()) })
                .containsExactly("1st group", "2nd group", "3rd group")
        }

    @Test
    fun auxiliaryLabels() =
        runTest {
            assertThat(Auxiliary.entries.associateWith { getString(it.label()) })
                .isEqualTo(
                    mapOf(
                        Auxiliary.AVOIR to "avoir",
                        Auxiliary.ETRE to "être",
                        Auxiliary.BOTH to "avoir or être",
                    ),
                )
        }

    @Test
    fun reflexiveLabels() =
        runTest {
            assertThat(getString(reflexiveLabel(true))).isEqualTo("reflexive")
            assertThat(getString(reflexiveLabel(false))).isEqualTo("non-reflexive")
        }

    @Test
    fun frequencyThresholds() =
        runTest {
            val frequencies = listOf(100.0, 99.9, 10.0, 9.9, 1.0, 0.99, 0.0)

            assertThat(frequencies.map { getString(frequencyLabel(it)) })
                .containsExactly("very common", "common", "common", "uncommon", "uncommon", "rare", "rare")
        }

    @Test
    fun metaLine() =
        runTest {
            val labels = verbMetaLabels(VerbGroup.I, Auxiliary.AVOIR, reflexive = false, frequency = 50.0)

            assertThat(labels.map { getString(it) }.joinToString(META_SEPARATOR))
                .isEqualTo("1st group · avoir · non-reflexive · common")
        }

    @Test
    fun scoreAndFavouriteFailure() =
        runTest {
            assertThat(getString(Res.string.score_percent, 80)).isEqualTo("80%")
            assertThat(getString(Res.string.favourite_update_failed))
                .isEqualTo("Couldn’t update favourites. Try again.")
        }
}
