package com.vamvisions.verbeclair.feature.verbdetails.presentation

import com.vamvisions.verbeclair.core.designsystem.component.ConjugationPart
import com.vamvisions.verbeclair.core.designsystem.component.ConjugationPartKind
import com.vamvisions.verbeclair.core.domain.verb.FormText
import com.vamvisions.verbeclair.core.domain.verb.FormTextRole
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbForm
import com.vamvisions.verbeclair.core.domain.verb.VerbMood
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbSynonym
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import com.vamvisions.verbeclair.core.domain.verb.formText
import com.vamvisions.verbeclair.core.domain.verb.speakableText
import com.vamvisions.verbeclair.core.presentation.verb.verbMetaLabels
import org.jetbrains.compose.resources.StringResource

/** One verb as the screen shows it. The forms are written once per read, not on every recomposition. */
data class VerbDetailsUi(
    val slug: String,
    val infinitive: String,
    val translation: String?,
    /** Group, auxiliary, reflexive and frequency (D-1). */
    val meta: List<StringResource>,
    val definition: String?,
    /** The language code of [translation] and [definition] (D-16). */
    val textLanguage: String,
    val synonyms: List<VerbSynonym>,
    /** In the API order, as are their tenses and rows (D-3). */
    val moods: List<MoodUi>,
)

data class MoodUi(
    val code: VerbMoodCode,
    val name: String,
    val tenses: List<TenseUi>,
)

data class TenseUi(
    val code: VerbTenseCode,
    val name: String,
    val rows: List<FormRowUi>,
) {

    /** The shown part of each of [rows], built once so the card gets the same list on every recomposition. */
    val rowParts: List<List<ConjugationPart>> = rows.map { it.parts }
}

/** One form: what the row shows and what the voice says for it (D-13). */
data class FormRowUi(val parts: List<ConjugationPart>, val spokenText: String)

fun VerbDetails.toUi(): VerbDetailsUi =
    VerbDetailsUi(
        slug = slug,
        infinitive = infinitive,
        translation = translation,
        meta = verbMetaLabels(group, auxiliary, reflexive, frequency),
        definition = definition,
        textLanguage = language,
        synonyms = synonyms,
        moods =
            moods.map { mood ->
                MoodUi(
                    code = mood.code,
                    name = mood.name,
                    tenses =
                        mood.tenses.map { tense ->
                            TenseUi(
                                code = tense.code,
                                name = tense.name,
                                rows = tense.forms.map { it.toRow(mood) },
                            )
                        },
                )
            },
    )

private fun VerbForm.toRow(mood: VerbMood): FormRowUi =
    FormRowUi(parts = formText(this, mood).toParts(), spokenText = speakableText(this, mood))

private fun FormText.toParts(): List<ConjugationPart> =
    parts.map { part ->
        val kind =
            when (part.role) {
                FormTextRole.CONTEXT -> ConjugationPartKind.Context
                FormTextRole.STEM -> ConjugationPartKind.Stem
                FormTextRole.ENDING -> ConjugationPartKind.Ending
            }
        ConjugationPart(part.text, kind)
    }
