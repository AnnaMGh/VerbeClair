package com.vamvisions.verbeclair.feature.verblist.presentation

import androidx.paging.testing.asSnapshot
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.vamvisions.verbeclair.core.domain.favourite.FavouritesRepository
import com.vamvisions.verbeclair.core.domain.preferences.FirstStepsPreferences
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.AuxiliaryFilter
import com.vamvisions.verbeclair.core.domain.verb.GroupBy
import com.vamvisions.verbeclair.core.domain.verb.ListChoices
import com.vamvisions.verbeclair.core.domain.verb.ListFilters
import com.vamvisions.verbeclair.core.domain.verb.ListTab
import com.vamvisions.verbeclair.core.domain.verb.SortOrder
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.domain.verb.VerbListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VerbListViewModelTest {
    private val catalog = FakeVerbCatalog(listOf(ARRIVER, ALLER))
    private val favourites = FakeFavouritesRepository()
    private val scores = FakeTestScoreRepository(mapOf("aller" to 92))
    private val preferences = FakeListPreferences()
    private val sync = FakeDataSyncTrigger()
    private val firstSteps = FakeFirstStepsPreferences()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** The initial loads start when the state is collected, so the tests collect it as the screen does. */
    private fun TestScope.viewModel(
        favouritesRepository: FavouritesRepository = favourites,
        scoreRepository: TestScoreRepository = scores,
        firstStepsPreferences: FirstStepsPreferences = firstSteps,
    ): VerbListViewModel {
        val viewModel =
            VerbListViewModel(catalog, favouritesRepository, scoreRepository, preferences, sync, firstStepsPreferences)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        return viewModel
    }

    /** Collects the rows as the screen does, so the list query runs. */
    private fun TestScope.collectRows(viewModel: VerbListViewModel) {
        backgroundScope.launch { viewModel.verbs.collect {} }
    }

    @Test
    fun typingWithinTheDebounceRunsOneQuery() =
        runTest {
            val viewModel = viewModel()
            collectRows(viewModel)
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnQueryChange("s"))
            advanceTimeBy(100)
            viewModel.onAction(VerbListAction.OnQueryChange("su"))
            advanceTimeBy(100)
            viewModel.onAction(VerbListAction.OnQueryChange("sui"))
            advanceTimeBy(299)
            assertThat(catalog.queries.map { it.search }).isEqualTo(listOf(""))

            advanceTimeBy(2)
            assertThat(catalog.queries.map { it.search }).isEqualTo(listOf("", "sui"))
        }

    @Test
    fun theListIsNotQueriedBeforeTheStoredChoicesAreRead() =
        runTest {
            val stored = ListChoices(sort = SortOrder.MOST_FREQUENT, groupBy = GroupBy.REFLEXIVE)
            preferences.storedChoices.value = stored
            preferences.loaded.value = false
            val viewModel = viewModel()
            collectRows(viewModel)
            advanceUntilIdle()
            assertThat(catalog.queries).isEmpty()

            preferences.loaded.value = true
            advanceUntilIdle()

            assertThat(catalog.queries.map { it.choices }).isEqualTo(listOf(stored))
        }

    @Test
    fun theSyncingFlagFollowsTheSync() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()
            assertThat(viewModel.state.value.isSyncing).isFalse()

            sync.syncing.value = true
            advanceUntilIdle()

            assertThat(viewModel.state.value.isSyncing).isTrue()
        }

    @Test
    fun clearingTheSearchAppliesAtOnce() =
        runTest {
            val viewModel = viewModel()
            collectRows(viewModel)
            advanceUntilIdle()
            viewModel.onAction(VerbListAction.OnQueryChange("sui"))
            advanceTimeBy(400)
            assertThat(catalog.queries.map { it.search }).isEqualTo(listOf("", "sui"))

            viewModel.onAction(VerbListAction.OnQueryChange(""))
            advanceTimeBy(1)
            runCurrent()

            assertThat(catalog.queries.map { it.search }).isEqualTo(listOf("", "sui", ""))
        }

    @Test
    fun aStarTapDoesNotReloadTheAllTab() =
        runTest {
            val viewModel = viewModel()
            collectRows(viewModel)
            advanceUntilIdle()
            val before = catalog.queries.size

            favourites.slugs.value = setOf("aller")
            advanceUntilIdle()

            assertThat(catalog.queries.size).isEqualTo(before)
            assertThat(catalog.queries.all { it.favouriteSlugs.isEmpty() }).isTrue()
        }

    @Test
    fun restoredFavouritesTabWaitsForTheFavourites() =
        runTest {
            val slowFavourites = FakeFavouritesRepository(setOf("aller"), loaded = false)
            preferences.storedTab.value = ListTab.FAVOURITES
            val viewModel = VerbListViewModel(catalog, slowFavourites, scores, preferences, sync, firstSteps)
            collectRows(viewModel)
            advanceUntilIdle()
            assertThat(catalog.queries).isEmpty()

            slowFavourites.loaded.value = true
            advanceUntilIdle()
            assertThat(catalog.queries.map { it.favouriteSlugs }).isEqualTo(listOf(setOf("aller")))
        }

    @Test
    fun allTabDoesNotWaitForTheFavourites() =
        runTest {
            val slowFavourites = FakeFavouritesRepository(setOf("aller"), loaded = false)
            val viewModel = VerbListViewModel(catalog, slowFavourites, scores, preferences, sync, firstSteps)
            collectRows(viewModel)
            advanceUntilIdle()

            assertThat(catalog.queries.map { it.tab }).isEqualTo(listOf(ListTab.ALL))
        }

    @Test
    fun activeChoicesAndBadgeFollowTheChoices() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnToggleAuxiliary(AuxiliaryFilter.ETRE))
            viewModel.onAction(VerbListAction.OnToggleReflexive(false))
            viewModel.onAction(VerbListAction.OnGroupBySelect(GroupBy.GROUP))
            viewModel.onAction(VerbListAction.OnSortSelect(SortOrder.MOST_FREQUENT))
            assertThat(viewModel.state.value.filterCount).isEqualTo(2)
            assertThat(viewModel.state.value.activeChoices).isEqualTo(
                listOf(
                    ActiveChoice.Auxiliary(AuxiliaryFilter.ETRE),
                    ActiveChoice.Reflexive(false),
                    ActiveChoice.Grouping(GroupBy.GROUP),
                    ActiveChoice.Sort(SortOrder.MOST_FREQUENT),
                ),
            )

            viewModel.onAction(VerbListAction.OnRemoveChoice(ActiveChoice.Auxiliary(AuxiliaryFilter.ETRE)))
            assertThat(viewModel.state.value.filterCount).isEqualTo(1)
            assertThat(viewModel.state.value.activeChoices.size).isEqualTo(3)

            viewModel.onAction(VerbListAction.OnRemoveChoice(ActiveChoice.Sort(SortOrder.MOST_FREQUENT)))
            assertThat(viewModel.state.value.choices.sort).isEqualTo(SortOrder.A_TO_Z)
        }

    @Test
    fun sheetOpensAndCloses() =
        runTest {
            val viewModel = viewModel()

            viewModel.onAction(VerbListAction.OnOpenSheet)
            assertThat(viewModel.state.value.isSheetOpen).isTrue()

            viewModel.onAction(VerbListAction.OnDismissSheet)
            assertThat(viewModel.state.value.isSheetOpen).isFalse()
        }

    @Test
    fun resetRestoresTheDefaults() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()
            viewModel.onAction(VerbListAction.OnToggleGroup(VerbGroup.I))
            viewModel.onAction(VerbListAction.OnGroupBySelect(GroupBy.AUXILIARY))
            viewModel.onAction(VerbListAction.OnSortSelect(SortOrder.Z_TO_A))

            viewModel.onAction(VerbListAction.OnReset)

            assertThat(viewModel.state.value.choices).isEqualTo(ListChoices.Default)
            assertThat(viewModel.state.value.activeChoices).isEmpty()
            advanceUntilIdle()
            assertThat(preferences.storedChoices.value).isEqualTo(ListChoices.Default)
        }

    @Test
    fun clearFiltersKeepsGroupingAndSort() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()
            viewModel.onAction(VerbListAction.OnQueryChange("xyz"))
            viewModel.onAction(VerbListAction.OnToggleGroup(VerbGroup.II))
            viewModel.onAction(VerbListAction.OnToggleReflexive(true))
            viewModel.onAction(VerbListAction.OnGroupBySelect(GroupBy.GROUP))
            viewModel.onAction(VerbListAction.OnSortSelect(SortOrder.Z_TO_A))

            viewModel.onAction(VerbListAction.OnClearFilters)

            val state = viewModel.state.value
            assertThat(state.query).isEqualTo("")
            assertThat(state.choices.filters).isEqualTo(ListFilters())
            assertThat(state.choices.groupBy).isEqualTo(GroupBy.GROUP)
            assertThat(state.choices.sort).isEqualTo(SortOrder.Z_TO_A)
        }

    @Test
    fun changingAChoiceKeepsTheSearchAndOnlyClearFiltersEmptiesIt() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()
            viewModel.onAction(VerbListAction.OnQueryChange("xyz"))

            viewModel.onAction(VerbListAction.OnToggleGroup(VerbGroup.II))
            viewModel.onAction(VerbListAction.OnGroupBySelect(GroupBy.GROUP))
            viewModel.onAction(VerbListAction.OnSortSelect(SortOrder.Z_TO_A))
            assertThat(viewModel.state.value.query).isEqualTo("xyz")

            viewModel.onAction(VerbListAction.OnClearFilters)
            assertThat(viewModel.state.value.query).isEqualTo("")
        }

    @Test
    fun tabAndChoicesAreRestoredButNotTheSearch() =
        runTest {
            val stored = ListChoices(sort = SortOrder.MOST_FREQUENT, groupBy = GroupBy.REFLEXIVE)
            preferences.storedChoices.value = stored
            preferences.storedTab.value = ListTab.FAVOURITES

            val viewModel = viewModel()
            collectRows(viewModel)
            advanceUntilIdle()

            viewModel.state.test {
                val state = awaitItem()
                assertThat(state.choices).isEqualTo(stored)
                assertThat(state.tab).isEqualTo(ListTab.FAVOURITES)
                assertThat(state.query).isEqualTo("")
            }
            // The first query already uses the restored choices.
            assertThat(catalog.queries.first().choices).isEqualTo(stored)
        }

    @Test
    fun changesAreWrittenToThePreferences() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnSortSelect(SortOrder.MOST_FREQUENT))
            viewModel.onAction(VerbListAction.OnTabSelect(ListTab.FAVOURITES))
            viewModel.onAction(VerbListAction.OnQueryChange("su"))
            advanceUntilIdle()

            assertThat(preferences.storedChoices.value.sort).isEqualTo(SortOrder.MOST_FREQUENT)
            assertThat(preferences.storedTab.value).isEqualTo(ListTab.FAVOURITES)
        }

    @Test
    fun togglingAFavouriteCallsTheRepository() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnToggleFavourite("aller"))
            advanceUntilIdle()
            assertThat(favourites.added).isEqualTo(listOf("aller"))
            assertThat(viewModel.state.value.favouritesCount).isEqualTo(1)

            viewModel.onAction(VerbListAction.OnToggleFavourite("aller"))
            advanceUntilIdle()
            assertThat(favourites.removed).isEqualTo(listOf("aller"))
            assertThat(viewModel.state.value.favouritesCount).isEqualTo(0)
        }

    @Test
    fun aFailedFavouriteChangeEmitsAnEventAndKeepsTheStar() =
        runTest {
            favourites.failing = true
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.events.test {
                viewModel.onAction(VerbListAction.OnToggleFavourite("aller"))

                assertThat(awaitItem()).isEqualTo(VerbListEvent.FavouriteUpdateFailed)
            }
            assertThat(viewModel.state.value.favouritesCount).isEqualTo(0)
        }

    @Test
    fun aFailedRemovalEmitsAnEventAndKeepsTheStarFilled() =
        runTest {
            favourites.slugs.value = setOf("aller")
            favourites.failing = true
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.events.test {
                viewModel.onAction(VerbListAction.OnToggleFavourite("aller"))

                assertThat(awaitItem()).isEqualTo(VerbListEvent.FavouriteUpdateFailed)
            }
            assertThat(viewModel.state.value.favouritesCount).isEqualTo(1)
        }

    @Test
    fun aSuccessfulFavouriteChangeEmitsNoEvent() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.events.test {
                viewModel.onAction(VerbListAction.OnToggleFavourite("aller"))
                advanceUntilIdle()

                expectNoEvents()
            }
        }

    @Test
    fun emptyDatabaseRequestsOneSync() =
        runTest {
            catalog.empty.value = true
            val viewModel = viewModel()
            advanceUntilIdle()
            assertThat(viewModel.state.value.isEmptyDatabase).isTrue()

            catalog.empty.value = false
            advanceUntilIdle()
            catalog.empty.value = true
            advanceUntilIdle()

            assertThat(sync.requests).isEqualTo(1)
        }

    @Test
    fun anExistingDatabaseFillsTheTopVerbsFromTheCatalog() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            assertThat(
                viewModel.state.value.topVerbs
                    .map { it.slug },
            ).isEqualTo(listOf("arriver", "aller"))
        }

    @Test
    fun topVerbsAreReadAgainWhenTheVerbsArriveAfterASync() =
        runTest {
            catalog.verbs = emptyList()
            catalog.empty.value = true
            val viewModel = viewModel()
            advanceUntilIdle()
            assertThat(viewModel.state.value.topVerbs).isEmpty()

            catalog.verbs = listOf(ARRIVER, ALLER)
            catalog.empty.value = false
            advanceUntilIdle()

            assertThat(
                viewModel.state.value.topVerbs
                    .map { it.slug },
            ).isEqualTo(listOf("arriver", "aller"))
        }

    @Test
    fun anExistingDatabaseRequestsNoSync() =
        runTest {
            catalog.empty.value = false
            val viewModel = viewModel()
            advanceUntilIdle()

            assertThat(viewModel.state.value.isEmptyDatabase).isFalse()
            assertThat(sync.requests).isEqualTo(0)
        }

    @Test
    fun scoresAreReadOnlyForTheRowsOfTheCurrentQuery() =
        runTest {
            val viewModel = viewModel()
            collectRows(viewModel)
            advanceUntilIdle()
            viewModel.verbs.asSnapshot()
            advanceUntilIdle()
            assertThat(scores.requested.last()).isEqualTo(setOf("arriver", "aller"))

            catalog.verbs = listOf(ALLER)
            viewModel.onAction(VerbListAction.OnQueryChange("all"))
            advanceTimeBy(400)
            viewModel.verbs.asSnapshot()
            advanceUntilIdle()

            assertThat(scores.requested.last()).isEqualTo(setOf("aller"))
        }

    @Test
    fun rowsCarryFavouritesScoresAndSectionHeaders() =
        runTest {
            favourites.slugs.value = setOf("aller")
            val viewModel = viewModel()
            advanceUntilIdle()
            viewModel.onAction(VerbListAction.OnGroupBySelect(GroupBy.GROUP))
            collectRows(viewModel)
            advanceUntilIdle()
            // Scores are read for the rows loaded so far, so they arrive just after the first page.
            viewModel.verbs.asSnapshot()
            advanceUntilIdle()

            val rows = viewModel.verbs.asSnapshot()

            assertThat(rows.map { it.key }).isEqualTo(listOf("section-group-I", "arriver", "section-group-III", "aller"))
            val aller = (rows.last() as VerbListRowUi.Verb).verb
            assertThat(aller.isFavourite).isTrue()
            assertThat(aller.score).isEqualTo(92)
        }

    @Test
    fun twoVerbsOfOneGroupShareASingleHeader() =
        runTest {
            catalog.verbs = listOf(ARRIVER, AIMER)
            val viewModel = viewModel()
            advanceUntilIdle()
            viewModel.onAction(VerbListAction.OnGroupBySelect(GroupBy.GROUP))
            collectRows(viewModel)
            advanceUntilIdle()

            val rows = viewModel.verbs.asSnapshot()

            assertThat(rows.map { it.key }).isEqualTo(listOf("section-group-I", "arriver", "aimer"))
        }

    private companion object {
        val ARRIVER = VerbListItem("arriver", "arriver", VerbGroup.I, false, Auxiliary.ETRE, 500.0)
        val ALLER = VerbListItem("aller", "aller", VerbGroup.III, false, Auxiliary.ETRE, 1_300.0)
        val AIMER = VerbListItem("aimer", "aimer", VerbGroup.I, false, Auxiliary.AVOIR, 900.0)
    }

    @Test
    fun firstStepsWaitForTheClosedFlagEvenWhenTheAttemptsHaveLoaded() =
        runTest {
            val slowFirstSteps = FakeFirstStepsPreferences(loaded = false)
            val viewModel = viewModel(firstStepsPreferences = slowFirstSteps)
            advanceUntilIdle()
            assertThat(viewModel.state.value.showFirstSteps).isFalse()

            slowFirstSteps.loaded.value = true
            advanceUntilIdle()
            assertThat(viewModel.state.value.showFirstSteps).isTrue()
        }

    @Test
    fun firstStepsWaitForTheAttemptsEvenWhenTheClosedFlagHasLoaded() =
        runTest {
            val slowScores = FakeTestScoreRepository(loaded = false)
            val viewModel = viewModel(scoreRepository = slowScores)
            advanceUntilIdle()
            assertThat(viewModel.state.value.showFirstSteps).isFalse()

            slowScores.loaded.value = true
            advanceUntilIdle()
            assertThat(viewModel.state.value.showFirstSteps).isTrue()
        }

    @Test
    fun freshInstallShowsTheFirstSteps() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            assertThat(viewModel.state.value.showFirstSteps).isTrue()
        }

    @Test
    fun searchingHidesTheFirstStepsAndClearingBringsThemBack() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnQueryChange("su"))
            assertThat(viewModel.state.value.showFirstSteps).isFalse()
            viewModel.onAction(VerbListAction.OnClearQuery)
            assertThat(viewModel.state.value.showFirstSteps).isTrue()
        }

    @Test
    fun aFilterHidesTheFirstSteps() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnToggleReflexive(false))
            assertThat(viewModel.state.value.showFirstSteps).isFalse()
        }

    @Test
    fun favouritesTabHidesTheFirstSteps() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnTabSelect(ListTab.FAVOURITES))
            assertThat(viewModel.state.value.showFirstSteps).isFalse()
        }

    @Test
    fun emptyDatabaseHidesTheFirstSteps() =
        runTest {
            catalog.empty.value = true
            val viewModel = viewModel()
            advanceUntilIdle()

            assertThat(viewModel.state.value.showFirstSteps).isFalse()
        }

    @Test
    fun aClosedCardStaysHidden() =
        runTest {
            val closed = FakeFirstStepsPreferences(closed = true)
            val viewModel = VerbListViewModel(catalog, favourites, scores, preferences, sync, closed)
            advanceUntilIdle()

            assertThat(viewModel.state.value.showFirstSteps).isFalse()
        }

    @Test
    fun theFirstAttemptHidesTheFirstSteps() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()
            assertThat(viewModel.state.value.showFirstSteps).isTrue()

            scores.hasAny.value = true
            assertThat(viewModel.state.value.showFirstSteps).isFalse()
        }

    @Test
    fun importedAttemptsHideTheFirstSteps() =
        runTest {
            val imported = FakeTestScoreRepository(hasAnyAttempt = true)
            val viewModel = VerbListViewModel(catalog, favourites, imported, preferences, sync, firstSteps)
            advanceUntilIdle()

            assertThat(viewModel.state.value.showFirstSteps).isFalse()
        }

    @Test
    fun groupingAndSortHideTheFirstStepsUntilTheirChipsAreRemoved() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnGroupBySelect(GroupBy.GROUP))
            assertThat(viewModel.state.value.showFirstSteps).isFalse()
            viewModel.onAction(VerbListAction.OnRemoveChoice(ActiveChoice.Grouping(GroupBy.GROUP)))
            assertThat(viewModel.state.value.showFirstSteps).isTrue()

            viewModel.onAction(VerbListAction.OnSortSelect(SortOrder.Z_TO_A))
            assertThat(viewModel.state.value.showFirstSteps).isFalse()
            viewModel.onAction(VerbListAction.OnReset)
            assertThat(viewModel.state.value.showFirstSteps).isTrue()
        }

    @Test
    fun closingTheCardStoresTheFlagAndHidesIt() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnFirstStepsClose)
            advanceUntilIdle()

            assertThat(firstSteps.storedClosed.value).isTrue()
            assertThat(viewModel.state.value.showFirstSteps).isFalse()
        }

    @Test
    fun mostCommonFirstSortsByFrequencyAndHidesTheCardUntilTheChipIsRemoved() =
        runTest {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onAction(VerbListAction.OnFirstStepsMostCommon)

            assertThat(viewModel.state.value.choices.sort).isEqualTo(SortOrder.MOST_FREQUENT)
            assertThat(viewModel.state.value.activeChoices).isEqualTo(listOf(ActiveChoice.Sort(SortOrder.MOST_FREQUENT)))
            assertThat(preferences.storedChoices.value.sort).isEqualTo(SortOrder.MOST_FREQUENT)
            assertThat(viewModel.state.value.showFirstSteps).isFalse()

            viewModel.onAction(VerbListAction.OnRemoveChoice(ActiveChoice.Sort(SortOrder.MOST_FREQUENT)))
            assertThat(viewModel.state.value.showFirstSteps).isTrue()
        }
}
