package com.vamvisions.verbeclair.feature.verbtest.presentation

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VerbTestViewModelTest {
    private val catalog = FakeCatalog()
    private val scores = FakeScores()
    private lateinit var viewModel: VerbTestViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = VerbTestViewModel(catalog, scores)
        viewModel.onAction(VerbTestAction.OnOpen("terminer"))
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val state get() = viewModel.state.value

    private fun selected() = state.moods.flatMap { mood -> mood.tenses.filter { it.selected }.map { mood.code to it.code } }

    private fun expanded() = state.moods.filter { it.expanded }.map { it.code }

    @Test
    fun opensWithTheDefaultSelectionAndTheInfinitifAndIndicatifExpanded() {
        assertThat(state.infinitive).isEqualTo("terminer")
        assertThat(state.score).isNull()
        assertThat(selected()).containsExactly(VerbMoodCode.INDICATIF to VerbTenseCode.PRESENT)
        assertThat(expanded()).containsExactly(VerbMoodCode.INFINITIF, VerbMoodCode.INDICATIF)
    }

    @Test
    fun togglesMoodsTensesAndRows() {
        viewModel.onAction(VerbTestAction.OnToggleMood(VerbMoodCode.INDICATIF))
        assertThat(selected()).isEmpty()

        viewModel.onAction(VerbTestAction.OnToggleTense(VerbMoodCode.IMPERATIF, VerbTenseCode.PRESENT))
        viewModel.onAction(VerbTestAction.OnToggleExpanded(VerbMoodCode.INDICATIF))

        assertThat(selected()).containsExactly(VerbMoodCode.IMPERATIF to VerbTenseCode.PRESENT)
        assertThat(expanded()).containsExactly(VerbMoodCode.INFINITIF)
    }

    @Test
    fun aChangedScoreAndASecondOpenKeepWhatWasChosen() {
        viewModel.onAction(VerbTestAction.OnToggleMood(VerbMoodCode.IMPERATIF))
        viewModel.onAction(VerbTestAction.OnToggleExpanded(VerbMoodCode.IMPERATIF))

        scores.scores.value = mapOf("terminer" to 80)
        viewModel.onAction(VerbTestAction.OnOpen("terminer"))

        assertThat(state.score).isEqualTo(80)
        assertThat(selected())
            .containsExactly(
                VerbMoodCode.INDICATIF to VerbTenseCode.PRESENT,
                VerbMoodCode.IMPERATIF to VerbTenseCode.PRESENT,
            )
        assertThat(expanded())
            .containsExactly(VerbMoodCode.INFINITIF, VerbMoodCode.INDICATIF, VerbMoodCode.IMPERATIF)
    }

    @Test
    fun aClosedTestStartsAfresh() {
        viewModel.onAction(VerbTestAction.OnToggleMood(VerbMoodCode.IMPERATIF))

        viewModel.onAction(VerbTestAction.OnClose)
        assertThat(state).isEqualTo(VerbTestState())
        viewModel.onAction(VerbTestAction.OnOpen("terminer"))

        assertThat(selected()).containsExactly(VerbMoodCode.INDICATIF to VerbTenseCode.PRESENT)
    }

    @Test
    fun aVerbThatIsNotStoredShowsNoMoods() {
        catalog.verb.value = null

        assertThat(state.infinitive).isNull()
        assertThat(state.moods).isEmpty()
    }

    @Test
    fun aVerbThatCannotBeReadShowsNoMoods() {
        val failing = VerbTestViewModel(FakeCatalog(failure = IllegalStateException("unreadable")), scores)

        failing.onAction(VerbTestAction.OnOpen("terminer"))

        assertThat(failing.state.value).isEqualTo(VerbTestState(slug = "terminer"))
    }

    @Test
    fun aClosedTestStopsFollowingTheVerbAndItsScore() {
        viewModel.onAction(VerbTestAction.OnClose)

        scores.scores.value = mapOf("terminer" to 80)

        assertThat(state).isEqualTo(VerbTestState())
    }
}
