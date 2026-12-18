package com.vamvisions.verbeclair.core.domain.verbtest

import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode

/** A tense of a test: a tense code alone exists in several moods. */
data class TenseId(val mood: VerbMoodCode, val tense: VerbTenseCode)

/** A mood a test of the verb can include, with its testable tenses in data order. */
data class OfferedMood(
    val code: VerbMoodCode,
    val name: String,
    val tenses: List<OfferedTense>,
) {

    val tenseIds: Set<TenseId> get() = tenses.mapTo(mutableSetOf()) { TenseId(code, it.code) }
}

data class OfferedTense(val code: VerbTenseCode, val name: String)

private val defaultTenses =
    setOf(
        TenseId(VerbMoodCode.INDICATIF, VerbTenseCode.PRESENT),
        TenseId(VerbMoodCode.INDICATIF, VerbTenseCode.PASSE_COMPOSE),
        TenseId(VerbMoodCode.INDICATIF, VerbTenseCode.IMPARFAIT),
        TenseId(VerbMoodCode.INDICATIF, VerbTenseCode.FUTUR_SIMPLE),
        TenseId(VerbMoodCode.CONDITIONNEL, VerbTenseCode.PRESENT),
        TenseId(VerbMoodCode.SUBJONCTIF, VerbTenseCode.PRESENT),
    )

/** The moods of the verb in D-3 order. Infinitif présent is never offered, and a mood left with no tense neither. */
fun offeredMoods(verb: VerbDetails): List<OfferedMood> =
    verb.moods
        .sortedBy { it.code }
        .map { mood ->
            val tenses =
                mood.tenses
                    .filterNot { mood.code == VerbMoodCode.INFINITIF && it.code == VerbTenseCode.PRESENT }
                    .map { OfferedTense(it.code, it.name) }
            OfferedMood(mood.code, mood.name, tenses)
        }.filter { it.tenses.isNotEmpty() }

/** The selection of a first test (TS-3): the default tenses the verb has. */
fun defaultSelection(moods: List<OfferedMood>): Set<TenseId> =
    moods.flatMapTo(mutableSetOf()) { it.tenseIds }.intersect(defaultTenses)

/** A mood is on while one of its tenses is selected: toggling an on mood clears it, an off one selects it all. */
fun toggleMood(selection: Set<TenseId>, mood: OfferedMood): Set<TenseId> {
    val tenses = mood.tenseIds
    return if (selection.any { it in tenses }) selection - tenses else selection + tenses
}

fun toggleTense(selection: Set<TenseId>, tense: TenseId): Set<TenseId> =
    if (tense in selection) selection - tense else selection + tense
