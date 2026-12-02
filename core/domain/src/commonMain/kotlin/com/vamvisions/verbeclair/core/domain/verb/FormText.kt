package com.vamvisions.verbeclair.core.domain.verb

/** What a piece of a written form is, so the UI can style it. */
enum class FormTextRole {
    /** Every word other than the verb word, with spaces, "/", "," and the pronoun's hyphen. */
    CONTEXT,

    /** The verb word, or its stem when it has an ending. */
    STEM,

    /** The ending of a regular verb word. */
    ENDING,
}

data class FormTextPart(val text: String, val role: FormTextRole)

/** A form as it is written; neighbouring parts never share a role and none is empty. */
data class FormText(val parts: List<FormTextPart>) {

    /** The plain string. */
    val text: String get() = parts.joinToString("") { it.text }
}

/**
 * Writes [form] of the mood [moodCode] by the API's *Building the displayed text* rules. A form with two
 * pronouns and two spellings is written once per pronoun.
 */
fun formText(form: VerbForm, moodCode: String): FormText {
    val pronouns = form.pronoun.orEmpty()
    val oncePerPronoun = pronouns.size > 1 && form.conjugation.size == pronouns.size
    val parts =
        if (oncePerPronoun) {
            pronouns.indices
                .map { form.phrase(moodCode, pronouns[it], listOf(form.spelling(it))) }
                .joinedBy(ALTERNATIVE_SEPARATOR)
        } else {
            val pronoun = pronouns.joinToString(PRONOUN_SEPARATOR)
            form.phrase(moodCode, pronoun, form.conjugation.indices.map { form.spelling(it) })
        }
    return FormText(parts.merged())
}

/** A word is one or more parts written without a space between them. */
private typealias Word = List<FormTextPart>

/** The leading words once, then every one of [spellings]. */
private fun VerbForm.phrase(
    moodCode: String,
    pronoun: String,
    spellings: List<Word>,
): Word {
    // In the Impératif the reflexive pronoun follows the conjugated verb word: the auxiliary, if any.
    val attached = reflexivePronoun?.takeIf { moodCode == IMPERATIVE }?.let { context("-$it") }
    val leading =
        listOf(
            preposition,
            conjunction,
            pronoun,
            semiAuxiliary,
            infinitivePreposition,
            reflexivePronoun.takeIf { attached == null },
        ).mapNotNull { it?.toWord() }

    val auxiliaryWord =
        auxiliary?.toWord()?.let { word -> if (attached == null) word else word + attached }

    val verbWords =
        if (attached != null && auxiliaryWord == null) spellings.map { it + attached } else spellings
    val separator = if (spellings.size > 2) LIST_SEPARATOR else ALTERNATIVE_SEPARATOR
    return (leading + listOfNotNull(auxiliaryWord) + listOf(verbWords.joinedBy(separator))).spaced()
}

/** Spelling [index] of the verb word, split into stem and ending when the form has them. */
private fun VerbForm.spelling(index: Int): Word {
    val ending = suffix?.getOrNull(index)
    return if (root != null && ending != null) {
        listOf(FormTextPart(root, FormTextRole.STEM), FormTextPart(ending, FormTextRole.ENDING))
    } else {
        listOf(FormTextPart(conjugation[index], FormTextRole.STEM))
    }
}

private fun context(text: String) = FormTextPart(text, FormTextRole.CONTEXT)

private fun String.toWord(): Word? = takeIf { it.isNotEmpty() }?.let { listOf(context(it)) }

/** Separates the words with spaces, except after an elided word ending in an apostrophe. */
private fun List<Word>.spaced(): Word =
    fold(emptyList()) { written, word ->
        val elided = written.lastOrNull()?.text?.endsWith('\'') == true
        if (written.isEmpty() || elided) written + word else written + context(" ") + word
    }

private fun List<Word>.joinedBy(separator: String): Word = reduce { joined, word -> joined + context(separator) + word }

/** Drops empty parts and joins neighbours with the same role. */
private fun Word.merged(): Word =
    filter { it.text.isNotEmpty() }.fold(emptyList()) { merged, part ->
        val last = merged.lastOrNull()
        if (last?.role == part.role) {
            merged.dropLast(1) + part.copy(text = last.text + part.text)
        } else {
            merged + part
        }
    }

private const val IMPERATIVE = "IMPERATIF"
private const val PRONOUN_SEPARATOR = "/"
private const val ALTERNATIVE_SEPARATOR = " / "
private const val LIST_SEPARATOR = ", "
