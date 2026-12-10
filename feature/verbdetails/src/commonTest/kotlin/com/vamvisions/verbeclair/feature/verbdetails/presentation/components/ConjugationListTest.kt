package com.vamvisions.verbeclair.feature.verbdetails.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import com.vamvisions.verbeclair.core.designsystem.component.TenseCard
import com.vamvisions.verbeclair.core.designsystem.theme.Spacing
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.feature.verbdetails.presentation.MoodUi
import com.vamvisions.verbeclair.feature.verbdetails.presentation.PreviewData
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsTestTags
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsUi
import com.vamvisions.verbeclair.feature.verbdetails.presentation.toUi
import kotlin.test.Test

/** The card flow of Screen 2 (design D7). */
@OptIn(ExperimentalTestApi::class)
class ConjugationListTest {

    private fun ComposeUiTest.show(
        moods: List<MoodUi>,
        width: Dp = 393.dp,
        layout: WindowLayout = WindowLayout.Compact,
        fontScale: Float = 1f,
        onListen: (String) -> Unit = {},
    ) {
        setContent {
            val density = LocalDensity.current.density
            // A fixed density of at most 1 keeps even a 753 dp wide list inside any test window.
            CompositionLocalProvider(LocalDensity provides Density(minOf(density, 1f), fontScale)) {
                VerbeClairTheme {
                    ConjugationList(
                        moods = moods,
                        // The list takes its columns from its width: 753 dp gives three in a tablet pane.
                        layout = layout,
                        scrollAnchor = remember { ScrollAnchorHolder() },
                        onListen = onListen,
                        modifier = Modifier.requiredWidth(width).requiredHeight(700.dp),
                    )
                }
            }
        }
    }

    private fun ComposeUiTest.card(mood: VerbMoodCode, tense: VerbTenseCode): DpRect =
        onNodeWithTag(tenseCardTag(mood, tense)).getUnclippedBoundsInRoot()

    private fun assertWidth(rect: DpRect, expected: Float) {
        assertThat(rect.width.value).isBetween(expected - 1f, expected + 1f)
    }

    private fun mood(verb: VerbDetailsUi, code: VerbMoodCode) = verb.moods.first { it.code == code }

    /** The n-th tense code, for lists of made-up tenses (T1 is the first code). */
    private fun numbered(n: Int) = VerbTenseCode.entries[n - 1]

    @Test
    fun twoShortOneRowCardsShareALineInHalves() =
        runComposeUiTest {
            show(listOf(mood(PreviewData.falloir.toUi(), VerbMoodCode.INFINITIF)))

            val present = card(VerbMoodCode.INFINITIF, VerbTenseCode.PRESENT)
            val past = card(VerbMoodCode.INFINITIF, VerbTenseCode.PASSE)
            assertThat(past.top).isEqualTo(present.top)
            assertThat(past.left.value).isGreaterThan(present.right.value)
            assertWidth(present, 174.5f)
            assertWidth(past, 174.5f)
        }

    @Test
    fun whenOneCardIsTooLongBothAreFullWidth() =
        runComposeUiTest {
            show(listOf(mood(PreviewData.aller.toUi(), VerbMoodCode.PARTICIPE)))

            val present = card(VerbMoodCode.PARTICIPE, VerbTenseCode.PRESENT)
            val past = card(VerbMoodCode.PARTICIPE, VerbTenseCode.PASSE)
            assertThat(past.top.value).isGreaterThan(present.bottom.value)
            assertWidth(present, 361f)
            assertWidth(past, 361f)
        }

    @Test
    fun aListenTapSpeaksTheFormOfItsOwnRow() =
        runComposeUiTest {
            val spoken = mutableListOf<String>()
            show(listOf(mood(PreviewData.terminer.toUi(), VerbMoodCode.INDICATIF)), onListen = { spoken += it })

            onAllNodes(hasContentDescription("Listen: tu termines"))[0].performClick()
            waitForIdle()

            assertThat(spoken).containsExactly("tu termines")
        }

    @Test
    fun aListenTapOnEitherPairedCardSpeaksItsForm() =
        runComposeUiTest {
            val spoken = mutableListOf<String>()
            show(listOf(mood(PreviewData.falloir.toUi(), VerbMoodCode.INFINITIF)), onListen = { spoken += it })

            onNodeWithContentDescription("Listen: falloir").performClick()
            onNodeWithContentDescription("Listen: avoir fallu").performClick()
            waitForIdle()

            assertThat(spoken).containsExactly("falloir", "avoir fallu")
        }

    @Test
    fun aOneRowCardWithNoOneRowNeighbourIsFullWidth() =
        runComposeUiTest {
            val sixRows = mood(PreviewData.terminer.toUi(), VerbMoodCode.INDICATIF).tenses.first()
            val oneRow = mood(PreviewData.falloir.toUi(), VerbMoodCode.INDICATIF).tenses[1]
            show(listOf(MoodUi(VerbMoodCode.INDICATIF, "Mood", listOf(sixRows, oneRow))))

            assertWidth(card(VerbMoodCode.INDICATIF, VerbTenseCode.IMPARFAIT), 361f)
        }

