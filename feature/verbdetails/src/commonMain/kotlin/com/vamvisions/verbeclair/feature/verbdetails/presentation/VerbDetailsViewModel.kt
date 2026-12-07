package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vamvisions.verbeclair.core.domain.favourite.FavouritesRepository
import com.vamvisions.verbeclair.core.domain.result.onFailure
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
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

    private val _events = Channel<VerbDetailsEvent>(Channel.BUFFERED)
    val events: Flow<VerbDetailsEvent> = _events.receiveAsFlow()

    /** Built from the three observed sources, so nothing is read until the screen collects it. */
    val state: StateFlow<VerbDetailsState> =
        combine(
            observeContent(catalog),
            favourites.observeSlugs().map { slug in it }.distinctUntilChanged(),
            scores.observeScores(setOf(slug)).map { it[slug] }.distinctUntilChanged(),
        ) { content, isFavourite, score -> VerbDetailsState(content, isFavourite, score) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), VerbDetailsState())

    private fun observeContent(catalog: VerbCatalog): Flow<VerbDetailsContent> =
        catalog
            .observeVerb(slug)
            .map { verb ->
                if (verb == null) VerbDetailsContent.Unavailable else VerbDetailsContent.Loaded(verb.toUi())
            }.catch { emit(VerbDetailsContent.Unavailable) }

    fun onAction(action: VerbDetailsAction) {
        when (action) {
            VerbDetailsAction.OnToggleFavourite -> toggleFavourite()
        }
    }

    private fun toggleFavourite() {
        viewModelScope.launch {
            // The favourites flow re-emits on success, so the star updates by itself.
            val result = if (state.value.isFavourite) favourites.remove(slug) else favourites.add(slug)
            result.onFailure { _events.send(VerbDetailsEvent.FavouriteUpdateFailed) }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
