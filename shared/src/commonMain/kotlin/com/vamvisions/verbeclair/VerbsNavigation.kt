package com.vamvisions.verbeclair

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsRoot
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ScrollAnchor
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ScrollAnchorHolder
import com.vamvisions.verbeclair.feature.verblist.presentation.VerbListRoot
import kotlinx.serialization.Serializable

/** The verb list, the start of the Verbs stack. */
@Serializable
internal data object VerbListRoute

/** Screen 2 for [slug], pushed on top of the list, or on top of another verb after a synonym (design D4). */
@Serializable
internal data class VerbDetailsRoute(val slug: String)

/**
 * The scroll positions of the verb details, one per slug (design D6). They live above the navigation host and the
 * layout switch, so moving a verb between a screen and the tablet pane, or leaving and re-entering it, keeps its scroll
 * position, and rotating keeps them through recreation ([Saver]).
 */
internal class DetailScrollStates private constructor(saved: List<List<Any>>) {

    constructor() : this(emptyList())

    private val lists = HashMap<String, LazyListState>()
    private val headers = HashMap<String, ScrollState>()
    private val anchors = HashMap<String, ScrollAnchorHolder>()

    init {
        saved.forEach { row ->
            val slug = row[SLUG_COLUMN] as String
            lists[slug] = LazyListState(row[INDEX_COLUMN] as Int, row[OFFSET_COLUMN] as Int)
            headers[slug] = ScrollState(row[HEADER_COLUMN] as Int)
            anchors[slug] = restoredAnchor(row)
        }
    }

    /** The conjugation list's state for [slug]. */
    fun list(slug: String): LazyListState = lists.getOrPut(slug) { LazyListState() }

    /** The header column's state for [slug] (phone landscape). */
    fun header(slug: String): ScrollState = headers.getOrPut(slug) { ScrollState(initial = 0) }

    /**
     * Which tense the list of [slug] was scrolled to, and in which layout. The raw index of [list] only means
     * something in the layout it was taken in, and a rotation changes the layout.
     */
    fun anchor(slug: String): ScrollAnchorHolder = anchors.getOrPut(slug) { ScrollAnchorHolder() }

    private fun restoredAnchor(row: List<Any>): ScrollAnchorHolder {
        val signature = row[SIGNATURE_COLUMN] as String
        // An empty signature means no anchor was taken yet; an empty tense is stored for no tense.
        val anchor =
            if (signature.isEmpty()) {
                null
            } else {
                ScrollAnchor(row[MOOD_COLUMN] as String, (row[TENSE_COLUMN] as String).ifEmpty { null })
            }
        return ScrollAnchorHolder(anchor, signature)
    }

    private fun save(): List<List<Any>> =
        (lists.keys + headers.keys + anchors.keys).map { slug ->
            val list = lists[slug]
            arrayListOf<Any>(
                slug,
                list?.firstVisibleItemIndex ?: 0,
                list?.firstVisibleItemScrollOffset ?: 0,
                headers[slug]?.value ?: 0,
                anchors[slug]?.anchor?.moodCode ?: "",
                anchors[slug]?.anchor?.tenseCode ?: "",
                anchors[slug]?.signature ?: "",
            )
        }

    companion object {
        private const val SLUG_COLUMN = 0
        private const val INDEX_COLUMN = 1
        private const val OFFSET_COLUMN = 2
        private const val HEADER_COLUMN = 3
        private const val MOOD_COLUMN = 4
        private const val TENSE_COLUMN = 5
        private const val SIGNATURE_COLUMN = 6

        val Saver: Saver<DetailScrollStates, List<List<Any>>> =
            Saver(save = { it.save() }, restore = { DetailScrollStates(it) })
    }
}

/**
 * The Verbs stack (design D4): the list, with verb details above it on a phone. In the list–detail layout the details
 * are the list's right pane and the stack stays on the list. [navController] belongs to the shell, so the bar and the
 * rail can return to the list (NV-2).
 *
 * One owner of "which verb is open" per layout (D6), and it is this function: the saved [selectedSlug] in list–detail,
 * the top route otherwise. The list only receives the selection and reports taps. When the window crosses into or out
 * of list–detail, the verb moves across: a route becomes the selection (the stack is popped to the list, with no
 * history, N-15), and a selection becomes a route.
 */
