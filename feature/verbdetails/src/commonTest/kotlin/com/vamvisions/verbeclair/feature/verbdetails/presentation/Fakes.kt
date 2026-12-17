package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.paging.PagingData
import com.vamvisions.verbeclair.core.domain.favourite.FavouritesRepository
import com.vamvisions.verbeclair.core.domain.result.DataError
import com.vamvisions.verbeclair.core.domain.result.EmptyResult
import com.vamvisions.verbeclair.core.domain.result.Result
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker
import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability
import com.vamvisions.verbeclair.core.domain.verb.ListQuery
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbListItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

/** Only reads one verb. Nothing is emitted until [emit] or [fail] is called, like a database that is still reading. */
class FakeDetailsCatalog : VerbCatalog {
    private val reads = MutableStateFlow<Read?>(null)
    val observed = mutableListOf<String>()

    /** The database now holds [verb], or no verb when it is null. */
    fun emit(verb: VerbDetails?) {
        reads.value = Read.Verb(verb)
    }

    /** Reading the database now throws. */
    fun fail() {
        reads.value = Read.Failure
    }

    override fun observeVerb(slug: String): Flow<VerbDetails?> {
        observed += slug
        return reads.filterNotNull().map { read ->
            when (read) {
                is Read.Verb -> read.verb
                Read.Failure -> error("The database could not be read")
            }
        }
    }

    private sealed interface Read {
        data class Verb(val verb: VerbDetails?) : Read

        data object Failure : Read
    }

    override fun pagedList(query: ListQuery): Flow<PagingData<VerbListItem>> = emptyFlow()

    override fun isEmpty(): Flow<Boolean> = emptyFlow()

    override suspend fun topVerbs(limit: Int): List<VerbListItem> = emptyList()

    override fun existingSlugs(slugs: Set<String>): Flow<Set<String>> = emptyFlow()
}

/** Favourites in memory; with `failing = true` every change fails like a full disk and stores nothing. */
class FakeFavouritesRepository(initial: Set<String> = emptySet(), var failing: Boolean = false) : FavouritesRepository {
    val slugs = MutableStateFlow(initial)

    override fun observeSlugs(): Flow<Set<String>> = slugs

    override fun observeCount(): Flow<Int> = slugs.map { it.size }

    override suspend fun add(slug: String): EmptyResult<DataError.Local> = change { it + slug }

    override suspend fun remove(slug: String): EmptyResult<DataError.Local> = change { it - slug }

    private fun change(transform: (Set<String>) -> Set<String>): EmptyResult<DataError.Local> {
        if (failing) return Result.Error(DataError.Local.DISK_FULL)
        slugs.value = transform(slugs.value)
        return Result.Success(Unit)
    }
}

class FakeTestScoreRepository(initial: Map<String, Int> = emptyMap()) : TestScoreRepository {
    val scores = MutableStateFlow(initial)

    override fun observeScores(slugs: Set<String>): Flow<Map<String, Int>> = scores.map { all -> all.filterKeys { it in slugs } }

    override fun observeHasAnyAttempt(): Flow<Boolean> = scores.map { it.isNotEmpty() }
}

class FakeFormSpeaker : FormSpeaker {
    val spoken = mutableListOf<String>()

    override val availability = MutableStateFlow(SpeechAvailability.Available)

    override var canInstallVoice = true

    var refreshes = 0
        private set

    var installs = 0
        private set

    /** What the next look at the device finds; null leaves [availability] as it is. */
    var availabilityAfterRefresh: SpeechAvailability? = null

    override fun refreshAvailability() {
        refreshes++
        availabilityAfterRefresh?.let { availability.value = it }
    }

    override fun installVoice() {
        installs++
    }

    var stops = 0
        private set

    /** What the last [speak] wants called if the device turns out to have no French voice. */
    var onNoFrenchVoice: () -> Unit = {}
        private set

    override fun speak(text: String, onNoFrenchVoice: () -> Unit) {
        spoken += text
        this.onNoFrenchVoice = onNoFrenchVoice
    }

    override fun stop() {
        stops++
    }
}
