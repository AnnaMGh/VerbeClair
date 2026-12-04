package com.vamvisions.verbeclair.core.database.verb

import androidx.room.Embedded
import androidx.room.Relation
import com.vamvisions.verbeclair.core.database.verb.entity.FormEntity
import com.vamvisions.verbeclair.core.database.verb.entity.SynonymEntity
import com.vamvisions.verbeclair.core.database.verb.entity.TranslationEntity
import com.vamvisions.verbeclair.core.database.verb.entity.VerbEntity

/** A verb with the rows of the other tables, in the order Room returns them; see [toEntities]. */
data class VerbWithRows(
    @Embedded val verb: VerbEntity,
    @Relation(parentColumn = "slug", entityColumn = "slug") val forms: List<FormEntity>,
    @Relation(parentColumn = "slug", entityColumn = "slug") val translation: TranslationEntity,
    @Relation(parentColumn = "slug", entityColumn = "slug") val synonyms: List<SynonymEntity>,
)

/** Room gives a relation's rows in no set order, so the display order (mood, tense, form) is restored here. */
fun VerbWithRows.toEntities(): VerbEntities =
    VerbEntities(
        verb = verb,
        forms = forms.sortedWith(compareBy({ it.moodPos }, { it.tensePos }, { it.formPos })),
        translation = translation,
        synonyms = synonyms.sortedBy { it.position },
        formSearch = emptyList(),
    )
