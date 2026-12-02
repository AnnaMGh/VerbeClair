package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme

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
 * wraps when it does not fit and a screen reader reads it whole (N-4).
 *
 * The speaker button Figma draws (D-13) comes with listening to forms.
 */
@Composable
fun ConjugationRow(parts: List<ConjugationPart>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val baseStyle = VerbeClairTheme.typography.conjugationForm
    val contextStyle = baseStyle.toSpanStyle().copy(color = colors.onSurfaceVariant)
    val stemStyle = baseStyle.toSpanStyle().copy(color = colors.onSurface)
    val endingStyle =
        VerbeClairTheme.typography.conjugationEnding
            .toSpanStyle()
            .copy(color = VerbeClairTheme.extendedColors.ending)

    val form =
        remember(parts, contextStyle, stemStyle, endingStyle) {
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
        }
    Text(
        text = form,
        modifier = modifier.fillMaxWidth().padding(vertical = VerbeClairTheme.spacing.space2),
        style = baseStyle,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowWithEndingLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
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
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowWithEndingDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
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
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-576
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowNoEndingLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            ConjugationRow(
                parts =
                    listOf(
                        ConjugationPart("je ", ConjugationPartKind.Context),
                        ConjugationPart("vais", ConjugationPartKind.Stem),
                    ),
            )
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1143
@Preview(widthDp = 329)
@Composable
private fun ConjugationRowNoEndingDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            ConjugationRow(
                parts =
                    listOf(
                        ConjugationPart("je ", ConjugationPartKind.Context),
                        ConjugationPart("vais", ConjugationPartKind.Stem),
                    ),
            )
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 200)
@Composable
private fun ConjugationRowWrappingLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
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
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-63
@Preview(widthDp = 200)
@Composable
private fun ConjugationRowWrappingDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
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
}
