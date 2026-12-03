package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme

/**
 * Synonym chip (Figma 5:100, Notion D-2): a verb's [label] on `primary-container`, 32 dp high with radius `sm`. It is
 * a button that opens that verb, with Material's 48 dp touch target, so it takes 48 dp of height in a layout.
 *
 * Not a [VerbeClairFilterChip]: that one is a toggle, and screen readers announce whether it is selected.
 */
@Composable
fun SynonymChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    SuggestionChip(
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        colors =
            SuggestionChipDefaults.suggestionChipColors(
                containerColor = colors.primaryContainer,
                labelColor = colors.onPrimaryContainer,
            ),
        border = null,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=5-100
@Preview
@Composable
private fun SynonymChipLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            SynonymChip(label = "finir", onClick = {})
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=5-100
@Preview
@Composable
private fun SynonymChipDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            SynonymChip(label = "finir", onClick = {})
        }
    }
}
