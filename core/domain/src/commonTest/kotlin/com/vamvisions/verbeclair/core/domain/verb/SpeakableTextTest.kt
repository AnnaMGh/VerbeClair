package com.vamvisions.verbeclair.core.domain.verb

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class SpeakableTextTest {
    private val indicatif = VerbMood(VerbMoodCode.INDICATIF, "Indicatif", emptyList())
    private val imperatif = VerbMood(VerbMoodCode.IMPERATIF, "Impératif", emptyList())

    @Test
    fun onlyTheFirstPronounIsSpoken() {
        val form = VerbForm(conjugation = listOf("termine"), pronoun = listOf("il", "elle"))

        assertThat(speakableText(form, indicatif)).isEqualTo("il termine")
    }

    @Test
    fun onlyTheFirstSpellingIsSpoken() {
        val form =
            VerbForm(
                conjugation = listOf("allés", "allées"),
                root = "all",
                suffix = listOf("és", "ées"),
                auxiliary = "sommes",
                pronoun = listOf("nous"),
            )

        assertThat(speakableText(form, indicatif)).isEqualTo("nous sommes allés")
    }

    @Test
    fun aPronounPerSpellingGivesTheFirstOfEach() {
        val form =
            VerbForm(
                conjugation = listOf("appelé", "appelée"),
                auxiliary = "est",
                reflexivePronoun = "s'",
                pronoun = listOf("il", "elle"),
            )

        assertThat(speakableText(form, indicatif)).isEqualTo("il s'est appelé")
    }

    @Test
    fun anElidedPronounStaysAttached() {
        val form = VerbForm(conjugation = listOf("aime"), pronoun = listOf("j'"))

        assertThat(speakableText(form, indicatif)).isEqualTo("j'aime")
    }

    @Test
    fun theImperativeKeepsTheScreensOrder() {
        val form = VerbForm(conjugation = listOf("appelle"), reflexivePronoun = "toi")

        assertThat(speakableText(form, imperatif)).isEqualTo("appelle-toi")
    }

    @Test
    fun aPronunciationHintWins() {
        val form =
            VerbForm(conjugation = listOf("président"), pronoun = listOf("ils", "elles"), spokenText = "ils préside")

        assertThat(speakableText(form, indicatif)).isEqualTo("ils préside")
    }

    @Test
    fun aBlankHintIsIgnored() {
        listOf("", "   ").forEach { hint ->
            val form = VerbForm(conjugation = listOf("président"), pronoun = listOf("ils"), spokenText = hint)

            assertThat(speakableText(form, indicatif)).isEqualTo("ils président")
        }
    }
}
