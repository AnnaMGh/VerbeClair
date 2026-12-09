package com.vamvisions.verbeclair.feature.verbdetails.presentation

import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbForm
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.domain.verb.VerbMood
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbSynonym
import com.vamvisions.verbeclair.core.domain.verb.VerbTense
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode

/** The verbs of the Figma frames, cut down to what a frame can show; the tests use them too. */
internal object PreviewData {

    private val persons = listOf("je", "tu", "il/elle", "nous", "vous", "ils/elles")

    /** D-01, D-07 and the tablet frames TP-01 and TL-01. */
    val terminer =
        verb(
            infinitive = "terminer",
            group = VerbGroup.I,
            auxiliary = Auxiliary.AVOIR,
            frequency = 42.0,
            translation = "to end",
            definition = "to end; to finish; to terminate",
            synonyms = listOf("achever", "finir"),
            moods =
                listOf(
                    infinitive(
                        regular(pronoun = "", "termin", "er"),
                        regular(pronoun = "", "termin", "é", auxiliary = "avoir"),
                    ),
                    mood(
                        VerbMoodCode.INDICATIF,
                        "Indicatif",
                        sixRows("Présent", "termin", listOf("e", "es", "e", "ons", "ez", "ent")),
                        sixRows("Imparfait", "termin", listOf("ais", "ais", "ait", "ions", "iez", "aient")),
                        sixRows(
                            "Passé composé",
                            "termin",
                            List(6) { "é" },
                            auxiliaries = listOf("ai", "as", "a", "avons", "avez", "ont"),
                        ),
                    ),
                ),
        )

    /** D-02: irregular forms and a Participe passé too long to share a line. */
    val aller =
        verb(
            infinitive = "aller",
            group = VerbGroup.III,
            auxiliary = Auxiliary.ETRE,
            frequency = 9992.0,
            translation = "to go",
            definition = "to go",
            synonyms = listOf("partir"),
            moods =
                listOf(
                    infinitive(
                        irregular(pronoun = "", "aller"),
                        irregular(pronoun = "", "allé", "allée", "allés", "allées", auxiliary = "être"),
                    ),
                    mood(
                        VerbMoodCode.INDICATIF,
                        "Indicatif",
                        tense(
                            "Présent",
                            persons.zip(listOf("vais", "vas", "va", "allons", "allez", "vont")).map { (person, form) ->
                                irregular(person, form)
                            },
                        ),
                        tense(
                            "Passé composé",
                            listOf(
                                irregular("je", "allé", "allée", auxiliary = "suis"),
                                irregular("nous", "allés", "allées", auxiliary = "sommes"),
                            ),
                        ),
                    ),
                    mood(
                        VerbMoodCode.PARTICIPE,
                        "Participe",
                        tense("Présent", listOf(irregular(pronoun = "", "allant"))),
                        tense("Passé", listOf(irregular(pronoun = "", "allé", "allée", "allés", "allées"))),
                    ),
                ),
        )

    /** D-03: a reflexive verb. */
    val sAppeler =
        verb(
            infinitive = "s'appeler",
            group = VerbGroup.I,
            reflexive = true,
            auxiliary = Auxiliary.ETRE,
            frequency = 1165.0,
            translation = "to be called",
            definition = "to be called; to have the name of",
            moods =
                listOf(
                    infinitive(
                        regular(pronoun = "", "appel", "er", reflexivePronoun = "s'"),
                        regular(pronoun = "", "appel", "é", auxiliary = "être", reflexivePronoun = "s'"),
                    ),
                    mood(
                        VerbMoodCode.INDICATIF,
                        "Indicatif",
                        tense(
                            "Présent",
                            listOf(
                                regular("je", "appell", "e", reflexivePronoun = "m'"),
                                regular("tu", "appell", "es", reflexivePronoun = "t'"),
                                regular("il/elle", "appell", "e", reflexivePronoun = "s'"),
                                regular("nous", "appel", "ons", reflexivePronoun = "nous"),
                                regular("vous", "appel", "ez", reflexivePronoun = "vous"),
                                regular("ils/elles", "appell", "ent", reflexivePronoun = "s'"),
                            ),
                        ),
                    ),
                ),
        )

