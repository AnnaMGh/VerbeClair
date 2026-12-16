package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vamvisions.verbeclair.core.domain.favourite.FavouritesRepository
import com.vamvisions.verbeclair.core.domain.result.onFailure
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker
import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Screen 2 (design D3). It shows the verb it was last told to open ([VerbDetailsAction.OnOpenVerb]), so one ViewModel
 * serves the pane whatever verb is selected. The verb, its star and its last score are observed, so the screen
 * follows every change without being reopened (SY-11).
 */
class VerbDetailsViewModel(
    catalog: VerbCatalog,
    private val favourites: FavouritesRepository,
    scores: TestScoreRepository,
    private val speaker: FormSpeaker,
) : ViewModel() {

    private val _events = Channel<VerbDetailsEvent>(Channel.BUFFERED)
    val events: Flow<VerbDetailsEvent> = _events.receiveAsFlow()

    /** Whether a no-French-voice message was sent and is not gone yet: further taps must not queue more of them. */
    private val noFrenchVoiceMessagePending = MutableStateFlow(false)

    /** The same for the "speech isn't working" message. */
    private val speechUnavailableMessagePending = MutableStateFlow(false)

    private val openSlug = MutableStateFlow<String?>(null)

    /** Built from the three observed sources of the open verb, so nothing is read until the screen collects it. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<VerbDetailsState> =
        openSlug
            .filterNotNull()
            .distinctUntilChanged()
            .flatMapLatest { slug ->
                combine(
                    observeContent(catalog, slug),
                    favourites.observeSlugs().map { slug in it }.distinctUntilChanged(),
                    scores.observeScores(setOf(slug)).map { it[slug] }.distinctUntilChanged(),
                    speaker.availability,
                ) { content, isFavourite, score, availability ->
                    VerbDetailsState(content, isFavourite, score, slug, availability)
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), VerbDetailsState())

    private fun observeContent(catalog: VerbCatalog, slug: String): Flow<VerbDetailsContent> =
        catalog
            .observeVerb(slug)
            .map { verb ->
                if (verb == null) VerbDetailsContent.Unavailable else VerbDetailsContent.Loaded(verb.toUi())
            }.catch { emit(VerbDetailsContent.Unavailable) }

    fun onAction(action: VerbDetailsAction) {
        when (action) {
            is VerbDetailsAction.OnOpenVerb -> openVerb(action.slug)
            VerbDetailsAction.OnToggleFavourite -> toggleFavourite()
            is VerbDetailsAction.OnListen -> listen(action.spokenText)
            VerbDetailsAction.OnStop -> speaker.stop()
            VerbDetailsAction.OnResume -> speaker.refreshAvailability()
            VerbDetailsAction.OnInstallVoice -> speaker.installVoice()
            VerbDetailsAction.OnNoFrenchVoiceMessageGone -> noFrenchVoiceMessagePending.value = false
            VerbDetailsAction.OnSpeechUnavailableMessageGone -> speechUnavailableMessagePending.value = false
        }
    }

    /** Says the form, or tells why it cannot be said (X-08). A tap on an engine that failed looks at it again. */
    private fun listen(spokenText: String) {
        when (speaker.availability.value) {
            SpeechAvailability.Available -> {
                speaker.speak(spokenText, onNoFrenchVoice = ::tellThereIsNoFrenchVoice)
            }

            SpeechAvailability.NoFrenchVoice -> {
                tellThereIsNoFrenchVoice()
            }

            SpeechAvailability.Unavailable -> {
                speaker.refreshAvailability()
                if (speechUnavailableMessagePending.compareAndSet(expect = false, update = true)) {
                    _events.trySend(VerbDetailsEvent.SpeechUnavailable)
                }
            }
        }
    }

    private fun tellThereIsNoFrenchVoice() {
        if (noFrenchVoiceMessagePending.compareAndSet(expect = false, update = true)) {
            _events.trySend(VerbDetailsEvent.NoFrenchVoice(canInstall = speaker.canInstallVoice))
        }
    }

    override fun onCleared() {
        speaker.stop()
    }

    /** Opening another verb silences the previous one's form (D-13). */
    private fun openVerb(slug: String) {
        val previous = openSlug.value
        if (previous != null && previous != slug) speaker.stop()
        openSlug.value = slug
    }

    private fun toggleFavourite() {
        val slug = openSlug.value ?: return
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
