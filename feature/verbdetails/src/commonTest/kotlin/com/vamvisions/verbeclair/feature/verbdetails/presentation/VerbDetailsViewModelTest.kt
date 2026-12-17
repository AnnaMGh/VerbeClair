package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.vamvisions.verbeclair.core.designsystem.component.ConjugationPart
import com.vamvisions.verbeclair.core.designsystem.component.ConjugationPartKind
import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.presentation.verb.verbMetaLabels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VerbDetailsViewModelTest {
    private val catalog = FakeDetailsCatalog()
    private val favourites = FakeFavouritesRepository()
    private val scores = FakeTestScoreRepository()
    private val speaker = FakeFormSpeaker()

    /** Runs [body] with the ViewModel's main dispatcher replaced. */
    private fun runViewModelTest(body: suspend TestScope.() -> Unit) =
        runTest {
            Dispatchers.setMain(UnconfinedTestDispatcher())
            body()
        }

    // Fully qualified: importing it is reported as a non-AssertK assertion, and the teardown rule needs it.
    @kotlin.test.AfterTest
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    /** The state is only built while it is collected, so the tests collect it like the screen does. */
    private fun TestScope.viewModel(): VerbDetailsViewModel {
        val viewModel = VerbDetailsViewModel(catalog, favourites, scores, speaker)
        viewModel.onAction(VerbDetailsAction.OnOpenVerb("terminer"))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        return viewModel
    }

    private fun VerbDetailsViewModel.loaded() = (state.value.content as VerbDetailsContent.Loaded).verb

    @Test
    fun itIsLoadingUntilTheVerbIsRead() =
        runViewModelTest {
            val viewModel = viewModel()

            assertThat(viewModel.state.value.content).isEqualTo(VerbDetailsContent.Loading)
            assertThat(catalog.observed).containsExactly("terminer")
        }

    @Test
    fun aStoredVerbIsShownWithItsForms() =
        runViewModelTest {
            val viewModel = viewModel()

            catalog.emit(PreviewData.terminer)

            val verb = viewModel.loaded()
            assertThat(verb.infinitive).isEqualTo("terminer")
            assertThat(verb).isEqualTo(PreviewData.terminer.toUi())
            val je =
                verb.moods
                    .first { it.code == VerbMoodCode.INDICATIF }
                    .tenses
                    .first()
                    .rows
                    .first()
                    .parts
            assertThat(je).containsExactly(
                ConjugationPart("je ", ConjugationPartKind.Context),
                ConjugationPart("termin", ConjugationPartKind.Stem),
                ConjugationPart("e", ConjugationPartKind.Ending),
            )
        }

    @Test
    fun theMetaLineAndTheSynonymsAreTheVerbsOwn() =
        runViewModelTest {
            val viewModel = viewModel()

            catalog.emit(PreviewData.terminer)

            val verb = viewModel.loaded()
            assertThat(verb.meta).hasSize(4)
            assertThat(verb.meta.map { it.key })
                .isEqualTo(verbMetaLabels(VerbGroup.I, Auxiliary.AVOIR, false, 42.0).map { it.key })
            assertThat(verb.synonyms).hasSize(2)
            assertThat(verb.synonyms).isEqualTo(PreviewData.terminer.synonyms)
        }

    @Test
    fun theMoodsKeepTheApiOrder() =
        runViewModelTest {
            val viewModel = viewModel()

            // Not alphabetical, so a sorted list would differ.
            catalog.emit(PreviewData.aller)

            assertThat(viewModel.loaded().moods.map { it.code }).containsExactly(
                VerbMoodCode.INFINITIF,
                VerbMoodCode.INDICATIF,
                VerbMoodCode.PARTICIPE,
            )
        }

    @Test
    fun theDefinitionIsTheVerbsDefinition() =
        runViewModelTest {
            val viewModel = viewModel()

            catalog.emit(PreviewData.terminer)

            assertThat(viewModel.loaded().definition).isEqualTo("to end; to finish; to terminate")
        }

    @Test
    fun anAbsentVerbIsUnavailable() =
        runViewModelTest {
            val viewModel = viewModel()

            catalog.emit(null)

            assertThat(viewModel.state.value.content).isEqualTo(VerbDetailsContent.Unavailable)
        }

    @Test
    fun aVerbDeletedWhileOpenBecomesUnavailable() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)

            catalog.emit(null)

            assertThat(viewModel.state.value.content).isEqualTo(VerbDetailsContent.Unavailable)
        }

    @Test
    fun aReadFailureIsUnavailable() =
        runViewModelTest {
            val viewModel = viewModel()

            catalog.fail()

            assertThat(viewModel.state.value.content).isEqualTo(VerbDetailsContent.Unavailable)
        }

    @Test
    fun changedVerbDataIsShown() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)

            catalog.emit(PreviewData.terminer.copy(translation = "to finish"))

            assertThat(viewModel.loaded().translation).isEqualTo("to finish")
        }

    @Test
    fun theFavouriteButtonAddsAndRemovesTheVerb() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)
            assertThat(viewModel.state.value.isFavourite).isFalse()

            viewModel.onAction(VerbDetailsAction.OnToggleFavourite)

            assertThat(favourites.slugs.value).isEqualTo(setOf("terminer"))
            assertThat(viewModel.state.value.isFavourite).isTrue()

            viewModel.onAction(VerbDetailsAction.OnToggleFavourite)

            assertThat(favourites.slugs.value).isEqualTo(emptySet())
            assertThat(viewModel.state.value.isFavourite).isFalse()
        }

    @Test
    fun aFailedFavouriteChangeKeepsTheStarAndSendsAnEvent() =
        runViewModelTest {
            favourites.failing = true
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)

            viewModel.events.test {
                viewModel.onAction(VerbDetailsAction.OnToggleFavourite)

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.FavouriteUpdateFailed)
            }
            assertThat(viewModel.state.value.isFavourite).isFalse()
        }

    @Test
    fun theScoreFollowsTheLastTest() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)
            assertThat(viewModel.state.value.score).isNull()

            scores.scores.value = mapOf("terminer" to 80, "aller" to 10)

            assertThat(viewModel.state.value.score).isEqualTo(80)
        }

    @Test
    fun itIsLoadingUntilItIsToldWhichVerbToOpen() =
        runViewModelTest {
            val viewModel = VerbDetailsViewModel(catalog, favourites, scores, speaker)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

            assertThat(viewModel.state.value).isEqualTo(VerbDetailsState())
            assertThat(catalog.observed).isEmpty()
        }

    @Test
    fun anotherVerbReplacesTheOpenOneAndItsStarAndScore() =
        runViewModelTest {
            favourites.slugs.value = setOf("finir")
            scores.scores.value = mapOf("terminer" to 80, "finir" to 55)
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)

            viewModel.onAction(VerbDetailsAction.OnOpenVerb("finir"))

            assertThat(catalog.observed).containsExactly("terminer", "finir")
            assertThat(viewModel.state.value.slug).isEqualTo("finir")
            assertThat(viewModel.state.value.isFavourite).isTrue()
            assertThat(viewModel.state.value.score).isEqualTo(55)
        }

    @Test
    fun theFavouriteButtonActsOnTheVerbOpenedLast() =
        runViewModelTest {
            val viewModel = viewModel()
            viewModel.onAction(VerbDetailsAction.OnOpenVerb("finir"))

            viewModel.onAction(VerbDetailsAction.OnToggleFavourite)

            assertThat(favourites.slugs.value).isEqualTo(setOf("finir"))
        }

    @Test
    fun everyRowCarriesWhatTheVoiceSaysForIt() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)

            val present =
                viewModel
                    .loaded()
                    .moods
                    .first { it.code == VerbMoodCode.INDICATIF }
                    .tenses
                    .first()

            assertThat(present.rows[2].spokenText).isEqualTo("il termine")
        }

    @Test
    fun listeningSpeaksTheTappedForm() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.onAction(VerbDetailsAction.OnListen("je termine"))

            assertThat(speaker.spoken).containsExactly("je termine")
        }

    @Test
    fun anotherFormIsSpokenAfterTheFirst() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.onAction(VerbDetailsAction.OnListen("je termine"))
            viewModel.onAction(VerbDetailsAction.OnListen("tu termines"))

            assertThat(speaker.spoken).containsExactly("je termine", "tu termines")
        }

    @Test
    fun tappingTheSameFormAgainSpeaksItAgain() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.onAction(VerbDetailsAction.OnListen("je termine"))
            viewModel.onAction(VerbDetailsAction.OnListen("je termine"))

            assertThat(speaker.spoken).containsExactly("je termine", "je termine")
        }

    @Test
    fun openingAnotherVerbStopsTheVoice() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.onAction(VerbDetailsAction.OnOpenVerb("finir"))

            assertThat(speaker.stops).isEqualTo(1)
        }

    @Test
    fun openingTheSameVerbAgainDoesNotStopTheVoice() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.onAction(VerbDetailsAction.OnOpenVerb("terminer"))

            assertThat(speaker.stops).isEqualTo(0)
        }

    @Test
    fun leavingTheScreenStopsTheVoice() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.onAction(VerbDetailsAction.OnStop)

            assertThat(speaker.stops).isEqualTo(1)
        }

    @Test
    fun theSpeechAvailabilityIsPartOfTheState() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)
            assertThat(viewModel.state.value.speechAvailability).isEqualTo(SpeechAvailability.Available)

            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            assertThat(viewModel.state.value.speechAvailability).isEqualTo(SpeechAvailability.NoFrenchVoice)

            speaker.availability.value = SpeechAvailability.Unavailable
            assertThat(viewModel.state.value.speechAvailability).isEqualTo(SpeechAvailability.Unavailable)
        }

    @Test
    fun aVoiceInstalledMeanwhileEnablesTheIconsOnResume() =
        runViewModelTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            val viewModel = viewModel()
            catalog.emit(PreviewData.terminer)
            assertThat(viewModel.state.value.speechAvailability).isEqualTo(SpeechAvailability.NoFrenchVoice)
            speaker.availabilityAfterRefresh = SpeechAvailability.Available

            viewModel.onAction(VerbDetailsAction.OnResume)

            assertThat(viewModel.state.value.speechAvailability).isEqualTo(SpeechAvailability.Available)
            assertThat(speaker.refreshes).isEqualTo(1)
        }

    @Test
    fun listeningWithoutAFrenchVoiceSpeaksNothingAndOffersTheInstallation() =
        runViewModelTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            val viewModel = viewModel()

            viewModel.events.test {
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.NoFrenchVoice(canInstall = true))
            }
            assertThat(speaker.spoken).isEmpty()
        }

    @Test
    fun whereNoVoiceCanBeInstalledTheEventSaysSo() =
        runViewModelTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            speaker.canInstallVoice = false
            val viewModel = viewModel()

            viewModel.events.test {
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.NoFrenchVoice(canInstall = false))
            }
        }

    @Test
    fun severalTapsWithoutAFrenchVoiceSendOneMessage() =
        runViewModelTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            val viewModel = viewModel()

            viewModel.events.test {
                repeat(3) { viewModel.onAction(VerbDetailsAction.OnListen("je termine")) }

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.NoFrenchVoice(canInstall = true))
                expectNoEvents()
            }
        }

    @Test
    fun onceTheMessageIsGoneTheNextTapSendsItAgain() =
        runViewModelTest {
            speaker.availability.value = SpeechAvailability.NoFrenchVoice
            val viewModel = viewModel()

            viewModel.events.test {
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))
                awaitItem()
                viewModel.onAction(VerbDetailsAction.OnNoFrenchVoiceMessageGone)
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.NoFrenchVoice(canInstall = true))
            }
        }

    @Test
    fun aTapThatTurnsOutToHaveNoFrenchVoiceSendsTheMessage() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.events.test {
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))
                expectNoEvents()

                speaker.availability.value = SpeechAvailability.NoFrenchVoice
                speaker.onNoFrenchVoice()

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.NoFrenchVoice(canInstall = true))
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))
                expectNoEvents()
            }
        }

    @Test
    fun listeningWithAnEngineThatFailedTellsSoAndLooksAtTheEngineAgain() =
        runViewModelTest {
            speaker.availability.value = SpeechAvailability.Unavailable
            val viewModel = viewModel()

            viewModel.events.test {
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.SpeechUnavailable)
            }
            assertThat(speaker.spoken).isEmpty()
            assertThat(speaker.refreshes).isEqualTo(1)
        }

    @Test
    fun severalTapsWithAnEngineThatFailedSendOneMessage() =
        runViewModelTest {
            speaker.availability.value = SpeechAvailability.Unavailable
            val viewModel = viewModel()

            viewModel.events.test {
                repeat(3) { viewModel.onAction(VerbDetailsAction.OnListen("je termine")) }

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.SpeechUnavailable)
                expectNoEvents()
            }
            // Only the message is held back: every tap still looks at the engine again.
            assertThat(speaker.refreshes).isEqualTo(3)
        }

    @Test
    fun onceTheSpeechUnavailableMessageIsGoneTheNextTapSendsItAgain() =
        runViewModelTest {
            speaker.availability.value = SpeechAvailability.Unavailable
            val viewModel = viewModel()

            viewModel.events.test {
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))
                awaitItem()
                viewModel.onAction(VerbDetailsAction.OnSpeechUnavailableMessageGone)
                viewModel.onAction(VerbDetailsAction.OnListen("je termine"))

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.SpeechUnavailable)
            }
        }

    @Test
    fun theInstallActionOpensTheVoiceInstallation() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.onAction(VerbDetailsAction.OnInstallVoice)

            assertThat(speaker.installs).isEqualTo(1)
        }

    @Test
    fun clearingTheViewModelStopsTheVoice() =
        runViewModelTest {
            val store = ViewModelStore()
            ViewModelProvider
                .create(store, viewModelFactory { initializer { viewModel() } })[VerbDetailsViewModel::class]

            store.clear()

            assertThat(speaker.stops).isEqualTo(1)
        }
}
