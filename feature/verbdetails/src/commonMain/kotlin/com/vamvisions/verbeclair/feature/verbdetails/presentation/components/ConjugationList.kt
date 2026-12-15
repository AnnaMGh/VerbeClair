package com.vamvisions.verbeclair.feature.verbdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vamvisions.verbeclair.core.designsystem.component.MoodHeader
import com.vamvisions.verbeclair.core.designsystem.component.TenseCard
import com.vamvisions.verbeclair.core.designsystem.theme.Spacing
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.core.presentation.window.currentWindowLayout
import com.vamvisions.verbeclair.feature.verbdetails.presentation.MoodUi
import com.vamvisions.verbeclair.feature.verbdetails.presentation.PreviewData
import com.vamvisions.verbeclair.feature.verbdetails.presentation.TenseUi
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsTestTags
import com.vamvisions.verbeclair.feature.verbdetails.presentation.toUi
import kotlin.math.max

// Design D7: 210 dp gives one column on TP-01 (393 dp), three on TL-01 (753 dp) and two at 471 dp.
private val MinColumnWidth = 210.dp

private const val MAX_COLUMNS = 3
private const val PHONE_LANDSCAPE_COLUMNS = 2

/** Test tag of the card of a tense, for UI tests. */
internal fun tenseCardTag(moodCode: VerbMoodCode, tenseCode: VerbTenseCode) =
    "verbDetails.tense.${moodCode.name}.${tenseCode.name}"

/**
 * The columns of the cards with several rows, for a conjugation area [width] wide (N-15). Figma `Tenses` frames
 * (12:517) have `space16` at the sides and `space12` between cards, taken from [spacing].
 */
internal fun cardColumns(
    layout: WindowLayout,
    width: Dp,
    spacing: Spacing,
): Int =
    when (layout) {
        WindowLayout.Compact -> {
            1
        }

        WindowLayout.PhoneLandscape -> {
            PHONE_LANDSCAPE_COLUMNS
        }

        WindowLayout.ListDetail -> {
            val sidePadding = spacing.space16
            val cardGap = spacing.space12
            ((width - sidePadding * 2 + cardGap) / (MinColumnWidth + cardGap)).toInt().coerceIn(1, MAX_COLUMNS)
        }
    }

/** One lazy item of the conjugation. */
internal sealed interface ConjugationItem {

    val moodCode: VerbMoodCode
    val key: String

    data class Title(override val moodCode: VerbMoodCode, val name: String) : ConjugationItem {

        override val key get() = "mood.${moodCode.name}"
    }

    /** Two neighbouring tenses of one row each: side by side when both fit, otherwise stacked. */
    data class Pair(
        override val moodCode: VerbMoodCode,
        val first: TenseUi,
        val second: TenseUi,
        val endsMood: Boolean,
    ) : ConjugationItem {

        override val key get() = "tense.${moodCode.name}.${first.code.name}"
    }

    /** A line of up to [columns] equal columns. A one-row tense without a neighbour has one column. */
    data class Columns(
        override val moodCode: VerbMoodCode,
        val tenses: List<TenseUi>,
        val columns: Int,
        val endsMood: Boolean,
    ) : ConjugationItem {

        override val key get() = "tense.${moodCode.name}.${tenses.first().code.name}"
    }
}

private val TenseUi.hasOneRow get() = rows.size == 1

/**
 * The place a list was scrolled to, in terms that do not depend on the layout: the mood and the first tense of the
 * line at the top. The lines of another layout group the tenses differently and the header is not always there, so
 * an item index means something else after a rotation or a resize.
 */
data class ScrollAnchor(val moodCode: VerbMoodCode?, val tenseCode: VerbTenseCode?) {

    companion object {
        /** The header, which has no mood of its own. */
        val Header = ScrollAnchor(moodCode = null, tenseCode = null)
    }
}

/**
 * The anchor of one verb's list and the layout it was taken in. It is kept by the caller, above the layouts and the
 * recreation of the activity, like the scroll states: a rotation switches to another layout's composables, so state
 * kept inside the list would be lost. [ScrollAnchor.Header] means the header.
 */
