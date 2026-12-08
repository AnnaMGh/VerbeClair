package com.vamvisions.verbeclair.feature.verblist.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.data.verb.RoomVerbCatalog
import com.vamvisions.verbeclair.core.database.verb.VerbDatabase
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.verb.ListQuery
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import com.vamvisions.verbeclair.core.domain.verb.VerbListItem
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlin.test.AfterTest
import kotlin.test.Test

/**
 * The real ViewModel and catalogue over an in-memory verb database (task 7.5). The configuration
 * change on Android (save and restore) is covered by `VerbListRotationTest` in `androidDeviceTest`.
 */
@OptIn(ExperimentalTestApi::class)
class VerbListRootTest {
    private val database: VerbDatabase = seededVerbDatabase()
    private val viewModel = verbListViewModel(database)

    @AfterTest
    fun close() {
        database.close()
    }

    @Test
    fun typingSuShowsEtreWithSuis() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    VerbListRoot(
                        onVerbClick = {},
                        onTestClick = {},
                        gridState = rememberLazyGridState(),
                        viewModel = viewModel,
                        layout = WindowLayout.Compact,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("verb00")).fetchSemanticsNodes().isNotEmpty() }

            onNode(hasSetTextAction()).performTextInput("su")

            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être suis")).fetchSemanticsNodes().isNotEmpty() }
            onNode(hasText("savoir su")).assertExists()
            onNode(hasText("suivre")).assertExists()
            onNode(hasText("verb00")).assertDoesNotExist()
        }

    @Test
    fun theVerbListEmptyDetailScreenShowsWhileNoVerbIsOpen() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    VerbListEmptyDetailRoot(onVerbClick = {}, viewModel = viewModel)
                }
            }

            onNodeWithTag(VerbListTestTags.DETAIL_PANE).assertExists()
        }

    @Test
    fun aFailedFavouriteChangeShowsTheSnackbar() =
        runComposeUiTest {
            val failing = FakeFavouritesRepository(failing = true)
            setContent {
                VerbeClairTheme {
                    VerbListRoot(
                        onVerbClick = {},
                        onTestClick = {},
                        gridState = rememberLazyGridState(),
                        viewModel = verbListViewModel(database, failing),
                        layout = WindowLayout.Compact,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("verb00")).fetchSemanticsNodes().isNotEmpty() }

            onAllNodes(hasContentDescription("Add to favourites"))[0].performClick()

            waitUntil(timeoutMillis = 5_000) {
                onAllNodes(hasText("Couldn’t update favourites. Try again.")).fetchSemanticsNodes().isNotEmpty()
            }
        }

    @Test
    fun tapsAndTheLayoutReachTheScreen() =
        runComposeUiTest {
            val opened = mutableListOf<String>()
            val tested = mutableListOf<String>()
            setContent {
                VerbeClairTheme {
                    VerbListRoot(
                        onVerbClick = { opened += it },
                        onTestClick = { tested += it },
                        gridState = rememberLazyGridState(),
                        viewModel = viewModel,
                        layout = WindowLayout.ListDetail,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être")).fetchSemanticsNodes().isNotEmpty() }

            // The first steps card and the top 10 panel also show "être"; the tap goes to the cell in the list.
            val etreCell = hasText("être") and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID))
            onNode(etreCell).performClick()
            onNode(hasContentDescription("Start a test") and hasAnyAncestor(etreCell)).performClick()

            // The caller decides what opening a verb means in this layout; the list only reports it.
            assertThat(opened).isEqualTo(listOf("etre"))
            assertThat(tested).isEqualTo(listOf("etre"))
        }

    @Test
    fun tappingACellOutsideListDetailOpensItsDetails() =
        runComposeUiTest {
            val opened = mutableListOf<String>()
            setContent {
                VerbeClairTheme {
                    VerbListRoot(
                        onVerbClick = { opened += it },
                        onTestClick = {},
                        gridState = rememberLazyGridState(),
                        viewModel = viewModel,
                        layout = WindowLayout.Compact,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être")).fetchSemanticsNodes().isNotEmpty() }

            // The first steps card also shows "être"; the tap goes to the cell in the list.
            onNode(hasText("être") and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID))).performClick()

            waitForIdle()
            assertThat(opened).containsExactly("etre")
        }

    @Test
    fun theFirstStepsTestEtreButtonOpensTheTestSetupForEtreOnly() =
        runComposeUiTest {
            val opened = mutableListOf<String>()
            val tested = mutableListOf<String>()
            setContent {
                VerbeClairTheme {
                    VerbListRoot(
                        onVerbClick = { opened += it },
                        onTestClick = { tested += it },
                        gridState = rememberLazyGridState(),
                        viewModel = viewModel,
                        layout = WindowLayout.Compact,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Test être")).fetchSemanticsNodes().isNotEmpty() }

            onNode(hasText("Test être")).performClick()

            waitForIdle()
            assertThat(tested).isEqualTo(listOf("etre"))
            assertThat(opened).isEmpty()
        }

    /**
     * Rotating a phone switches between the Compact and PhoneLandscape structures. On iOS (and on an
     * Android resize without recreation) the composition is kept, so only the layout changes.
     */
    @Test
    fun switchingToLandscapeKeepsTheQueryAndTheFirstVisibleItem() =
        runComposeUiTest {
            var layout by mutableStateOf(WindowLayout.Compact)
            setContent {
                VerbeClairTheme {
                    VerbListRoot(
                        onVerbClick = {},
                        onTestClick = {},
                        gridState = rememberLazyGridState(),
                        viewModel = viewModel,
                        layout = layout,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("verb00")).fetchSemanticsNodes().isNotEmpty() }
            onNode(hasSetTextAction()).performTextInput("verb")
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être")).fetchSemanticsNodes().isEmpty() }
            // An even index stays the first item of its line once the grid has 2 columns.
            onNodeWithTag(VerbListTestTags.GRID).performScrollToIndex(20)
            waitForIdle()
            onNode(hasText("verb20")).assertIsDisplayed()

            layout = WindowLayout.PhoneLandscape
            waitForIdle()

            assertThat(viewModel.state.value.query).isEqualTo("verb")
            onNode(hasSetTextAction() and hasText("verb")).assertExists()
            onNode(hasText("verb20")).assertIsDisplayed()
            onNode(hasText("verb00")).assertDoesNotExist()
        }

    @Test
    fun theLandscapeLayoutReachesTheScreenAsTwoColumns() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    VerbListRoot(
                        onVerbClick = {},
                        onTestClick = {},
                        gridState = rememberLazyGridState(),
                        viewModel = viewModel,
                        layout = WindowLayout.PhoneLandscape,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("verb00")).fetchSemanticsNodes().isNotEmpty() }
            onNode(hasSetTextAction()).performTextInput("verb")
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être")).fetchSemanticsNodes().isEmpty() }

            assertThat(onNode(hasText("verb01")).getBoundsInRoot().top)
                .isEqualTo(onNode(hasText("verb00")).getBoundsInRoot().top)
        }

    @Test
    fun theSelectedSlugMarksItsCell() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    VerbListRoot(
                        onVerbClick = {},
                        onTestClick = {},
                        gridState = rememberLazyGridState(),
                        viewModel = viewModel,
                        layout = WindowLayout.ListDetail,
                        selectedSlug = "etre",
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être")).fetchSemanticsNodes().isNotEmpty() }

            onNode(hasText("être") and isSelected() and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID))).assertExists()
        }

    @Test
    fun closingTheFirstStepsTipReplacesTheTopTenPanel() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    VerbListEmptyDetailRoot(onVerbClick = {}, viewModel = viewModel)
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être")).fetchSemanticsNodes().isNotEmpty() }

            viewModel.onAction(VerbListAction.OnFirstStepsClose)

            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être")).fetchSemanticsNodes().isEmpty() }
        }

    @Test
    fun anEmptyFirstPageHidesTheTopTenPanelWithTheCard() = assertNoTopTenPanel(PagingData.empty())

    @Test
    fun aFailedFirstPageHidesTheTopTenPanelWithTheCard() =
        assertNoTopTenPanel(
            PagingData.from(
                data = emptyList(),
                sourceLoadStates =
                    LoadStates(
                        refresh = LoadState.Error(IllegalStateException("read failed")),
                        prepend = LoadState.NotLoading(endOfPaginationReached = false),
                        append = LoadState.NotLoading(endOfPaginationReached = false),
                    ),
            ),
        )

    /** The ViewModel's rules allow the card and the top 10 are loaded, but [firstPage] has no verb to show. */
    private fun assertNoTopTenPanel(firstPage: PagingData<VerbListItem>) =
        runComposeUiTest {
            val room = RoomVerbCatalog(database)
            val catalog =
                object : VerbCatalog by room {
                    override fun pagedList(query: ListQuery): Flow<PagingData<VerbListItem>> = flowOf(firstPage)
                }
            val viewModel =
                VerbListViewModel(
                    catalog = catalog,
                    favourites = FakeFavouritesRepository(),
                    scores = FakeTestScoreRepository(),
                    preferences = FakeListPreferences(),
                    syncTrigger = FakeDataSyncTrigger(),
                    firstSteps = FakeFirstStepsPreferences(),
                )
            setContent {
                VerbeClairTheme {
                    VerbListEmptyDetailRoot(onVerbClick = {}, viewModel = viewModel)
                }
            }
            waitUntil(timeoutMillis = 5_000) {
                viewModel.state.value.showFirstSteps &&
                    viewModel.state.value.topVerbs
                        .isNotEmpty()
            }
            waitForIdle()

            onNode(hasText("être")).assertDoesNotExist()
        }
}
