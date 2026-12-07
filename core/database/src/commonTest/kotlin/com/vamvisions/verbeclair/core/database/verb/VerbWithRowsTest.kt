package com.vamvisions.verbeclair.core.database.verb

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.database.dataset.DatasetJson
import com.vamvisions.verbeclair.core.database.dataset.VerbDetailsRecord
import com.vamvisions.verbeclair.core.database.fixture.DatasetFixtures
import kotlin.test.Test

class VerbWithRowsTest {

    private val stored = DatasetJson.decodeFromString<VerbDetailsRecord>(DatasetFixtures.terminer).toEntities()

    @Test
    fun rowsReadInAnotherOrderComeBackInDisplayOrder() {
        val read =
            VerbWithRows(
                verb = stored.verb,
                forms = stored.forms.reversed(),
                translation = stored.translation,
                synonyms = stored.synonyms.reversed(),
            )

        val entities = read.toEntities()

        assertThat(entities.forms).isEqualTo(stored.forms)
        assertThat(entities.synonyms).isEqualTo(stored.synonyms)
    }
}
