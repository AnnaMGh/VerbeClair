package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import com.vamvisions.verbeclair.core.designsystem.generated.resources.Res
import com.vamvisions.verbeclair.core.designsystem.generated.resources.language_fallback_english
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import org.jetbrains.compose.resources.stringResource

// A language code, the same in every app language.
private const val ENGLISH_CODE = "EN"

/**
 * Language fallback tag (Figma 152:15346, Notion D-16): "EN" after a line that is shown in English because the app
 * language's text is missing. Screen readers read "in English", translated.
 */
@Composable
fun LanguageFallbackTag(modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.language_fallback_english)
    val spacing = VerbeClairTheme.spacing
    Text(
        text = ENGLISH_CODE,
        modifier =
            modifier
                .clearAndSetSemantics { contentDescription = description }
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    RoundedCornerShape(VerbeClairTheme.radius.xs),
                ).padding(horizontal = spacing.space8, vertical = spacing.space2),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=152-15346
@Preview
@Composable
private fun LanguageFallbackTagLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            LanguageFallbackTag()
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=152-15346
@Preview
@Composable
private fun LanguageFallbackTagDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            LanguageFallbackTag()
        }
    }
}
