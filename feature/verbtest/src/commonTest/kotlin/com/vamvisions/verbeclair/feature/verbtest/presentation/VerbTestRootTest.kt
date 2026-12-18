package com.vamvisions.verbeclair.feature.verbtest.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.designsystem.generated.resources.app_bar_back
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.feature.verbtest.generated.resources.Res
import com.vamvisions.verbeclair.feature.verbtest.generated.resources.test_setup_last_score
import com.vamvisions.verbeclair.feature.verbtest.generated.resources.test_setup_not_tested
import com.vamvisions.verbeclair.feature.verbtest.generated.resources.test_setup_title
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import com.vamvisions.verbeclair.core.designsystem.generated.resources.Res as DsRes

private fun string(resource: StringResource, vararg args: Any): String = runBlocking { getString(resource, *args) }

/** The setup screen with its real ViewModel. */
@OptIn(ExperimentalTestApi::class)
class VerbTestRootTest {
    private var closes = 0
    private val indicatif = isToggleable() and hasContentDescription("Indicatif")

    @Test
    fun showsTheSetupOfANeverTestedVerbAndTogglesAMood() =
        runComposeUiTest {
            val viewModel = VerbTestViewModel(FakeCatalog(), FakeScores())
            setContent {
                VerbeClairTheme { VerbTestRoot(slug = "terminer", onClose = { closes++ }, viewModel = viewModel) }
            }

            onNodeWithText(string(Res.string.test_setup_title, "terminer")).assertExists()
            onNodeWithText(string(Res.string.test_setup_not_tested)).assertExists()
            onNode(indicatif).assertIsOn().performClick()
            onNode(indicatif).assertIsOff()
        }

    @Test
    fun showsTheLastScoreAndBackClosesAndForgetsTheSelection() =
        runComposeUiTest {
            val viewModel = VerbTestViewModel(FakeCatalog(), FakeScores(mapOf("terminer" to 80)))
            setContent {
                VerbeClairTheme { VerbTestRoot(slug = "terminer", onClose = { closes++ }, viewModel = viewModel) }
            }
            onNodeWithText(string(Res.string.test_setup_last_score, 80)).assertExists()

            onNodeWithContentDescription(string(DsRes.string.app_bar_back)).performClick()

            assertThat(closes).isEqualTo(1)
            assertThat(viewModel.state.value).isEqualTo(VerbTestState())
        }
}
