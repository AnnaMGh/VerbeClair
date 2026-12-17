package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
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
import com.vamvisions.verbeclair.core.designsystem.component.ListenDimmed
import com.vamvisions.verbeclair.core.designsystem.generated.resources.app_bar_back
import com.vamvisions.verbeclair.core.designsystem.generated.resources.favourite_add
import com.vamvisions.verbeclair.core.designsystem.generated.resources.favourite_remove
import com.vamvisions.verbeclair.core.designsystem.generated.resources.test_start
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.Res
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.synonyms_title
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_back_to_list
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_body
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_title
import kotlin.test.Test
import com.vamvisions.verbeclair.core.designsystem.generated.resources.Res as DsRes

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

    @Test
    fun theSpeakerIconsFollowTheSpeechAvailabilityInPortrait() = assertSpeakerIconsFollowTheAvailability(WindowLayout.Compact)

    @Test
    fun theSpeakerIconsFollowTheSpeechAvailabilityInPhoneLandscape() = assertSpeakerIconsFollowTheAvailability(WindowLayout.PhoneLandscape)

    @Test
    fun theSpeakerIconsFollowTheSpeechAvailabilityInTheTabletPane() = assertSpeakerIconsFollowTheAvailability(WindowLayout.ListDetail)

    /** X-08. Infinitif has two cards side by side and Indicatif full cards, so both ways a card is placed are seen. */
    private fun assertSpeakerIconsFollowTheAvailability(layout: WindowLayout) =
        runComposeUiTest {
            var state by mutableStateOf(loaded())
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(minOf(LocalDensity.current.density, 1f))) {
                    VerbeClairTheme {
                        Box(Modifier.requiredSize(1_100.dp, 2_400.dp)) {
                            VerbDetailsScreen(
                                state = state,
                                layout = layout,
                                appLanguage = "en",
                                onAction = {},
                                onBackClick = {},
                                onSynonymClick = {},
                                onTestClick = {},
                                onBackToListClick = {},
                            )
                        }
                    }
                }
            }
            val icons = hasContentDescription("Listen: ", substring = true)
            val count = onAllNodes(icons).fetchSemanticsNodes().size
            assertThat(count).isGreaterThan(6)

            listOf(
                SpeechAvailability.Available to false,
                SpeechAvailability.NoFrenchVoice to true,
                SpeechAvailability.Unavailable to true,
                SpeechAvailability.Available to false,
            ).forEach { (availability, dimmed) ->
                state = state.copy(speechAvailability = availability)
                waitForIdle()

                onAllNodes(icons and SemanticsMatcher.expectValue(ListenDimmed, dimmed)).assertCountEquals(count)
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
            onNodeWithContentDescription(string(DsRes.string.test_start)).assertDoesNotExist()
            onNodeWithContentDescription(string(DsRes.string.favourite_add)).assertDoesNotExist()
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

            onNodeWithText(string(Res.string.synonyms_title)).assertIsDisplayed()
            onNode(appBarTitle).assertIsDisplayed()
        }

    @Test
    fun theBackButtonReportsItsTap() =
        runComposeUiTest {
            show(loaded())

            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).performClick()

            assertThat(events).containsExactly("back")
        }

    @Test
    fun aSynonymReportsItsTap() =
        runComposeUiTest {
            show(loaded())

            onNodeWithText("finir").performClick()

            assertThat(events).containsExactly("finir")
        }

    @Test
    fun theFavouriteButtonSendsItsAction() =
        runComposeUiTest {
            show(loaded())

            onNodeWithContentDescription(string(DsRes.string.favourite_add)).performClick()

            assertThat(events).containsExactly("OnToggleFavourite")
        }

    @Test
    fun aFavouriteVerbShowsTheRemoveButton() =
        runComposeUiTest {
            show(loaded().copy(isFavourite = true))

            onNodeWithContentDescription(string(DsRes.string.favourite_remove)).assertExists()
            onNodeWithContentDescription(string(DsRes.string.favourite_add)).assertDoesNotExist()
        }

    @Test
    fun theTestButtonReportsItsTap() =
        runComposeUiTest {
            show(loaded())

            onNodeWithContentDescription(string(DsRes.string.test_start)).performClick()

            assertThat(events).containsExactly("test")
        }

    @Test
    fun loadingShowsTheAppBarAndNothingElse() =
        runComposeUiTest {
            show(VerbDetailsState())

            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).assertIsDisplayed()
            onNodeWithTag(VerbDetailsTestTags.LIST).assertDoesNotExist()
            onNodeWithText(string(Res.string.unavailable_title)).assertDoesNotExist()
        }

    @Test
    fun loadingInPhoneLandscapeShowsTheAppBarAndNotTheUnavailableMessage() =
        runComposeUiTest {
            show(VerbDetailsState(), WindowLayout.PhoneLandscape, width = 772.dp, height = 393.dp)

            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).assertIsDisplayed()
            onNodeWithTag(VerbDetailsTestTags.LIST).assertDoesNotExist()
            onNodeWithText(string(Res.string.unavailable_title)).assertDoesNotExist()
        }

    @Test
    fun anUnavailableVerbSaysSo() =
        runComposeUiTest {
            show(VerbDetailsState(VerbDetailsContent.Unavailable))

            onNodeWithText(string(Res.string.unavailable_title)).assertIsDisplayed()
            onNodeWithText(string(Res.string.unavailable_body)).assertIsDisplayed()
        }

    @Test
    fun anUnavailableVerbOffersTheListButton() =
        runComposeUiTest {
            show(VerbDetailsState(VerbDetailsContent.Unavailable))

            onNodeWithText(string(Res.string.unavailable_back_to_list)).performClick()

            assertThat(events).containsExactly("list")
        }

    @Test
    fun anUnavailableVerbKeepsTheAppBarBack() =
        runComposeUiTest {
            show(VerbDetailsState(VerbDetailsContent.Unavailable))

            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).performClick()

            assertThat(events).containsExactly("back")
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

            onNodeWithText(string(Res.string.unavailable_title)).assertIsDisplayed()
            onNodeWithText(string(Res.string.unavailable_back_to_list)).performClick()
            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).performClick()

            assertThat(events).containsExactly("list", "back")
        }

    @Test
    fun landscapePutsTheHeaderBesideTheTwoColumnConjugation() =
        runComposeUiTest {
            show(loaded(), WindowLayout.PhoneLandscape, width = 772.dp, height = 393.dp)

            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).assertIsDisplayed()
            val header = onNodeWithTag(VerbDetailsTestTags.HEADER_COLUMN).getUnclippedBoundsInRoot()
            val list = onNodeWithTag(VerbDetailsTestTags.LIST).getUnclippedBoundsInRoot()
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

            onAllNodes(hasContentDescription(string(DsRes.string.app_bar_back))).assertCountEquals(0)
            onNodeWithTag(VerbDetailsTestTags.APP_BAR).assertDoesNotExist()
            // The header scrolls with the conjugation, 16 dp below the top.
            val title = onNode(hasContentDescription(string(DsRes.string.test_start))).getUnclippedBoundsInRoot()
            assertThat(title.top.value).isGreaterThan(15f)
            onNodeWithTag(VerbDetailsTestTags.LIST).performScrollToIndex(2)
            onNodeWithContentDescription(string(DsRes.string.test_start)).assertDoesNotExist()
        }

    @Test
    fun anUnavailableVerbInThePaneHasNoBackArrow() =
        runComposeUiTest {
            show(VerbDetailsState(VerbDetailsContent.Unavailable), WindowLayout.ListDetail, width = 753.dp)

            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).assertDoesNotExist()
            onNodeWithText(string(Res.string.unavailable_back_to_list)).performClick()

            assertThat(events).containsExactly("list")
        }
}
