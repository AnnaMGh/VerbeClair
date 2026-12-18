package com.vamvisions.verbeclair.core.domain.verbtest

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.domain.verb.VerbMood
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode.CONDITIONNEL
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode.IMPERATIF
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode.INDICATIF
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode.INFINITIF
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode.SUBJONCTIF
import com.vamvisions.verbeclair.core.domain.verb.VerbTense
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode.FUTUR_SIMPLE
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode.IMPARFAIT
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode.PASSE
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode.PASSE_COMPOSE
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode.PASSE_SIMPLE
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode.PRESENT
import kotlin.test.Test

class TestSelectionTest {
    private val verb =
        VerbDetails(
            slug = "terminer",
            infinitive = "terminer",
            group = VerbGroup.I,
            reflexive = false,
            auxiliary = Auxiliary.AVOIR,
            frequency = 1.0,
            updatedAt = "",
            language = "en",
            definition = null,
            translation = null,
            synonyms = emptyList(),
            moods =
                listOf(
                    mood(INDICATIF, PRESENT, PASSE_SIMPLE),
                    mood(INFINITIF, PRESENT, PASSE),
                    mood(IMPERATIF),
                    mood(CONDITIONNEL, PRESENT, PASSE),
                ),
        )
    private val moods = offeredMoods(verb)

    private fun mood(code: VerbMoodCode, vararg tenses: VerbTenseCode) =
        VerbMood(code, code.name, tenses.map { VerbTense(it, it.name, emptyList()) })

    @Test
    fun offersMoodsInOrderWithoutInfinitifPresentOrEmptyMoods() {
        assertThat(moods.map { it.code }).containsExactly(INFINITIF, INDICATIF, CONDITIONNEL)
        assertThat(moods.first().tenses.map { it.code }).containsExactly(PASSE)
    }

    @Test
    fun selectsOnlyTheDefaultTensesTheVerbHas() {
        assertThat(defaultSelection(moods))
            .containsExactlyInAnyOrder(TenseId(INDICATIF, PRESENT), TenseId(CONDITIONNEL, PRESENT))
    }

    @Test
    fun turningAMoodOnSelectsAllItsTensesAndOffClearsThem() {
        val infinitif = moods.first()

        val on = toggleMood(emptySet(), infinitif)

        assertThat(on).isEqualTo(setOf(TenseId(INFINITIF, PASSE)))
        assertThat(toggleMood(on, infinitif)).isEmpty()
    }

    @Test
    fun aMoodWithSomeTensesSelectedIsOnSoTogglingClearsIt() {
        val indicatif = moods[1]

        assertThat(toggleMood(setOf(TenseId(INDICATIF, PRESENT)), indicatif)).isEmpty()
    }

    @Test
    fun togglingATenseAddsAndRemovesOnlyThatTense() {
        val other = TenseId(CONDITIONNEL, PRESENT)
        val tense = TenseId(INDICATIF, PRESENT)

        val added = toggleTense(setOf(other), tense)

        assertThat(added).containsExactlyInAnyOrder(other, tense)
        assertThat(toggleTense(added, tense)).isEqualTo(setOf(other))
    }

    @Test
    fun keepsTheNamesOfTheMoodsAndTenses() {
        assertThat(moods.first().name).isEqualTo("INFINITIF")
        assertThat(moods.first().tenses.map { it.name }).containsExactly("PASSE")
    }

    @Test
    fun selectsEveryDefaultTenseAndNoOther() {
        val all =
            offeredMoods(
                verb.copy(
                    moods =
                        listOf(
                            mood(INDICATIF, PRESENT, PASSE_COMPOSE, IMPARFAIT, FUTUR_SIMPLE, PASSE_SIMPLE),
                            mood(CONDITIONNEL, PRESENT, PASSE),
                            mood(SUBJONCTIF, PRESENT, PASSE),
                        ),
                ),
            )

        assertThat(defaultSelection(all))
            .containsExactlyInAnyOrder(
                TenseId(INDICATIF, PRESENT),
                TenseId(INDICATIF, PASSE_COMPOSE),
                TenseId(INDICATIF, IMPARFAIT),
                TenseId(INDICATIF, FUTUR_SIMPLE),
                TenseId(CONDITIONNEL, PRESENT),
                TenseId(SUBJONCTIF, PRESENT),
            )
    }

    @Test
    fun togglingAMoodKeepsWhatIsSelectedInOtherMoods() {
        val indicatif = moods[1]
        val other = TenseId(CONDITIONNEL, PRESENT)

        val on = toggleMood(setOf(other), indicatif)

        assertThat(on)
            .containsExactlyInAnyOrder(other, TenseId(INDICATIF, PRESENT), TenseId(INDICATIF, PASSE_SIMPLE))
        assertThat(toggleMood(on, indicatif)).isEqualTo(setOf(other))
    }
}
