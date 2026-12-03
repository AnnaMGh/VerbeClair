package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vamvisions.verbeclair.core.domain.favourite.FavouritesRepository
import com.vamvisions.verbeclair.core.domain.result.Result
import com.vamvisions.verbeclair.core.domain.result.onFailure
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Screen 2 for the verb [slug] (design D3). The verb, its star and its last score are observed, so the screen
 * follows every change without being reopened (SY-11).
 */
class VerbDetailsViewModel(
    private val slug: String,
    catalog: VerbCatalog,
    private val favourites: FavouritesRepository,
    scores: TestScoreRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(VerbDetailsState())
    val state: StateFlow<VerbDetailsState> = _state.asStateFlow()

    private val _events = Channel<VerbDetailsEvent>(Channel.BUFFERED)
    val events: Flow<VerbDetailsEvent> = _events.receiveAsFlow()

    init {
        val content =
            catalog.observeVerb(slug).map { result ->
                val verb = (result as? Result.Success)?.data
                if (verb == null) VerbDetailsContent.Unavailable else VerbDetailsContent.Loaded(verb.toUi())
            }
        combine(
            content,
            favourites.observeSlugs().map { slug in it }.distinctUntilChanged(),
            scores.observeScores(setOf(slug)).map { it[slug] }.distinctUntilChanged(),
        ) { verb, isFavourite, score -> VerbDetailsState(verb, isFavourite, score) }
            .onEach { latest -> _state.update { latest } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: VerbDetailsAction) {
        when (action) {
            VerbDetailsAction.OnToggleFavourite -> toggleFavourite()
            VerbDetailsAction.OnTestClick -> openTestSetup()
        }
    }

    private fun toggleFavourite() {
        viewModelScope.launch {
            // The favourites flow re-emits on success, so the star updates by itself.
            val result = if (_state.value.isFavourite) favourites.remove(slug) else favourites.add(slug)
            result.onFailure { _events.send(VerbDetailsEvent.FavouriteUpdateFailed) }
        }
    }

    private fun openTestSetup() {
        viewModelScope.launch { _events.send(VerbDetailsEvent.OpenTestSetup(slug)) }
    }
}
