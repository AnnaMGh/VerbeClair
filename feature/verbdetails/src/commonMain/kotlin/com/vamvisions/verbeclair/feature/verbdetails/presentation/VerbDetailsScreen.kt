package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vamvisions.verbeclair.core.designsystem.component.AppBarTitleStyle
import com.vamvisions.verbeclair.core.designsystem.component.EmptyState
import com.vamvisions.verbeclair.core.designsystem.component.EmptyStateTone
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairAppBar
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairButton
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairSnackbar
import com.vamvisions.verbeclair.core.designsystem.flag.flagScreenBackground
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.presentation.event.ObserveAsEvents
import com.vamvisions.verbeclair.core.presentation.generated.resources.favourite_update_failed
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.core.presentation.window.currentWindowLayout
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.Res
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_back_to_list
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_body
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_title
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ConjugationList
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ScrollAnchorHolder
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.VerbHeader
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.vamvisions.verbeclair.core.presentation.generated.resources.Res as CoreRes

// Figma PL-02 (87:9840): the header column of phone landscape.
private val HeaderColumnWidth = 300.dp

// Figma `Snackbar` (7:144) is 361 dp wide.
private val SnackbarMaxWidth = 361.dp

// The item D-02 is scrolled to: past the header, so the app bar has the title.
private const val ALLER_SCROLLED_ITEM = 3

private val NoInsets = WindowInsets(0, 0, 0, 0)

/**
 * Screen 2 for the verb [slug], wired to its ViewModel (design D3), which is keyed by the slug so a new slug in the
 * same place gets its own. The scroll states start over for another slug and are saved across recreation. A failed
 * favourite change is shown as a snackbar; the other callbacks are the caller's navigation.
 */
@Composable
fun VerbDetailsRoot(
    slug: String,
    onBackClick: () -> Unit,
    onSynonymClick: (String) -> Unit,
    onBackToListClick: () -> Unit,
    onTestClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    layout: WindowLayout = currentWindowLayout(),
    viewModel: VerbDetailsViewModel = koinViewModel(key = slug) { parametersOf(slug) },
    appLanguage: String = Locale.current.language,
    listState: LazyListState = rememberSaveable(slug, saver = LazyListState.Saver) { LazyListState() },
    headerScrollState: ScrollState = rememberSaveable(slug, saver = ScrollState.Saver) { ScrollState(initial = 0) },
    scrollAnchor: ScrollAnchorHolder = remember(slug) { ScrollAnchorHolder() },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val favouriteFailedMessage = stringResource(CoreRes.string.favourite_update_failed)

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            VerbDetailsEvent.FavouriteUpdateFailed -> {
                snackbarHostState.showSnackbar(favouriteFailedMessage, duration = SnackbarDuration.Short)
            }
        }
    }

    Box(modifier) {
        VerbDetailsScreen(
            state = state,
            layout = layout,
            appLanguage = appLanguage,
            onAction = viewModel::onAction,
            onBackClick = onBackClick,
            onSynonymClick = onSynonymClick,
            onTestClick = { onTestClick(slug) },
            onBackToListClick = onBackToListClick,
            listState = listState,
            headerScrollState = headerScrollState,
            scrollAnchor = scrollAnchor,
        )
        // The bottom bar (Compact) already sits below this box and takes the navigation inset.
        val insets =
            if (layout == WindowLayout.Compact) {
                Modifier
            } else {
                Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .then(insets)
                    .padding(VerbeClairTheme.spacing.space16)
                    .widthIn(max = SnackbarMaxWidth),
        ) { data ->
            VerbeClairSnackbar(message = data.visuals.message, icon = VerbeClairIcons.Alert)
        }
    }
}

