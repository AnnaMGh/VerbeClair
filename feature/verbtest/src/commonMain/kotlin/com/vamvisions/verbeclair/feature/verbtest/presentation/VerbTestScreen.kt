package com.vamvisions.verbeclair.feature.verbtest.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.vamvisions.verbeclair.core.designsystem.component.MoodRow
import com.vamvisions.verbeclair.core.designsystem.component.MoodRowTense
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairAppBar
import com.vamvisions.verbeclair.core.designsystem.flag.flagScreenBackground
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.feature.verbtest.generated.resources.Res
import com.vamvisions.verbeclair.feature.verbtest.generated.resources.test_setup_last_score
import com.vamvisions.verbeclair.feature.verbtest.generated.resources.test_setup_not_tested
import com.vamvisions.verbeclair.feature.verbtest.generated.resources.test_setup_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// Notion N-15: setup is one centred column at most this wide on a wide window.
private val MaxColumnWidth = 600.dp

/** The test of the verb [slug], wired to its ViewModel. [onClose] leaves it, after back from the bar or system. */
@Composable
fun VerbTestRoot(
    slug: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VerbTestViewModel = koinViewModel(),
) {
    LaunchedEffect(slug) { viewModel.onAction(VerbTestAction.OnOpen(slug)) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val close = {
        viewModel.onAction(VerbTestAction.OnClose)
        onClose()
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        onBackCompleted = close,
    )
    VerbTestScreen(
        // Until the ViewModel follows the new slug, another verb's state must not show.
        state = if (state.slug == slug) state else VerbTestState(),
        onAction = viewModel::onAction,
        onBackClick = close,
        modifier = modifier,
    )
}

/** Test setup (Figma TS-01, TS-02): the title, the last score and one row per mood. */
@Composable
fun VerbTestScreen(
    state: VerbTestState,
    onAction: (VerbTestAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxSize()
            .flagScreenBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.widthIn(max = MaxColumnWidth).fillMaxWidth().fillMaxHeight()) {
            VerbeClairAppBar(
                onBackClick = onBackClick,
                title = state.infinitive?.let { stringResource(Res.string.test_setup_title, it) },
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
            )
            if (state.infinitive != null) {
                Moods(
                    state.score,
                    state.moods,
                    onAction,
                    WindowInsets.navigationBars.asPaddingValues(),
                    Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun Moods(
    score: Int?,
    moods: List<MoodUi>,
    onAction: (VerbTestAction) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val spacing = VerbeClairTheme.spacing
    LazyColumn(modifier.fillMaxWidth().testTag(VerbTestTestTags.MOODS), contentPadding = contentPadding) {
        item(key = "score") {
            Text(
                text =
                    score?.let { stringResource(Res.string.test_setup_last_score, it) }
                        ?: stringResource(Res.string.test_setup_not_tested),
                modifier = Modifier.padding(start = spacing.space16, end = spacing.space16, bottom = spacing.space8),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(moods, key = { it.code }) { mood ->
            MoodRow(
                mood = mood.name,
                checked = mood.checked,
                expanded = mood.expanded,
                tenses = mood.tenses.map { MoodRowTense(it.name, it.selected) },
                onCheckedChange = { onAction(VerbTestAction.OnToggleMood(mood.code)) },
                onExpandedChange = { onAction(VerbTestAction.OnToggleExpanded(mood.code)) },
                onTenseClick = { onAction(VerbTestAction.OnToggleTense(mood.code, mood.tenses[it].code)) },
            )
        }
    }
}

@Composable
private fun PreviewSetup(
    darkTheme: Boolean,
    moods: List<MoodUi> = emptyList(),
    score: Int? = null,
    infinitive: String? = "terminer",
) {
    val state = VerbTestState(slug = "terminer", infinitive = infinitive, score = score, moods = moods)

    VerbeClairTheme(darkTheme = darkTheme) {
        VerbTestScreen(state = state, onAction = {}, onBackClick = {})
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4231
@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun SetupFirstTestPhoneLightPreview() = PreviewSetup(moods = previewFirstTest, darkTheme = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4407
@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun SetupFirstTestPhoneDarkPreview() = PreviewSetup(moods = previewFirstTest, darkTheme = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4424
@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun SetupMoodOffPhoneLightPreview() = PreviewSetup(moods = previewMoodOff, score = 80, darkTheme = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4587
@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun SetupMoodOffPhoneDarkPreview() = PreviewSetup(moods = previewMoodOff, score = 80, darkTheme = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4231
@Preview(widthDp = 852, heightDp = 393)
@Composable
private fun SetupFirstTestPhoneLandscapeLightPreview() = PreviewSetup(moods = previewFirstTest, darkTheme = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4407
@Preview(widthDp = 852, heightDp = 393)
@Composable
private fun SetupFirstTestPhoneLandscapeDarkPreview() = PreviewSetup(moods = previewFirstTest, darkTheme = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4424
@Preview(widthDp = 852, heightDp = 393)
@Composable
private fun SetupMoodOffPhoneLandscapeLightPreview() =
    PreviewSetup(moods = previewMoodOff, score = 80, darkTheme = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4587
@Preview(widthDp = 852, heightDp = 393)
@Composable
private fun SetupMoodOffPhoneLandscapeDarkPreview() = PreviewSetup(moods = previewMoodOff, score = 80, darkTheme = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4231
@Preview(widthDp = 834, heightDp = 1194)
@Composable
private fun SetupFirstTestTabletLightPreview() = PreviewSetup(moods = previewFirstTest, darkTheme = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4407
@Preview(widthDp = 834, heightDp = 1194)
@Composable
private fun SetupFirstTestTabletDarkPreview() = PreviewSetup(moods = previewFirstTest, darkTheme = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4424
@Preview(widthDp = 834, heightDp = 1194)
@Composable
private fun SetupMoodOffTabletLightPreview() = PreviewSetup(moods = previewMoodOff, score = 80, darkTheme = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4587
@Preview(widthDp = 834, heightDp = 1194)
@Composable
private fun SetupMoodOffTabletDarkPreview() = PreviewSetup(moods = previewMoodOff, score = 80, darkTheme = true)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4231
@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun SetupLoadingLightPreview() = PreviewSetup(infinitive = null, darkTheme = false)

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=56-4407
@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun SetupLoadingDarkPreview() = PreviewSetup(infinitive = null, darkTheme = true)