    /** D-04: two spellings of one person are two rows. */
    val payer =
        verb(
            infinitive = "payer",
            group = VerbGroup.I,
            auxiliary = Auxiliary.AVOIR,
            frequency = 416.0,
            translation = "to pay",
            definition = "to pay (for)",
            synonyms = listOf("allonger", "banquer", "casquer", "raquer"),
            moods =
                listOf(
                    infinitive(
                        regular(pronoun = "", "pay", "er"),
                        regular(pronoun = "", "pay", "é", auxiliary = "avoir"),
                    ),
                    mood(
                        VerbMoodCode.INDICATIF,
                        "Indicatif",
                        tense(
                            "Présent",
                            listOf(
                                regular("je", "pay", "e"),
                                regular("je", "pai", "e"),
                                regular("tu", "pay", "es"),
                                regular("tu", "pai", "es"),
                            ),
                        ),
                    ),
                ),
        )

    /** D-05, TP-05 and TL-05: an impersonal verb with one-row tenses and no synonyms. */
    val falloir =
        verb(
            infinitive = "falloir",
            group = VerbGroup.III,
            auxiliary = Auxiliary.AVOIR,
            frequency = 1653.0,
            translation = "to be necessary",
            definition = "to be necessary; to have to; to need",
            moods =
                listOf(
                    infinitive(
                        irregular(pronoun = "", "falloir"),
                        irregular(pronoun = "", "fallu", auxiliary = "avoir"),
                    ),
                    mood(
                        VerbMoodCode.INDICATIF,
                        "Indicatif",
                        tense("Présent", listOf(irregular("il", "faut"))),
                        tense("Imparfait", listOf(irregular("il", "fallait"))),
                        tense("Passé composé", listOf(irregular("il", "fallu", auxiliary = "a"))),
                        tense("Plus-que-parfait", listOf(irregular("il", "fallu", auxiliary = "avait"))),
                        tense("Passé simple", listOf(irregular("il", "fallut"))),
                        tense("Futur simple", listOf(irregular("il", "faudra"))),
                    ),
                ),
        )

    private fun verb(
        infinitive: String,
        group: VerbGroup,
        auxiliary: Auxiliary,
        frequency: Double,
        translation: String,
        definition: String,
        moods: List<VerbMood>,
        reflexive: Boolean = false,
        synonyms: List<String> = emptyList(),
    ) = VerbDetails(
        slug = infinitive.replace('\'', '-'),
        infinitive = infinitive,
        group = group,
        reflexive = reflexive,
        auxiliary = auxiliary,
        frequency = frequency,
        updatedAt = "2026-10-08T09:26:22Z",
        language = "en",
        definition = definition,
        translation = translation,
        synonyms = synonyms.map { VerbSynonym(it, it) },
        moods = moods,
    )

    private fun mood(
        code: VerbMoodCode,
        name: String,
        vararg tenses: VerbTense,
    ) = VerbMood(code, name, tenses.toList())

    private fun infinitive(present: VerbForm, past: VerbForm) =
        mood(VerbMoodCode.INFINITIF, "Infinitif", tense("Présent", listOf(present)), tense("Passé", listOf(past)))

    /** The code of each tense name used here; a function, not a map, since the verbs above are built first. */
    private fun tenseCode(name: String) =
        when (name) {
            "Présent" -> VerbTenseCode.PRESENT
            "Passé" -> VerbTenseCode.PASSE
            "Imparfait" -> VerbTenseCode.IMPARFAIT
            "Passé composé" -> VerbTenseCode.PASSE_COMPOSE
            "Plus-que-parfait" -> VerbTenseCode.PLUS_QUE_PARFAIT
            "Passé simple" -> VerbTenseCode.PASSE_SIMPLE
            "Futur simple" -> VerbTenseCode.FUTUR_SIMPLE
            else -> error("No tense code for '$name' in the preview data")
        }

    private fun tense(name: String, forms: List<VerbForm>) = VerbTense(tenseCode(name), name, forms)

    private fun sixRows(
        name: String,
        root: String,
        endings: List<String>,
        auxiliaries: List<String>? = null,
    ) = tense(
        name,
        persons.mapIndexed {
            index,
            person,
            ->
            regular(person, root, endings[index], auxiliaries?.get(index))
        },
    )

    private fun regular(
        pronoun: String,
        root: String,
        ending: String,
        auxiliary: String? = null,
        reflexivePronoun: String? = null,
    ) = VerbForm(
        conjugation = listOf(root + ending),
        root = root,
        suffix = listOf(ending),
        auxiliary = auxiliary,
        reflexivePronoun = reflexivePronoun,
        pronoun = pronounsOf(pronoun),
    )

    private fun irregular(
        pronoun: String,
        vararg spellings: String,
        auxiliary: String? = null,
    ) = VerbForm(conjugation = spellings.toList(), auxiliary = auxiliary, pronoun = pronounsOf(pronoun))

    private fun pronounsOf(pronoun: String) = pronoun.takeIf { it.isNotEmpty() }?.split('/')
}
