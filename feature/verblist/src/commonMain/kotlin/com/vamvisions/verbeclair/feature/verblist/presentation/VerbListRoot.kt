package com.vamvisions.verbeclair.feature.verblist.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairSnackbarHost
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.presentation.event.ObserveAsEvents
import com.vamvisions.verbeclair.core.presentation.generated.resources.favourite_update_failed
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.core.presentation.window.currentWindowLayout
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.vamvisions.verbeclair.core.presentation.generated.resources.Res as CoreRes

// Figma `Snackbar` (7:144) is 361 dp wide.

/** Test tag of the snackbar host, for UI tests. */
const val VERB_LIST_SNACKBAR_TAG = "verbList.snackbar"

/**
 * Screen 1 wired to its ViewModel (design D10). The caller owns [gridState]: the list leaves the composition while a
 * verb's details fill the window (phone), and a state created here would forget the scroll position. One-off
 * [VerbListEvent]s are shown as a snackbar at the bottom of the content, above the bottom bar on phones.
 *
 * [selectedSlug] marks the open verb's cell in the list–detail layout; opening a verb is the caller's, through
 * [onVerbClick] (design D5, D6).
 */
@Composable
fun VerbListRoot(
    onVerbClick: (String) -> Unit,
    onTestClick: (String) -> Unit,
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    viewModel: VerbListViewModel = koinViewModel(),
    layout: WindowLayout = currentWindowLayout(),
    selectedSlug: String? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val verbs = viewModel.verbs.collectAsLazyPagingItems()

    val snackbarHostState = remember { SnackbarHostState() }
    val favouriteFailedMessage = stringResource(CoreRes.string.favourite_update_failed)

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            VerbListEvent.FavouriteUpdateFailed -> {
                snackbarHostState.showSnackbar(favouriteFailedMessage, duration = SnackbarDuration.Short)
            }
        }
    }

    Box(modifier) {
        VerbListScreen(
            state = state,
            verbs = verbs,
            layout = layout,
            onAction = viewModel::onAction,
            onVerbClick = onVerbClick,
            onTestClick = onTestClick,
            gridState = gridState,
            selectedSlug = selectedSlug,
        )
        VerbeClairSnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    // The bottom bar (Compact) already sits below this box and takes the navigation inset.
                    .then(
                        if (layout == WindowLayout.Compact) {
                            Modifier
                        } else {
                            Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        },
                    ).testTag(VERB_LIST_SNACKBAR_TAG),
        )
    }
}

/**
 * The right pane of the list–detail layout while no verb is open (design D5): the top 10 panel while the first steps
 * card is shown, otherwise the empty state. It reads the list's own ViewModel, so it has to be composed under the same
 * owner as [VerbListRoot], and a tap in the panel opens the verb through [onVerbClick] like a tap in the list. The rows
 * are cached in the ViewModel, so this second collector shares the list's pages and only reads their count.
 */
@Composable
fun VerbListEmptyDetailRoot(
    onVerbClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VerbListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val verbs = viewModel.verbs.collectAsLazyPagingItems()
    VerbListEmptyDetailScreen(
        topVerbs = state.topVerbs.takeIf { firstStepsVisible(state, verbs) }.orEmpty(),
        onVerbClick = onVerbClick,
        modifier = modifier.testTag(VerbListTestTags.DETAIL_PANE),
    )
}

/** The pane's content: the top 10 panel when [topVerbs] is not empty (TP-07), otherwise the Neutral empty state (N-15). */
@Composable
internal fun VerbListEmptyDetailScreen(
    topVerbs: List<VerbUi>,
    onVerbClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (topVerbs.isEmpty()) {
        DetailPlaceholder(modifier)
    } else {
        // Figma TP-07 (195:18187): 16 dp above the panel.
        TopVerbsPanel(topVerbs, onVerbClick, modifier.padding(top = VerbeClairTheme.spacing.space16))
    }
}