/**
 * Screen 2, verb details (design D12), in the structure of [layout]:
 * - [WindowLayout.Compact]: the app bar over one list of header and conjugation; the infinitive becomes the app
 *   bar's title once it has scrolled away (D-02);
 * - [WindowLayout.PhoneLandscape]: a 300 dp column with the app bar and the scrollable header, a divider and the
 *   conjugation;
 * - [WindowLayout.ListDetail]: the right pane of the list, with no app bar. The list screen around it draws the
 *   background and takes the top and end insets.
 *
 * While the verb is being read, only the background and the phone's app bar are shown. [appLanguage] decides the
 * English fallback tag (D-16). [listState] and [headerScrollState] are hoisted so the scroll position can be kept.
 */
@Composable
fun VerbDetailsScreen(
    state: VerbDetailsState,
    onAction: (VerbDetailsAction) -> Unit,
    layout: WindowLayout,
    appLanguage: String,
    onBackClick: () -> Unit,
    onSynonymClick: (String) -> Unit,
    onTestClick: () -> Unit,
    onBackToListClick: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    headerScrollState: ScrollState = rememberScrollState(),
    scrollAnchor: ScrollAnchorHolder = remember { ScrollAnchorHolder() },
) {
    val header: @Composable (Modifier, VerbDetailsUi, (Int) -> Unit) -> Unit =
        { headerModifier, verb, onTitleRowHeightChange ->
            VerbHeader(
                verb = verb,
                isFavourite = state.isFavourite,
                score = state.score,
                appLanguage = appLanguage,
                onFavouriteClick = { onAction(VerbDetailsAction.OnToggleFavourite) },
                onTestClick = onTestClick,
                onSynonymClick = onSynonymClick,
                modifier = headerModifier,
                onTitleRowHeightChange = onTitleRowHeightChange,
            )
        }
    when (layout) {
        WindowLayout.Compact -> {
            PortraitDetails(state.content, header, onBackClick, onBackToListClick, listState, scrollAnchor, modifier)
        }

        WindowLayout.PhoneLandscape -> {
            LandscapeDetails(
                state.content,
                header,
                onBackClick,
                onBackToListClick,
                listState,
                headerScrollState,
                scrollAnchor,
                modifier,
            )
        }

        WindowLayout.ListDetail -> {
            PaneDetails(state.content, header, onBackToListClick, listState, scrollAnchor, modifier)
        }
    }
}

private typealias Header = @Composable (Modifier, VerbDetailsUi, (Int) -> Unit) -> Unit

@Composable
private fun PortraitDetails(
    content: VerbDetailsContent,
    header: Header,
    onBackClick: () -> Unit,
    onBackToListClick: () -> Unit,
    listState: LazyListState,
    scrollAnchor: ScrollAnchorHolder,
    modifier: Modifier = Modifier,
) {
    var titleRowHeight by remember { mutableIntStateOf(0) }
    val titleScrolledAway by
        remember(listState) {
            derivedStateOf {
                listState.firstVisibleItemIndex > 0 ||
                    (titleRowHeight > 0 && listState.firstVisibleItemScrollOffset >= titleRowHeight)
            }
        }
    val verb = (content as? VerbDetailsContent.Loaded)?.verb
    val screen =
        modifier
            .fillMaxSize()
            .flagScreenBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
    Column(screen) {
        AppBar(onBackClick, title = verb?.infinitive?.takeIf { titleScrolledAway })
        when (content) {
            VerbDetailsContent.Loading -> {
                // Only the background, and the app bar on a phone.
            }

            VerbDetailsContent.Unavailable -> {
                Unavailable(onBackToListClick)
            }

            is VerbDetailsContent.Loaded -> {
                // The bottom bar sits below the screen and takes the navigation inset.
                ConjugationList(
                    moods = content.verb.moods,
                    listState = listState,
                    scrollAnchor = scrollAnchor,
                    contentPadding = PaddingValues(),
                    header = { header(Modifier, content.verb) { titleRowHeight = it } },
                )
            }
        }
    }
}

