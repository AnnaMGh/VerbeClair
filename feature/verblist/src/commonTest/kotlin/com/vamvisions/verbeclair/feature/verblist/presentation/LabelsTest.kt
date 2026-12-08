package com.vamvisions.verbeclair.feature.verblist.presentation

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.AuxiliaryFilter
import com.vamvisions.verbeclair.core.domain.verb.GroupBy
import com.vamvisions.verbeclair.core.domain.verb.ListChoices
import com.vamvisions.verbeclair.core.domain.verb.ListFilters
import com.vamvisions.verbeclair.core.domain.verb.SortOrder
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.domain.verb.VerbListItem
import com.vamvisions.verbeclair.core.presentation.verb.META_SEPARATOR
import com.vamvisions.verbeclair.core.presentation.verb.label
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getString
import kotlin.test.Test

/** The labels table (Notion section 6) and the active choices row (L-6), in English. */
class LabelsTest {

    @Test
    fun allerMetaLine() =
        runTest {
            val aller = verb(VerbGroup.III, Auxiliary.ETRE, reflexive = false, frequency = 1_300.0)

            assertThat(meta(aller)).isEqualTo("3rd group · être · non-reflexive · very common")
        }

    @Test
    fun bothAuxiliariesLabel() =
        runTest {
            val passer = verb(VerbGroup.I, Auxiliary.BOTH, reflexive = false, frequency = 400.0)

            assertThat(meta(passer)).isEqualTo("1st group · avoir or être · non-reflexive · very common")
        }

    @Test
    fun reflexiveLabel() =
        runTest {
            val sAppeler = verb(VerbGroup.I, Auxiliary.ETRE, reflexive = true, frequency = 0.5)

            assertThat(meta(sAppeler)).isEqualTo("1st group · être · reflexive · rare")
        }

    @Test
    fun activeChoicesInRowOrder() =
        runTest {
            val choices =
                ListChoices(
                    filters = ListFilters(auxiliaries = setOf(AuxiliaryFilter.ETRE), reflexive = setOf(false)),
                    groupBy = GroupBy.GROUP,
                    sort = SortOrder.MOST_FREQUENT,
                )

            assertThat(
                choices.activeChoices().map { getString(it.label()) },
            ).isEqualTo(listOf("être", "Non-reflexive", "By group", "Most frequent"))
        }

    @Test
    fun everyChoiceHasItsOwnLabel() =
        runTest {
            assertThat(VerbGroup.entries.map { getString(it.label()) }).isEqualTo(listOf("1st group", "2nd group", "3rd group"))
            assertThat(AuxiliaryFilter.entries.map { getString(it.label()) }).isEqualTo(listOf("avoir", "être"))
            assertThat(GroupBy.entries.map { getString(it.label()) }).isEqualTo(listOf("None", "Group", "Auxiliary", "Reflexive"))
            assertThat(SortOrder.entries.map { getString(it.label()) }).isEqualTo(listOf("A → Z", "Z → A", "Most frequent"))
            assertThat(
                listOf(GroupBy.GROUP, GroupBy.AUXILIARY, GroupBy.REFLEXIVE).map {
                    getString(ActiveChoice.Grouping(it).label())
                },
            ).isEqualTo(listOf("By group", "By auxiliary", "By reflexive"))
        }

    @Test
    fun defaultChoicesHaveNoActiveChoice() {
        assertThat(ListChoices.Default.activeChoices()).isEmpty()
    }

    @Test
    fun removingAChoiceRestoresItsDefault() {
        val choices =
            ListChoices(
                filters = ListFilters(groups = setOf(VerbGroup.I, VerbGroup.II)),
                groupBy = GroupBy.AUXILIARY,
                sort = SortOrder.Z_TO_A,
            )

        assertThat(choices.without(ActiveChoice.Group(VerbGroup.I)).filters.groups).isEqualTo(setOf(VerbGroup.II))
        assertThat(choices.without(ActiveChoice.Grouping(GroupBy.AUXILIARY)).groupBy).isEqualTo(GroupBy.NONE)
        assertThat(choices.without(ActiveChoice.Sort(SortOrder.Z_TO_A)).sort).isEqualTo(SortOrder.A_TO_Z)
    }

    @Test
    fun sectionsFollowTheGrouping() =
        runTest {
            val monter = verb(VerbGroup.I, Auxiliary.BOTH, reflexive = false, frequency = 50.0)

            assertThat(monter.section(GroupBy.NONE)).isNull()
            assertThat(getString(monter.section(GroupBy.GROUP)!!.title)).isEqualTo("1st group")
            assertThat(getString(monter.section(GroupBy.AUXILIARY)!!.title)).isEqualTo("avoir or être")
            assertThat(getString(monter.section(GroupBy.REFLEXIVE)!!.title)).isEqualTo("non-reflexive")
        }

    private suspend fun meta(item: VerbListItem): String =
        item
            .toUi()
            .meta
            .map { getString(it) }
            .joinToString(META_SEPARATOR)

    /** The ids key the section headers, so each value of a grouping needs its own. */
    @Test
    fun eachGroupingValueHasItsOwnSectionId() {
        val groups = VerbGroup.entries.map { verb(it, Auxiliary.AVOIR, false, 1.0).section(GroupBy.GROUP)?.id }
        val auxiliaries = Auxiliary.entries.map { verb(VerbGroup.I, it, false, 1.0).section(GroupBy.AUXILIARY)?.id }
        val reflexive = listOf(false, true).map { verb(VerbGroup.I, Auxiliary.AVOIR, it, 1.0).section(GroupBy.REFLEXIVE)?.id }

        val ids = groups + auxiliaries + reflexive
        assertThat(ids.toSet().size, name = "ids: $ids").isEqualTo(ids.size)
        assertThat(verb(VerbGroup.I, Auxiliary.AVOIR, false, 1.0).section(GroupBy.NONE)).isNull()
    }

    private fun verb(
        group: VerbGroup,
        auxiliary: Auxiliary,
        reflexive: Boolean,
        frequency: Double,
    ) = VerbListItem("slug", "infinitive", group, reflexive, auxiliary, frequency)
}
