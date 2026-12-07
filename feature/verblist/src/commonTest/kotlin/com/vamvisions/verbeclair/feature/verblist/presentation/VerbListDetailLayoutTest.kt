package com.vamvisions.verbeclair.feature.verblist.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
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
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The tablet list–detail structure (task 7.4, Figma TP-01 / TL-01). */
@OptIn(ExperimentalTestApi::class)
class VerbListDetailLayoutTest {
    private val opened = mutableListOf<String>()

    /** The selection lives in the test, as it does in the app, so a test pane can change it. */
    private var selectedSlug by mutableStateOf<String?>(null)

    /** 834 × 1194 dp minus the 80 dp rail; selection is kept in local state like the ViewModel does. */
    private fun ComposeUiTest.showTablet(detailPane: VerbDetailPane = PlaceholderDetailPane) {
        setContent {
            VerbeClairTheme {
                Box(Modifier.requiredSize(754.dp, 1150.dp)) {
                    VerbListScreen(
                        state = VerbListState(),
                        selectedSlug = selectedSlug,
                        onSelectVerb = { selectedSlug = it },
                        onClearSelection = { selectedSlug = null },
                        verbs = previewItems(PreviewData.tablet),
                        layout = WindowLayout.ListDetail,
                        onAction = {},
                        onVerbClick = { opened += it },
                        onTestClick = {},
                        detailPane = detailPane,
                    )
                }
            }
        }
    }

    private val selected = SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)

    @Test
    fun tappingACellOnlySelectsItAndLeavesNavigationToThePane() =
        runComposeUiTest {
            showTablet()
            onNode(hasText("terminer") and selected).assertDoesNotExist()

            onNodeWithText("terminer").performClick()

            onNode(hasText("terminer") and selected).assertExists()
            assertEquals(emptyList(), opened)
        }

    private val showSlug: VerbDetailPane = { slug, modifier ->
        Column(modifier) {
            Text("details of $slug")
            Text("select finir", Modifier.clickable { selectedSlug = "finir" })
            Text("clear", Modifier.clickable { selectedSlug = null })
        }
    }

    @Test
    fun theSelectedVerbIsShownByThePaneSlot() =
        runComposeUiTest {
            showTablet(showSlug)

            onNodeWithText("terminer").performClick()

            onNodeWithText("details of terminer").assertExists()
        }

    @Test
    fun aSynonymSelectedInThePaneReplacesThePaneAndSelectsTheCell() =
        runComposeUiTest {
            showTablet(showSlug)
            onNodeWithText("terminer").performClick()

            onNodeWithText("select finir").performClick()

            onNodeWithText("details of finir").assertExists()
            onNodeWithText("details of terminer").assertDoesNotExist()
        }

    @Test
    fun clearingTheSelectionFromThePaneShowsTheEmptyState() =
        runComposeUiTest {
            showTablet(showSlug)
            onNodeWithText("terminer").performClick()

            onNodeWithText("clear").performClick()

            onNodeWithText("Choose a verb to see its conjugation").assertExists()
            onNode(hasText("terminer") and selected).assertDoesNotExist()
        }

    @Test
    fun rightPaneShowsTheEmptyStateWhileNothingIsSelected() =
        runComposeUiTest {
            showTablet()
            val emptyState =
                hasText("Choose a verb to see its conjugation") and
                    hasAnyAncestor(hasTestTag(VerbListTestTags.DETAIL_PANE))
            onNode(emptyState).assertExists()
        }

    @Test
    fun listPaneIs360DpWide() =
        runComposeUiTest {
            showTablet()

            val grid = onNodeWithTag(VerbListTestTags.GRID).getBoundsInRoot()

            assertTrue(abs((grid.right - grid.left - 360.dp).value) < 1f, "List pane width ${grid.right - grid.left}")
        }
}
