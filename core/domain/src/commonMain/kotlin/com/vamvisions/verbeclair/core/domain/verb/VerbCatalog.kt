package com.vamvisions.verbeclair.core.domain.verb

import androidx.paging.PagingData
import com.vamvisions.verbeclair.core.domain.result.DataError
import com.vamvisions.verbeclair.core.domain.result.Result
import kotlinx.coroutines.flow.Flow

/** The local, offline verb catalogue (verb-data). */
interface VerbCatalog {
    /** The list for [query], page by page, each verb at most once. */
    fun pagedList(query: ListQuery): Flow<PagingData<VerbListItem>>

    /** True while the local verb database holds no verb (L-10). */
    fun isEmpty(): Flow<Boolean>

    /** The [limit] most frequent verbs that are not reflexive, most frequent first (OB-1). */
    suspend fun topVerbs(limit: Int): List<VerbListItem>

    /**
     * The verb [slug] with its full conjugation, again after every change of it; null while it is not
     * stored. A read failure is the last value.
     */
    fun observeVerb(slug: String): Flow<Result<VerbDetails?, DataError.Local>>

    /** The subset of [slugs] that exist in the local verb database. */
    fun existingSlugs(slugs: Set<String>): Flow<Set<String>>
}
