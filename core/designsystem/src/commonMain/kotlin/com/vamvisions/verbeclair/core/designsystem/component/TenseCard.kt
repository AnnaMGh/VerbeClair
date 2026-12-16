package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme

private val BorderWidth = 1.dp

/**
 * Tense card (Figma 7:72, Notion D-4): the [tense] name over one [ConjugationRow] per entry of [rows], on an outlined
 * `surface-container-low` card. [rows] holds the parts of each form, in display order. With [onListen] every row has a
 * speaker button, which reports the row's index and is dimmed when [listenEnabled] is false.
 */
@Composable
fun TenseCard(
    tense: String,
    rows: List<List<ConjugationPart>>,
    modifier: Modifier = Modifier,
    onListen: ((rowIndex: Int) -> Unit)? = null,
    listenEnabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = VerbeClairTheme.spacing
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = colors.surfaceContainerLow),
        border = BorderStroke(BorderWidth, colors.outlineVariant),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    // Figma's padding starts inside the border; Compose draws the border over the content.
                    .padding(horizontal = spacing.space16 + BorderWidth, vertical = spacing.space12 + BorderWidth),
            verticalArrangement = Arrangement.spacedBy(spacing.space4),
        ) {
            Text(
                text = tense,
                style = MaterialTheme.typography.titleSmall,
                color = colors.primary,
            )
            rows.forEachIndexed { index, parts ->
                ConjugationRow(parts = parts, onListen = onListen?.let { { it(index) } }, listenEnabled = listenEnabled)
            }
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-519
@Preview(widthDp = 175)
@Composable
private fun TenseCardOneRowLightPreview() {
    ComponentPreview(darkTheme = false) {
        TenseCard(
            tense = "Présent",
            rows = listOf(previewRow(pronoun = "", stem = "termin", ending = "er")),
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1109
@Preview(widthDp = 175)
@Composable
private fun TenseCardOneRowDarkPreview() {
    ComponentPreview(darkTheme = true) {
        TenseCard(
            tense = "Présent",
            rows = listOf(previewRow(pronoun = "", stem = "termin", ending = "er")),
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-531
@Preview(widthDp = 361)
@Composable
private fun TenseCardSixRowsLightPreview() {
    ComponentPreview(darkTheme = false) {
        TenseCard(
            tense = "Présent",
            rows =
                listOf(
                    "je " to "e",
                    "tu " to "es",
                    "il/elle " to "e",
                    "nous " to "ons",
                    "vous " to "ez",
                    "ils/elles " to "ent",
                ).map { (pronoun, ending) -> previewRow(pronoun, "termin", ending) },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1117
@Preview(widthDp = 361)
@Composable
private fun TenseCardSixRowsDarkPreview() {
    ComponentPreview(darkTheme = true) {
        TenseCard(
            tense = "Présent",
            rows =
                listOf(
                    "je " to "e",
                    "tu " to "es",
                    "il/elle " to "e",
                    "nous " to "ons",
                    "vous " to "ez",
                    "ils/elles " to "ent",
                ).map { (pronoun, ending) -> previewRow(pronoun, "termin", ending) },
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=62-8110
@Preview(widthDp = 361)
@Composable
private fun TenseCardListenDisabledLightPreview() {
    ComponentPreview(darkTheme = false) {
        TenseCard(
            tense = "Présent",
            rows =
                listOf(
                    "je " to "e",
                    "tu " to "es",
                    "il/elle " to "e",
                    "nous " to "ons",
                    "vous " to "ez",
                    "ils/elles " to "ent",
                ).map { (pronoun, ending) -> previewRow(pronoun, "termin", ending) },
            onListen = {},
            listenEnabled = false,
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=62-8282
@Preview(widthDp = 361)
@Composable
private fun TenseCardListenDisabledDarkPreview() {
    ComponentPreview(darkTheme = true) {
        TenseCard(
            tense = "Présent",
            rows =
                listOf(
                    "je " to "e",
                    "tu " to "es",
                    "il/elle " to "e",
                    "nous " to "ons",
                    "vous " to "ez",
                    "ils/elles " to "ent",
                ).map { (pronoun, ending) -> previewRow(pronoun, "termin", ending) },
            onListen = {},
            listenEnabled = false,
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-72
@Preview(widthDp = 240)
@Composable
private fun TenseCardWrappingLightPreview() {
    ComponentPreview(darkTheme = false) {
        TenseCard(
            tense = "Passé composé",
            rows =
                listOf(
                    previewRow("il s'est appelé / elle s'est ", "appel", "ée"),
                    previewRow("ils se sont appelés / elles se sont ", "appel", "ées"),
                ),
            onListen = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-72
@Preview(widthDp = 240)
@Composable
private fun TenseCardWrappingDarkPreview() {
    ComponentPreview(darkTheme = true) {
        TenseCard(
            tense = "Passé composé",
            rows =
                listOf(
                    previewRow("il s'est appelé / elle s'est ", "appel", "ée"),
                    previewRow("ils se sont appelés / elles se sont ", "appel", "ées"),
                ),
            onListen = {},
        )
    }
}

private fun previewRow(
    pronoun: String,
    stem: String,
    ending: String,
) = listOf(
    ConjugationPart(pronoun, ConjugationPartKind.Context),
    ConjugationPart(stem, ConjugationPartKind.Stem),
    ConjugationPart(ending, ConjugationPartKind.Ending),
)
