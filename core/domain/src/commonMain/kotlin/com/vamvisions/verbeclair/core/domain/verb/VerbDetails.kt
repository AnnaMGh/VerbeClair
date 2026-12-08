package com.vamvisions.verbeclair.core.domain.verb

/** One verb with its full conjugation (the data of `GET /verbs/{slug}`). */
data class VerbDetails(
    val slug: String,
    /** The infinitive in its original spelling. */
    val infinitive: String,
    val group: VerbGroup,
    val reflexive: Boolean,
    val auxiliary: Auxiliary,
    val frequency: Double,
    val updatedAt: String,
    /** The language code of [definition] and [translation]. */
    val language: String,
    val definition: String?,
    val translation: String?,
    /** In the API order. */
    val synonyms: List<VerbSynonym>,
    /** In display order, as are their tenses and forms. */
    val moods: List<VerbMood>,
)

data class VerbSynonym(val slug: String, val infinitive: String)

/** [code] is for logic, [name] is the French label to display. */
data class VerbMood(
    val code: VerbMoodCode,
    val name: String,
    val tenses: List<VerbTense>,
)

/** The API's mood codes, in display order. */
enum class VerbMoodCode {
    INFINITIF,
    INDICATIF,
    CONDITIONNEL,
    SUBJONCTIF,
    IMPERATIF,
    PARTICIPE,
    GERONDIF,
    CONSTRUCTIONS_VERBALES,
}

/** A tense is identified by its mood's code and its own [code] together. */
data class VerbTense(
    val code: VerbTenseCode,
    val name: String,
    val forms: List<VerbForm>,
)

/**
 * The API's tense codes. A code such as [PRESENT] or [PASSE] exists in several moods, so a tense is
 * identified by its mood's code and this code together.
 */
enum class VerbTenseCode {
    PRESENT,
    PASSE,
    IMPARFAIT,
    PASSE_COMPOSE,
    PLUS_QUE_PARFAIT,
    PASSE_SIMPLE,
    PASSE_ANTERIEUR,
    FUTUR_SIMPLE,
    FUTUR_ANTERIEUR,
    PASSE_PREMIERE_FORME,
    PASSE_DEUXIEME_FORME,
    FUTUR_PROCHE,
    PASSE_RECENT,
}

enum class VerbPerson {
    FIRST_SINGULAR,
    SECOND_SINGULAR,
    THIRD_SINGULAR,
    FIRST_PLURAL,
    SECOND_PLURAL,
    THIRD_PLURAL,
}

/** One form split into its parts (the API's *Form object*). A part that doesn't apply is null. */
data class VerbForm(
    /** The verb word; further entries are agreement variants. Never empty. */
    val conjugation: List<String>,
    val person: VerbPerson? = null,
    /** The shared stem of a regular form, set together with [suffix]. */
    val root: String? = null,
    /** One ending per [conjugation] entry. */
    val suffix: List<String>? = null,
    val auxiliary: String? = null,
    val semiAuxiliary: String? = null,
    val infinitivePreposition: String? = null,
    val reflexivePronoun: String? = null,
    val conjunction: String? = null,
    val preposition: String? = null,
    val pronoun: List<String>? = null,
    /** For the speech engine only; never shown. */
    val spokenText: String? = null,
)