@Composable
private fun LandscapeDetails(
    content: VerbDetailsContent,
    header: Header,
    onBackClick: () -> Unit,
    onBackToListClick: () -> Unit,
    listState: LazyListState,
    headerScrollState: ScrollState,
    scrollAnchor: ScrollAnchorHolder,
    modifier: Modifier = Modifier,
) {
    // The rail takes the start inset.
    val screen =
        modifier
            .fillMaxSize()
            .flagScreenBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End))
    if (content !is VerbDetailsContent.Loaded) {
        Column(screen) {
            AppBar(onBackClick)
            if (content == VerbDetailsContent.Unavailable) Unavailable(onBackToListClick)
        }
        return
    }
    val bottomInset = navigationBarHeight()
    Row(screen) {
        Column(Modifier.width(HeaderColumnWidth).fillMaxHeight().testTag(VerbDetailsTestTags.HEADER_COLUMN)) {
            AppBar(onBackClick)
            Column(Modifier.weight(1f).verticalScroll(headerScrollState).padding(bottom = bottomInset)) {
                header(Modifier, content.verb) {}
            }
        }
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ConjugationList(
            moods = content.verb.moods,
            listState = listState,
            scrollAnchor = scrollAnchor,
            // Figma PL-02 (87:9867): the first mood header sits 4 dp below the top of the conjugation.
            contentPadding = PaddingValues(top = VerbeClairTheme.spacing.space4, bottom = bottomInset),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PaneDetails(
    content: VerbDetailsContent,
    header: Header,
    onBackToListClick: () -> Unit,
    listState: LazyListState,
    scrollAnchor: ScrollAnchorHolder,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        when (content) {
            VerbDetailsContent.Loading -> {
                // Only the background, and the app bar on a phone.
            }

            VerbDetailsContent.Unavailable -> {
                Unavailable(onBackToListClick)
            }

            is VerbDetailsContent.Loaded -> {
                ConjugationList(
                    moods = content.verb.moods,
                    listState = listState,
                    scrollAnchor = scrollAnchor,
                    contentPadding =
                        PaddingValues(top = VerbeClairTheme.spacing.space16, bottom = navigationBarHeight()),
                    header = { header(Modifier, content.verb) {} },
                )
            }
        }
    }
}

@Composable
private fun navigationBarHeight(): Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

@Composable
private fun AppBar(onBackClick: () -> Unit, title: String? = null) {
    VerbeClairAppBar(
        onBackClick = onBackClick,
        modifier = Modifier.fillMaxWidth().testTag(VerbDetailsTestTags.APP_BAR),
        title = title,
        titleStyle = AppBarTitleStyle.Verb,
        // The screen already takes the insets.
        windowInsets = NoInsets,
    )
}

/** The verb is not stored any more, or could not be read (D-11, Figma D-06 12:793). */
@Composable
private fun Unavailable(onBackToListClick: () -> Unit) {
    val spacing = VerbeClairTheme.spacing
    Box(
        modifier = Modifier.fillMaxSize().padding(bottom = spacing.space48),
        contentAlignment = Alignment.Center,
    ) {
        EmptyState(
            icon = VerbeClairIcons.FileX,
            title = stringResource(Res.string.unavailable_title),
            body = stringResource(Res.string.unavailable_body),
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = spacing.space24),
            tone = EmptyStateTone.Error,
            action = {
                VerbeClairButton(
                    text = stringResource(Res.string.unavailable_back_to_list),
                    onClick = onBackToListClick,
                )
            },
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitTerminerLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitTerminerDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-559
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitAllerScrolledLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.aller, score = null),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
            listState = rememberLazyListState(ALLER_SCROLLED_ITEM),
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1136
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitAllerScrolledDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.aller, score = null),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
            listState = rememberLazyListState(ALLER_SCROLLED_ITEM),
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-615
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitSAppelerLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.sAppeler, score = null),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1169
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitSAppelerDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.sAppeler, score = null),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-667
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitPayerLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.payer, score = null),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1198
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitPayerDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.payer, score = null),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-717
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitFalloirLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.falloir, score = null),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1225
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitFalloirDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.falloir, score = null),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-780
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitUnavailableLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = VerbDetailsState(VerbDetailsContent.Unavailable),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1269
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitUnavailableDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = VerbDetailsState(VerbDetailsContent.Unavailable),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=152-15587
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitEnglishFallbackLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "ro",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=154-16442
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitEnglishFallbackDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "ro",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitLoadingLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = VerbDetailsState(),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitLoadingDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = VerbDetailsState(),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=87-9815
@Preview(widthDp = 772, heightDp = 393)
@Composable
private fun LandscapeLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.PhoneLandscape,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12124
@Preview(widthDp = 772, heightDp = 393)
@Composable
private fun LandscapeDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.PhoneLandscape,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=88-744
@Preview(widthDp = 393, heightDp = 1150)
@Composable
private fun TabletPortraitPaneLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.ListDetail,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12250
@Preview(widthDp = 393, heightDp = 1150)
@Composable
private fun TabletPortraitPaneDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.ListDetail,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=89-1153
@Preview(widthDp = 753, heightDp = 790)
@Composable
private fun TabletLandscapePaneLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.ListDetail,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12336
@Preview(widthDp = 753, heightDp = 790)
@Composable
private fun TabletLandscapePaneDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.ListDetail,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14196
@Preview(widthDp = 393, heightDp = 1150)
@Composable
private fun TabletPortraitFalloirPaneLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.falloir, score = null),
            onAction = {},
            layout = WindowLayout.ListDetail,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14614