@Composable
internal fun VerbsNavHost(
    navController: NavHostController,
    layout: WindowLayout,
    modifier: Modifier = Modifier,
) {
    var selectedSlug by rememberSaveable { mutableStateOf<String?>(null) }
    val scrolls = rememberSaveable(saver = DetailScrollStates.Saver) { DetailScrollStates() }
    NavHost(navController = navController, startDestination = VerbListRoute, modifier = modifier) {
        composable<VerbListRoute> {
            VerbListRoot(
                onVerbClick = { navController.navigate(VerbDetailsRoute(it)) },
                // The test setup screen is not built yet.
                onTestClick = {},
                layout = layout,
                selectedSlug = selectedSlug,
                onSelectVerb = { selectedSlug = it },
                onClearSelection = { selectedSlug = null },
                detailPane = { slug, onSelectVerb, onClearSelection, paneModifier ->
                    // The list's entry is never popped: the pane's ViewModel gets its own store, or every verb opened
                    // would stay alive in it for the session.
                    PaneViewModelStore(slug) {
                        VerbDetailsRoot(
                            slug = slug,
                            // The pane has no app bar, so no back arrow.
                            onBackClick = {},
                            onSynonymClick = onSelectVerb,
                            onBackToListClick = onClearSelection,
                            onTestClick = {},
                            modifier = paneModifier,
                            layout = layout,
                            listState = scrolls.list(slug),
                            headerScrollState = scrolls.header(slug),
                            scrollAnchor = scrolls.anchor(slug),
                        )
                    }
                },
            )
        }
        composable<VerbDetailsRoute> { entry ->
            val slug = entry.toRoute<VerbDetailsRoute>().slug
            VerbDetailsRoot(
                slug = slug,
                onBackClick = { navController.popBackStack() },
                onSynonymClick = { navController.navigate(VerbDetailsRoute(it)) },
                onBackToListClick = { navController.popBackStack(VerbListRoute, inclusive = false) },
                onTestClick = {},
                layout = layout,
                listState = scrolls.list(slug),
                headerScrollState = scrolls.header(slug),
                scrollAnchor = scrolls.anchor(slug),
            )
        }
    }

    MoveOpenVerbOnLayoutChange(
        navController = navController,
        inListDetail = layout == WindowLayout.ListDetail,
        selectedSlug = selectedSlug,
        onSelectedSlugChange = { selectedSlug = it },
    )
}

/** Moves the open verb between the top route and the selection when the window crosses into or out of list–detail. */
@Composable
private fun MoveOpenVerbOnLayoutChange(
    navController: NavHostController,
    inListDetail: Boolean,
    selectedSlug: String?,
    onSelectedSlugChange: (String?) -> Unit,
) {
    val currentSelectedSlug by rememberUpdatedState(selectedSlug)
    val currentOnSelectedSlugChange by rememberUpdatedState(onSelectedSlugChange)
    // Saved, so that a recreation caused by the size change (unfolding, resizing) still sees the crossing.
    var wasListDetail by rememberSaveable { mutableStateOf(inListDetail) }
    LaunchedEffect(inListDetail) {
        if (inListDetail == wasListDetail) return@LaunchedEffect
        wasListDetail = inListDetail
        if (inListDetail) {
            val entry = navController.currentBackStackEntry
            if (entry != null && entry.destination.hasRoute<VerbDetailsRoute>()) {
                val slug = entry.toRoute<VerbDetailsRoute>().slug
                navController.popBackStack(VerbListRoute, inclusive = false)
                currentOnSelectedSlugChange(slug)
            }
        } else {
            val slug = currentSelectedSlug
            if (slug != null) {
                // Cleared first: back from the details then reaches the list with nothing selected.
                currentOnSelectedSlugChange(null)
                navController.navigate(VerbDetailsRoute(slug))
            }
        }
    }
}
