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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vamvisions.verbeclair.core.designsystem.component.AppBarTitleStyle
import com.vamvisions.verbeclair.core.designsystem.component.EmptyState
import com.vamvisions.verbeclair.core.designsystem.component.EmptyStateTone
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairAppBar
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairButton
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairSnackbar
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairSnackbarAction
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairSnackbarHost
import com.vamvisions.verbeclair.core.designsystem.component.VerbeClairSnackbarVisuals
import com.vamvisions.verbeclair.core.designsystem.flag.flagScreenBackground
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.presentation.event.ObserveAsEvents
import com.vamvisions.verbeclair.core.presentation.generated.resources.favourite_update_failed
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.core.presentation.window.currentWindowLayout
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.Res
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.no_french_voice
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.no_french_voice_install
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.no_french_voice_on_device
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.speech_unavailable
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.speech_unavailable_restart
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_back_to_list
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_body
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_title
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ConjugationList
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.ScrollAnchorHolder
import com.vamvisions.verbeclair.feature.verbdetails.presentation.components.VerbHeader
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.vamvisions.verbeclair.core.presentation.generated.resources.Res as CoreRes

// Figma PL-02 (87:9840): the header column of phone landscape.
private val HeaderColumnWidth = 300.dp

// Figma `Snackbar` (7:144) is 361 dp wide.

// The item D-02 is scrolled to: past the header, so the app bar has the title.
private const val ALLER_SCROLLED_ITEM = 3

private val NoInsets = WindowInsets(0, 0, 0, 0)

/**
 * Screen 2 for the verb [slug], wired to its ViewModel (design D3), which is told the new slug when it changes. The
 * scroll states start over for another slug and are saved across recreation. A failed favourite change and a device
 * that cannot speak (X-08) are shown as snackbars; the other callbacks are the caller's navigation. [onRestartApp] is
 * the platform's restart, which reopens [slug]: without it (iOS cannot restart an app) the "speech does not work"
 * snackbar has no action.
 */
@Composable
fun VerbDetailsRoot(
    slug: String,
    onBackClick: () -> Unit,
    onSynonymClick: (String) -> Unit,
    onBackToListClick: () -> Unit,
    onTestClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onRestartApp: ((slug: String) -> Unit)? = null,
    layout: WindowLayout = currentWindowLayout(),
    viewModel: VerbDetailsViewModel = koinViewModel(),
    appLanguage: String = Locale.current.language,
    listState: LazyListState = rememberSaveable(slug, saver = LazyListState.Saver) { LazyListState() },
    headerScrollState: ScrollState = rememberSaveable(slug, saver = ScrollState.Saver) { ScrollState(initial = 0) },
    scrollAnchor: ScrollAnchorHolder = remember(slug) { ScrollAnchorHolder() },
) {
    LaunchedEffect(slug) { viewModel.onAction(VerbDetailsAction.OnOpenVerb(slug)) }
    // The ViewModel outlives the screen, so leaving it and the app going to the background are told from here.
    LifecycleStartEffect(viewModel) { onStopOrDispose { viewModel.onAction(VerbDetailsAction.OnStop) } }
    // A French voice may have been installed while the app was away (X-08).
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(VerbDetailsAction.OnResume)
        onPauseOrDispose {}
    }
    val viewModelState by viewModel.state.collectAsStateWithLifecycle()
    // Until the ViewModel follows the new slug, the previous verb must not show: it is Loading, as for a first open.
    val state = if (viewModelState.slug == slug) viewModelState else VerbDetailsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val favouriteFailedMessage = stringResource(CoreRes.string.favourite_update_failed)

    val noFrenchVoiceMessage = stringResource(Res.string.no_french_voice)
    val noFrenchVoiceOnDeviceMessage = stringResource(Res.string.no_french_voice_on_device)
    val installLabel = stringResource(Res.string.no_french_voice_install)

    val speechUnavailableMessage = stringResource(Res.string.speech_unavailable)
    val restartLabel = stringResource(Res.string.speech_unavailable_restart)

    // Read when Restart is tapped: another verb may have been opened while the snackbar was showing.
    val currentSlug by rememberUpdatedState(slug)
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            VerbDetailsEvent.FavouriteUpdateFailed -> {
                snackbarHostState.showSnackbar(favouriteFailedMessage, duration = SnackbarDuration.Short)
            }

            is VerbDetailsEvent.NoFrenchVoice -> {
                try {
                    val visuals =
                        VerbeClairSnackbarVisuals(
                            message = if (event.canInstall) noFrenchVoiceMessage else noFrenchVoiceOnDeviceMessage,
                            icon = VerbeClairIcons.CloudOff,
                            actionLabel = installLabel.takeIf { event.canInstall },
                        )
                    if (snackbarHostState.showSnackbar(visuals) == SnackbarResult.ActionPerformed) {
                        viewModel.onAction(VerbDetailsAction.OnInstallVoice)
                    }
                } finally {
                    // Also when the screen stops and cancels the snackbar, or no tap would show it again.
                    viewModel.onAction(VerbDetailsAction.OnNoFrenchVoiceMessageGone)
                }
            }

            VerbDetailsEvent.SpeechUnavailable -> {
                try {
                    val visuals =
                        VerbeClairSnackbarVisuals(
                            message = speechUnavailableMessage,
                            actionLabel = restartLabel.takeIf { onRestartApp != null },
                        )
                    if (snackbarHostState.showSnackbar(visuals) == SnackbarResult.ActionPerformed) {
                        onRestartApp?.invoke(currentSlug)
                    }
                } finally {
                    viewModel.onAction(VerbDetailsAction.OnSpeechUnavailableMessageGone)
                }
            }
        }
    }
    // A voice installed meanwhile makes the message wrong. Other snackbars in this host are left alone.
    LaunchedEffect(viewModelState.speechAvailability) {
        val shown = snackbarHostState.currentSnackbarData
        val isNoFrenchVoiceMessage = (shown?.visuals as? VerbeClairSnackbarVisuals)?.icon == VerbeClairIcons.CloudOff
        if (isNoFrenchVoiceMessage && viewModelState.speechAvailability != SpeechAvailability.NoFrenchVoice) {
            shown.dismiss()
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
        VerbeClairSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).then(insets),
        )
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
    val onListen = { spokenText: String -> onAction(VerbDetailsAction.OnListen(spokenText)) }
    val listenEnabled = state.speechAvailability == SpeechAvailability.Available
    when (layout) {
        WindowLayout.Compact -> {
            PortraitDetails(
                state.content,
                header,
                onListen,
                listenEnabled,
                onBackClick,
                onBackToListClick,
                listState,
                scrollAnchor,
                modifier,
            )
        }

        WindowLayout.PhoneLandscape -> {
            LandscapeDetails(
                state.content,
                header,
                onListen,
                listenEnabled,
                onBackClick,
                onBackToListClick,
                listState,
                headerScrollState,
                scrollAnchor,
                modifier,
            )
        }

        WindowLayout.ListDetail -> {
            PaneDetails(
                state.content,
                header,
                onListen,
                listenEnabled,
                onBackToListClick,
                listState,
                scrollAnchor,
                modifier,
            )
        }
    }
}

