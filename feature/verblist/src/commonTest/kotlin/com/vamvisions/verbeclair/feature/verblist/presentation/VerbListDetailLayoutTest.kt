package com.vamvisions.verbeclair.feature.verblist.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isCloseTo
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import kotlin.test.Test

/** The tablet list–detail structure (task 7.4, Figma TP-01 / TL-01): the list pane and the right pane beside it. */
@OptIn(ExperimentalTestApi::class)
class VerbListDetailLayoutTest {
    private val opened = mutableListOf<String>()

    /** The open verb lives in the test, as it does in the app, which marks its cell. */
    private var selectedSlug by mutableStateOf<String?>(null)

    /** 834 × 1194 dp minus the 80 dp rail. */
    private fun ComposeUiTest.showTablet(state: VerbListState = VerbListState()) {
        setContent {
            VerbeClairTheme {
                Box(Modifier.requiredSize(754.dp, 1150.dp)) {
                    TabletVerbListScreen(
                        state = state,
                        verbs = previewItems(PreviewData.tablet),
                        onAction = {},
                        onVerbClick = {
                            opened += it
                            selectedSlug = it
                        },
                        onTestClick = {},
                        selectedSlug = selectedSlug,
                    )
                }
            }
        }
    }

    private val selected = SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)

    @Test
    fun tappingACellReportsItToTheCaller() =
        runComposeUiTest {
            showTablet()

            onNodeWithText("terminer").performClick()

            assertThat(opened).isEqualTo(listOf("terminer"))
        }

    @Test
    fun theOpenVerbsCellIsMarked() =
        runComposeUiTest {
            showTablet()
            onNode(hasText("terminer") and selected).assertDoesNotExist()

            onNodeWithText("terminer").performClick()

            onNode(hasText("terminer") and selected).assertExists()
        }

    @Test
    fun rightPaneShowsTheEmptyStateWhileNothingIsOpen() =
        runComposeUiTest {
            showTablet()
            val emptyState =
                hasText("Choose a verb to see its conjugation") and
                    hasAnyAncestor(hasTestTag(VerbListTestTags.DETAIL_PANE))
            onNode(emptyState).assertExists()
        }

    @Test
    fun listPaneIsBesideTheRightPane() =
        runComposeUiTest {
            showTablet()

            val grid = onNodeWithTag(VerbListTestTags.GRID).getBoundsInRoot()
            val pane = onNodeWithTag(VerbListTestTags.DETAIL_PANE).getBoundsInRoot()

            assertThat(grid.right <= pane.left).isEqualTo(true)
        }

    @Test
    fun theListPaneHasItsFixedWidth() =
        runComposeUiTest {
            showTablet()

            // The 754 dp box is centred on a narrower device, so the width is measured from the list's left edge.
            val listLeft = onNodeWithTag(VerbListTestTags.GRID).getBoundsInRoot().left
            val paneLeft = onNodeWithTag(VerbListTestTags.DETAIL_PANE).getBoundsInRoot().left
            assertThat((paneLeft - listLeft).value).isCloseTo(VerbListPaneWidth.value, 1f)
        }

    @Test
    fun anOpenVerbHidesTheTopTenPanel() =
        runComposeUiTest {
            val firstSteps =
                VerbListState(favouritesCount = 12, firstStepsClosed = false, hasAnyAttempt = false, topVerbs = PreviewData.topVerbs)
            selectedSlug = "terminer"
            showTablet(firstSteps)

            onNode(
                hasText("Choose a verb to see its conjugation") and hasAnyAncestor(hasTestTag(VerbListTestTags.DETAIL_PANE)),
            ).assertExists()
        }
}
