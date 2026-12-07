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
        moods =
            mood.map { mood ->
                VerbMood(
                    code = VerbMoodCode.valueOf(mood.code),
                    name = mood.name,
                    tenses = mood.tense.map { VerbTense(it.code, it.name, it.form.map { form -> form.toForm() }) },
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
