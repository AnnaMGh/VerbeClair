package com.vamvisions.verbeclair.core.presentation.verb

import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.presentation.generated.resources.Res
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_auxiliary_avoir
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_auxiliary_both
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_auxiliary_etre
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_frequency_common
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_frequency_rare
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_frequency_uncommon
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_frequency_very_common
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_group_1
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_group_2
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_group_3
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_non_reflexive
import com.vamvisions.verbeclair.core.presentation.generated.resources.label_reflexive
import org.jetbrains.compose.resources.StringResource

/** Separator of the meta line parts (L-8, D-1). */
const val META_SEPARATOR = " · "

// Lowest occurrences per million words of each frequency label.
private const val VERY_COMMON_FROM = 100.0
private const val COMMON_FROM = 10.0
private const val UNCOMMON_FROM = 1.0

fun VerbGroup.label(): StringResource =
    when (this) {
        VerbGroup.I -> Res.string.label_group_1
        VerbGroup.II -> Res.string.label_group_2
        VerbGroup.III -> Res.string.label_group_3
    }

fun Auxiliary.label(): StringResource =
    when (this) {
        Auxiliary.AVOIR -> Res.string.label_auxiliary_avoir
        Auxiliary.ETRE -> Res.string.label_auxiliary_etre
        Auxiliary.BOTH -> Res.string.label_auxiliary_both
    }

fun reflexiveLabel(reflexive: Boolean): StringResource =
    if (reflexive) Res.string.label_reflexive else Res.string.label_non_reflexive

/** Occurrences per million words: 100 or more very common, 10 or more common, 1 or more uncommon, else rare. */
fun frequencyLabel(frequency: Double): StringResource =
    when {
        frequency >= VERY_COMMON_FROM -> Res.string.label_frequency_very_common
        frequency >= COMMON_FROM -> Res.string.label_frequency_common
        frequency >= UNCOMMON_FROM -> Res.string.label_frequency_uncommon
        else -> Res.string.label_frequency_rare
    }

/** The meta line of a verb (labels table, Notion section 6): group, auxiliary, reflexive and frequency. */
fun verbMetaLabels(
    group: VerbGroup,
    auxiliary: Auxiliary,
    reflexive: Boolean,
    frequency: Double,
): List<StringResource> = listOf(group.label(), auxiliary.label(), reflexiveLabel(reflexive), frequencyLabel(frequency))
