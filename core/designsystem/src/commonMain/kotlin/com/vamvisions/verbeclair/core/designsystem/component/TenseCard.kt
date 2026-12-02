package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
 * `surface-container-low` card. [rows] holds the parts of each form, in display order.
 */
@Composable
fun TenseCard(
    tense: String,
    rows: List<List<ConjugationPart>>,
    modifier: Modifier = Modifier,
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
            rows.forEach { ConjugationRow(parts = it) }
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-519
@Preview(widthDp = 175)
@Composable
private fun TenseCardOneRowLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            TenseCard(tense = "Présent", rows = listOf(previewRow("", "termin", "er")))
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1109
@Preview(widthDp = 175)
@Composable
private fun TenseCardOneRowDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            TenseCard(tense = "Présent", rows = listOf(previewRow("", "termin", "er")))
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-531
@Preview(widthDp = 361)
@Composable
private fun TenseCardSixRowsLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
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
            )
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1117
@Preview(widthDp = 361)
@Composable
private fun TenseCardSixRowsDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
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
            )
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-72
@Preview(widthDp = 240)
@Composable
private fun TenseCardWrappingLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            TenseCard(
                tense = "Passé composé",
                rows =
                    listOf(
                        previewRow("il s'est appelé / elle s'est ", "appel", "ée"),
                        previewRow("ils se sont appelés / elles se sont ", "appel", "ées"),
                    ),
            )
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-72
@Preview(widthDp = 240)
@Composable
private fun TenseCardWrappingDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            TenseCard(
                tense = "Passé composé",
                rows =
                    listOf(
                        previewRow("il s'est appelé / elle s'est ", "appel", "ée"),
                        previewRow("ils se sont appelés / elles se sont ", "appel", "ées"),
                    ),
            )
        }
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
