package com.vamvisions.verbeclair.core.domain.verb

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.domain.verb.FormTextRole.CONTEXT
import com.vamvisions.verbeclair.core.domain.verb.FormTextRole.ENDING
import com.vamvisions.verbeclair.core.domain.verb.FormTextRole.STEM
import kotlin.test.Test

/** The *Form text*, *Agreement variants* and *Highlighting* examples. Forms are copied from dataset v3. */
class FormTextTest {

    // ── Form text ───────────────────────────────────────────────────────────────

    @Test
    fun noSpaceAfterAnApostrophe() {
        val form = regular("termin", "é", pronoun = listOf("j'"), auxiliary = "ai")

        assertThat(write(form)).isEqualTo("j'ai terminé")
    }

    @Test
    fun allPartsComeInOrder() {
        val form =
            regular("appel", "er", pronoun = listOf("je"), reflexivePronoun = "m'")
                .copy(semiAuxiliary = "viens", infinitivePreposition = "de")

        assertThat(write(form, VerbMoodCode.CONSTRUCTIONS_VERBALES)).isEqualTo("je viens de m'appeler")
    }

    @Test
    fun conjunctionComesBeforeThePronoun() {
        val form = regular("termin", "e", pronoun = listOf("je")).copy(conjunction = "que")

        assertThat(write(form, VerbMoodCode.SUBJONCTIF)).isEqualTo("que je termine")
    }

    @Test
    fun prepositionComesFirst() {
        val form = VerbForm(listOf("eu"), preposition = "en", auxiliary = "ayant")

        assertThat(write(form, VerbMoodCode.GERONDIF)).isEqualTo("en ayant eu")
    }

    @Test
    fun thePrepositionComesBeforeTheConjunctionAndThePronoun() {
        val form = VerbForm(listOf("eu"), preposition = "en", conjunction = "que", pronoun = listOf("il"))

        assertThat(write(form)).isEqualTo("en que il eu")
    }

    @Test
    fun twoPronounsAreJoinedWithASlash() {
        val form = regular("termin", "e", pronoun = listOf("il", "elle"))

        assertThat(write(form)).isEqualTo("il/elle termine")
    }

    @Test
    fun imperativePresentAttachesTheReflexivePronounToTheVerb() {
        val form = regular("appell", "e", reflexivePronoun = "toi")

        assertThat(write(form, VerbMoodCode.IMPERATIF)).isEqualTo("appelle-toi")
    }

    @Test
    fun imperativePastAttachesTheReflexivePronounToTheAuxiliary() {
        val form =
            regular("appel", "é", "ée", auxiliary = "sois", reflexivePronoun = "toi")

        assertThat(write(form, VerbMoodCode.IMPERATIF)).isEqualTo("sois-toi appelé / appelée")
    }

    @Test
    fun imperativeWithoutAReflexivePronounHasNoHyphen() {
        val form = VerbForm(listOf("allé", "allée"), auxiliary = "sois")

        assertThat(write(form, VerbMoodCode.IMPERATIF)).isEqualTo("sois allé / allée")
    }

    @Test
    fun reflexiveGerundPast() {
        val form =
            regular("appel", "é", "ée", "és", "ées", auxiliary = "étant", reflexivePronoun = "s'")
                .copy(preposition = "en")

        assertThat(write(form, VerbMoodCode.GERONDIF)).isEqualTo("en s'étant appelé, appelée, appelés, appelées")
    }

    @Test
    fun originalSpellingIsKept() {
        assertThat(write(VerbForm(listOf("œuvré"), auxiliary = "j’ai"))).isEqualTo("j’ai œuvré")
    }

    // ── Agreement variants ──────────────────────────────────────────────────────

    @Test
    fun twoPronounsWriteTheWholeFormOncePerSpelling() {
        val form = VerbForm(listOf("allé", "allée"), pronoun = listOf("il", "elle"), auxiliary = "est")

        assertThat(write(form)).isEqualTo("il est allé / elle est allée")
    }

    @Test
    fun twoPronounsRepeatTheConjunction() {
        val form =
            VerbForm(listOf("allé", "allée"), pronoun = listOf("il", "elle"), auxiliary = "soit", conjunction = "qu'")

        assertThat(write(form, VerbMoodCode.SUBJONCTIF)).isEqualTo("qu'il soit allé / qu'elle soit allée")
    }

    @Test
    fun twoPronounsRepeatTheReflexivePronoun() {
        val form =
            regular("appel", "é", "ée", pronoun = listOf("il", "elle"), auxiliary = "est", reflexivePronoun = "s'")

        assertThat(write(form)).isEqualTo("il s'est appelé / elle s'est appelée")
    }

