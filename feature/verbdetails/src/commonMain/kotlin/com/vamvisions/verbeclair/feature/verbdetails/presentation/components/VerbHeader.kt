package com.vamvisions.verbeclair.feature.verbdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vamvisions.verbeclair.core.designsystem.component.LanguageFallbackTag
import com.vamvisions.verbeclair.core.designsystem.component.SynonymChip
import com.vamvisions.verbeclair.core.designsystem.generated.resources.favourite_add
import com.vamvisions.verbeclair.core.designsystem.generated.resources.favourite_remove
import com.vamvisions.verbeclair.core.designsystem.generated.resources.test_start
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.verb.VerbSynonym
import com.vamvisions.verbeclair.core.presentation.generated.resources.score_percent
import com.vamvisions.verbeclair.core.presentation.verb.META_SEPARATOR
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.Res
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.synonyms_title
import com.vamvisions.verbeclair.feature.verbdetails.presentation.PreviewData
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsTestTags
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsUi
import com.vamvisions.verbeclair.feature.verbdetails.presentation.toUi
import org.jetbrains.compose.resources.stringResource
import com.vamvisions.verbeclair.core.designsystem.generated.resources.Res as DesignRes
import com.vamvisions.verbeclair.core.presentation.generated.resources.Res as CoreRes

// Figma D-01 (52:3653) test and favourite buttons: 10 dp around a 24 dp icon, as on the verb cell.
private val HeaderButtonSize = 44.dp

private const val ROMANIAN = "ro"

/** D-16: in a Romanian app, a line whose text is not Romanian is the English fallback. */
private fun isEnglishFallback(appLanguage: String, textLanguage: String) =
    appLanguage == ROMANIAN && textLanguage != ROMANIAN

/**
 * The header of Screen 2 (Figma D-01, 12:501; Notion D-1, D-2, D-14…D-16): the infinitive with the last [score],
 * the test and favourite buttons, then the translation, the meta line, the definition and the synonyms. A missing
 * line takes no space. [appLanguage] decides the English fallback tag.
 *
 * [onTitleRowHeightChange] reports the height in pixels of the infinitive's row, so the screen knows when it has
 * scrolled away (D-02).
 */
@Composable
internal fun VerbHeader(
    verb: VerbDetailsUi,
    isFavourite: Boolean,
    score: Int?,
    appLanguage: String,
    onFavouriteClick: () -> Unit,
    onTestClick: () -> Unit,
    onSynonymClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onTitleRowHeightChange: (Int) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val spacing = VerbeClairTheme.spacing
    val showsTag = isEnglishFallback(appLanguage, verb.textLanguage)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                // A synonym chip's 48 dp touch target already holds the 8 dp below the chips.
                .padding(
                    start = spacing.space16,
                    end = spacing.space16,
                    bottom = if (verb.synonyms.isEmpty()) spacing.space8 else 0.dp,
                ),
        verticalArrangement = Arrangement.spacedBy(spacing.space4),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().onSizeChanged { onTitleRowHeightChange(it.height) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = verb.infinitive,
                modifier = Modifier.weight(1f).testTag(VerbDetailsTestTags.TITLE),
                style = MaterialTheme.typography.displaySmall,
                color = colors.onSurface,
            )
            HeaderActions(isFavourite, score, onFavouriteClick, onTestClick)
        }

        if (verb.translation != null) {
            TaggedLine(verb.translation, MaterialTheme.typography.titleMedium, colors.primary, showsTag)
        }
        val meta = verb.meta.map { stringResource(it) }.joinToString(META_SEPARATOR)
        Text(text = meta, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)

        if (verb.definition != null) {
            // Figma puts 16 dp above the definition: the column's 4 dp gap plus this padding.
            TaggedLine(
                text = verb.definition,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface,
                showsTag = showsTag,
                modifier = Modifier.padding(top = spacing.space12),
            )
        }
        if (verb.synonyms.isNotEmpty()) {
            Synonyms(verb.synonyms, onSynonymClick)
        }
    }
}