class ScrollAnchorHolder(var anchor: ScrollAnchor? = null, var signature: String = "")

/** The anchor of the line at [index] of these items; null when the index is not one of them (the header). */
internal fun List<ConjugationItem>.anchorAt(index: Int): ScrollAnchor? =
    when (val item = getOrNull(index)) {
        null -> null
        is ConjugationItem.Title -> ScrollAnchor(item.moodCode, tenseCode = null)
        is ConjugationItem.Pair -> ScrollAnchor(item.moodCode, item.first.code)
        is ConjugationItem.Columns -> ScrollAnchor(item.moodCode, item.tenses.first().code)
    }

/** The index of the line that holds [anchor]: its tense, or else the title of its mood; null when neither is here. */
internal fun List<ConjugationItem>.indexOfAnchor(anchor: ScrollAnchor): Int? =
    indexOfFirst { item ->
        item.moodCode == anchor.moodCode &&
            when (item) {
                is ConjugationItem.Title -> anchor.tenseCode == null
                is ConjugationItem.Pair -> anchor.tenseCode in listOf(item.first.code, item.second.code)
                is ConjugationItem.Columns -> item.tenses.any { it.code == anchor.tenseCode }
            }
    }.takeIf { it >= 0 }
        ?: indexOfFirst { it is ConjugationItem.Title && it.moodCode == anchor.moodCode }.takeIf { it >= 0 }

/**
 * The lines of [moods], keeping the API order (D-3): neighbouring one-row tenses of a mood are paired two at a
 * time, and the others fill lines of [columns].
 */
internal fun conjugationItems(moods: List<MoodUi>, columns: Int): List<ConjugationItem> =
    moods.flatMap { mood ->
        buildList<ConjugationItem> {
            add(ConjugationItem.Title(mood.code, mood.name))
            var next = 0
            while (next < mood.tenses.size) {
                val rest = mood.tenses.subList(next, mood.tenses.size)
                val first = rest.first()
                val taken =
                    if (first.hasOneRow) {
                        if (rest.getOrNull(1)?.hasOneRow == true) 2 else 1
                    } else {
                        rest.take(columns).takeWhile { !it.hasOneRow }.size
                    }

                next += taken
                val endsMood = next == mood.tenses.size
                add(
                    if (first.hasOneRow && taken == 2) {
                        ConjugationItem.Pair(mood.code, first, rest[1], endsMood)
                    } else {
                        ConjugationItem.Columns(
                            moodCode = mood.code,
                            tenses = rest.take(taken),
                            columns = if (first.hasOneRow) 1 else columns,
                            endsMood = endsMood,
                        )
                    },
                )
            }
        }
    }

/**
 * The conjugation of [moods], after the [header] when it scrolls with it. The columns follow the list's own width.
 * The list reads the [layout] of the window itself; previews and tests pass one. [scrollAnchor] has no default: it
 * has to be kept by the caller to survive a rotation (see [ScrollAnchorHolder]).
 * The items are lazy: a verb has up to about 130 rows and must open quickly (N-2).
 */
@Composable
internal fun ConjugationList(
    moods: List<MoodUi>,
    scrollAnchor: ScrollAnchorHolder,
    onListen: (spokenText: String) -> Unit,
    modifier: Modifier = Modifier,
    listenEnabled: Boolean = true,
    layout: WindowLayout = currentWindowLayout(),
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
    header: (@Composable () -> Unit)? = null,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val columns = cardColumns(layout, maxWidth, VerbeClairTheme.spacing)
        val items = remember(moods, columns) { conjugationItems(moods, columns) }
        KeepThePlaceAcrossLayouts(
            listState,
            scrollAnchor,
            items,
            signature = "$columns/${header != null}",
            hasHeader = header != null,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag(VerbDetailsTestTags.LIST),
            state = listState,
            contentPadding = contentPadding,
        ) {
            if (header != null) {
                item(key = "header") { header() }
            }
            conjugation(items, onListen, listenEnabled)
        }
    }
}