    @Test
    fun onePronounWritesTheLeadingWordsOnce() {
        val singular = VerbForm(listOf("allé", "allée"), pronoun = listOf("je"), auxiliary = "suis")
        val plural = VerbForm(listOf("allés", "allées"), pronoun = listOf("nous"), auxiliary = "sommes")

        assertThat(write(singular)).isEqualTo("je suis allé / allée")
        assertThat(write(plural)).isEqualTo("nous sommes allés / allées")
    }

    @Test
    fun fourSpellingsAreSeparatedByCommas() {
        val spellings = listOf("allé", "allée", "allés", "allées")

        assertThat(write(VerbForm(spellings), VerbMoodCode.PARTICIPE)).isEqualTo("allé, allée, allés, allées")
        assertThat(write(VerbForm(spellings, auxiliary = "être"), VerbMoodCode.INFINITIF))
            .isEqualTo("être allé, allée, allés, allées")
        assertThat(write(VerbForm(spellings, auxiliary = "étant", preposition = "en"), VerbMoodCode.GERONDIF))
            .isEqualTo("en étant allé, allée, allés, allées")
    }

    @Test
    fun threeSpellingsAreSeparatedByCommasToo() {
        assertThat(write(VerbForm(listOf("allé", "allée", "allés")), VerbMoodCode.PARTICIPE)).isEqualTo("allé, allée, allés")
    }

    @Test
    fun eachAlternativeSpellingIsWrittenOnItsOwn() {
        val paye = regular("pay", "e", pronoun = listOf("je"))
        val paie = VerbForm(listOf("paie"), pronoun = listOf("je"))

        assertThat(listOf(paye, paie).map { write(it) }).containsExactly("je paye", "je paie")
        assertThat(formText(paie, mood(VerbMoodCode.INDICATIF)).parts).containsExactly(context("je "), stem("paie"))
    }

    // ── Highlighting ────────────────────────────────────────────────────────────

    @Test
    fun onlyTheEndingOfARegularFormIsAnEnding() {
        val form = regular("termin", "e", pronoun = listOf("je"))

        assertThat(formText(form, mood(VerbMoodCode.INDICATIF)).parts)
            .containsExactly(context("je "), stem("termin"), ending("e"))
    }

    @Test
    fun anIrregularFormHasNoEnding() {
        val form = VerbForm(listOf("vais"), pronoun = listOf("je"))

        assertThat(formText(form, mood(VerbMoodCode.INDICATIF)).parts).containsExactly(context("je "), stem("vais"))
    }

    @Test
    fun anEmptyEndingAddsNoPart() {
        val form = regular("appel", "", pronoun = listOf("il"))

        assertThat(formText(form, mood(VerbMoodCode.INDICATIF)).parts).containsExactly(context("il "), stem("appel"))
    }

    @Test
    fun everyEndingOfARepeatedFormIsAnEnding() {
        val form = regular("appel", "é", "ée", pronoun = listOf("il", "elle"), auxiliary = "est")

        assertThat(formText(form, mood(VerbMoodCode.INDICATIF)).parts).containsExactly(
            context("il est "),
            stem("appel"),
            ending("é"),
            context(" / elle est "),
            stem("appel"),
            ending("ée"),
        )
    }

    @Test
    fun commasBetweenSpellingsAreContext() {
        val form = regular("appel", "é", "ée", "és", "ées")

        assertThat(formText(form, mood(VerbMoodCode.PARTICIPE)).parts).containsExactly(
            stem("appel"),
            ending("é"),
            context(", "),
            stem("appel"),
            ending("ée"),
            context(", "),
            stem("appel"),
            ending("és"),
            context(", "),
            stem("appel"),
            ending("ées"),
        )
    }

    @Test
    fun theHyphenatedPronounIsContext() {
        val form = regular("appell", "e", reflexivePronoun = "toi")

        assertThat(formText(form, mood(VerbMoodCode.IMPERATIF)).parts)
            .containsExactly(stem("appell"), ending("e"), context("-toi"))
    }

    private fun write(form: VerbForm, moodCode: VerbMoodCode = VerbMoodCode.INDICATIF) = formText(form, mood(moodCode)).text

    private fun mood(code: VerbMoodCode) = VerbMood(code = code, name = code.name, tenses = emptyList())

    private fun regular(
        root: String,
        vararg suffixes: String,
        pronoun: List<String>? = null,
        auxiliary: String? = null,
        reflexivePronoun: String? = null,
    ) = VerbForm(
        conjugation = suffixes.map { root + it },
        root = root,
        suffix = suffixes.toList(),
        pronoun = pronoun,
        auxiliary = auxiliary,
        reflexivePronoun = reflexivePronoun,
    )

    private fun context(text: String) = FormTextPart(text, CONTEXT)

    private fun stem(text: String) = FormTextPart(text, STEM)

    private fun ending(text: String) = FormTextPart(text, ENDING)
}
