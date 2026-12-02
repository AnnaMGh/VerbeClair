package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme

// Figma `Mood header` (7:60) accent bar.
private val AccentWidth = 4.dp
private val AccentHeight = 24.dp

/**
 * Mood header (Figma 7:60, Notion D-3, D-4): a `primary` accent bar and the [mood] name in Headline/Small, announced
 * as a heading.
 */
@Composable
fun MoodHeader(mood: String, modifier: Modifier = Modifier) {
    val spacing = VerbeClairTheme.spacing
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    start = spacing.space16,
                    end = spacing.space16,
                    top = spacing.space24,
                    bottom = spacing.space8,
                ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.space12),
    ) {
        Box(
            Modifier
                .size(width = AccentWidth, height = AccentHeight)
                .background(MaterialTheme.colorScheme.primary, VerbeClairTheme.radius.full),
        )
        Text(
            text = mood,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-60
@Preview(widthDp = 393)
@Composable
private fun MoodHeaderLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            MoodHeader(mood = "Indicatif")
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-60
@Preview(widthDp = 393)
@Composable
private fun MoodHeaderDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            MoodHeader(mood = "Indicatif")
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-60
@Preview(widthDp = 240)
@Composable
private fun MoodHeaderLongNameLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            MoodHeader(mood = "Constructions verbales")
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-60
@Preview(widthDp = 240)
@Composable
private fun MoodHeaderLongNameDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            MoodHeader(mood = "Constructions verbales")
        }
    }
}