/**
 * Keeps the same tense at the top when the lines change: a rotation, a resize or a fold gives the list another
 * number of columns or no header, so the saved item index would point at another tense. The anchor is kept in
 * [scrollAnchor], which also survives the recreation that a rotation causes. Within one layout it changes nothing.
 */
@Composable
private fun KeepThePlaceAcrossLayouts(
    listState: LazyListState,
    scrollAnchor: ScrollAnchorHolder,
    items: List<ConjugationItem>,
    signature: String,
    hasHeader: Boolean,
) {
    val headerCount = if (hasHeader) 1 else 0

    LaunchedEffect(items, signature) {
        val saved = scrollAnchor.anchor
        if (saved != null && scrollAnchor.signature != signature) {
            listState.scrollToItem(items.indexToRestore(saved, headerCount))
        }
        scrollAnchor.signature = signature

        // Followed with a flow, so scrolling does not restart this effect.
        snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->
            // The header has no anchor of its own: it is saved as an anchor without a mood.
            scrollAnchor.anchor = items.anchorAt(index - headerCount) ?: ScrollAnchor.Header
        }
    }
}

/** The list index to scroll to for a saved anchor; the header and anything not found mean the top. */
internal fun List<ConjugationItem>.indexToRestore(anchor: ScrollAnchor, headerCount: Int): Int =
    if (anchor.moodCode == null) 0 else indexOfAnchor(anchor)?.plus(headerCount) ?: 0

