package com.vamvisions.verbeclair.feature.verbdetails.presentation.components

import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.vamvisions.verbeclair.core.designsystem.theme.Spacing
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.feature.verbdetails.presentation.MoodUi
import com.vamvisions.verbeclair.feature.verbdetails.presentation.PreviewData
import com.vamvisions.verbeclair.feature.verbdetails.presentation.TenseUi
import com.vamvisions.verbeclair.feature.verbdetails.presentation.toUi
import kotlin.test.Test

/** The lines of the conjugation and the place a list is restored to after a rotation (design D6, D7). */
class ConjugationItemsTest {
    private val manyRows: TenseUi =
        PreviewData.terminer
            .toUi()
            .moods
            .first { it.code == VerbMoodCode.INDICATIF }
            .tenses
            .first()
    private val oneRow: TenseUi =
        PreviewData.falloir
            .toUi()
            .moods
            .first { it.code == VerbMoodCode.INDICATIF }
            .tenses
            .first()

    private fun tense(source: TenseUi, code: VerbTenseCode) = source.copy(code = code, name = code.name)

    @Test
    fun aLoneOneRowTenseHasOneColumnWhateverTheLayout() {
        val mood =
            MoodUi(VerbMoodCode.INDICATIF, "Mood", listOf(tense(manyRows, VerbTenseCode.PRESENT), tense(oneRow, VerbTenseCode.IMPARFAIT)))

        val lone = conjugationItems(listOf(mood), columns = 3).last()

        assertThat(lone).isInstanceOf<ConjugationItem.Columns>()
        assertThat((lone as ConjugationItem.Columns).columns).isEqualTo(1)
    }

    @Test
    fun aTenseThatIsGoneFallsBackToTheTitleOfItsMood() {
        val items =
            conjugationItems(
                listOf(
                    MoodUi(VerbMoodCode.INDICATIF, "First", listOf(tense(manyRows, VerbTenseCode.PRESENT))),
                    MoodUi(
                        VerbMoodCode.SUBJONCTIF,
                        "Second",
                        listOf(tense(manyRows, VerbTenseCode.IMPARFAIT), tense(manyRows, VerbTenseCode.PASSE_COMPOSE)),
                    ),
                ),
                columns = 1,
            )

        // Items: title Indicatif, Présent, title Subjonctif, Imparfait, Passé composé.
        assertThat(items.indexOfAnchor(ScrollAnchor(VerbMoodCode.SUBJONCTIF, VerbTenseCode.FUTUR_PROCHE))).isEqualTo(2)
        assertThat(items.indexOfAnchor(ScrollAnchor(VerbMoodCode.SUBJONCTIF, tenseCode = null))).isEqualTo(2)
        assertThat(items.indexOfAnchor(ScrollAnchor(VerbMoodCode.SUBJONCTIF, VerbTenseCode.PASSE_COMPOSE))).isEqualTo(4)
    }

    @Test
    fun theHeaderMovesTheRestoredLineDownByOne() {
        val items =
            conjugationItems(
                listOf(MoodUi(VerbMoodCode.INDICATIF, "Mood", VerbTenseCode.entries.take(4).map { tense(manyRows, it) })),
                columns = 1,
            )
        val anchor = ScrollAnchor(VerbMoodCode.INDICATIF, VerbTenseCode.entries[2])

        assertThat(items.indexToRestore(anchor, headerCount = 0)).isEqualTo(3)
        assertThat(items.indexToRestore(anchor, headerCount = 1)).isEqualTo(4)
    }

    @Test
    fun theHeaderAndAnythingNotFoundMeanTheTop() {
        val items =
            conjugationItems(listOf(MoodUi(VerbMoodCode.INDICATIF, "Mood", listOf(tense(manyRows, VerbTenseCode.PRESENT)))), columns = 1)

        assertThat(items.indexToRestore(ScrollAnchor.Header, headerCount = 1)).isEqualTo(0)
        assertThat(items.indexToRestore(ScrollAnchor(VerbMoodCode.GERONDIF, VerbTenseCode.PRESENT), headerCount = 1)).isEqualTo(0)
    }

    /** (width - 2 x 16 + 12) / (210 + 12): two columns from 464 dp, three from 686 dp. */
    @Test
    fun theTabletColumnsChangeExactlyAtTheirThresholds() {
        assertThat(
            listOf(463.dp, 464.dp, 685.dp, 686.dp).map { cardColumns(WindowLayout.ListDetail, it, Spacing()) },
        ).containsExactly(1, 2, 2, 3)
    }

    @Test
    fun onlyTheLastLineOfAMoodEndsIt() {
        val items =
            conjugationItems(
                listOf(
                    MoodUi(
                        VerbMoodCode.INDICATIF,
                        "First",
                        listOf(
                            tense(oneRow, VerbTenseCode.PRESENT),
                            tense(oneRow, VerbTenseCode.IMPARFAIT),
                            tense(manyRows, VerbTenseCode.PASSE_COMPOSE),
                        ),
                    ),
                    MoodUi(
                        VerbMoodCode.SUBJONCTIF,
                        "Second",
                        listOf(tense(oneRow, VerbTenseCode.PRESENT), tense(oneRow, VerbTenseCode.PASSE)),
                    ),
                ),
                columns = 1,
            )

        val ends =
            items.mapNotNull { item ->
                when (item) {
                    is ConjugationItem.Title -> null
                    is ConjugationItem.Pair -> item.endsMood
                    is ConjugationItem.Columns -> item.endsMood
                }
            }
        // Pair A B, columns C, pair D E.
        assertThat(ends).containsExactly(false, true, true)
    }

    @Test
    fun theSecondTenseOfALineFindsThatLine() {
        val pairs =
            conjugationItems(
                listOf(
                    MoodUi(
                        VerbMoodCode.INDICATIF,
                        "Mood",
                        listOf(tense(oneRow, VerbTenseCode.PRESENT), tense(oneRow, VerbTenseCode.IMPARFAIT)),
                    ),
                ),
                columns = 1,
            )
        val columns =
            conjugationItems(
                listOf(MoodUi(VerbMoodCode.INDICATIF, "Mood", VerbTenseCode.entries.take(3).map { tense(manyRows, it) })),
                columns = 3,
            )

        // Items: title, pair of the first two tenses. And: title, columns of the first three tenses.
        assertThat(pairs.indexOfAnchor(ScrollAnchor(VerbMoodCode.INDICATIF, VerbTenseCode.IMPARFAIT))).isEqualTo(1)
        assertThat(columns.indexOfAnchor(ScrollAnchor(VerbMoodCode.INDICATIF, VerbTenseCode.entries[2]))).isEqualTo(1)
    }

    @Test
    fun aOneRowTenseIsNotPairedWithAManyRowNeighbour() {
        val lines =
            conjugationItems(
                listOf(
                    MoodUi(
                        VerbMoodCode.INDICATIF,
                        "Mood",
                        listOf(tense(oneRow, VerbTenseCode.PRESENT), tense(manyRows, VerbTenseCode.IMPARFAIT)),
                    ),
                ),
                columns = 2,
            ).map { it::class.simpleName }

        assertThat(lines).containsExactly("Title", "Columns", "Columns")
    }
}