@Composable
private fun HeaderActions(
    isFavourite: Boolean,
    score: Int?,
    onFavouriteClick: () -> Unit,
    onTestClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (score != null) {
        Text(
            text = stringResource(CoreRes.string.score_percent, score),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
        )
    }
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides HeaderButtonSize) {
        IconButton(onClick = onTestClick) {
            Icon(
                imageVector = VerbeClairIcons.Exam,
                contentDescription = stringResource(DesignRes.string.test_start),
                tint = colors.onSurfaceVariant,
            )
        }
        IconButton(onClick = onFavouriteClick) {
            Icon(
                imageVector = if (isFavourite) VerbeClairIcons.StarFilled else VerbeClairIcons.Star,
                contentDescription =
                    stringResource(
                        if (isFavourite) DesignRes.string.favourite_remove else DesignRes.string.favourite_add,
                    ),
                tint = if (isFavourite) VerbeClairTheme.extendedColors.ending else colors.onSurfaceVariant,
            )
        }
    }
}

/** A line of verb text, followed by the "EN" tag when it is the English fallback (D-07). */
@Composable
private fun TaggedLine(
    text: String,
    style: TextStyle,
    color: Color,
    showsTag: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(VerbeClairTheme.spacing.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Not filling, so the tag follows the text and a long text wraps before it.
        Text(text = text, modifier = Modifier.weight(1f, fill = false), style = style, color = color)
        if (showsTag) LanguageFallbackTag()
    }
}

@Composable
private fun Synonyms(synonyms: List<VerbSynonym>, onSynonymClick: (String) -> Unit) {
    val spacing = VerbeClairTheme.spacing
    // No gap before the chips: their 48 dp touch target holds the 8 dp above them.
    Column(Modifier.fillMaxWidth().padding(top = spacing.space8)) {
        Text(
            text = stringResource(Res.string.synonyms_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.space8)) {
            synonyms.forEach { synonym ->
                SynonymChip(label = synonym.infinitive, onClick = { onSynonymClick(synonym.slug) })
            }
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486
@Preview(widthDp = 393)
@Composable
private fun FullHeaderLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbHeader(
            verb = PreviewData.terminer.toUi(),
            isFavourite = false,
            score = 80,
            appLanguage = "en",
            onFavouriteClick = {},
            onTestClick = {},
            onSynonymClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092
@Preview(widthDp = 393)
@Composable
private fun FullHeaderDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbHeader(
            verb = PreviewData.terminer.toUi(),
            isFavourite = false,
            score = 80,
            appLanguage = "en",
            onFavouriteClick = {},
            onTestClick = {},
            onSynonymClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-717
@Preview(widthDp = 393)
@Composable
private fun NoSynonymsNoScoreHeaderLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbHeader(
            verb = PreviewData.falloir.toUi(),
            isFavourite = false,
            score = null,
            appLanguage = "en",
            onFavouriteClick = {},
            onTestClick = {},
            onSynonymClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1225
@Preview(widthDp = 393)
@Composable
private fun NoSynonymsNoScoreHeaderDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbHeader(
            verb = PreviewData.falloir.toUi(),
            isFavourite = false,
            score = null,
            appLanguage = "en",
            onFavouriteClick = {},
            onTestClick = {},
            onSynonymClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486
@Preview(widthDp = 393)
@Composable
private fun NoDefinitionHeaderLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbHeader(
            verb = PreviewData.terminer.copy(definition = null).toUi(),
            isFavourite = false,
            score = 80,
            appLanguage = "en",
            onFavouriteClick = {},
            onTestClick = {},
            onSynonymClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092
@Preview(widthDp = 393)
@Composable
private fun NoDefinitionHeaderDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbHeader(
            verb = PreviewData.terminer.copy(definition = null).toUi(),
            isFavourite = false,
            score = 80,
            appLanguage = "en",
            onFavouriteClick = {},
            onTestClick = {},
            onSynonymClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=152-15587
@Preview(widthDp = 393)
@Composable
private fun EnglishFallbackHeaderLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbHeader(
            verb = PreviewData.terminer.toUi(),
            isFavourite = false,
            score = 80,
            appLanguage = "ro",
            onFavouriteClick = {},
            onTestClick = {},
            onSynonymClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=154-16442
@Preview(widthDp = 393)
@Composable
private fun EnglishFallbackHeaderDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbHeader(
            verb = PreviewData.terminer.toUi(),
            isFavourite = false,
            score = 80,
            appLanguage = "ro",
            onFavouriteClick = {},
            onTestClick = {},
            onSynonymClick = {},
        )
    }
}

@Composable
private fun PreviewFrame(darkTheme: Boolean, content: @Composable () -> Unit) {
    VerbeClairTheme(darkTheme = darkTheme) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) { content() }
    }
}
