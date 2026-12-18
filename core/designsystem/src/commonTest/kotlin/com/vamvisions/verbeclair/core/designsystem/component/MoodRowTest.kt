package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MoodRowTest {
    private val taps = mutableListOf<String>()
    private val checkbox = isToggleable() and hasContentDescription("Indicatif")

    @Composable
    private fun Row(checked: Boolean, expanded: Boolean) {
        VerbeClairTheme {
            MoodRow(
                mood = "Indicatif",
                checked = checked,
                expanded = expanded,
                tenses = listOf(MoodRowTense("Présent", selected = true), MoodRowTense("Imparfait", selected = false)),
                onCheckedChange = { taps += "checked $it" },
                onExpandedChange = { taps += "expanded $it" },
                onTenseClick = { taps += "tense $it" },
            )
        }
    }

    @Test
    fun anOnExpandedRowReportsItsCheckboxArrowAndChips() =
        runComposeUiTest {
            setContent { Row(checked = true, expanded = true) }

            onNode(checkbox)
                .assertIsOn()
                .assertWidthIsAtLeast(48.dp)
                .assertHeightIsAtLeast(48.dp)
                .performClick()
            onNodeWithText("Présent").assertIsSelected().assertTouchHeightIsEqualTo(48.dp)
            onNodeWithText("Imparfait").assertIsNotSelected().assertIsEnabled().performClick()
            onNodeWithText("Indicatif").performSemanticsAction(SemanticsActions.Collapse)

            assertThat(taps).containsExactly("checked false", "tense 1", "expanded false")
        }

    @Test
    fun anOffRowShowsItsChipsUnselectedAndNotTappable() =
        runComposeUiTest {
            setContent { Row(checked = false, expanded = true) }

            onNode(checkbox).assertIsOff()
            onNodeWithText("Présent").assertIsNotEnabled().assertIsNotSelected().performClick()

            assertThat(taps).containsExactly()
        }

    @Test
    fun aCollapsedRowHidesItsChipsAndExpandsOnTap() =
        runComposeUiTest {
            setContent { Row(checked = true, expanded = false) }

            onNodeWithText("Présent").assertDoesNotExist()
            onNodeWithText("Indicatif").performClick()

            assertThat(taps).containsExactly("expanded true")
        }
}
