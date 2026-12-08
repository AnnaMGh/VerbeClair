package com.vamvisions.verbeclair.feature.verblist.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.verb.ListTab
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test

/** Screen 1 in the Compact structure (task 7.1). */
@OptIn(ExperimentalTestApi::class)
class VerbListScreenTest {
    private val actions = mutableListOf<VerbListAction>()
    private val opened = mutableListOf<String>()
    private val tested = mutableListOf<String>()

    private fun ComposeUiTest.show(
        state: VerbListState,
        rows: List<VerbListRowUi>? = PreviewData.tablet,
        layout: WindowLayout = WindowLayout.Compact,
        loadingNextPage: Boolean = false,
    ) {
        setContent {
            VerbeClairTheme {
                VerbListScreen(
                    state = state,
                    verbs =
                        when {
                            rows == null -> previewLoadingItems()
                            loadingNextPage -> loadingNextPageItems(rows)
                            else -> previewItems(rows)
                        },
                    layout = layout,
                    onAction = { actions += it },
                    onVerbClick = { opened += it },
                    onTestClick = { tested += it },
                )
            }
        }
    }

    private fun cellOf(infinitive: String) = hasAnyAncestor(hasText(infinitive, substring = true))

    @Test
    fun tappingACellOpensThatVerb() =
        runComposeUiTest {
            show(VerbListState())

            onNodeWithText("terminer").performClick()

            assertThat(opened).isEqualTo(listOf("terminer"))
            assertThat(tested).isEmpty()
        }

    @Test
    fun scoreShowsOnePercentSign() =
        runComposeUiTest {
            show(VerbListState())

            onNodeWithText("80%").assertExists()
            onNodeWithText("80%%").assertDoesNotExist()
        }

    @Test
    fun tappingTheTestButtonOnlyStartsATest() =
        runComposeUiTest {
            show(VerbListState())

            onTerminerButton("Start a test").performClick()

            assertThat(tested).isEqualTo(listOf("terminer"))
            assertThat(opened).isEmpty()
            assertThat(actions.none { it is VerbListAction.OnToggleFavourite }).isTrue()
        }

    @Test
    fun tappingTheStarOnlyTogglesTheFavourite() =
        runComposeUiTest {
            show(VerbListState())

            onTerminerButton("Add to favourites").performClick()

            assertThat(actions).isEqualTo(listOf<VerbListAction>(VerbListAction.OnToggleFavourite("terminer")))
            assertThat(opened).isEmpty()
            assertThat(tested).isEmpty()
        }

    @Test
    fun clearButtonEmptiesTheSearch() =
        runComposeUiTest {
            show(VerbListState(query = "su"), PreviewData.searchSu)

            onNodeWithContentDescription("Clear search").performClick()

            assertThat(actions).isEqualTo(listOf<VerbListAction>(VerbListAction.OnQueryChange("")))
        }

    @Test
    fun emptyResultOffersClearFilters() =
        runComposeUiTest {
            show(VerbListState(query = "xyz"), emptyList())

            onNodeWithText("No verbs match your search or filters").assertExists()
            onNodeWithText("Clear filters").performClick()

            assertThat(actions).isEqualTo(listOf<VerbListAction>(VerbListAction.OnClearFilters))
        }

    @Test
    fun listHasNoClearFiltersButton() =
        runComposeUiTest {
            show(VerbListState())

            onNodeWithText("Clear filters").assertDoesNotExist()
        }

    @Test
    fun noDataHasNoButton() =
        runComposeUiTest {
            show(VerbListState(isEmptyDatabase = true), emptyList())

            onNodeWithText("No verbs yet").assertExists()
            onNodeWithText("Clear filters").assertDoesNotExist()
        }

    @Test
    fun noFavouritesHasNoButton() =
        runComposeUiTest {
            show(VerbListState(tab = ListTab.FAVOURITES), emptyList())

            onNodeWithText("No favourites yet").assertExists()
            onNodeWithText("Clear filters").assertDoesNotExist()
        }

    @Test
    fun favouritesThatDoNotMatchShowTheEmptyResult() =
        runComposeUiTest {
            show(VerbListState(tab = ListTab.FAVOURITES, favouritesCount = 3, query = "xyz"), emptyList())

            onNodeWithText("No verbs match your search or filters").assertExists()
            onNodeWithText("No favourites yet").assertDoesNotExist()
        }

    @Test
    fun tappingATabSelectsIt() =
        runComposeUiTest {
            show(VerbListState(favouritesCount = 3))

            onNodeWithText("Favourites (3)").performClick()
            onNodeWithText("All").performClick()

            assertThat(
                actions.filterIsInstance<VerbListAction.OnTabSelect>(),
            ).isEqualTo(listOf(VerbListAction.OnTabSelect(ListTab.FAVOURITES), VerbListAction.OnTabSelect(ListTab.ALL)))
        }

    @Test
    fun skeletonWaitsForTheDelay() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            show(VerbListState(), rows = null)

            mainClock.advanceTimeBy(100)
            onNodeWithTag(VerbListTestTags.SKELETON).assertDoesNotExist()

            mainClock.advanceTimeBy(100)
            onNodeWithTag(VerbListTestTags.SKELETON).assertExists()
        }

    @Test
    fun nextPageSkeletonWaitsForTheDelay() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            show(VerbListState(), rows = PreviewData.tablet.take(2), loadingNextPage = true)

            mainClock.advanceTimeBy(100)
            onAllNodesWithTag(VerbListTestTags.NEXT_PAGE_SKELETON).assertCountEquals(0)

            mainClock.advanceTimeBy(100)
            onAllNodesWithTag(VerbListTestTags.NEXT_PAGE_SKELETON).assertCountEquals(1)
        }

    @Test
    fun loadedListShowsNoSkeleton() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            show(VerbListState())

            mainClock.advanceTimeBy(300)
            onNodeWithTag(VerbListTestTags.SKELETON).assertDoesNotExist()
            onNodeWithText("terminer").assertExists()
        }

    @Test
    fun badgeCountsTheSelectedFilters() =
        runComposeUiTest {
            show(VerbListState(choices = PreviewData.groupedChoices))

            waitUntilAtLeastOneExists(hasContentDescription("List controls, 2"), timeoutMillis = 5_000)
            onNode(hasContentDescription("List controls, 2")).assertExists()
            onNodeWithText("By group").assertExists()
            onNodeWithText("Most frequent").performClick()

            assertThat(actions.size).isEqualTo(1)
            assertThat(actions.single()).isInstanceOf<VerbListAction.OnRemoveChoice>()
        }

    /** [rows] loaded, with the next page still loading. */
    @Composable
    private fun loadingNextPageItems(rows: List<VerbListRowUi>): LazyPagingItems<VerbListRowUi> {
        val start = LoadState.NotLoading(endOfPaginationReached = true)
        return flowOf(PagingData.from(rows, LoadStates(LoadState.NotLoading(false), start, LoadState.Loading)))
            .collectAsLazyPagingItems()
    }

    private fun ComposeUiTest.onTerminerButton(label: String) = onNode(hasContentDescription(label) and cellOf("terminer"))
}