    /** The list is just wide enough for both cards without their listen buttons (Figma 7:63). */
    @Test
    fun aPairThatFitsOnlyWithoutTheListenButtonsIsStacked() =
        runComposeUiTest {
            val infinitive = mood(PreviewData.falloir.toUi(), VerbMoodCode.INFINITIF)
            var listWidth by mutableStateOf<Dp?>(null)
            setContent {
                val density = LocalDensity.current.density
                CompositionLocalProvider(LocalDensity provides Density(minOf(density, 1f), 1f)) {
                    VerbeClairTheme {
                        val width = listWidth
                        if (width == null) {
                            Column(Modifier.width(IntrinsicSize.Max)) {
                                infinitive.tenses.forEach {
                                    TenseCard(it.name, it.rows.map { row -> row.parts }, Modifier.testTag("plain"))
                                }
                            }
                        } else {
                            ConjugationList(
                                moods = listOf(infinitive),
                                layout = WindowLayout.Compact,
                                scrollAnchor = remember { ScrollAnchorHolder() },
                                onListen = {},
                                modifier = Modifier.requiredWidth(width).requiredHeight(700.dp),
                            )
                        }
                    }
                }
            }
            val plainCard = onAllNodes(hasTestTag("plain"))[0].getUnclippedBoundsInRoot().width
            // 16 dp at each side, 12 dp between the halves, and 8 dp to spare in each half.
            listWidth = (plainCard + 8.dp) * 2 + 44.dp
            waitForIdle()

            val present = card(VerbMoodCode.INFINITIF, VerbTenseCode.PRESENT)
            val past = card(VerbMoodCode.INFINITIF, VerbTenseCode.PASSE)
            assertThat(past.top.value).isGreaterThan(present.bottom.value)
        }

    @Test
    fun aLargeFontBreaksAPairThatNoLongerFits() =
        runComposeUiTest {
            val indicative = mood(PreviewData.falloir.toUi(), VerbMoodCode.INDICATIF)
            show(
                listOf(indicative.copy(tenses = indicative.tenses.subList(2, 4))),
                fontScale = 2f,
            )

            val first = card(VerbMoodCode.INDICATIF, VerbTenseCode.PASSE_COMPOSE)
            val second = card(VerbMoodCode.INDICATIF, VerbTenseCode.PLUS_QUE_PARFAIT)
            assertThat(second.top.value).isGreaterThan(first.bottom.value)
            assertWidth(first, 361f)
            assertWidth(second, 361f)
        }

    @Test
    fun manyRowCardsFillThreeColumnsInTheApiOrder() =
        runComposeUiTest {
            val indicative = mood(PreviewData.terminer.toUi(), VerbMoodCode.INDICATIF)
            val fourth = indicative.tenses.first().copy(code = VerbTenseCode.FUTUR_SIMPLE, name = "Fourth")
            show(listOf(indicative.copy(tenses = indicative.tenses + fourth)), width = 753.dp, layout = WindowLayout.ListDetail)

            val cards =
                listOf(VerbTenseCode.PRESENT, VerbTenseCode.IMPARFAIT, VerbTenseCode.PASSE_COMPOSE).map {
                    card(VerbMoodCode.INDICATIF, it)
                }
            assertThat(cards.map { it.top }.distinct().size).isEqualTo(1)
            assertThat(cards.map { it.left.value }).isEqualTo(cards.map { it.left.value }.sorted())
            cards.forEach { assertWidth(it, (753f - 32f - 24f) / 3) }
            val wrapped = card(VerbMoodCode.INDICATIF, VerbTenseCode.FUTUR_SIMPLE)
            assertThat(wrapped.top.value).isGreaterThan(cards.first().bottom.value)
            assertThat(wrapped.left).isEqualTo(cards.first().left)
            // The unfinished line keeps the column width.
            assertWidth(wrapped, (753f - 32f - 24f) / 3)
        }

    @Test
    fun theColumnCountFollowsTheLayoutAndTheWidth() {
        assertThat(cardColumns(WindowLayout.Compact, 599.dp, Spacing())).isEqualTo(1)
        assertThat(cardColumns(WindowLayout.PhoneLandscape, 471.dp, Spacing())).isEqualTo(2)
        assertThat(
            listOf(200.dp, 393.dp, 471.dp, 753.dp, 1400.dp).map { cardColumns(WindowLayout.ListDetail, it, Spacing()) },
        ).containsExactly(1, 1, 2, 3, 3)
    }

