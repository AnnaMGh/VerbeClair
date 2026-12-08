package com.vamvisions.verbeclair.core.database.verb

import com.vamvisions.verbeclair.core.database.dataset.FormRecord
import com.vamvisions.verbeclair.core.database.dataset.VerbDetailsRecord
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbForm
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.domain.verb.VerbMood
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbPerson
import com.vamvisions.verbeclair.core.domain.verb.VerbSynonym
import com.vamvisions.verbeclair.core.domain.verb.VerbTense
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode

/** The *Get verb details* record as the app's model; the order is kept. */
fun VerbDetailsRecord.toDetails(): VerbDetails =
    VerbDetails(
        slug = slug,
        infinitive = name,
        group = VerbGroup.valueOf(group),
        reflexive = reflexive,
        auxiliary = Auxiliary.valueOf(auxiliary),
        frequency = frequency,
        updatedAt = updatedAt,
        language = language,
        definition = definition,
        translation = translation,
        synonyms = synonyms.map { VerbSynonym(it.slug, it.infinitive) },
        // A mood or tense whose code this version of the app does not know is skipped rather than shown wrongly.
        moods =
            mood.mapNotNull { mood ->
                val moodCode = VerbMoodCode.entries.firstOrNull { it.name == mood.code } ?: return@mapNotNull null
                VerbMood(
                    code = moodCode,
                    name = mood.name,
                    tenses =
                        mood.tense.mapNotNull { tense ->
                            val tenseCode =
                                VerbTenseCode.entries.firstOrNull { it.name == tense.code } ?: return@mapNotNull null
                            VerbTense(tenseCode, tense.name, tense.form.map { form -> form.toForm() })
                        },
                )
            },
    )

private fun FormRecord.toForm() =
    VerbForm(
        conjugation = conjugation,
        person = person?.let(VerbPerson::valueOf),
        root = root,
        suffix = suffix,
        auxiliary = auxiliary,
        semiAuxiliary = semiAuxiliary,
        infinitivePreposition = infinitivePreposition,
        reflexivePronoun = reflexivePronoun,
        conjunction = conjunction,
        preposition = preposition,
        pronoun = pronoun,
        spokenText = spokenText,
    )