private fun LazyListScope.conjugation(
    items: List<ConjugationItem>,
    onListen: (String) -> Unit,
    listenEnabled: Boolean,
) {
    items(items, key = { it.key }) { item ->
        val spacing = VerbeClairTheme.spacing
        // Figma `Tenses` frames end a mood with 8 dp below the last card.
        val moodEnd = spacing.space8
        val cardGap = spacing.space12
        val sidePadding = spacing.space16

        when (item) {
            is ConjugationItem.Title -> {
                MoodHeader(mood = item.name)
            }

            is ConjugationItem.Pair -> {
                TensePair(
                    modifier = Modifier.lineSpacing(sidePadding, moodEnd.takeIf { item.endsMood } ?: cardGap),
                    first = { Tense(item.moodCode, item.first, onListen, listenEnabled) },
                    second = { Tense(item.moodCode, item.second, onListen, listenEnabled) },
                )
            }

            is ConjugationItem.Columns -> {
                Row(
                    modifier =
                        Modifier.fillMaxWidth().lineSpacing(
                            sidePadding,
                            moodEnd.takeIf { item.endsMood } ?: cardGap,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(cardGap),
                ) {
                    item.tenses.forEach { Tense(item.moodCode, it, onListen, listenEnabled, Modifier.weight(1f)) }
                    // An unfinished line keeps the column width.
                    repeat(item.columns - item.tenses.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

private fun Modifier.lineSpacing(sidePadding: Dp, bottom: Dp): Modifier =
    padding(start = sidePadding, end = sidePadding, bottom = bottom)

@Composable
private fun Tense(
    moodCode: VerbMoodCode,
    tense: TenseUi,
    onListen: (spokenText: String) -> Unit,
    listenEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    TenseCard(
        tense = tense.name,
        rows = tense.rowParts,
        modifier = modifier.testTag(tenseCardTag(moodCode, tense.code)),
        onListen = { index -> onListen(tense.rows[index].spokenText) },
        listenEnabled = listenEnabled,
    )
}

/**
 * [first] and [second] side by side in equal halves when both fit in half of the line without wrapping, otherwise
 * stacked at full width. It asks the real cards, so text styles, padding and font scale are counted (design D7).
 */
@Composable
private fun TensePair(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardGap = VerbeClairTheme.spacing.space12
    Layout(contents = listOf(first, second), modifier = modifier) { (firsts, seconds), constraints ->
        val cards = listOf(firsts.single(), seconds.single())
        val width = constraints.maxWidth
        val gap = cardGap.roundToPx()
        val half = (width - gap) / 2

        val sideBySide = cards.all { it.maxIntrinsicWidth(Constraints.Infinity) <= half }
        val cardWidth = if (sideBySide) half else width
        val placeables = cards.map { it.measure(Constraints.fixedWidth(cardWidth)) }

        val (left, right) = placeables
        val height = if (sideBySide) max(left.height, right.height) else left.height + gap + right.height

        layout(width, height) {
            left.placeRelative(0, 0)
            if (sideBySide) {
                right.placeRelative(width - cardWidth, 0)
            } else {
                right.placeRelative(0, left.height + gap)
            }
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-717
@Preview(widthDp = 393)
@Composable
private fun ConjugationSharedLineLightPreview() {
    PreviewFrame(darkTheme = false) {
        ConjugationList(
            moods =
                listOf(
                    PreviewData.falloir
                        .toUi()
                        .moods
                        .first(),
                ),
            layout = WindowLayout.Compact,
            scrollAnchor = remember { ScrollAnchorHolder() },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1225
@Preview(widthDp = 393)
@Composable
private fun ConjugationSharedLineDarkPreview() {
    PreviewFrame(darkTheme = true) {
        ConjugationList(
            moods =
                listOf(
                    PreviewData.falloir
                        .toUi()
                        .moods
                        .first(),
                ),
            layout = WindowLayout.Compact,
            scrollAnchor = remember { ScrollAnchorHolder() },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-559
@Preview(widthDp = 393)
@Composable
private fun ConjugationStackedPairLightPreview() {
    PreviewFrame(darkTheme = false) {
        ConjugationList(
            moods =
                PreviewData.aller
                    .toUi()
                    .moods
                    .takeLast(1),
            layout = WindowLayout.Compact,
            scrollAnchor = remember { ScrollAnchorHolder() },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1136
@Preview(widthDp = 393)
@Composable
private fun ConjugationStackedPairDarkPreview() {
    PreviewFrame(darkTheme = true) {
        ConjugationList(
            moods =
                PreviewData.aller
                    .toUi()
                    .moods
                    .takeLast(1),
            layout = WindowLayout.Compact,
            scrollAnchor = remember { ScrollAnchorHolder() },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=89-1153
@Preview(widthDp = 753)
@Composable
private fun ConjugationThreeColumnsLightPreview() {
    PreviewFrame(darkTheme = false) {
        ConjugationList(
            moods = PreviewData.terminer.toUi().moods,
            layout = WindowLayout.ListDetail,
            scrollAnchor = remember { ScrollAnchorHolder() },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12336
@Preview(widthDp = 753)
@Composable
private fun ConjugationThreeColumnsDarkPreview() {
    PreviewFrame(darkTheme = true) {
        ConjugationList(
            moods = PreviewData.terminer.toUi().moods,
            layout = WindowLayout.ListDetail,
            scrollAnchor = remember { ScrollAnchorHolder() },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-667
@Preview(widthDp = 393)
@Composable
private fun ConjugationAlternativeSpellingsLightPreview() {
    PreviewFrame(darkTheme = false) {
        ConjugationList(
            moods = PreviewData.payer.toUi().moods,
            layout = WindowLayout.Compact,
            scrollAnchor = remember { ScrollAnchorHolder() },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1198
@Preview(widthDp = 393)
@Composable
private fun ConjugationAlternativeSpellingsDarkPreview() {
    PreviewFrame(darkTheme = true) {
        ConjugationList(
            moods = PreviewData.payer.toUi().moods,
            layout = WindowLayout.Compact,
            scrollAnchor = remember { ScrollAnchorHolder() },
            onListen = {},
        )
    }
}

@Composable
private fun PreviewFrame(darkTheme: Boolean, content: @Composable () -> Unit) {
    VerbeClairTheme(darkTheme = darkTheme) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) { content() }
    }
}
