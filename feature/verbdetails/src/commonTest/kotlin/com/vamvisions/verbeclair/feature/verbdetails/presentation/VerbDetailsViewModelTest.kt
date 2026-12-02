package com.vamvisions.verbeclair.feature.verbdetails.presentation

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.vamvisions.verbeclair.core.designsystem.component.ConjugationPart
import com.vamvisions.verbeclair.core.designsystem.component.ConjugationPartKind
import com.vamvisions.verbeclair.core.domain.result.DataError
import com.vamvisions.verbeclair.core.domain.result.Result
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.presentation.verb.verbMetaLabels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    private fun viewModel() = VerbDetailsViewModel("terminer", catalog, favourites, scores)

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

            catalog.verb.value = Result.Success(PreviewData.terminer)

            val verb = viewModel.loaded()
            assertThat(verb.infinitive).isEqualTo("terminer")
            assertThat(verb).isEqualTo(PreviewData.terminer.toUi())
            val je =
                verb.moods
                    .first { it.code == "INDICATIF" }
                    .tenses
                    .first()
                    .rows
                    .first()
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

            catalog.verb.value = Result.Success(PreviewData.terminer)

            val verb = viewModel.loaded()
            assertThat(verb.meta).hasSize(4)
            assertThat(verb.meta.map { it.key })
                .isEqualTo(verbMetaLabels(VerbGroup.I, Auxiliary.AVOIR, false, 42.0).map { it.key })
            assertThat(verb.synonyms).hasSize(2)
            assertThat(verb.synonyms).isEqualTo(PreviewData.terminer.synonyms)
        }

    @Test
    fun anAbsentVerbIsUnavailable() =
        runViewModelTest {
            val viewModel = viewModel()

            catalog.verb.value = Result.Success(null)

            assertThat(viewModel.state.value.content).isEqualTo(VerbDetailsContent.Unavailable)
        }

    @Test
    fun aVerbDeletedWhileOpenBecomesUnavailable() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.verb.value = Result.Success(PreviewData.terminer)

            catalog.verb.value = Result.Success(null)

            assertThat(viewModel.state.value.content).isEqualTo(VerbDetailsContent.Unavailable)
        }

    @Test
    fun aReadFailureIsUnavailable() =
        runViewModelTest {
            val viewModel = viewModel()

            catalog.verb.value = Result.Error(DataError.Local.UNKNOWN)

            assertThat(viewModel.state.value.content).isEqualTo(VerbDetailsContent.Unavailable)
        }

    @Test
    fun changedVerbDataIsShown() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.verb.value = Result.Success(PreviewData.terminer)

            catalog.verb.value = Result.Success(PreviewData.terminer.copy(translation = "to finish"))

            assertThat(viewModel.loaded().translation).isEqualTo("to finish")
        }

    @Test
    fun theFavouriteButtonAddsAndRemovesTheVerb() =
        runViewModelTest {
            val viewModel = viewModel()
            catalog.verb.value = Result.Success(PreviewData.terminer)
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
            catalog.verb.value = Result.Success(PreviewData.terminer)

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
            catalog.verb.value = Result.Success(PreviewData.terminer)
            assertThat(viewModel.state.value.score).isNull()

            scores.scores.value = mapOf("terminer" to 80, "aller" to 10)

            assertThat(viewModel.state.value.score).isEqualTo(80)
        }

    @Test
    fun theTestButtonAsksForTheTestSetupOfThisVerb() =
        runViewModelTest {
            val viewModel = viewModel()

            viewModel.events.test {
                viewModel.onAction(VerbDetailsAction.OnTestClick)

                assertThat(awaitItem()).isEqualTo(VerbDetailsEvent.OpenTestSetup("terminer"))
            }
        }
}
