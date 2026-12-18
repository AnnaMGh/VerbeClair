package com.vamvisions.verbeclair.feature.verbtest.presentation

import androidx.paging.PagingData
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.ListQuery
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.domain.verb.VerbListItem
import com.vamvisions.verbeclair.core.domain.verb.VerbMood
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTense
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

/** terminer with an infinitive mood, two indicative tenses and an imperative. */
internal val terminer =
    VerbDetails(
        slug = "terminer",
        infinitive = "terminer",
        group = VerbGroup.I,
        reflexive = false,
        auxiliary = Auxiliary.AVOIR,
        frequency = 1.0,
        updatedAt = "",
        language = "en",
        definition = null,
        translation = null,
        synonyms = emptyList(),
        moods =
            listOf(
                mood(VerbMoodCode.INFINITIF, "Infinitif", VerbTenseCode.PRESENT to "Présent", VerbTenseCode.PASSE to "Passé"),
                mood(VerbMoodCode.INDICATIF, "Indicatif", VerbTenseCode.PRESENT to "Présent", VerbTenseCode.PASSE_SIMPLE to "Passé simple"),
                mood(VerbMoodCode.IMPERATIF, "Impératif", VerbTenseCode.PRESENT to "Présent"),
            ),
    )

private fun mood(
    code: VerbMoodCode,
    name: String,
    vararg tenses: Pair<VerbTenseCode, String>,
) = VerbMood(code, name, tenses.map { VerbTense(it.first, it.second, emptyList()) })

internal class FakeCatalog(verb: VerbDetails? = terminer, private val failure: Throwable? = null) : VerbCatalog {
    val verb = MutableStateFlow(verb)

    override fun observeVerb(slug: String): Flow<VerbDetails?> =
        verb.map { stored ->
            failure?.let { throw it }
            stored?.takeIf { it.slug == slug }
        }

    override fun pagedList(query: ListQuery): Flow<PagingData<VerbListItem>> = emptyFlow()

    override fun isEmpty(): Flow<Boolean> = emptyFlow()

    override suspend fun topVerbs(limit: Int): List<VerbListItem> = emptyList()

    override fun existingSlugs(slugs: Set<String>): Flow<Set<String>> = emptyFlow()
}

internal class FakeScores(initial: Map<String, Int> = emptyMap()) : TestScoreRepository {
    val scores = MutableStateFlow(initial)

    override fun observeScores(slugs: Set<String>): Flow<Map<String, Int>> = scores.map { all -> all.filterKeys { it in slugs } }

    override fun observeHasAnyAttempt(): Flow<Boolean> = scores.map { it.isNotEmpty() }
}
