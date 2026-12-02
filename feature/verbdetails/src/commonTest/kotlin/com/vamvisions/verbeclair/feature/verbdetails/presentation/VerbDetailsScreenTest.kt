package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isGreaterThan
import assertk.assertions.isLessThan
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class VerbDetailsScreenTest {
    private val events = mutableListOf<String>()

    private fun loaded(verb: VerbDetailsUi = PreviewData.terminer.toUi()) = VerbDetailsState(VerbDetailsContent.Loaded(verb), score = 80)

    private fun ComposeUiTest.show(
        state: VerbDetailsState,
        layout: WindowLayout = WindowLayout.Compact,
        width: Dp = 393.dp,
        height: Dp = 760.dp,
    ) {
        setContent {
            // A density of at most 1 keeps a landscape or tablet screen inside any test window.
            CompositionLocalProvider(LocalDensity provides Density(minOf(LocalDensity.current.density, 1f))) {
                VerbeClairTheme {
                    Box(Modifier.requiredSize(width, height)) {
                        VerbDetailsScreen(
                            state = state,
                            layout = layout,
                            appLanguage = "en",
                            onAction = { events += it.toString() },
                            onBackClick = { events += "back" },
                            onSynonymClick = { events += it },
                            onTestClick = { events += "test" },
                            onBackToListClick = { events += "list" },
                        )
                    }
                }
            }
        }
    }

    private val appBarTitle = hasText("terminer") and hasAnyAncestor(hasTestTag(VerbDetailsTestTags.APP_BAR))

    @Test
    fun theAppBarShowsTheInfinitiveOnceTheHeaderHasScrolledAway() =
        runComposeUiTest {
            show(loaded())
            onNode(appBarTitle).assertDoesNotExist()

            onNodeWithTag(VerbDetailsTestTags.LIST).performScrollToIndex(2)
            waitForIdle()

            onNode(appBarTitle).assertIsDisplayed()
            // The collapsed title has no star or test button (D-02).
            onNodeWithContentDescription("Start a test").assertDoesNotExist()
            onNodeWithContentDescription("Add to favourites").assertDoesNotExist()
        }

    @Test
    fun theTitleAppearsAsSoonAsTheInfinitiveRowIsGoneWhileTheHeaderIsStillShown() =
        runComposeUiTest {
            show(loaded(), height = 500.dp)
            onNode(appBarTitle).assertDoesNotExist()

            // A drag of 90 px (dp at this density) minus the touch slop passes the 44 dp row, not the header.
            onNodeWithTag(VerbDetailsTestTags.LIST).performTouchInput {
                val start = center
                swipe(start, start.copy(y = start.y - 90f), durationMillis = 1_000)
            }
            waitForIdle()

            onNodeWithText("Synonyms").assertIsDisplayed()
            onNode(appBarTitle).assertIsDisplayed()
        }

    @Test
    fun theButtonsReportTheirTaps() =
        runComposeUiTest {
            show(loaded())

            onNodeWithContentDescription("Back").performClick()
            onNodeWithText("finir").performClick()
            onNodeWithContentDescription("Add to favourites").performClick()
            onNodeWithContentDescription("Start a test").performClick()

            assertThat(events).containsExactly("back", "finir", "OnToggleFavourite", "test")
        }

    @Test
    fun loadingShowsTheAppBarAndNothingElse() =
        runComposeUiTest {
            show(VerbDetailsState())

            onNodeWithContentDescription("Back").assertIsDisplayed()
            onNodeWithTag(VerbDetailsTestTags.LIST).assertDoesNotExist()
            onNodeWithText("This verb is no longer available").assertDoesNotExist()
        }

    @Test
    fun loadingInPhoneLandscapeShowsTheAppBarAndNotTheUnavailableMessage() =
        runComposeUiTest {
            show(VerbDetailsState(), WindowLayout.PhoneLandscape, width = 772.dp, height = 393.dp)

            onNodeWithContentDescription("Back").assertIsDisplayed()
            onNodeWithTag(VerbDetailsTestTags.LIST).assertDoesNotExist()
            onNodeWithText("This verb is no longer available").assertDoesNotExist()
        }

    @Test
    fun anUnavailableVerbOffersTheListAndKeepsTheAppBarBack() =
        runComposeUiTest {
            show(VerbDetailsState(VerbDetailsContent.Unavailable))

            onNodeWithText("This verb is no longer available").assertIsDisplayed()
            onNodeWithText("It was removed in the latest verb data update.").assertIsDisplayed()
            onNodeWithText("Back to the list").performClick()
            onNodeWithContentDescription("Back").performClick()

            assertThat(events).containsExactly("list", "back")
        }

    @Test
    fun anUnavailableVerbInPhoneLandscapeOffersTheListAndKeepsTheAppBarBack() =
        runComposeUiTest {
            show(
                VerbDetailsState(VerbDetailsContent.Unavailable),
                WindowLayout.PhoneLandscape,
                width = 772.dp,
                height = 393.dp,
            )

            onNodeWithText("This verb is no longer available").assertIsDisplayed()
            onNodeWithText("Back to the list").performClick()
            onNodeWithContentDescription("Back").performClick()

            assertThat(events).containsExactly("list", "back")
        }

    @Test
    fun landscapePutsTheHeaderBesideTheTwoColumnConjugation() =
        runComposeUiTest {
            show(loaded(), WindowLayout.PhoneLandscape, width = 772.dp, height = 393.dp)

            onNodeWithContentDescription("Back").assertIsDisplayed()
            val header = onNodeWithTag(VerbDetailsTestTags.HEADER_COLUMN).getUnclippedBoundsInRoot()
            val list = onNodeWithTag(VerbDetailsTestTags.LIST).getUnclippedBoundsInRoot()
            assertThat((header.right - header.left).value).isGreaterThan(299f)
            assertThat((header.right - header.left).value).isLessThan(301f)
            assertThat(list.left.value).isGreaterThan(header.right.value)
        }

    @Test
    fun aHeaderTallerThanTheLandscapeWindowScrolls() =
        runComposeUiTest {
            show(loaded(), WindowLayout.PhoneLandscape, width = 772.dp, height = 220.dp)
            onNodeWithText("finir").assertIsNotDisplayed()

            onNodeWithText("finir").performScrollTo()

            onNodeWithText("finir").assertIsDisplayed()
        }

    @Test
    fun theTabletPaneHasNoAppBarOrBackArrow() =
        runComposeUiTest {
            show(loaded(), WindowLayout.ListDetail, width = 753.dp, height = 300.dp)

            onAllNodes(hasContentDescription("Back")).assertCountEquals(0)
            onNodeWithTag(VerbDetailsTestTags.APP_BAR).assertDoesNotExist()
            // The header scrolls with the conjugation, 16 dp below the top.
            val title = onNode(hasContentDescription("Start a test")).getUnclippedBoundsInRoot()
            assertThat(title.top.value).isGreaterThan(15f)
            onNodeWithTag(VerbDetailsTestTags.LIST).performScrollToIndex(2)
            onNodeWithContentDescription("Start a test").assertDoesNotExist()
        }

    @Test
    fun anUnavailableVerbInThePaneHasNoBackArrow() =
        runComposeUiTest {
            show(VerbDetailsState(VerbDetailsContent.Unavailable), WindowLayout.ListDetail, width = 753.dp)

            onNodeWithContentDescription("Back").assertDoesNotExist()
            onNodeWithText("Back to the list").performClick()

            assertThat(events).containsExactly("list")
        }
}
