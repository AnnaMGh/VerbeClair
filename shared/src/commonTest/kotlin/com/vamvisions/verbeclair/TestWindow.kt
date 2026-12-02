package com.vamvisions.verbeclair

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout

/**
 * The size of the test window for [layout]: a tablet in list–detail, so the details pane has room beside the 360 dp
 * list, and the whole window otherwise. One modifier on one box, so changing the layout does not rebuild the composition.
 */
internal fun windowSize(layout: WindowLayout): Modifier =
    if (layout == WindowLayout.ListDetail) Modifier.requiredSize(834.dp, 1194.dp) else Modifier.fillMaxSize()
