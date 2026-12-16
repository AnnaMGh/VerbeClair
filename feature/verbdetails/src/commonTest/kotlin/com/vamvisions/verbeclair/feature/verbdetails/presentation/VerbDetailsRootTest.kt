package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.data.verb.RoomVerbCatalog
import com.vamvisions.verbeclair.core.database.dataset.FormRecord
import com.vamvisions.verbeclair.core.database.dataset.MoodRecord
import com.vamvisions.verbeclair.core.database.dataset.SynonymRecord
import com.vamvisions.verbeclair.core.database.dataset.TenseRecord
import com.vamvisions.verbeclair.core.database.dataset.VerbDetailsRecord
import com.vamvisions.verbeclair.core.database.verb.VerbDatabase
import com.vamvisions.verbeclair.core.database.verb.toEntities
import com.vamvisions.verbeclair.core.designsystem.generated.resources.app_bar_back
import com.vamvisions.verbeclair.core.designsystem.generated.resources.favourite_add
import com.vamvisions.verbeclair.core.designsystem.generated.resources.test_start
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.favourite.FavouritesRepository
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker
import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.presentation.generated.resources.score_percent
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.feature.verbdetails.di.verbDetailsPresentationModule
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.Res
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_back_to_list
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.unavailable_title
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module
import kotlin.test.Test
import com.vamvisions.verbeclair.core.designsystem.generated.resources.Res as DsRes
import com.vamvisions.verbeclair.core.presentation.generated.resources.Res as CpRes

/** The real ViewModel and catalogue over an in-memory verb database (task 4.8). */
@OptIn(ExperimentalTestApi::class)
class VerbDetailsRootTest {
    private val database: VerbDatabase =
        inMemoryVerbDatabaseBuilder()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    private val catalog = RoomVerbCatalog(database)
    private val favourites = FakeFavouritesRepository()
    private val scores = FakeTestScoreRepository(mapOf("terminer" to 80))
    private val speaker = FakeFormSpeaker()
    private val events = mutableListOf<String>()

    /** Runs [body] on a screen over the seeded database, and closes the database afterwards. */
    private fun runRootTest(body: ComposeUiTest.() -> Unit) {
        runBlocking {
            database.verbDao().replace(
                listOf(
                    record("terminer", "to end", "termine", synonym = "finir").toEntities(),
                    record("finir", "to finish", "finis", synonym = null).toEntities(),
                ),
            )
        }
        try {
            runComposeUiTest { body() }
        } finally {
            database.close()
        }
    }

    private fun viewModel() = VerbDetailsViewModel(catalog, favourites, scores, speaker)

    private val restarts = mutableListOf<String>()

    /** [host] stands for what holds the screen: it can leave it out or give it another lifecycle. */
    private fun ComposeUiTest.show(
        viewModel: VerbDetailsViewModel,
        layout: WindowLayout = WindowLayout.Compact,
        onRestartApp: ((String) -> Unit)? = null,
        slug: () -> String = { "terminer" },
        host: @Composable (@Composable () -> Unit) -> Unit = { it() },
    ) {
        setContent {
            host {
                VerbeClairTheme {
                    VerbDetailsRoot(
                        slug = slug(),
                        onBackClick = { events += "back" },
                        onSynonymClick = { events += "synonym $it" },
                        onBackToListClick = { events += "list" },
                        onTestClick = { events += "test $it" },
                        onRestartApp = onRestartApp,
                        layout = layout,
                        viewModel = viewModel,
                        appLanguage = "en",
                    )
                }
            }
        }
    }

    private fun ComposeUiTest.waitForText(text: String) =
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun theStoredVerbIsShownWithItsScore() =
        runRootTest {
            show(viewModel())
            waitForText("to end")

            onNodeWithText("je termine").assertExists()
            onNodeWithText(string(CpRes.string.score_percent, 80)).assertExists()
        }

    @Test
    fun theListenButtonOfAFormSpeaksIt() =
        runRootTest {
            show(viewModel())
            waitForText("to end")

            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForIdle()

            assertThat(speaker.spoken).containsExactly("je termine")
        }

    @Test
    fun withoutAFrenchVoiceATapShowsTheSnackbarAndInstallOpensTheInstallation() =
        runRootTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            show(viewModel())
            waitForText("to end")

            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForText("No French voice installed")
            onNodeWithText("Install").performClick()
            waitForIdle()

