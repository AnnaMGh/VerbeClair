package com.vamvisions.verbeclair.feature.verbtest.presentation

import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode

private fun mood(
    code: VerbMoodCode,
    name: String,
    expanded: Boolean,
    vararg tenses: TenseUi,
) = MoodUi(code, name, expanded, tenses.toList())

private fun on(code: VerbTenseCode, name: String) = TenseUi(code, name, selected = true)

private fun off(code: VerbTenseCode, name: String) = TenseUi(code, name, selected = false)

private val indicatif =
    mood(
        VerbMoodCode.INDICATIF,
        "Indicatif",
        expanded = true,
        on(VerbTenseCode.PRESENT, "Présent"),
        on(VerbTenseCode.PASSE_COMPOSE, "Passé composé"),
        on(VerbTenseCode.IMPARFAIT, "Imparfait"),
        off(VerbTenseCode.PLUS_QUE_PARFAIT, "Plus-que-parfait"),
        off(VerbTenseCode.PASSE_SIMPLE, "Passé simple"),
        off(VerbTenseCode.PASSE_ANTERIEUR, "Passé antérieur"),
        on(VerbTenseCode.FUTUR_SIMPLE, "Futur simple"),
        off(VerbTenseCode.FUTUR_ANTERIEUR, "Futur antérieur"),
    )

/** TS-01: the first test of terminer. */
internal val previewFirstTest =
    listOf(
        mood(VerbMoodCode.INFINITIF, "Infinitif", expanded = true, off(VerbTenseCode.PASSE, "Passé")),
        indicatif,
        mood(VerbMoodCode.CONDITIONNEL, "Conditionnel", expanded = false, on(VerbTenseCode.PRESENT, "Présent")),
        mood(VerbMoodCode.SUBJONCTIF, "Subjonctif", expanded = false, on(VerbTenseCode.PRESENT, "Présent")),
        mood(VerbMoodCode.IMPERATIF, "Impératif", expanded = false, off(VerbTenseCode.PRESENT, "Présent")),
    )

/** TS-02: a mood turned off, with its greyed chips. */
internal val previewMoodOff =
    listOf(
        indicatif.copy(expanded = false),
        mood(
            VerbMoodCode.CONDITIONNEL,
            "Conditionnel",
            expanded = true,
            off(VerbTenseCode.PRESENT, "Présent"),
            off(VerbTenseCode.PASSE, "Passé"),
        ),
        mood(
            VerbMoodCode.SUBJONCTIF,
            "Subjonctif",
            expanded = true,
            on(VerbTenseCode.PRESENT, "Présent"),
            on(VerbTenseCode.PASSE, "Passé"),
        ),
    )
