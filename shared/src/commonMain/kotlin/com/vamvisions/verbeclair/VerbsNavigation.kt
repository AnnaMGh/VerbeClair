package com.vamvisions.verbeclair

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.core.presentation.window.currentWindowIsMediumWidth
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsRoot
import com.vamvisions.verbeclair.feature.verblist.presentation.VerbListEmptyDetailRoot
import com.vamvisions.verbeclair.feature.verblist.presentation.VerbListPaneWidth
import com.vamvisions.verbeclair.feature.verblist.presentation.VerbListRoot
import kotlinx.coroutines.launch

/**
 * The pane directive of the Verbs stack: the scaffold shows two panes only in [WindowLayout.ListDetail]. The layout
 * comes from [WindowLayout] and not from the window size class, because a phone in landscape is as wide as a tablet
 * but shows one pane (N-15).
 */
internal fun verbsDirective(base: PaneScaffoldDirective, layout: WindowLayout): PaneScaffoldDirective =
    base.copy(
        maxHorizontalPartitions = if (layout == WindowLayout.ListDetail) 2 else 1,
        horizontalPartitionSpacerSize = 0.dp,
        maxVerticalPartitions = 1,
        verticalPartitionSpacerSize = 0.dp,
    )

/**
 * The navigator of the Verbs stack (design D4, D6): one history of list and details destinations, keyed by the verb's
 * slug, saved across recreation. It lives above [VerbsPanes], and the shell uses it to return to the list.
 */
@Composable
internal fun rememberVerbsNavigator(layout: WindowLayout): ThreePaneScaffoldNavigator<String> {
    val base = calculatePaneScaffoldDirective(currentWindowAdaptiveInfo())
    val directive = remember(base, layout) { verbsDirective(base, layout) }
    return rememberListDetailPaneScaffoldNavigator<String>(scaffoldDirective = directive)
}

/** Whether a verb is open: the current destination is a details destination. */
private val ThreePaneScaffoldNavigator<String>.isShowingVerb: Boolean
    get() = currentDestination?.pane == ListDetailPaneScaffoldRole.Detail

/** Back to the list, whatever number of verbs were opened on the way (a synonym chain, a "Back to the list" button). */
internal suspend fun ThreePaneScaffoldNavigator<String>.backToList() {
    if (isShowingVerb) navigateBack(BackNavigationBehavior.PopUntilCurrentDestinationChange)
}

/**
 * The Verbs stack (design D4): the list and the verb details as the two panes of a list–detail scaffold. The scaffold
 * shows one of them on a phone and both in [WindowLayout.ListDetail], so the open verb is the navigator's current
 * destination in every layout and nothing moves when the window changes (D6). The scroll positions are kept per slug
 * above the scaffold, and the list's grid state too, as the list leaves the composition while a verb fills a phone.
 *
 * Back on a phone goes to the previous verb, then to the list. In the list–detail layout there is no history to walk:
 * opening a verb replaces the open one, and on Medium width back clears it (N-15). [isMediumWidth] comes from the
 * window; tests set it, as their window is phone-wide. [startVerbSlug] is opened once when the stack is first shown
 * (the app restarted itself from that verb); [onRestartApp] is handed to the details screen.
 */
@Composable
internal fun VerbsPanes(
    navigator: ThreePaneScaffoldNavigator<String>,
    layout: WindowLayout,
    onTestClick: (slug: String) -> Unit,
    modifier: Modifier = Modifier,
    isMediumWidth: Boolean = currentWindowIsMediumWidth(),
    startVerbSlug: String? = null,
    onRestartApp: ((slug: String) -> Unit)? = null,
    gridState: LazyGridState = rememberLazyGridState(),
    scrolls: DetailScrollStates = rememberSaveable(saver = DetailScrollStates.Saver) { DetailScrollStates() },
) {
    val scope = rememberCoroutineScope()
    val inListDetail = layout == WindowLayout.ListDetail

    val openVerb: (String) -> Unit = { slug ->
        scope.launch {
            // One open verb in list–detail: replace it, so a later phone layout starts from a single verb.
            if (inListDetail) navigator.backToList()
            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, slug)
        }
    }
    val goBack: () -> Unit = {
        scope.launch {
            if (inListDetail) {
                navigator.backToList()
            } else {
                navigator.navigateBack(BackNavigationBehavior.PopLatest)
            }
        }
    }

    OpenOnce(startVerbSlug, openVerb)

    VerbsBackHandler(navigator = navigator, inListDetail = inListDetail, isMediumWidth = isMediumWidth, onBack = goBack)

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        modifier = modifier,
        listPane = {
            AnimatedPane(Modifier.preferredWidth(VerbListPaneWidth)) {
                VerbListRoot(
                    onVerbClick = openVerb,
                    onTestClick = onTestClick,
                    gridState = gridState,
                    layout = layout,
                    selectedSlug = navigator.currentDestination?.contentKey,
                )
            }
        },
        detailPane = {
            AnimatedPane {
                val slug = navigator.currentDestination?.contentKey
                if (slug == null) {
                    VerbListEmptyDetailRoot(onVerbClick = openVerb)
                } else {
                    VerbDetailsPane(
                        slug = slug,
                        layout = layout,
                        scrolls = scrolls,
                        onBackClick = {
                            // Only the verb this pane shows goes back: a second tap during the exit animation finds
                            // another destination and does nothing, instead of popping one more.
                            if (navigator.currentDestination?.contentKey == slug) goBack()
                        },
                        onSynonymClick = openVerb,
                        onBackToListClick = { scope.launch { navigator.backToList() } },
                        onTestClick = onTestClick,
                        onRestartApp = onRestartApp,
                    )
                }
            }
        },
    )
}

/** Opens [slug] the first time the stack is shown. A rotation gives it again, and must not open it again. */
@Composable
private fun OpenOnce(slug: String?, open: (String) -> Unit) {
    var handled by rememberSaveable { mutableStateOf(false) }
    val currentOpen by rememberUpdatedState(open)
    LaunchedEffect(slug) {
        if (!handled && slug != null) currentOpen(slug)
        handled = true
    }
}

/** The details of [slug] in a pane: one ViewModel serves whatever verb is open, and is told the new slug. */
@Composable
private fun VerbDetailsPane(
    slug: String,
    layout: WindowLayout,
    scrolls: DetailScrollStates,
    onBackClick: () -> Unit,
    onSynonymClick: (String) -> Unit,
    onBackToListClick: () -> Unit,
    onTestClick: (String) -> Unit,
    onRestartApp: ((slug: String) -> Unit)?,
) {
    VerbDetailsRoot(
        slug = slug,
        onBackClick = onBackClick,
        onSynonymClick = onSynonymClick,
        onBackToListClick = onBackToListClick,
        onTestClick = onTestClick,
        onRestartApp = onRestartApp,
        layout = layout,
        listState = scrolls.list(slug),
        headerScrollState = scrolls.header(slug),
        scrollAnchor = scrolls.anchor(slug),
    )
}

/** Back: to the previous verb, then the list, on a phone; clears the open verb on Medium width in list–detail (N-15). */
@Composable
private fun VerbsBackHandler(
    navigator: ThreePaneScaffoldNavigator<String>,
    inListDetail: Boolean,
    isMediumWidth: Boolean,
    onBack: () -> Unit,
) {
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled =
            if (inListDetail) {
                isMediumWidth && navigator.isShowingVerb
            } else {
                navigator.canNavigateBack(BackNavigationBehavior.PopLatest)
            },
        onBackCompleted = onBack,
    )
}
