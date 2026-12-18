package com.vamvisions.verbeclair.feature.verbtest.presentation

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import kotlin.test.Test

/** The two Figma states of the setup screen, without a ViewModel. */
@OptIn(ExperimentalTestApi::class)
class VerbTestScreenTest {

    private fun ComposeUiTest.show(moods: List<MoodUi>) =
        setContent {
            VerbeClairTheme {
                VerbTestScreen(
                    state = VerbTestState(slug = "terminer", infinitive = "terminer", moods = moods),
                    onAction = {},
                    onBackClick = {},
                )
            }
        }

    private fun ComposeUiTest.checkbox(mood: String) = onNode(isToggleable() and hasContentDescription(mood))

    @Test
    fun theFirstTestShowsWhichTensesAreChosen() =
        runComposeUiTest {
            show(previewFirstTest)

            checkbox("Infinitif").assertIsOff()
            checkbox("Indicatif").assertIsOn()
            onNodeWithText("Passé composé").assertIsSelected()
            onNodeWithText("Passé simple").assertIsNotSelected()
        }

    @Test
    fun aMoodThatIsOffGreysItsChips() =
        runComposeUiTest {
            show(previewMoodOff)

            checkbox("Conditionnel").assertIsOff()
            onAllNodesWithText("Présent").onFirst().assertIsNotEnabled().assertIsNotSelected()
            checkbox("Subjonctif").assertIsOn()
            onAllNodesWithText("Présent")[1].assertIsEnabled().assertIsSelected()
        }
}