            assertThat(speaker.spoken).isEmpty()
            assertThat(speaker.installs).isEqualTo(1)
        }

    @Test
    fun whereNoVoiceCanBeInstalledTheSnackbarHasNoInstallAction() =
        runRootTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            speaker.canInstallVoice = false
            show(viewModel())
            waitForText("to end")

            onNodeWithContentDescription("Listen: je termine").performClick()

            waitForText("No French voice is installed on this device")
            onAllNodes(hasText("Install")).assertCountEquals(0)
        }

    @Test
    fun aTapThatTurnsOutToHaveNoFrenchVoiceShowsTheSnackbar() =
        runRootTest {
            show(viewModel())
            waitForText("to end")
            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForIdle()

            runOnIdle {
                speaker.availability.value = SpeechAvailability.NoFrenchVoice
                speaker.onNoFrenchVoice()
            }

            waitForText("No French voice installed")
        }

    @Test
    fun theNoVoiceSnackbarGoesAwayOnceAVoiceIsAvailable() =
        runRootTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            show(viewModel())
            waitForText("to end")
            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForText("No French voice installed")

            mainClock.autoAdvance = false
            speaker.availability.value = SpeechAvailability.Available
            mainClock.advanceTimeBy(1_500)

            onAllNodes(hasText("No French voice installed")).assertCountEquals(0)
        }

    @Test
    fun tapsMadeBeforeLeavingLeaveNoSnackbarsBehindOnceAVoiceIsInstalled() =
        runRootTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            lateinit var owner: TestLifecycleOwner
            show(viewModel()) { screen ->
                owner = remember { TestLifecycleOwner() }
                CompositionLocalProvider(LocalLifecycleOwner provides owner, content = screen)
            }
            waitForText("to end")
            repeat(3) {
                onNodeWithContentDescription("Listen: je termine").performClick()
                waitForIdle()
            }
            waitForText("No French voice installed")

            runOnIdle { owner.lifecycle.currentState = Lifecycle.State.CREATED }
            waitForIdle()
            runOnIdle { owner.lifecycle.currentState = Lifecycle.State.RESUMED }
            waitForIdle()
            mainClock.autoAdvance = false
            speaker.availability.value = SpeechAvailability.Available
            mainClock.advanceTimeBy(1_500)

            onAllNodes(hasText("No French voice installed")).assertCountEquals(0)
        }

    @Test
    fun aSnackbarCutShortByLeavingIsShownAgainOnTheNextTap() =
        runRootTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            lateinit var owner: TestLifecycleOwner
            show(viewModel()) { screen ->
                owner = remember { TestLifecycleOwner() }
                CompositionLocalProvider(LocalLifecycleOwner provides owner, content = screen)
            }
            waitForText("to end")
            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForText("No French voice installed")

            runOnIdle { owner.lifecycle.currentState = Lifecycle.State.CREATED }
            waitForIdle()
            runOnIdle { owner.lifecycle.currentState = Lifecycle.State.RESUMED }
            waitForIdle()
            onAllNodes(hasText("No French voice installed")).assertCountEquals(0)

            onNodeWithContentDescription("Listen: je termine").performClick()

            waitForText("No French voice installed")
        }

    @Test
    fun aFailedEngineShowsRestartAndRestartCallsTheHostWithTheVerb() =
        runRootTest {
            speaker.availability.value = SpeechAvailability.Unavailable
            show(viewModel(), onRestartApp = { restarts += it })
            waitForText("to end")

            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForText("Speech isn’t working. Restart the app and try again.")
            onNodeWithText("Restart").performClick()
            waitForIdle()

            assertThat(restarts).containsExactly("terminer")
        }

    @Test
    fun restartReopensTheVerbOpenedWhileTheSnackbarWasShowing() =
        runRootTest {
            speaker.availability.value = SpeechAvailability.Unavailable
            var slug by mutableStateOf("terminer")
            show(viewModel(), onRestartApp = { restarts += it }, slug = { slug })
            waitForText("to end")
            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForText("Speech isn’t working. Restart the app and try again.")

            slug = "finir"
            waitForText("to finish")
            onNodeWithText("Restart").performClick()
            waitForIdle()

            assertThat(restarts).containsExactly("finir")
        }

    @Test
    fun withoutARestartTheFailedEngineSnackbarHasNoAction() =
        runRootTest {
            speaker.availability.value = SpeechAvailability.Unavailable
            show(viewModel())
            waitForText("to end")

            onNodeWithContentDescription("Listen: je termine").performClick()

            waitForText("Speech isn’t working. Restart the app and try again.")
            onAllNodes(hasText("Restart")).assertCountEquals(0)
        }

    @Test
    fun aFailedEngineSnackbarCutShortByLeavingIsShownAgainOnTheNextTap() =
        runRootTest {
            val message = "Speech isn’t working. Restart the app and try again."
            speaker.availability.value = SpeechAvailability.Unavailable
            lateinit var owner: TestLifecycleOwner
            show(viewModel()) { screen ->
                owner = remember { TestLifecycleOwner() }
                CompositionLocalProvider(LocalLifecycleOwner provides owner, content = screen)
            }
            waitForText("to end")
            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForText(message)

            runOnIdle { owner.lifecycle.currentState = Lifecycle.State.CREATED }
            waitForIdle()
            runOnIdle { owner.lifecycle.currentState = Lifecycle.State.RESUMED }
            waitForIdle()
            onAllNodes(hasText(message)).assertCountEquals(0)

            onNodeWithContentDescription("Listen: je termine").performClick()

            waitForText(message)
        }

    @Test
    fun showingTheScreenLooksAtTheVoicesAgain() =
        runRootTest {
            show(viewModel())
            waitForText("to end")

            assertThat(speaker.refreshes).isEqualTo(1)
        }

    @Test
    fun theListenButtonSaysThePronunciationHint() =
        runRootTest {
            runBlocking {
                database.verbDao().replace(
                    listOf(record("terminer", "to end", "termine", synonym = null, hint = "je termin").toEntities()),
                )
            }
            show(viewModel())
            waitForText("to end")

            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForIdle()

            assertThat(speaker.spoken).containsExactly("je termin")
        }

    @Test
    fun leavingTheScreenStopsTheVoice() =
        runRootTest {
            var shown by mutableStateOf(true)
            show(viewModel()) { screen -> if (shown) screen() }
            waitForText("to end")
            assertThat(speaker.stops).isEqualTo(0)

            shown = false
            waitForIdle()

            assertThat(speaker.stops).isEqualTo(1)
        }

    @Test
    fun theAppGoingToTheBackgroundStopsTheVoice() =
        runRootTest {
            lateinit var owner: TestLifecycleOwner
            show(viewModel()) { screen ->
                owner = remember { TestLifecycleOwner() }
                CompositionLocalProvider(LocalLifecycleOwner provides owner, content = screen)
            }
            waitForText("to end")
            assertThat(speaker.stops).isEqualTo(0)

            runOnIdle { owner.lifecycle.currentState = Lifecycle.State.CREATED }
            waitForIdle()

            assertThat(speaker.stops).isEqualTo(1)
        }

    @Test
    fun aPauseAloneDoesNotStopTheVoice() =
        runRootTest {
            lateinit var owner: TestLifecycleOwner
            show(viewModel()) { screen ->
                owner = remember { TestLifecycleOwner() }
                CompositionLocalProvider(LocalLifecycleOwner provides owner, content = screen)
            }
            waitForText("to end")

            runOnIdle { owner.lifecycle.currentState = Lifecycle.State.STARTED }
            waitForIdle()

            assertThat(speaker.stops).isEqualTo(0)
        }

    private class TestLifecycleOwner : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.RESUMED }
    }

    @Test
    fun theListenButtonSpeaksInPhoneLandscape() = assertListenSpeaksIn(WindowLayout.PhoneLandscape)

    @Test
    fun theListenButtonSpeaksInTheTabletPane() = assertListenSpeaksIn(WindowLayout.ListDetail)

    private fun assertListenSpeaksIn(layout: WindowLayout) =
        runRootTest {
            show(viewModel(), layout)
            waitForText("to end")

            onNodeWithContentDescription("Listen: je termine").performClick()
            waitForIdle()

            assertThat(speaker.spoken).containsExactly("je termine")
        }

    @Test
    fun aSynonymTapReachesTheCallback() =
        runRootTest {
            show(viewModel())
            waitForText("to end")

            onNodeWithText("finir").performClick()
            waitForIdle()

            assertThat(events).containsExactly("synonym finir")
        }

    @Test
    fun theTestTapReachesTheCallbackWithTheSlug() =
        runRootTest {
            show(viewModel())
            waitForText("to end")

            onNodeWithContentDescription(string(DsRes.string.test_start)).performClick()
            waitForIdle()

            assertThat(events).containsExactly("test terminer")
        }

    @Test
    fun theBackTapReachesTheCallback() =
        runRootTest {
            show(viewModel())
            waitForText("to end")

            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).performClick()
            waitForIdle()

            assertThat(events).containsExactly("back")
        }

    @Test
    fun aVerbDeletedWhileOpenShowsTheUnavailableState() =
        runRootTest {
            show(viewModel())
            waitForText("to end")

            runBlocking { database.verbDao().deleteVerbs(listOf("terminer")) }

            waitForText(string(Res.string.unavailable_title))
            onNodeWithText(string(Res.string.unavailable_back_to_list)).performClick()
            assertThat(events).containsExactly("list")
        }

    @Test
    fun aFailedFavouriteChangeShowsTheSnackbarAndKeepsTheStar() =
        runRootTest {
            favourites.failing = true
            show(viewModel())
            waitForText("to end")

            onNodeWithContentDescription(string(DsRes.string.favourite_add)).performClick()

            waitForText("Couldn’t update favourites. Try again.")
            onNodeWithContentDescription(string(DsRes.string.favourite_add)).assertExists()
        }

    /** D3: one ViewModel per slug, so the tablet pane follows a new selection. */
    @Test
    fun anotherSlugGetsItsOwnViewModelFromKoin() =
        runRootTest {
            var slug by mutableStateOf("terminer")
            val data =
                module {
                    single<VerbCatalog> { catalog }
                    single<FavouritesRepository> { favourites }
                    single<TestScoreRepository> { scores }
                    single<FormSpeaker> { speaker }
                }
            setContent {
                KoinApplication(configuration = koinConfiguration { modules(data, verbDetailsPresentationModule) }) {
                    VerbeClairTheme {
                        VerbDetailsRoot(
                            slug = slug,
                            onBackClick = {},
                            onSynonymClick = {},
                            onBackToListClick = {},
                            onTestClick = {},
                            layout = WindowLayout.ListDetail,
                        )
                    }
                }
            }
            waitForText("to end")

            slug = "finir"

            waitForText("to finish")
            onAllNodes(hasText("to end")).assertCountEquals(0)
            onAllNodes(hasContentDescription(string(DsRes.string.app_bar_back))).assertCountEquals(0)
        }

    @Test
    fun thePreviousVerbIsHiddenUntilTheViewModelFollowsTheNewSlug() =
        runRootTest {
            // finir is never read, so the ViewModel keeps terminer's state after the slug changes.
            val stalled =
                object : VerbCatalog by catalog {
                    override fun observeVerb(slug: String): Flow<VerbDetails?> =
                        if (slug == "finir") flow { awaitCancellation() } else catalog.observeVerb(slug)
                }
            val viewModel = VerbDetailsViewModel(stalled, favourites, scores, speaker)
            var slug by mutableStateOf("terminer")
            setContent {
                VerbeClairTheme {
                    VerbDetailsRoot(
                        slug = slug,
                        onBackClick = {},
                        onSynonymClick = {},
                        onBackToListClick = {},
                        onTestClick = {},
                        layout = WindowLayout.Compact,
                        viewModel = viewModel,
                        appLanguage = "en",
                    )
                }
            }
            waitForText("to end")

            slug = "finir"
            waitForIdle()

            onAllNodes(hasText("to end")).assertCountEquals(0)
            onAllNodes(hasText(string(Res.string.unavailable_title))).assertCountEquals(0)
        }

    private fun record(
        slug: String,
        translation: String,
        spelling: String,
        synonym: String?,
        hint: String? = null,
    ) = VerbDetailsRecord(
        slug = slug,
        name = slug,
        group = "I",
        reflexive = false,
        auxiliary = "AVOIR",
        frequency = 42.0,
        updatedAt = "2026-10-08T09:26:22Z",
        language = "en",
        definition = null,
        translation = translation,
        synonyms = listOfNotNull(synonym).map { SynonymRecord(it, it) },
        mood =
            listOf(
                MoodRecord(
                    "INDICATIF",
                    "Indicatif",
                    listOf(
                        TenseRecord(
                            "PRESENT",
                            "Présent",
                            listOf(
                                FormRecord(
                                    person = "FIRST_SINGULAR",
                                    conjugation = listOf(spelling),
                                    root = null,
                                    suffix = null,
                                    auxiliary = null,
                                    semiAuxiliary = null,
                                    infinitivePreposition = null,
                                    reflexivePronoun = null,
                                    conjunction = null,
                                    preposition = null,
                                    pronoun = listOf("je"),
                                    spokenText = hint,
                                ),
                            ),
                        ),
                    ),
                ),
            ),
    )
}
