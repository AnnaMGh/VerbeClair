package com.vamvisions.verbeclair.feature.verblist.presentation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.paging.compose.LazyPagingItems
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout

/**
 * Screen 1 with the rows of its default Figma frame for [layout], for the app shell's previews:
 * L-01 / PL-01 (A → Z) on phones, TP-01 / TL-01 (terminer selected) in the list–detail layout.
 */
@Composable
fun VerbListPreviewContent(layout: WindowLayout, modifier: Modifier = Modifier) {
    val isListDetail = layout == WindowLayout.ListDetail
    Row(modifier) {
        VerbListScreen(
            state = VerbListState(favouritesCount = 12),
            verbs = previewItems(if (isListDetail) PreviewData.tablet else PreviewData.default),
            layout = layout,
            onAction = {},
            onVerbClick = {},
            onTestClick = {},
            modifier = if (isListDetail) Modifier.width(VerbListPaneWidth) else Modifier.weight(1f),
            selectedSlug = if (isListDetail) "terminer" else null,
        )
        if (isListDetail) {
            VerbListEmptyDetailScreen(
                topVerbs = emptyList(),
                onVerbClick = {},
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

/**
 * The list pane and, beside it, the right pane as the app's scaffold lays them out in the list–detail layout: the
 * top 10 panel or the empty state, whichever applies while no verb is open. For previews and tests.
 */
@Composable
internal fun TabletVerbListScreen(
    state: VerbListState,
    onAction: (VerbListAction) -> Unit,
    verbs: LazyPagingItems<VerbListRowUi>,
    onVerbClick: (String) -> Unit,
    onTestClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedSlug: String? = null,
) {
    Row(modifier) {
        VerbListScreen(
            state = state,
            verbs = verbs,
            layout = WindowLayout.ListDetail,
            onAction = onAction,
            onVerbClick = onVerbClick,
            onTestClick = onTestClick,
            modifier = Modifier.width(VerbListPaneWidth),
            selectedSlug = selectedSlug,
        )
        VerbListEmptyDetailScreen(
            topVerbs = state.topVerbs.takeIf { firstStepsVisible(state, verbs) && selectedSlug == null }.orEmpty(),
            onVerbClick = onVerbClick,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag(VerbListTestTags.DETAIL_PANE),
        )
    }
}
