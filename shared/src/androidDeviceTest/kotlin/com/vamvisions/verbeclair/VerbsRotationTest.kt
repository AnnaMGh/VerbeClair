package com.vamvisions.verbeclair

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.StateRestorationTester
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import assertk.assertThat
import assertk.assertions.isBetween
import com.vamvisions.verbeclair.core.data.di.PlatformPaths
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.di.appModules
import com.vamvisions.verbeclair.di.createTestDirectory
import com.vamvisions.verbeclair.di.deleteTestDirectory
import com.vamvisions.verbeclair.di.withTestPlatform
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsTestTags
import com.vamvisions.verbeclair.feature.verblist.presentation.VerbListTestTags
import org.koin.compose.KoinContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test

/**
 * Rotating a phone recreates the activity: the composition is rebuilt from saved state while the ViewModels survive,
 * and the layout switches between the phone layouts (task 5.3). A `pixel_6` never enters list–detail, so this covers
 * keeping the open verb and its scroll position through recreation, not the move between layouts (see
 * [VerbsNavigationTest]). Android only, because `StateRestorationTester` is not implemented on iOS.
 */
@OptIn(ExperimentalTestApi::class)
class VerbsRotationTest {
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

    private val title = hasTestTag(VerbDetailsTestTags.TITLE) and hasText("terminer")

    private fun rotationTest(
        initialLayout: WindowLayout = WindowLayout.Compact,
        body: AndroidComposeUiTest<ComponentActivity>.(StateRestorationTester, (WindowLayout) -> Unit) -> Unit,
    ) {
        setUp()
        try {
            runAndroidComposeUiTest<ComponentActivity> {
                val restoration = StateRestorationTester(this)
                var layout by mutableStateOf(initialLayout)
                restoration.setContent {
                    KoinContext(app.koin) {
                        CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                            VerbeClairTheme { Box(windowSize(layout)) { AppShell(layout = layout) } }
                        }
                    }
                }
                body(restoration) { layout = it }
            }
        } finally {
            tearDown()
        }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.waitForNode(matcher: SemanticsMatcher) =
        waitUntil(timeoutMillis = 30_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun AndroidComposeUiTest<ComponentActivity>.openTerminer() {
        waitForNode(hasSetTextAction())
        onNode(hasSetTextAction()).performTextInput("terminer")
        val cell = hasText("terminer") and hasAnyAncestor(hasTestTag(VerbListTestTags.GRID))
        waitForNode(cell)
        onNode(cell).performClick()
        waitForNode(title)
    }

    @Test
    fun rotatingKeepsTheOpenVerbAndItsScrollPosition() =
        rotationTest { restoration, _ ->
            openTerminer()
            onNodeWithTag(VerbDetailsTestTags.LIST).performScrollToIndex(3)
            waitForIdle()
            onNodeWithText("Synonyms").assertDoesNotExist()

            restoration.emulateSaveAndRestore()
            waitForIdle()

            // Scrolled past the header, the verb is named by the app bar.
            val appBarTitle = hasText("terminer") and hasAnyAncestor(hasTestTag(VerbDetailsTestTags.APP_BAR))
            waitForNode(appBarTitle)
            onAllNodes(appBarTitle).assertCountEquals(1)
            onNodeWithText("Synonyms").assertDoesNotExist()
        }

    @Test
    fun rotatingToLandscapeKeepsTheOpenVerbAndBackReachesTheList() =
        rotationTest { restoration, setLayout ->
            openTerminer()

            restoration.emulateSaveAndRestore()
            setLayout(WindowLayout.PhoneLandscape)
            waitForIdle()

            waitForNode(title)
            onAllNodes(title).assertCountEquals(1)
            onNode(hasContentDescription("Back")).performClick()
            waitForNode(hasTestTag(VerbListTestTags.GRID))
        }

    @Test
    fun systemBackFromTheDetailsReachesTheList() =
        rotationTest { _, _ ->
            openTerminer()

            runOnUiThread { activity!!.onBackPressedDispatcher.onBackPressed() }

            waitForNode(hasTestTag(VerbListTestTags.GRID))
            onAllNodes(title).assertCountEquals(0)
        }

    /**
     * Portrait has the header in the list and one column, landscape has two columns and no header, so an item index
     * means another tense after the turn. The tense at the top must stay at the top of the recreated list.
     */
    @Test
    fun rotatingToLandscapeKeepsTheTenseThatWasAtTheTop() =
        rotationTest { restoration, setLayout ->
            openTerminer()
            onNodeWithTag(VerbDetailsTestTags.LIST).performScrollToIndex(7)
            waitForIdle()
            val tenseAtTheTop = topmostTenseCardTag()

            restoration.emulateSaveAndRestore()
            setLayout(WindowLayout.PhoneLandscape)
            waitForIdle()

            waitForNode(hasTestTag(tenseAtTheTop))
            val list = onNodeWithTag(VerbDetailsTestTags.LIST).fetchSemanticsNode().boundsInRoot
            val card = onNodeWithTag(tenseAtTheTop).fetchSemanticsNode().boundsInRoot
            // Inside the first line of the list: the tense is where the user was reading, not further down.
            assertThat(card.top - list.top).isBetween(-1f, 1f)
        }

    /** The tag of the tense card that starts nearest to the top of the list without being above it. */
    private fun AndroidComposeUiTest<ComponentActivity>.topmostTenseCardTag(): String {
        val list = onNodeWithTag(VerbDetailsTestTags.LIST).fetchSemanticsNode().boundsInRoot
        return onAllNodes(hasTestTagStartingWith("verbDetails.tense."))
            .fetchSemanticsNodes()
            .filter { it.boundsInRoot.top >= list.top - 1f }
            .minBy { it.boundsInRoot.top }
            .config[SemanticsProperties.TestTag]
    }

    private fun hasTestTagStartingWith(prefix: String) =
        SemanticsMatcher("has a test tag starting with $prefix") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true
        }

    /**
     * A phone never enters list–detail, so the layout is set to it here: the selection lives in `:shared`'s saved
     * state, and the recreated pane must show the same verb with its cell selected.
     */
    @Test
    fun recreatingTheTabletLayoutKeepsTheSelectedVerb() =
        rotationTest(WindowLayout.ListDetail) { restoration, _ ->
            openTerminer()
            val selectedCell =
                hasText("terminer") and
                    hasAnyAncestor(hasTestTag(VerbListTestTags.GRID)) and
                    SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)
            waitForNode(selectedCell)

            restoration.emulateSaveAndRestore()
            waitForIdle()

            waitForNode(title)
            onAllNodes(title).assertCountEquals(1)
            waitForNode(selectedCell)
        }
}
