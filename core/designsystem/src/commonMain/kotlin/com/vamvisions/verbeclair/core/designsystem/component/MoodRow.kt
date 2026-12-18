package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme

// Figma `Mood row` (52:3100).
private val HeaderMinHeight = 56.dp
private const val OFF_ALPHA = 0.38f

// The 32 dp chips take 40 dp, which gives Figma's 8 dp between chip lines. Their touch target stays 48 dp.
private val ChipLineHeight = 40.dp

/** A tense chip of a [MoodRow]. */
data class MoodRowTense(val label: String, val selected: Boolean)

/**
 * Mood row (Figma 52:3100, Notion TS-2): a checkbox, the [mood] name and an arrow that shows or hides the tense chips.
 * An off row shows its chips unselected, dimmed to 38 % and not tappable. [onTenseClick] gets the chip's index.
 */
@Composable
fun MoodRow(
    mood: String,
    checked: Boolean,
    expanded: Boolean,
    tenses: List<MoodRowTense>,
    onCheckedChange: (Boolean) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onTenseClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = VerbeClairTheme.spacing
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(
            // The checkbox's 48 dp target holds its 24 dp box, so 4 dp here puts the box at Figma's 16 dp.
            modifier = Modifier.padding(start = spacing.space4, end = spacing.space8).heightIn(min = HeaderMinHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.space4),
        ) {
            VerbeClairCheckbox(checked = checked, onCheckedChange = onCheckedChange, contentDescription = mood)
            Row(
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = HeaderMinHeight)
                        .clickable(role = Role.Button) { onExpandedChange(!expanded) }
                        // Screen readers say whether the row is expanded and offer the other state.
                        .semantics {
                            val toggle = {
                                onExpandedChange(!expanded)
                                true
                            }
                            if (expanded) collapse(action = toggle) else expand(action = toggle)
                        },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = mood,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Icon(
                    imageVector = if (expanded) VerbeClairIcons.ChevronDown else VerbeClairIcons.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.padding(spacing.space12),
                    tint = colors.onSurfaceVariant,
                )
            }
        }
        if (expanded) {
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides ChipLineHeight) {
                FlowRow(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            // Figma: chips from 56 dp, 4 dp under the header and 12 dp above the divider.
                            .padding(start = 56.dp, end = spacing.space8, bottom = spacing.space8)
                            .alpha(if (checked) 1f else OFF_ALPHA),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space8),
                ) {
                    tenses.forEachIndexed { index, tense ->
                        VerbeClairFilterChip(
                            label = tense.label,
                            selected = checked && tense.selected,
                            onClick = { onTenseClick(index) },
                            enabled = checked,
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = colors.outlineVariant)
    }
}

private val previewTenses =
    listOf(
        MoodRowTense("Présent", selected = true),
        MoodRowTense("Passé composé", selected = true),
        MoodRowTense("Imparfait", selected = true),
        MoodRowTense("Plus-que-parfait", selected = true),
        MoodRowTense("Passé simple", selected = false),
        MoodRowTense("Passé antérieur", selected = false),
        MoodRowTense("Futur simple", selected = true),
        MoodRowTense("Futur antérieur", selected = false),
    )

@Composable
private fun PreviewRow(
    darkTheme: Boolean,
    checked: Boolean,
    expanded: Boolean,
) {
    ComponentPreview(darkTheme = darkTheme) {
        MoodRow("Indicatif", checked, expanded, previewTenses, {}, {}, {})
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=52-3031
@Preview(widthDp = 393)
@Composable
private fun MoodRowOnExpandedLightPreview() = PreviewRow(darkTheme = false, checked = true, expanded = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=52-3031
@Preview(widthDp = 393)
@Composable
private fun MoodRowOnExpandedDarkPreview() = PreviewRow(darkTheme = true, checked = true, expanded = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=52-3067
@Preview(widthDp = 393)
@Composable
private fun MoodRowOnCollapsedLightPreview() = PreviewRow(darkTheme = false, checked = true, expanded = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=52-3067
@Preview(widthDp = 393)
@Composable
private fun MoodRowOnCollapsedDarkPreview() = PreviewRow(darkTheme = true, checked = true, expanded = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=52-3076
@Preview(widthDp = 393)
@Composable
private fun MoodRowOffExpandedLightPreview() = PreviewRow(darkTheme = false, checked = false, expanded = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=52-3076
@Preview(widthDp = 393)
@Composable
private fun MoodRowOffExpandedDarkPreview() = PreviewRow(darkTheme = true, checked = false, expanded = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=55-4130
@Preview(widthDp = 393)
@Composable
private fun MoodRowOffCollapsedLightPreview() = PreviewRow(darkTheme = false, checked = false, expanded = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=55-4130
@Preview(widthDp = 393)
@Composable
private fun MoodRowOffCollapsedDarkPreview() = PreviewRow(darkTheme = true, checked = false, expanded = false)