    @Test
    fun theSameTenseStaysAtTheTopWhenTheLayoutChanges() =
        runComposeUiTest {
            var layout by mutableStateOf(WindowLayout.Compact)
            val many = mood(PreviewData.terminer.toUi(), VerbMoodCode.INDICATIF).tenses.first()
            // Enough cards for the line of T6 to reach the top in both layouts, not just the end of the list. Two moods of
            // eight, since one mood has fewer than sixteen tense codes.
            val tenses = (1..8).map { many.copy(code = numbered(it), name = "T$it") }
            val moreTenses = (1..8).map { many.copy(code = numbered(it), name = "U$it") }
            setContent {
                val density = LocalDensity.current.density
                CompositionLocalProvider(LocalDensity provides Density(minOf(density, 1f), 1f)) {
                    VerbeClairTheme {
                        ConjugationList(
                            moods =
                                listOf(
                                    MoodUi(VerbMoodCode.INDICATIF, "Mood", tenses),
                                    MoodUi(VerbMoodCode.SUBJONCTIF, "More", moreTenses),
                                ),
                            layout = layout,
                            scrollAnchor = remember { ScrollAnchorHolder() },
                            onListen = {},
                            modifier = Modifier.requiredWidth(393.dp).requiredHeight(700.dp),
                            // Portrait scrolls the header with the list; landscape keeps it in its own column.
                            header = if (layout == WindowLayout.Compact) ({ Box(Modifier.requiredHeight(200.dp)) }) else null,
                        )
                    }
                }
            }

            // Portrait items: header, title, T1 … T8, title, U1 … U8, so T6 is item 7. T6 is the second card of its line in landscape, so no
            // item of the other layout has its key: only the saved anchor can find it.
            onNodeWithTag(VerbDetailsTestTags.LIST).performScrollToIndex(7)
            waitForIdle()
            assertThat(topOfTheTense(numbered(6))).isBetween(0f, 1f)

            // Two columns and no header: the line that holds T6 (T5 and T6) is at the top, not whatever the old index is.
            layout = WindowLayout.PhoneLandscape
            waitForIdle()
            onNodeWithTag(tenseCardTag(VerbMoodCode.INDICATIF, numbered(6))).assertIsDisplayed()
            assertThat(topOfTheTense(numbered(6))).isBetween(0f, 1f)
        }

    /** How far below the top of the list the card of [tense] starts, in dp. */
    private fun ComposeUiTest.topOfTheTense(tense: VerbTenseCode): Float =
        (card(VerbMoodCode.INDICATIF, tense).top - onNodeWithTag(VerbDetailsTestTags.LIST).getUnclippedBoundsInRoot().top).value

    @Test
    fun theAnchorFollowsAScrolledLineToTheOtherLayoutAndBack() {
        val items2 = conjugationItems(listOf(MoodUi(VerbMoodCode.INDICATIF, "Mood", manyRowTenses(5))), columns = 2)
        val items1 = conjugationItems(listOf(MoodUi(VerbMoodCode.INDICATIF, "Mood", manyRowTenses(5))), columns = 1)

        // One column: title, T1, T2, T3, T4 (index 4), T5. Two columns: title, T1 T2, T3 T4, T5.
        val anchor = items1.anchorAt(4)
        assertThat(anchor).isEqualTo(ScrollAnchor(VerbMoodCode.INDICATIF, numbered(4)))
        assertThat(items2.indexOfAnchor(anchor!!)).isEqualTo(2)
        assertThat(items2.anchorAt(2)).isEqualTo(ScrollAnchor(VerbMoodCode.INDICATIF, numbered(3)))
        assertThat(items1.indexOfAnchor(ScrollAnchor(VerbMoodCode.INDICATIF, numbered(3)))).isEqualTo(3)
        assertThat(items1.indexOfAnchor(ScrollAnchor(VerbMoodCode.GERONDIF, tenseCode = null))).isEqualTo(null)
    }

    private fun manyRowTenses(count: Int) =
        (1..count).map { index ->
            mood(PreviewData.terminer.toUi(), VerbMoodCode.INDICATIF).tenses.first().copy(code = numbered(index), name = "T$index")
        }

    @Test
    fun onlyOneRowNeighboursArePairedAndTheOrderIsKept() {
        val many = mood(PreviewData.terminer.toUi(), VerbMoodCode.INDICATIF).tenses.first()
        val one = mood(PreviewData.falloir.toUi(), VerbMoodCode.INDICATIF).tenses.first()
        val tenses =
            listOf(one, one, one, many, many, many, one, one).mapIndexed { i, tense -> tense.copy(code = numbered(i + 1), name = "$i") }

        val lines =
            conjugationItems(listOf(MoodUi(VerbMoodCode.INDICATIF, "Mood", tenses)), columns = 2).map { item ->
                when (item) {
                    is ConjugationItem.Title -> "title"
                    is ConjugationItem.Pair -> "pair ${item.first.name} ${item.second.name}"
                    is ConjugationItem.Columns -> "columns ${item.tenses.joinToString(" ") { it.name }}"
                }
            }

        assertThat(lines)
            .containsExactly("title", "pair 0 1", "columns 2", "columns 3 4", "columns 5", "pair 6 7")
    }
}