@Preview(widthDp = 393, heightDp = 1150)
@Composable
private fun TabletPortraitFalloirPaneDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.falloir, score = null),
            onAction = {},
            layout = WindowLayout.ListDetail,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14684
@Preview(widthDp = 753, heightDp = 790)
@Composable
private fun TabletLandscapeFalloirPaneLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.falloir, score = null),
            onAction = {},
            layout = WindowLayout.ListDetail,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-15080
@Preview(widthDp = 753, heightDp = 790)
@Composable
private fun TabletLandscapeFalloirPaneDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.falloir, score = null),
            onAction = {},
            layout = WindowLayout.ListDetail,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486 (D-01 at font scale 2)
@Preview(widthDp = 393, heightDp = 708, fontScale = 2f)
@Composable
private fun PortraitFontScale2LightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092 (D-01 at font scale 2)
@Preview(widthDp = 393, heightDp = 708, fontScale = 2f)
@Composable
private fun PortraitFontScale2DarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "en",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486 (D-01 in French)
@Preview(widthDp = 393, heightDp = 708, locale = "fr")
@Composable
private fun PortraitFrenchLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "fr",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092 (D-01 in French)
@Preview(widthDp = 393, heightDp = 708, locale = "fr")
@Composable
private fun PortraitFrenchDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "fr",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486 (D-01 in Romanian)
@Preview(widthDp = 393, heightDp = 708, locale = "ro")
@Composable
private fun PortraitRomanianLightPreview() {
    PreviewFrame(darkTheme = false) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "ro",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092 (D-01 in Romanian)
@Preview(widthDp = 393, heightDp = 708, locale = "ro")
@Composable
private fun PortraitRomanianDarkPreview() {
    PreviewFrame(darkTheme = true) {
        VerbDetailsScreen(
            state = loadedState(PreviewData.terminer, score = 80),
            onAction = {},
            layout = WindowLayout.Compact,
            appLanguage = "ro",
            onBackClick = {},
            onSynonymClick = {},
            onTestClick = {},
            onBackToListClick = {},
        )
    }
}

private fun loadedState(verb: VerbDetails, score: Int?) =
    VerbDetailsState(VerbDetailsContent.Loaded(verb.toUi()), score = score)

@Composable
private fun PreviewFrame(darkTheme: Boolean, content: @Composable () -> Unit) {
    VerbeClairTheme(darkTheme = darkTheme) {
        // The pane has no background of its own: the list screen draws it.
        Box(Modifier.flagScreenBackground()) { content() }
    }
}
