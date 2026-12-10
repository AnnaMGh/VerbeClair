package com.vamvisions.verbeclair.core.domain.verb

/**
 * What the voice says for [form] of [mood] (D-13): the displayed form with only its first pronoun and its first
 * (default) spelling, written by [formText] so elision and word order match the screen.
 */
fun speakableText(form: VerbForm, mood: VerbMood): String {
    val first =
        form.copy(
            pronoun = form.pronoun?.take(1),
            conjugation = form.conjugation.take(1),
            suffix = form.suffix?.take(1),
        )
    return formText(first, mood).text
}
