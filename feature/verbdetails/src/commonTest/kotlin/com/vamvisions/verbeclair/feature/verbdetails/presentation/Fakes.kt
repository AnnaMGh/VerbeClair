package com.vamvisions.verbeclair.feature.verbdetails.presentation

import androidx.paging.PagingData
import com.vamvisions.verbeclair.core.domain.favourite.FavouritesRepository
import com.vamvisions.verbeclair.core.domain.result.DataError
import com.vamvisions.verbeclair.core.domain.result.EmptyResult
import com.vamvisions.verbeclair.core.domain.result.Result
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.verb.ListQuery
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbListItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

/** Only reads one verb. Nothing is emitted until [verb] is set, like a database that is still reading. */
class FakeDetailsCatalog : VerbCatalog {
    val verb = MutableStateFlow<Result<VerbDetails?, DataError.Local>?>(null)
    val observed = mutableListOf<String>()

    override fun observeVerb(slug: String): Flow<Result<VerbDetails?, DataError.Local>> {
        observed += slug
        return verb.filterNotNull()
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
