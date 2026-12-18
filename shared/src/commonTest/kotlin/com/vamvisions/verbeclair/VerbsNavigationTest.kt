package com.vamvisions.verbeclair

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackCompletedFallback
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.vamvisions.verbeclair.core.data.di.PlatformPaths
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.di.appModules
import com.vamvisions.verbeclair.di.createTestDirectory
import com.vamvisions.verbeclair.di.deleteTestDirectory
import com.vamvisions.verbeclair.di.withTestPlatform
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsTestTags
import com.vamvisions.verbeclair.feature.verblist.presentation.VerbListTestTags
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.KoinContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test

/**
 * The Verbs stack over the real graph and the bundled data (task 5.1, design D4): list → details → synonym → back,
 * the list's state after coming back, "Back to the list" and re-tapping Verbs. The verbs used are terminer, which
 * has the synonym finir, and falloir, which has none.
 */
@OptIn(ExperimentalTestApi::class)
class VerbsNavigationTest {
    private lateinit var directory: String
    private lateinit var app: KoinApplication
    private val owner =
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }

    private fun setUp() {
        directory = createTestDirectory()
        val paths =
            module {
                single<PlatformPaths> {
                    object : PlatformPaths {
                        override val verbDatabaseFile = "$directory/verbs.db"
                        override val userDatabaseFile = "$directory/user.db"
                        override val dataStoreFile = "$directory/app_settings.preferences_pb"
                        override val firstStepsFile = "$directory/first_steps.preferences_pb"
                    }
                }
            }
        app =
            koinApplication {
                allowOverride(true)
                withTestPlatform()
                modules(appModules + paths)
            }
    }

    private fun tearDown() {
        owner.viewModelStore.clear()
        app.close()
        deleteTestDirectory(directory)
    }

    /** Runs [body] over a fresh graph, and closes it afterwards. */
    private fun navigationTest(body: ComposeUiTest.() -> Unit) {
        setUp()
        try {
            runComposeUiTest { body() }
        } finally {
            tearDown()
        }
    }

    /** System back, sent by the test; [backFellThrough] is set when no handler took it and it went to the system. */
    private val systemBack = DirectNavigationEventInput()
    private var backFellThrough = false
    private val backOwner =
        object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher =
                NavigationEventDispatcher(
                    object : OnBackCompletedFallback {
                        override fun onBackCompletedFallback() {
                            backFellThrough = true
                        }
                    },
                ).also { it.addInput(systemBack) }
        }

    private var layout by mutableStateOf(WindowLayout.Compact)
    private var navigator: ThreePaneScaffoldNavigator<String>? = null
    private var scope: CoroutineScope? = null

    /** Shows the app at [initial]; the test window is phone-wide, so [isMediumWidth] stands in for the window's width. */
    private fun ComposeUiTest.show(
        initial: WindowLayout = WindowLayout.Compact,
        isMediumWidth: Boolean = false,
        startVerbSlug: String? = null,
    ) {
        layout = initial
        setContent {
            KoinContext(app.koin) {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides owner,
                    LocalNavigationEventDispatcherOwner provides backOwner,
                ) {
                    VerbeClairTheme {
                        val verbsNavigator = rememberVerbsNavigator(layout)
                        navigator = verbsNavigator
                        scope = rememberCoroutineScope()
                        Box(windowSize(layout)) {
                            AppShell(layout = layout, navigator = verbsNavigator) { contentModifier ->
                                VerbsPanes(
                                    navigator = verbsNavigator,
                                    layout = layout,
                                    onTestClick = {},
                                    modifier = contentModifier,
                                    isMediumWidth = isMediumWidth,
                                    startVerbSlug = startVerbSlug,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /** Shows the whole app on a phone, where the test of a verb opens over the shell. */
    private fun ComposeUiTest.showRoot(layout: WindowLayout = WindowLayout.Compact) {
        setContent {
            KoinContext(app.koin) {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides owner,
                    LocalNavigationEventDispatcherOwner provides backOwner,
                ) {
                    VerbeClairTheme {
                        Box(windowSize(layout)) { AppHost(layout = layout) }
                    }
                }
            }
        }
    }

    private fun ComposeUiTest.assertSetupOf(infinitive: String) {
        waitForNode(hasText("Test: $infinitive"))
        onNodeWithTag(AppShellTestTags.BOTTOM_BAR).assertDoesNotExist()
        onNodeWithTag(AppShellTestTags.RAIL).assertDoesNotExist()
    }

    private fun ComposeUiTest.firstCellText(): String =
        onNodeWithTag(VerbListTestTags.GRID)
            .onChildren()
            .onFirst()
            .fetchSemanticsNode()
            .config
            .getOrNull(SemanticsProperties.Text)
            ?.joinToString()
            .orEmpty()

    @Test
    fun setupOpenedFromAScrolledListHasNoBarAndBackKeepsThePosition() =
        navigationTest {
            showRoot()
            waitForNode(hasTestTag(VerbListTestTags.GRID))
            onNodeWithTag(VerbListTestTags.GRID).performScrollToIndex(30)
            waitForIdle()
            val before = firstCellText()

            onAllNodes(hasContentDescription("Start a test")).onFirst().performClick()
            waitForNode(hasText("Test: ", substring = true))
            onNodeWithTag(AppShellTestTags.BOTTOM_BAR).assertDoesNotExist()
            pressSystemBack()

            waitForNode(hasTestTag(VerbListTestTags.GRID))
            onNodeWithTag(AppShellTestTags.BOTTOM_BAR).assertExists()
            assertThat(firstCellText()).isEqualTo(before)
        }

    @Test
    fun setupOpenedFromTheDetailsReturnsToThemWithTheSearchKept() =
        navigationTest {
            showRoot()
            openTerminerFromTheList()

            onNodeWithContentDescription("Start a test").performClick()
            assertSetupOf("terminer")
            onNodeWithContentDescription("Back").performClick()

            waitForNode(titleIs("terminer"))
            onNodeWithContentDescription("Back").performClick()
            waitForNode(listCell("terminer"))
            onNode(hasSetTextAction()).assertTextContains("terminer")
        }

    @Test
    fun testEtreOnTheFirstStepsCardOpensItsSetup() =
        navigationTest {
            showRoot()
            waitForNode(hasText("Test être"))

            onNodeWithText("Test être").performClick()

            assertSetupOf("être")
        }

    @Test
    fun setupOnAWideWindowHidesTheRailAndBackBringsItBack() =
        navigationTest {
            showRoot(WindowLayout.ListDetail)
            waitForNode(hasText("Test être"))
            onNodeWithTag(AppShellTestTags.RAIL).assertExists()

            onNodeWithText("Test être").performClick()
            assertSetupOf("être")
            pressSystemBack()

            waitForNode(hasTestTag(VerbListTestTags.GRID))
            onNodeWithTag(AppShellTestTags.RAIL).assertExists()
        }

    private fun ComposeUiTest.pressSystemBack() {
        runOnUiThread { systemBack.backCompleted() }
        waitForIdle()
    }

    private fun ComposeUiTest.waitForNode(matcher: SemanticsMatcher) =
        waitUntil(timeoutMillis = 30_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private val title = hasTestTag(VerbDetailsTestTags.TITLE)

    private fun titleIs(infinitive: String) = title and hasText(infinitive)

    private val listCell = { infinitive: String -> hasText(infinitive) and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID)) }

    /** Searches for [infinitive] and waits for its cell. */
    private fun ComposeUiTest.searchFor(infinitive: String) {
        waitForNode(hasSetTextAction())
        onNode(hasSetTextAction()).performTextInput(infinitive)
        waitForNode(listCell(infinitive))
    }

    private fun ComposeUiTest.openTerminerFromTheList() {
        searchFor("terminer")
        onNode(listCell("terminer")).performClick()
        waitForNode(titleIs("terminer"))
    }

    /** The app restarted itself from a verb (speech did not start): the new process opens that verb. */
    @Test
    fun aStartVerbIsOpenedOnceTheAppIsShownAndBackReturnsToTheList() =
        navigationTest {
            show(startVerbSlug = "terminer")
            waitForNode(titleIs("terminer"))

            onNodeWithContentDescription("Back").performClick()

            waitForNode(hasTestTag(VerbListTestTags.GRID))
            onNode(title).assertDoesNotExist()
        }

    @Test
    fun withoutAStartVerbTheListIsShown() =
        navigationTest {
            show()

            waitForNode(hasTestTag(VerbListTestTags.GRID))
            onNode(title).assertDoesNotExist()
        }

    @Test
    fun tappingACellOpensItsDetailsAndBackReturnsToTheList() =
        navigationTest {
            show()
            openTerminerFromTheList()

            onNodeWithContentDescription("Back").performClick()

            waitForNode(listCell("terminer"))
            onNode(title).assertDoesNotExist()
        }

    @Test
    fun theListKeepsItsScrollPositionWhenBackFromTheDetails() =
        navigationTest {
            show()
            waitForNode(hasTestTag(VerbListTestTags.GRID))
            onNodeWithTag(VerbListTestTags.GRID).performScrollToIndex(30)
            waitForIdle()
            val grid = onNodeWithTag(VerbListTestTags.GRID)
            val firstCell = grid.onChildren().onFirst()
            val label =
                firstCell
                    .fetchSemanticsNode()
                    .config
                    .getOrNull(SemanticsProperties.Text)
                    ?.firstOrNull()
                    ?.text
                    .orEmpty()
            firstCell.performClick()
            waitForNode(title)

            onNodeWithContentDescription("Back").performClick()

            waitForNode(hasTestTag(VerbListTestTags.GRID))
            onNodeWithTag(VerbListTestTags.GRID).onChildren().onFirst().assertTextContains(label, substring = true)
        }

    @Test
    fun theListKeepsItsSearchWhenBackFromTheDetails() =
        navigationTest {
            show()
            openTerminerFromTheList()

            onNodeWithContentDescription("Back").performClick()

            waitForNode(listCell("terminer"))
            onNode(hasSetTextAction()).assertTextContains("terminer")
        }

    @Test
    fun aSynonymOpensOnTopAndBackReturnsToThePreviousVerbThenTheList() =
        navigationTest {
            show()
            openTerminerFromTheList()

            onNodeWithText("finir").performClick()
            waitForNode(titleIs("finir"))
            onNodeWithContentDescription("Back").performClick()
            waitForNode(titleIs("terminer"))
            onNodeWithContentDescription("Back").performClick()

            waitForNode(listCell("terminer"))
        }

    @Test
    fun theBottomBarsVerbsReturnsToTheListFromDetailsAndSynonyms() =
        navigationTest {
            show()
            openTerminerFromTheList()
            onNodeWithText("finir").performClick()
            waitForNode(titleIs("finir"))

            onNodeWithText("Verbs").performClick()

            waitForNode(listCell("terminer"))
            onNode(title).assertDoesNotExist()
        }

    /** A synonym that was removed from the data: its screen has "Back to the list", which skips the verbs between. */
    @Test
    fun backToTheListFromAnUnavailableVerbSkipsTheHistory() =
        navigationTest {
            show()
            openTerminerFromTheList()
            runOnUiThread { scope?.launch { navigator?.navigateTo(ListDetailPaneScaffoldRole.Detail, "no-such-verb") } }
            waitForNode(hasText("Back to the list"))

            onNodeWithText("Back to the list").performClick()

            waitForNode(listCell("terminer"))
            onNode(title).assertDoesNotExist()
        }

    private val selected = SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)

    // Task 5.3, design D6: the open verb moves across a layout change, shown once, with one back to the list.

    @Test
    fun detailsOpenOnAPhoneBecomeTheSelectionWhenTheWindowBecomesListDetail() =
        navigationTest {
            show()
            openTerminerFromTheList()

            layout = WindowLayout.ListDetail

            waitForIdle()
            waitForNode(listCell("terminer") and selected)
            onAllNodes(titleIs("terminer")).assertCountEquals(1)
        }

    @Test
    fun aSelectionBecomesOpenDetailsWithOneBackToTheListWhenTheWindowNarrows() =
        navigationTest {
            show(WindowLayout.ListDetail)
            searchFor("terminer")
            onNode(listCell("terminer")).performClick()
            waitForNode(titleIs("terminer"))

            layout = WindowLayout.Compact

            waitForIdle()
            waitForNode(hasContentDescription("Back"))
            onAllNodes(titleIs("terminer")).assertCountEquals(1)
            onNodeWithContentDescription("Back").performClick()
            waitForNode(listCell("terminer"))
            onNode(title).assertDoesNotExist()

            // The selection moved to the route: widening again must not bring the verb back into the pane.
            layout = WindowLayout.ListDetail
            waitForIdle()
            waitForNode(listCell("terminer"))
            onAllNodes(listCell("terminer") and selected).assertCountEquals(0)
            onNode(title).assertDoesNotExist()
        }

    @Test
    fun aSynonymTappedInThePaneReplacesTheOpenVerb() =
        navigationTest {
            show(WindowLayout.ListDetail)
            searchFor("terminer")
            onNode(listCell("terminer")).performClick()
            waitForNode(titleIs("terminer"))

            // Android's test window is phone-wide, so the pane has no width to touch: use the click action.
            onNodeWithText("finir").performSemanticsAction(SemanticsActions.OnClick)

            waitForNode(titleIs("finir"))
            onAllNodes(titleIs("terminer")).assertCountEquals(0)
        }

    /** The synonym replaced terminer in the history too: on a phone, one back reaches the list. */
    @Test
    fun aSynonymTappedInThePaneLeavesOneVerbForAPhone() =
        navigationTest {
            show(WindowLayout.ListDetail)
            searchFor("terminer")
            onNode(listCell("terminer")).performClick()
            waitForNode(titleIs("terminer"))
            onNodeWithText("finir").performSemanticsAction(SemanticsActions.OnClick)
            waitForNode(titleIs("finir"))

            layout = WindowLayout.Compact
            waitForIdle()
            waitForNode(hasContentDescription("Back"))
            onNodeWithContentDescription("Back").performClick()

            waitForNode(listCell("terminer"))
            onNode(title).assertDoesNotExist()
        }

    // Two taps in the same frame in list–detail: both reach openVerb before either navigation has run. The second verb
    // stays open and the history keeps one verb, so a phone needs one back to reach the list.

    @Test
    fun twoQuickTapsInTheTopTenPanelLeaveOneVerbForAPhone() =
        navigationTest {
            show(WindowLayout.ListDetail)
            val panelVerb = { infinitive: String ->
                hasText(infinitive) and hasAnyAncestor(hasTestTag(VerbListTestTags.DETAIL_PANE))
            }

            tapBothInOneFrame(panelVerb("être"), panelVerb("avoir"))

            assertOneVerbForAPhone(open = "avoir", replaced = "être")
        }

    /** A verb is open, so the first tap's own "replace it" step is still running when the second tap starts. */
    @Test
    fun twoQuickTapsWhileAVerbIsOpenLeaveOneVerbForAPhone() =
        navigationTest {
            show(WindowLayout.ListDetail)
            // Both cells show the matched form "suis": "être suis" and "suivre suis".
            val etreCell = hasText("être suis") and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID))
            val suivreCell = hasText("suivre suis") and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID))
            waitForNode(hasSetTextAction())
            onNode(hasSetTextAction()).performTextInput("suis")
            waitForNode(etreCell)
            waitForNode(suivreCell)
            onNode(etreCell).performSemanticsAction(SemanticsActions.OnClick)
            waitForNode(titleIs("être"))

            tapBothInOneFrame(suivreCell, etreCell)

            assertOneVerbForAPhone(open = "être", replaced = "suivre")
        }

    /** Runs the click actions of [first] then [second] in one go on the UI thread, with no frame between them. */
    private fun ComposeUiTest.tapBothInOneFrame(first: SemanticsMatcher, second: SemanticsMatcher) {
        waitForNode(first)
        waitForNode(second)
        val tapFirst = onNode(first).fetchSemanticsNode().config[SemanticsActions.OnClick].action
        val tapSecond = onNode(second).fetchSemanticsNode().config[SemanticsActions.OnClick].action
        runOnUiThread {
            tapFirst?.invoke()
            tapSecond?.invoke()
        }
    }

    private fun ComposeUiTest.assertOneVerbForAPhone(open: String, replaced: String) {
        waitForNode(titleIs(open))
        waitForIdle()
        onAllNodes(titleIs(replaced)).assertCountEquals(0)

        layout = WindowLayout.Compact
        waitForIdle()
        waitForNode(hasContentDescription("Back"))
        onNodeWithContentDescription("Back").performClick()

        waitForNode(hasTestTag(VerbListTestTags.GRID))
        waitForIdle()
        onNode(title).assertDoesNotExist()
    }

    @Test
    fun aSynonymHistoryIsDroppedWhenTheVerbMovesIntoThePane() =
        navigationTest {
            show()
            openTerminerFromTheList()
            onNodeWithText("finir").performClick()
            waitForNode(titleIs("finir"))

            layout = WindowLayout.ListDetail

            waitForIdle()
            onAllNodes(titleIs("finir")).assertCountEquals(1)
            onAllNodes(titleIs("terminer")).assertCountEquals(0)
        }

    @Test
    fun theScrollPositionOfTheOpenVerbIsKeptWhenItMovesToThePane() =
        navigationTest {
            show()
            openTerminerFromTheList()
            onNodeWithTag(VerbDetailsTestTags.LIST).performScrollToIndex(3)
            waitForIdle()
            onNodeWithText("Synonyms").assertDoesNotExist()

            layout = WindowLayout.ListDetail

            waitForIdle()
            waitForNode(hasTestTag(VerbDetailsTestTags.LIST))
            onNodeWithText("Synonyms").assertDoesNotExist()
        }

    // Task 5.2, N-15: system back walks the history on a phone; in list–detail it clears the open verb on Medium width
    // only, and on Expanded width it is left to the system.

    @Test
    fun systemBackOnAPhoneGoesToThePreviousVerbThenTheList() =
        navigationTest {
            show()
            openTerminerFromTheList()
            onNodeWithText("finir").performClick()
            waitForNode(titleIs("finir"))

            pressSystemBack()
            waitForNode(titleIs("terminer"))
            pressSystemBack()

            waitForNode(listCell("terminer"))
            onNode(title).assertDoesNotExist()
            assertThat(backFellThrough).isFalse()
        }

    @Test
    fun systemBackClearsTheOpenVerbOnMediumWidth() =
        navigationTest {
            show(WindowLayout.ListDetail, isMediumWidth = true)
            openTerminerFromTheList()

            pressSystemBack()

            waitUntil(timeoutMillis = 30_000) { onAllNodes(title).fetchSemanticsNodes().isEmpty() }
            onAllNodes(listCell("terminer") and selected).assertCountEquals(0)
            assertThat(backFellThrough).isFalse()
        }

    @Test
    fun systemBackLeavesTheOpenVerbToTheSystemOnExpandedWidth() =
        navigationTest {
            show(WindowLayout.ListDetail, isMediumWidth = false)
            openTerminerFromTheList()

            pressSystemBack()

            onAllNodes(titleIs("terminer")).assertCountEquals(1)
            onAllNodes(listCell("terminer") and selected).assertCountEquals(1)
            assertThat(backFellThrough).isTrue()
        }
}
