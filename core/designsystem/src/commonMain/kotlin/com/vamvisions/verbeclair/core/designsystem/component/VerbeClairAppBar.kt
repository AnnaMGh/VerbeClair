package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.vamvisions.verbeclair.core.designsystem.generated.resources.Res
import com.vamvisions.verbeclair.core.designsystem.generated.resources.app_bar_back
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import org.jetbrains.compose.resources.stringResource

/** The title styles of Figma `App bar` (7:56). */
enum class AppBarTitleStyle {
    /** Title/Large, the component's own style: a page name. */
    Page,

    /** Title/Verb: a verb as the collapsed title of its details (D-02). */
    Verb,
}

/**
 * App bar (Figma 7:56): a back button labelled "Back" and an optional one-line [title], shortened with an ellipsis
 * when it does not fit. It has no background of its own, so the screen's flag stripe shows behind it.
 *
 * Pass [windowInsets] without a side when something else, such as the navigation rail, already takes that inset.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerbeClairAppBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleStyle: AppBarTitleStyle = AppBarTitleStyle.Page,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    val colors = MaterialTheme.colorScheme
    val textStyle =
        when (titleStyle) {
            AppBarTitleStyle.Page -> MaterialTheme.typography.titleLarge
            AppBarTitleStyle.Verb -> VerbeClairTheme.typography.titleVerb
        }
    val spacing = VerbeClairTheme.spacing
    TopAppBar(
        title = {
            if (title != null) {
                Text(
                    text = title,
                    // M3 leaves 4 dp on each side of the title; Figma has 12 dp before it and 16 dp after it.
                    modifier = Modifier.padding(horizontal = spacing.space8),
                    style = textStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        modifier = modifier,
        navigationIcon = {
            // Not VerbeClairIconButton: Figma tints this arrow `on-surface`, the app bar's navigation icon colour.
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = VerbeClairIcons.ArrowBack,
                    contentDescription = stringResource(Res.string.app_bar_back),
                )
            }
        },
        windowInsets = windowInsets,
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
                navigationIconContentColor = colors.onSurface,
                titleContentColor = colors.onSurface,
            ),
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-787
@Preview(widthDp = 393)
@Composable
private fun AppBarNoTitleLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            VerbeClairAppBar(onBackClick = {})
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1271
@Preview(widthDp = 393)
@Composable
private fun AppBarNoTitleDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            VerbeClairAppBar(onBackClick = {})
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-56
@Preview(widthDp = 393)
@Composable
private fun AppBarPageTitleLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            VerbeClairAppBar(onBackClick = {}, title = "Settings")
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=7-56
@Preview(widthDp = 393)
@Composable
private fun AppBarPageTitleDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            VerbeClairAppBar(onBackClick = {}, title = "Settings")
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-566
@Preview(widthDp = 393)
@Composable
private fun AppBarVerbTitleLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            VerbeClairAppBar(onBackClick = {}, title = "aller", titleStyle = AppBarTitleStyle.Verb)
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1138
@Preview(widthDp = 393)
@Composable
private fun AppBarVerbTitleDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            VerbeClairAppBar(onBackClick = {}, title = "aller", titleStyle = AppBarTitleStyle.Verb)
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-566
@Preview(widthDp = 393)
@Composable
private fun AppBarLongVerbTitleLightPreview() {
    VerbeClairTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            VerbeClairAppBar(
                onBackClick = {},
                title = "s'entre-déchirer s'entre-déchirer s'entre-déchirer",
                titleStyle = AppBarTitleStyle.Verb,
            )
        }
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1138
@Preview(widthDp = 393)
@Composable
private fun AppBarLongVerbTitleDarkPreview() {
    VerbeClairTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            VerbeClairAppBar(
                onBackClick = {},
                title = "s'entre-déchirer s'entre-déchirer s'entre-déchirer",
                titleStyle = AppBarTitleStyle.Verb,
            )
        }
    }
}
