package com.vamvisions.verbeclair.feature.verbtest.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verbtest.OfferedMood
import com.vamvisions.verbeclair.core.domain.verbtest.OfferedTense
import com.vamvisions.verbeclair.core.domain.verbtest.TenseId
import com.vamvisions.verbeclair.core.domain.verbtest.defaultSelection
import com.vamvisions.verbeclair.core.domain.verbtest.offeredMoods
import com.vamvisions.verbeclair.core.domain.verbtest.toggleMood
import com.vamvisions.verbeclair.core.domain.verbtest.toggleTense
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val initiallyExpanded = setOf(VerbMoodCode.INFINITIF, VerbMoodCode.INDICATIF)

/** The test of one verb. It lives longer than the screen, so it is told when a test is opened and closed. */
class VerbTestViewModel(private val catalog: VerbCatalog, private val scores: TestScoreRepository) : ViewModel() {

    private val _state = MutableStateFlow(VerbTestState())
    val state: StateFlow<VerbTestState> = _state.asStateFlow()

    private var observation: Job? = null

    fun onAction(action: VerbTestAction) {
        when (action) {
            is VerbTestAction.OnOpen -> open(action.slug)
            VerbTestAction.OnClose -> close()
            is VerbTestAction.OnToggleMood -> toggle(action.mood)
            is VerbTestAction.OnToggleExpanded -> toggleExpanded(action.mood)
            is VerbTestAction.OnToggleTense -> select { toggleTense(it, TenseId(action.mood, action.tense)) }
        }
    }

    private fun open(slug: String) {
        if (slug == _state.value.slug) return
        close()
        _state.update { VerbTestState(slug = slug) }
        observation =
            viewModelScope.launch {
                combine(
                    // A verb that cannot be read leaves the screen empty, with back still working.
                    catalog.observeVerb(slug).catch { emit(null) },
                    scores.observeScores(setOf(slug)),
                ) { verb, allScores -> verb to allScores[slug] }
                    .collect { (verb, score) -> _state.update { it.with(verb, score) } }
            }
    }

    private fun close() {
        observation?.cancel()
        _state.update { VerbTestState() }
    }

    /** The state for [verb] as just read, keeping what was chosen. */
    private fun VerbTestState.with(verb: VerbDetails?, score: Int?): VerbTestState {
        val offered = verb?.let(::offeredMoods).orEmpty()
        val selection = if (moods.isEmpty()) defaultSelection(offered) else selection()
        val expanded = if (moods.isEmpty()) initiallyExpanded else moods.filter { it.expanded }.map { it.code }.toSet()
        return copy(
            infinitive = verb?.infinitive,
            score = score,
            moods = offered.map { it.toUi(selection, expanded = it.code in expanded) },
        )
    }

    private fun toggle(code: VerbMoodCode) {
        val mood = _state.value.moods.firstOrNull { it.code == code } ?: return
        select { toggleMood(it, mood.toOffered()) }
    }

    private fun select(change: (Set<TenseId>) -> Set<TenseId>) {
        _state.update { state ->
            val selection = change(state.selection())
            state.copy(
                moods =
                    state.moods.map { mood ->
                        mood.copy(
                            tenses = mood.tenses.map { it.copy(selected = TenseId(mood.code, it.code) in selection) },
                        )
                    },
            )
        }
    }

    private fun toggleExpanded(code: VerbMoodCode) {
        _state.update { state ->
            state.copy(moods = state.moods.map { if (it.code == code) it.copy(expanded = !it.expanded) else it })
        }
    }
}

private fun VerbTestState.selection(): Set<TenseId> =
    moods.flatMapTo(mutableSetOf()) { mood ->
        mood.tenses.filter { it.selected }.map { TenseId(mood.code, it.code) }
    }

private fun MoodUi.toOffered(): OfferedMood = OfferedMood(code, name, tenses.map { OfferedTense(it.code, it.name) })

private fun OfferedMood.toUi(selection: Set<TenseId>, expanded: Boolean): MoodUi =
    MoodUi(code, name, expanded, tenses.map { TenseUi(it.code, it.name, TenseId(code, it.code) in selection) })
