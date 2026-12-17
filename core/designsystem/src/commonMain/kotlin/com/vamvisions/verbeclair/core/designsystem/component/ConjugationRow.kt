package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vamvisions.verbeclair.core.designsystem.generated.resources.Res
import com.vamvisions.verbeclair.core.designsystem.generated.resources.listen_form
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import org.jetbrains.compose.resources.stringResource

// Figma 7:63, instance 52:283.
private val ListenIconSize = 18.dp

// Figma X-08 (62:8112, instance 52:283): the disabled Listen icon is drawn at 30% opacity.
private const val LISTEN_DISABLED_ALPHA = 0.3f

/** Whether a listen button draws its icon dimmed. A colour is not in the semantics tree, so UI tests read this. */
val ListenDimmed = SemanticsPropertyKey<Boolean>("ListenDimmed")

/** What a part of a conjugated form is, which decides its style. */
enum class ConjugationPartKind {
    /** Every word other than the verb word, with spaces and separators: `on-surface-variant`. */
    Context,

    /** The verb word, or its stem when it has an ending: `on-surface`. */
    Stem,

    /** The ending of a regular verb word: `ending`, bold, so colour is not the only cue (D-8). */
    Ending,
}

/** One part of a conjugated form. The parts are written as given: any space belongs to a part's [text]. */
@Immutable
data class ConjugationPart(val text: String, val kind: ConjugationPartKind)

/**
 * Conjugation row (Figma 7:63, Notion D-5, D-8): one conjugated form, made of [parts]. It is a single text, so it
 * wraps when it does not fit and a screen reader reads it whole (N-4). With [onListen] it has Figma's speaker button
 * on its right (D-13), labelled with the form; the button takes taps over 48 dp without making the row higher. With
 * [listenEnabled] false the icon is dimmed (X-08) but still takes taps, so the screen can say why nothing is spoken.
 */
@Composable
fun ConjugationRow(
    parts: List<ConjugationPart>,
    modifier: Modifier = Modifier,
    onListen: (() -> Unit)? = null,
    listenEnabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val baseStyle = VerbeClairTheme.typography.conjugationForm
    val contextStyle = baseStyle.toSpanStyle().copy(color = colors.onSurfaceVariant)
    val stemStyle = baseStyle.toSpanStyle().copy(color = colors.onSurface)
    val endingStyle =
        VerbeClairTheme.typography.conjugationEnding
            .toSpanStyle()
            .copy(color = VerbeClairTheme.extendedColors.ending)

    val form =
        buildAnnotatedString {
            parts.forEach { part ->
                val style =
                    when (part.kind) {
                        ConjugationPartKind.Context -> contextStyle
                        ConjugationPartKind.Stem -> stemStyle
                        ConjugationPartKind.Ending -> endingStyle
                    }
                withStyle(style) { append(part.text) }
            }
        }
    val rowModifier = modifier.fillMaxWidth().padding(vertical = VerbeClairTheme.spacing.space2)
    if (onListen == null) {
        Text(text = form, modifier = rowModifier, style = baseStyle)
    } else {
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(VerbeClairTheme.spacing.space8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = form, modifier = Modifier.weight(1f), style = baseStyle)
            ListenButton(form = form.text, enabled = listenEnabled, onClick = onListen)
        }
    }
}

/**
 * A default `IconButton` in a slot of the icon's 18 dp, so the row stays as high as Figma draws it; the button's
 * state layer and touch area overflow the slot.
 */
