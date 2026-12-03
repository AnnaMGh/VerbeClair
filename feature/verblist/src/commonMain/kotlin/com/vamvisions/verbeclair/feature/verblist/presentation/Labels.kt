package com.vamvisions.verbeclair.feature.verblist.presentation

import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.AuxiliaryFilter
import com.vamvisions.verbeclair.core.domain.verb.GroupBy
import com.vamvisions.verbeclair.core.domain.verb.SortOrder
import com.vamvisions.verbeclair.core.presentation.verb.label
import com.vamvisions.verbeclair.feature.verblist.generated.resources.Res
import com.vamvisions.verbeclair.feature.verblist.generated.resources.active_by_auxiliary
import com.vamvisions.verbeclair.feature.verblist.generated.resources.active_by_group
import com.vamvisions.verbeclair.feature.verblist.generated.resources.active_by_reflexive
import com.vamvisions.verbeclair.feature.verblist.generated.resources.chip_non_reflexive
import com.vamvisions.verbeclair.feature.verblist.generated.resources.chip_reflexive
import com.vamvisions.verbeclair.feature.verblist.generated.resources.group_by_auxiliary
import com.vamvisions.verbeclair.feature.verblist.generated.resources.group_by_group
import com.vamvisions.verbeclair.feature.verblist.generated.resources.group_by_none
import com.vamvisions.verbeclair.feature.verblist.generated.resources.group_by_reflexive
import com.vamvisions.verbeclair.feature.verblist.generated.resources.sort_a_to_z
import com.vamvisions.verbeclair.feature.verblist.generated.resources.sort_most_frequent
import com.vamvisions.verbeclair.feature.verblist.generated.resources.sort_z_to_a
import org.jetbrains.compose.resources.StringResource

/** Filter chip label in the sheet and the active choices row (Figma 10:519, 10:320). */
fun AuxiliaryFilter.label(): StringResource =
    when (this) {
        AuxiliaryFilter.AVOIR -> Auxiliary.AVOIR.label()
        AuxiliaryFilter.ETRE -> Auxiliary.ETRE.label()
    }

fun reflexiveChipLabel(reflexive: Boolean): StringResource =
    if (reflexive) Res.string.chip_reflexive else Res.string.chip_non_reflexive

/** Group by chip label in the sheet. */
fun GroupBy.label(): StringResource =
    when (this) {
        GroupBy.NONE -> Res.string.group_by_none
        GroupBy.GROUP -> Res.string.group_by_group
        GroupBy.AUXILIARY -> Res.string.group_by_auxiliary
        GroupBy.REFLEXIVE -> Res.string.group_by_reflexive
    }

fun SortOrder.label(): StringResource =
    when (this) {
        SortOrder.A_TO_Z -> Res.string.sort_a_to_z
        SortOrder.Z_TO_A -> Res.string.sort_z_to_a
        SortOrder.MOST_FREQUENT -> Res.string.sort_most_frequent
    }

/** Chip label of an active choice (L-6): "être", "Non-reflexive", "By group", "Most frequent". */
fun ActiveChoice.label(): StringResource =
    when (this) {
        is ActiveChoice.Group -> {
            group.label()
        }

        is ActiveChoice.Auxiliary -> {
            auxiliary.label()
        }

        is ActiveChoice.Reflexive -> {
            reflexiveChipLabel(reflexive)
        }

        is ActiveChoice.Grouping -> {
            when (groupBy) {
                GroupBy.NONE -> Res.string.group_by_none
                GroupBy.GROUP -> Res.string.active_by_group
                GroupBy.AUXILIARY -> Res.string.active_by_auxiliary
                GroupBy.REFLEXIVE -> Res.string.active_by_reflexive
            }
        }

        is ActiveChoice.Sort -> {
            sort.label()
        }
    }
