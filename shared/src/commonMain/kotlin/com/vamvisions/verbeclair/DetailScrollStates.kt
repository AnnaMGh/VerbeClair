package com.vamvisions.verbeclair

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.saveable.Saver
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ScrollAnchor
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ScrollAnchorHolder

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
        // An empty signature means no anchor was taken yet. The codes are saved by name, and an empty name (or one
        // this version does not know) is no mood (the header) or no tense (a mood title).
        val anchor =
            if (signature.isEmpty()) {
                null
            } else {
                ScrollAnchor(
                    moodCode = VerbMoodCode.entries.firstOrNull { it.name == row[MOOD_COLUMN] },
                    tenseCode = VerbTenseCode.entries.firstOrNull { it.name == row[TENSE_COLUMN] },
                )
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
                anchors[slug]?.anchor?.moodCode?.name ?: "",
                anchors[slug]?.anchor?.tenseCode?.name ?: "",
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