@Composable
private fun ListenButton(
    form: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(modifier = Modifier.size(ListenIconSize), contentAlignment = Alignment.Center) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.wrapContentSize(unbounded = true).semantics { this[ListenDimmed] = !enabled },
        ) {
            Icon(
                imageVector = VerbeClairIcons.Volume,
                contentDescription = stringResource(Res.string.listen_form, form),
                modifier = Modifier.size(ListenIconSize),
                tint =
                    MaterialTheme.colorScheme.onSurfaceVariant.let {
                        if (enabled) it else it.copy(alpha = LISTEN_DISABLED_ALPHA)
                    },
            )
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowWithEndingLightPreview() {
    ComponentPreview(darkTheme = false) {
        ConjugationRow(
            parts =
                listOf(
                    ConjugationPart("je ", ConjugationPartKind.Context),
                    ConjugationPart("termin", ConjugationPartKind.Stem),
                    ConjugationPart("e", ConjugationPartKind.Ending),
                ),
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowWithEndingDarkPreview() {
    ComponentPreview(darkTheme = true) {
        ConjugationRow(
            parts =
                listOf(
                    ConjugationPart("je ", ConjugationPartKind.Context),
                    ConjugationPart("termin", ConjugationPartKind.Stem),
                    ConjugationPart("e", ConjugationPartKind.Ending),
                ),
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-576
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowNoEndingLightPreview() {
    ComponentPreview(darkTheme = false) {
        ConjugationRow(
            parts =
                listOf(
                    ConjugationPart("je ", ConjugationPartKind.Context),
                    ConjugationPart("vais", ConjugationPartKind.Stem),
                ),
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1143
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowNoEndingDarkPreview() {
    ComponentPreview(darkTheme = true) {
        ConjugationRow(
            parts =
                listOf(
                    ConjugationPart("je ", ConjugationPartKind.Context),
                    ConjugationPart("vais", ConjugationPartKind.Stem),
                ),
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 200)
@Composable
private fun ConjugationRowWrappingLightPreview() {
    ComponentPreview(darkTheme = false) {
        ConjugationRow(
            parts =
                listOf(
                    ConjugationPart("qu'il se soit ", ConjugationPartKind.Context),
                    ConjugationPart("appelé", ConjugationPartKind.Stem),
                    ConjugationPart(" / qu'elle se soit ", ConjugationPartKind.Context),
                    ConjugationPart("appelée", ConjugationPartKind.Stem),
                ),
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 200)
@Composable
private fun ConjugationRowWrappingDarkPreview() {
    ComponentPreview(darkTheme = true) {
        ConjugationRow(
            parts =
                listOf(
                    ConjugationPart("qu'il se soit ", ConjugationPartKind.Context),
                    ConjugationPart("appelé", ConjugationPartKind.Stem),
                    ConjugationPart(" / qu'elle se soit ", ConjugationPartKind.Context),
                    ConjugationPart("appelée", ConjugationPartKind.Stem),
                ),
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowListenLightPreview() {
    ComponentPreview(darkTheme = false) {
        ConjugationRow(parts = listenPreviewParts, onListen = {})
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowListenDarkPreview() {
    ComponentPreview(darkTheme = true) {
        ConjugationRow(parts = listenPreviewParts, onListen = {})
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 200)
@Composable
private fun ConjugationRowListenWrappingLightPreview() {
    ComponentPreview(darkTheme = false) {
        ConjugationRow(parts = longPreviewParts, onListen = {})
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 200)
@Composable
private fun ConjugationRowListenWrappingDarkPreview() {
    ComponentPreview(darkTheme = true) {
        ConjugationRow(parts = longPreviewParts, onListen = {})
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=62-8112
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowListenDisabledLightPreview() {
    ComponentPreview(darkTheme = false) {
        ConjugationRow(parts = listenPreviewParts, onListen = {}, listenEnabled = false)
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=62-8284
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowListenDisabledDarkPreview() {
    ComponentPreview(darkTheme = true) {
        ConjugationRow(parts = listenPreviewParts, onListen = {}, listenEnabled = false)
    }
}

private val listenPreviewParts =
    listOf(
        ConjugationPart("je ", ConjugationPartKind.Context),
        ConjugationPart("termin", ConjugationPartKind.Stem),
        ConjugationPart("e", ConjugationPartKind.Ending),
    )

private val longPreviewParts =
    listOf(
        ConjugationPart("qu'il se soit ", ConjugationPartKind.Context),
        ConjugationPart("appelé", ConjugationPartKind.Stem),
        ConjugationPart(" / qu'elle se soit ", ConjugationPartKind.Context),
        ConjugationPart("appelée", ConjugationPartKind.Stem),
    )
