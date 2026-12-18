package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons

// Figma `Checkbox` (49:152) sizes. Material 3's checkbox box is 18 dp and cannot be resized.
private val BoxSize = 24.dp
private val TargetSize = 48.dp
private val CheckSize = 18.dp
private val BorderWidth = 2.dp

/**
 * Checkbox (Figma 49:152): a 24 dp box with a 48 dp touch target. Checked: `primary` with a check. Unchecked: a 2 dp
 * `on-surface-variant` border. [contentDescription] names it, as it draws no label of its own.
 */
@Composable
fun VerbeClairCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        modifier =
            modifier
                .size(TargetSize)
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
                .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        val box =
            if (checked) {
                Modifier.background(colors.primary, shape)
            } else {
                Modifier.border(BorderWidth, colors.onSurfaceVariant, shape)
            }
        Box(Modifier.size(BoxSize).then(box), contentAlignment = Alignment.Center) {
            if (checked) {
                Icon(
                    VerbeClairIcons.Check,
                    contentDescription = null,
                    Modifier.size(CheckSize),
                    tint = colors.onPrimary,
                )
            }
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=49-148
@Preview
@Composable
private fun CheckboxCheckedLightPreview() {
    ComponentPreview(darkTheme = false) { VerbeClairCheckbox(checked = true, onCheckedChange = {}, "Indicatif") }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=49-148
@Preview
@Composable
private fun CheckboxCheckedDarkPreview() {
    ComponentPreview(darkTheme = true) { VerbeClairCheckbox(checked = true, onCheckedChange = {}, "Indicatif") }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=49-151
@Preview
@Composable
private fun CheckboxUncheckedLightPreview() {
    ComponentPreview(darkTheme = false) { VerbeClairCheckbox(checked = false, onCheckedChange = {}, "Indicatif") }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=49-151
@Preview
@Composable
private fun CheckboxUncheckedDarkPreview() {
    ComponentPreview(darkTheme = true) { VerbeClairCheckbox(checked = false, onCheckedChange = {}, "Indicatif") }
}
