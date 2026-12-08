package com.vamvisions.verbeclair.feature.verbdetails.presentation.components

import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.vamvisions.verbeclair.core.designsystem.theme.Spacing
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
            .first { it.code == "INDICATIF" }
            .tenses
            .first()
    private val oneRow: TenseUi =
        PreviewData.falloir
            .toUi()
            .moods
            .first { it.code == "INDICATIF" }
            .tenses
            .first()

    private fun tense(source: TenseUi, code: String) = source.copy(code = code, name = code)

    @Test
    fun aLoneOneRowTenseHasOneColumnWhateverTheLayout() {
        val mood = MoodUi("M", "Mood", listOf(tense(manyRows, "A"), tense(oneRow, "B")))

        val lone = conjugationItems(listOf(mood), columns = 3).last()

        assertThat(lone).isInstanceOf<ConjugationItem.Columns>()
        assertThat((lone as ConjugationItem.Columns).columns).isEqualTo(1)
    }

    @Test
    fun aTenseThatIsGoneFallsBackToTheTitleOfItsMood() {
        val items =
            conjugationItems(
                listOf(
                    MoodUi("M", "First", listOf(tense(manyRows, "A"))),
                    MoodUi("N", "Second", listOf(tense(manyRows, "B"), tense(manyRows, "C"))),
                ),
                columns = 1,
            )

        // Items: title M, A, title N, B, C.
        assertThat(items.indexOfAnchor(ScrollAnchor("N", "GONE"))).isEqualTo(2)
        assertThat(items.indexOfAnchor(ScrollAnchor("N", null))).isEqualTo(2)
        assertThat(items.indexOfAnchor(ScrollAnchor("N", "C"))).isEqualTo(4)
    }

    @Test
    fun theHeaderMovesTheRestoredLineDownByOne() {
        val items = conjugationItems(listOf(MoodUi("M", "Mood", (1..4).map { tense(manyRows, "T$it") })), columns = 1)
        val anchor = ScrollAnchor("M", "T3")

        assertThat(items.indexToRestore(anchor, headerCount = 0)).isEqualTo(3)
        assertThat(items.indexToRestore(anchor, headerCount = 1)).isEqualTo(4)
    }

    @Test
    fun theHeaderAndAnythingNotFoundMeanTheTop() {
        val items = conjugationItems(listOf(MoodUi("M", "Mood", listOf(tense(manyRows, "A")))), columns = 1)

        assertThat(items.indexToRestore(ScrollAnchor("", null), headerCount = 1)).isEqualTo(0)
        assertThat(items.indexToRestore(ScrollAnchor("Gone", "A"), headerCount = 1)).isEqualTo(0)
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
                    MoodUi("M", "First", listOf(tense(oneRow, "A"), tense(oneRow, "B"), tense(manyRows, "C"))),
                    MoodUi("N", "Second", listOf(tense(oneRow, "D"), tense(oneRow, "E"))),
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
        val pairs = conjugationItems(listOf(MoodUi("M", "Mood", listOf(tense(oneRow, "A"), tense(oneRow, "B")))), 1)
        val columns =
            conjugationItems(listOf(MoodUi("M", "Mood", (1..3).map { tense(manyRows, "T$it") })), columns = 3)

        // Items: title, pair A B. And: title, columns T1 T2 T3.
        assertThat(pairs.indexOfAnchor(ScrollAnchor("M", "B"))).isEqualTo(1)
        assertThat(columns.indexOfAnchor(ScrollAnchor("M", "T3"))).isEqualTo(1)
    }

    @Test
    fun aOneRowTenseIsNotPairedWithAManyRowNeighbour() {
        val lines =
            conjugationItems(listOf(MoodUi("M", "Mood", listOf(tense(oneRow, "A"), tense(manyRows, "B")))), 2).map {
                it::class.simpleName
            }

        assertThat(lines).containsExactly("Title", "Columns", "Columns")
    }
}
