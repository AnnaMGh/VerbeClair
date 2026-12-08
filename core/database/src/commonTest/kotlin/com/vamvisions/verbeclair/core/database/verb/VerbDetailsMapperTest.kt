package com.vamvisions.verbeclair.core.database.verb

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsExactly
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.database.dataset.DatasetJson
import com.vamvisions.verbeclair.core.database.dataset.VerbDetailsRecord
import com.vamvisions.verbeclair.core.database.fixture.DatasetFixtures
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbPerson
import com.vamvisions.verbeclair.core.domain.verb.VerbSynonym
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import com.vamvisions.verbeclair.core.domain.verb.formText
import kotlin.test.Test

class VerbDetailsMapperTest {

    private fun record(json: String): VerbDetailsRecord = DatasetJson.decodeFromString<VerbDetailsRecord>(json)

    private fun details(json: String): VerbDetails = record(json).toDetails()

    private fun VerbDetails.written(mood: VerbMoodCode, tense: VerbTenseCode): List<String> {
        val verbMood = moods.single { it.code == mood }
        return verbMood.tenses
            .single { it.code == tense }
            .forms
            .map { formText(it, verbMood).text }
    }

    @Test
    fun theMoodCodesBecomeTheMoodTypeInTheApiOrder() {
        assertThat(details(DatasetFixtures.terminer).moods.map { it.code }).containsExactly(
            VerbMoodCode.INFINITIF,
            VerbMoodCode.INDICATIF,
            VerbMoodCode.CONDITIONNEL,
            VerbMoodCode.SUBJONCTIF,
            VerbMoodCode.IMPERATIF,
            VerbMoodCode.PARTICIPE,
            VerbMoodCode.GERONDIF,
            VerbMoodCode.CONSTRUCTIONS_VERBALES,
        )
    }

    @Test
    fun aCompoundFormKeepsItsAuxiliary() {
        assertThat(details(DatasetFixtures.terminer).written(VerbMoodCode.INDICATIF, VerbTenseCode.PASSE_COMPOSE).first())
            .isEqualTo("j'ai terminé")
    }

    @Test
    fun aReflexiveFormKeepsItsPronoun() {
        assertThat(details(DatasetFixtures.sAppeler).written(VerbMoodCode.INDICATIF, VerbTenseCode.PRESENT).first())
            .isEqualTo("je m'appelle")
    }

    @Test
    fun theDefinitionAndTheTranslationKeepTheirOwnText() {
        val terminer = details(DatasetFixtures.terminer)

        assertThat(terminer.definition).isEqualTo("to end; to finish; to terminate")
        assertThat(terminer.translation).isEqualTo("to end")
    }

    @Test
    fun aSynonymKeepsItsSlugApartFromItsWrittenInfinitive() {
        assertThat(details(DatasetFixtures.terminer).synonyms).contains(VerbSynonym("cloturer", "clôturer"))
    }

    @Test
    fun aFormKeepsItsPersonStemAndEnding() {
        val form =
            details(DatasetFixtures.terminer)
                .moods
                .single { it.code == VerbMoodCode.INDICATIF }
                .tenses
                .single { it.code == VerbTenseCode.PRESENT }
                .forms
                .first()

        assertThat(form.person).isEqualTo(VerbPerson.FIRST_SINGULAR)
        assertThat(form.root).isEqualTo("termin")
        assertThat(form.suffix).isEqualTo(listOf("e"))
    }

    @Test
    fun aMoodWithAnUnknownCodeIsSkipped() {
        val terminer = record(DatasetFixtures.terminer)
        val renamed = terminer.copy(mood = terminer.mood.map { if (it.code == "GERONDIF") it.copy(code = "NOUVEAU") else it })

        val moods = renamed.toDetails().moods.map { it.code }

        assertThat(moods).doesNotContain(VerbMoodCode.GERONDIF)
        assertThat(moods.size).isEqualTo(terminer.mood.size - 1)
    }

    @Test
    fun aTenseWithAnUnknownCodeIsSkippedAndItsMoodKept() {
        val terminer = record(DatasetFixtures.terminer)
        val renamed =
            terminer.copy(
                mood =
                    terminer.mood.map { mood ->
                        if (mood.code != "INDICATIF") {
                            mood
                        } else {
                            mood.copy(tense = mood.tense.map { if (it.code == "IMPARFAIT") it.copy(code = "NOUVEAU") else it })
                        }
                    },
            )

        val indicatif = renamed.toDetails().moods.single { it.code == VerbMoodCode.INDICATIF }

        assertThat(indicatif.tenses.map { it.code }).containsExactly(
            VerbTenseCode.PRESENT,
            VerbTenseCode.PASSE_COMPOSE,
            VerbTenseCode.PLUS_QUE_PARFAIT,
            VerbTenseCode.PASSE_SIMPLE,
            VerbTenseCode.PASSE_ANTERIEUR,
            VerbTenseCode.FUTUR_SIMPLE,
            VerbTenseCode.FUTUR_ANTERIEUR,
        )
    }
}
