package com.vamvisions.verbeclair.core.domain.verb

import androidx.paging.PagingData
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
     * stored. A read failure ends the flow with its exception, for the collector to handle once.
     */
    fun observeVerb(slug: String): Flow<VerbDetails?>

    /** The subset of [slugs] that exist in the local verb database. */
    fun existingSlugs(slugs: Set<String>): Flow<Set<String>>
}
