package com.vamvisions.verbeclair.core.database.verb

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.database.dataset.DatasetJson
import com.vamvisions.verbeclair.core.database.dataset.VerbDetailsRecord
import com.vamvisions.verbeclair.core.database.fixture.DatasetFixtures
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.formText
import kotlin.test.Test

class VerbDetailsMapperTest {

    private fun details(json: String): VerbDetails = DatasetJson.decodeFromString<VerbDetailsRecord>(json).toDetails()

    private fun VerbDetails.written(mood: VerbMoodCode, tense: String): List<String> {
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
        assertThat(details(DatasetFixtures.terminer).written(VerbMoodCode.INDICATIF, "PASSE_COMPOSE").first())
            .isEqualTo("j'ai terminé")
    }

    @Test
    fun aReflexiveFormKeepsItsPronoun() {
        assertThat(details(DatasetFixtures.sAppeler).written(VerbMoodCode.INDICATIF, "PRESENT").first())
            .isEqualTo("je m'appelle")
    }
}
