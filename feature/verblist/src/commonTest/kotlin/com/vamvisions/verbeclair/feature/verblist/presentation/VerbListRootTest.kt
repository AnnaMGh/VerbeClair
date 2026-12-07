package com.vamvisions.verbeclair.feature.verblist.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import com.vamvisions.verbeclair.core.database.verb.VerbDatabase
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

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
                        onSelectVerb = {},
                        onClearSelection = {},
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
    fun thePaneReceivesTheSelectionAndACellTapIsReported() =
        runComposeUiTest {
            val calls = mutableListOf<String>()
            setContent {
                VerbeClairTheme {
                    Box(Modifier.requiredSize(754.dp, 1150.dp)) {
                        VerbListRoot(
                            onVerbClick = {},
                            onTestClick = {},
                            onSelectVerb = { calls += "select $it" },
                            onClearSelection = { calls += "clear" },
                            viewModel = viewModel,
                            layout = WindowLayout.ListDetail,
                            selectedSlug = "etre",
                            detailPane = { slug, modifier -> Text("pane $slug", modifier) },
                        )
                    }
                }
            }

            onNode(hasText("pane etre")).assertExists()
            onNode(hasText("verb00") and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID))).performClick()

            assertEquals(listOf("select verb00"), calls)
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
                        onSelectVerb = {},
                        onClearSelection = {},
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
                        onSelectVerb = {},
                        onClearSelection = {},
                        viewModel = viewModel,
                        layout = WindowLayout.ListDetail,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("être")).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag(VerbListTestTags.DETAIL_PANE).assertExists()

            // The first steps card and the top 10 panel also show "être"; the tap goes to the cell in the list.
            val etreCell = hasText("être") and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID))
            onNode(etreCell).performClick()
            onNode(hasContentDescription("Start a test") and hasAnyAncestor(etreCell)).performClick()

            // The tap selects the verb for the pane; navigation is only reported outside list–detail.
            assertEquals(emptyList(), opened)
            assertEquals(listOf("etre"), tested)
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
                        onSelectVerb = {},
                        onClearSelection = {},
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
                        onSelectVerb = {},
                        onClearSelection = {},
                        viewModel = viewModel,
                        layout = WindowLayout.Compact,
                    )
                }
            }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Test être")).fetchSemanticsNodes().isNotEmpty() }

            onNode(hasText("Test être")).performClick()

            waitForIdle()
            assertEquals(listOf("etre"), tested)
            assertEquals(emptyList(), opened)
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
                        onSelectVerb = {},
                        onClearSelection = {},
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

            assertEquals("verb", viewModel.state.value.query)
            onNode(hasSetTextAction() and hasText("verb")).assertExists()
            onNode(hasText("verb20")).assertIsDisplayed()
            onNode(hasText("verb00")).assertDoesNotExist()
        }
}