private typealias Header = @Composable (Modifier, VerbDetailsUi, (Int) -> Unit) -> Unit

@Composable
private fun PortraitDetails(
    content: VerbDetailsContent,
    header: Header,
    onListen: (String) -> Unit,
    listenEnabled: Boolean,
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
                    onListen = onListen,
                    listenEnabled = listenEnabled,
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
    onListen: (String) -> Unit,
    listenEnabled: Boolean,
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
            onListen = onListen,
            listenEnabled = listenEnabled,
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
    onListen: (String) -> Unit,
    listenEnabled: Boolean,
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
                    onListen = onListen,
                    listenEnabled = listenEnabled,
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
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = false,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitTerminerDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-559
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitAllerScrolledLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.aller, score = null),
        darkTheme = false,
        firstVisibleItem = ALLER_SCROLLED_ITEM,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1136
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitAllerScrolledDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.aller, score = null),
        darkTheme = true,
        firstVisibleItem = ALLER_SCROLLED_ITEM,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-615
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitSAppelerLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.sAppeler, score = null),
        darkTheme = false,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1169
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitSAppelerDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.sAppeler, score = null),
        darkTheme = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-667
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitPayerLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.payer, score = null),
        darkTheme = false,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1198
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitPayerDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.payer, score = null),
        darkTheme = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-717
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitFalloirLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.falloir, score = null),
        darkTheme = false,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1225
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitFalloirDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.falloir, score = null),
        darkTheme = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-780
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitUnavailableLightPreview() {
    PreviewScreen(
        state = VerbDetailsState(VerbDetailsContent.Unavailable),
        darkTheme = false,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1269
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitUnavailableDarkPreview() {
    PreviewScreen(
        state = VerbDetailsState(VerbDetailsContent.Unavailable),
        darkTheme = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=152-15587
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitEnglishFallbackLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = false,
        appLanguage = "ro",
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=154-16442
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitEnglishFallbackDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = true,
        appLanguage = "ro",
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitLoadingLightPreview() {
    PreviewScreen(
        state = VerbDetailsState(),
        darkTheme = false,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitLoadingDarkPreview() {
    PreviewScreen(
        state = VerbDetailsState(),
        darkTheme = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=62-8078
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitNoFrenchVoiceLightPreview() {
    PreviewScreen(
        state =
            loadedState(
                PreviewData.terminer,
                score = 80,
            ).copy(speechAvailability = SpeechAvailability.NoFrenchVoice),
        darkTheme = false,
        showNoFrenchVoiceSnackbar = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=62-8250
@Preview(widthDp = 393, heightDp = 708)
@Composable
private fun PortraitNoFrenchVoiceDarkPreview() {
    PreviewScreen(
        state =
            loadedState(
                PreviewData.terminer,
                score = 80,
            ).copy(speechAvailability = SpeechAvailability.NoFrenchVoice),
        darkTheme = true,
        showNoFrenchVoiceSnackbar = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=87-9815
@Preview(widthDp = 772, heightDp = 393)
@Composable
private fun LandscapeLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = false,
        layout = WindowLayout.PhoneLandscape,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12124
@Preview(widthDp = 772, heightDp = 393)
@Composable
private fun LandscapeDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = true,
        layout = WindowLayout.PhoneLandscape,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=88-744
@Preview(widthDp = 393, heightDp = 1150)
@Composable
private fun TabletPortraitPaneLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = false,
        layout = WindowLayout.ListDetail,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12250
@Preview(widthDp = 393, heightDp = 1150)
@Composable
private fun TabletPortraitPaneDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = true,
        layout = WindowLayout.ListDetail,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=89-1153
@Preview(widthDp = 753, heightDp = 790)
@Composable
private fun TabletLandscapePaneLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = false,
        layout = WindowLayout.ListDetail,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=90-12336
@Preview(widthDp = 753, heightDp = 790)
@Composable
private fun TabletLandscapePaneDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = true,
        layout = WindowLayout.ListDetail,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14196
@Preview(widthDp = 393, heightDp = 1150)
@Composable
private fun TabletPortraitFalloirPaneLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.falloir, score = null),
        darkTheme = false,
        layout = WindowLayout.ListDetail,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14614
@Preview(widthDp = 393, heightDp = 1150)
@Composable
private fun TabletPortraitFalloirPaneDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.falloir, score = null),
        darkTheme = true,
        layout = WindowLayout.ListDetail,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-14684
@Preview(widthDp = 753, heightDp = 790)
@Composable
private fun TabletLandscapeFalloirPaneLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.falloir, score = null),
        darkTheme = false,
        layout = WindowLayout.ListDetail,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=110-15080
@Preview(widthDp = 753, heightDp = 790)
@Composable
private fun TabletLandscapeFalloirPaneDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.falloir, score = null),
        darkTheme = true,
        layout = WindowLayout.ListDetail,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486 (D-01 at font scale 2)
@Preview(widthDp = 393, heightDp = 708, fontScale = 2f)
@Composable
private fun PortraitFontScale2LightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = false,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092 (D-01 at font scale 2)
@Preview(widthDp = 393, heightDp = 708, fontScale = 2f)
@Composable
private fun PortraitFontScale2DarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = true,
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486 (D-01 in French)
@Preview(widthDp = 393, heightDp = 708, locale = "fr")
@Composable
private fun PortraitFrenchLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = false,
        appLanguage = "fr",
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092 (D-01 in French)
@Preview(widthDp = 393, heightDp = 708, locale = "fr")
@Composable
private fun PortraitFrenchDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = true,
        appLanguage = "fr",
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=12-486 (D-01 in Romanian)
@Preview(widthDp = 393, heightDp = 708, locale = "ro")
@Composable
private fun PortraitRomanianLightPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = false,
        appLanguage = "ro",
    )
}

// Figma: https://www.figma.com/design/1TyF6efL7m5d6DSTktnnLy/VerbeClair-%E2%80%94-Design-System---App?node-id=13-1092 (D-01 in Romanian)
@Preview(widthDp = 393, heightDp = 708, locale = "ro")
@Composable
private fun PortraitRomanianDarkPreview() {
    PreviewScreen(
        state = loadedState(PreviewData.terminer, score = 80),
        darkTheme = true,
        appLanguage = "ro",
    )
}

private fun loadedState(verb: VerbDetails, score: Int?) =
    VerbDetailsState(VerbDetailsContent.Loaded(verb.toUi()), score = score)

/** One preview of the screen: the theme, the pane background and the screen itself, with the preview defaults. */
@Composable
private fun PreviewScreen(
    state: VerbDetailsState,
    darkTheme: Boolean,
    layout: WindowLayout = WindowLayout.Compact,
    appLanguage: String = "en",
    firstVisibleItem: Int = 0,
    showNoFrenchVoiceSnackbar: Boolean = false,
) {
    VerbeClairTheme(darkTheme = darkTheme) {
        // The pane has no background of its own: the list screen draws it.
        Box(Modifier.flagScreenBackground()) {
            VerbDetailsScreen(
                state = state,
                onAction = {},
                layout = layout,
                appLanguage = appLanguage,
                onBackClick = {},
                onSynonymClick = {},
                onTestClick = {},
                onBackToListClick = {},
                listState = rememberLazyListState(firstVisibleItem),
            )
            if (showNoFrenchVoiceSnackbar) {
                // Figma X-08 (62:8239): above the bottom bar, which this preview leaves out.
                VerbeClairSnackbar(
                    message = "No French voice installed",
                    icon = VerbeClairIcons.CloudOff,
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(VerbeClairTheme.spacing.space16)
                            .widthIn(max = 361.dp),
                    action = VerbeClairSnackbarAction("Install") {},
                )
            }
        }
    }
}
