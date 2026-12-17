package com.vamvisions.verbeclair.core.designsystem.component

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isBetween
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import com.vamvisions.verbeclair.core.designsystem.icon.VerbeClairIcons
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class VerbDetailsComponentsTest {

    // App bar

    @Test
    fun appBarWithoutATitleShowsOnlyTheBackButton() =
        runComposeUiTest {
            var backs = 0
            setContent { VerbeClairTheme { VerbeClairAppBar(onBackClick = { backs++ }) } }
            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .assertCountEquals(0)
            onAllNodes(hasClickAction()).assertCountEquals(1)
            onNodeWithContentDescription("Back").performClick()
            assertThat(backs).isEqualTo(1)
        }

    @Test
    fun appBarTitleFollowsTheBackButton() =
        runComposeUiTest {
            setContent { VerbeClairTheme { VerbeClairAppBar(onBackClick = {}, title = "aller") } }
            // Figma 7:56: 4 dp, the 48 dp back button, then 12 dp.
            onNodeWithText("aller").assertLeftPositionInRootIsEqualTo(64.dp)
        }

    // Mood header

    @Test
    fun moodHeaderIsAHeading() =
        runComposeUiTest {
            setContent { VerbeClairTheme { MoodHeader(mood = "Indicatif") } }
            onNode(isHeading()).assertExists()
            onNodeWithText("Indicatif").assert(isHeading())
        }

    // Conjugation row and tense card

    @Test
    fun conjugationRowIsReadAsOneText() =
        runComposeUiTest {
            setContent { VerbeClairTheme { ConjugationRow(parts = regular) } }
            assertTextNodes("je termine")
            onNodeWithText("termin").assertDoesNotExist()
        }

    @Test
    fun aRowWithoutAListenActionHasNoButton() =
        runComposeUiTest {
            setContent { VerbeClairTheme { ConjugationRow(parts = regular) } }

            onAllNodes(hasClickAction()).assertCountEquals(0)
        }

    @Test
    fun theListenButtonIsLabelledWithTheWholeFormAndCallsOncePerTap() =
        runComposeUiTest {
            var taps = 0
            setContent { VerbeClairTheme { ConjugationRow(parts = regular, onListen = { taps++ }) } }

            onNodeWithContentDescription("Listen: je termine")
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .performClick()

            assertThat(taps).isEqualTo(1)
            assertTextNodes("je termine")
        }

    /** X-08: the icon is dimmed, yet a tap still arrives so the screen can say why nothing is spoken. */
    @Test
    fun aDisabledListenButtonStillCallsOnTap() =
        runComposeUiTest {
            var taps = 0
            setContent {
                VerbeClairTheme { ConjugationRow(parts = regular, onListen = { taps++ }, listenEnabled = false) }
            }

            onNodeWithContentDescription("Listen: je termine").assertIsEnabled().performClick()

            assertThat(taps).isEqualTo(1)
        }

    @Test
    fun theListenIconIsDimmedOnlyWhenListeningIsDisabled() =
        runComposeUiTest {
            var enabled by mutableStateOf(true)
            setContent {
                VerbeClairTheme { ConjugationRow(parts = regular, onListen = {}, listenEnabled = enabled) }
            }
            val button = onNodeWithContentDescription("Listen: je termine")
            button.assert(SemanticsMatcher.expectValue(ListenDimmed, expectedValue = false))

            enabled = false

            button.assert(SemanticsMatcher.expectValue(ListenDimmed, expectedValue = true))
        }

    @Test
    fun aSnackbarWithAnActionCallsItOnTap() =
        runComposeUiTest {
            var actions = 0
            setContent {
                VerbeClairTheme {
                    VerbeClairSnackbar(
                        message = "No French voice installed",
                        icon = VerbeClairIcons.CloudOff,
                        action = VerbeClairSnackbarAction("Install") { actions++ },
                    )
                }
            }

            onNodeWithText("No French voice installed").assertExists()
            onNodeWithText("Install").performClick()

            assertThat(actions).isEqualTo(1)
        }

    @Test
    fun aSnackbarWithoutAnActionHasNoButton() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme { VerbeClairSnackbar(message = "Hello", icon = VerbeClairIcons.Alert) }
            }

            onAllNodes(hasClickAction()).assertCountEquals(0)
        }

    /** Figma 7:63: the row stays 28 dp high, while the 18 dp icon takes taps over 48 dp. */
    @Test
    fun theListenButtonHasALargeTouchAreaAndDoesNotGrowTheRow() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    ConjugationRow(parts = regular, onListen = {}, modifier = Modifier.testTag("row"))
                }
            }

            onNodeWithTag("row").assertHeightIsEqualTo(28.dp)
            onNodeWithContentDescription("Listen: je termine")
                .assertTouchHeightIsEqualTo(48.dp)
                .assertTouchWidthIsEqualTo(48.dp)
        }

    /** The button keeps its own size and overflows the icon's slot, so its state layer is not cut to 18 dp. */
    @Test
    fun theListenButtonIsLargerThanItsSlot() =
        runComposeUiTest {
            setContent { VerbeClairTheme { ConjugationRow(parts = regular, onListen = {}) } }

            val button = onNodeWithContentDescription("Listen: je termine").getUnclippedBoundsInRoot()
            assertThat(button.width.value).isGreaterThan(18f)
        }

    @Test
    fun aLongFormWrapsAndLeavesTheListenButtonAtTheEndOfTheRow() =
        runComposeUiTest {
            val long = listOf(ConjugationPart("qu'il se soit appelé / qu'elle se soit appelée", ConjugationPartKind.Stem))
            setContent {
                VerbeClairTheme {
                    ConjugationRow(parts = long, onListen = {}, modifier = Modifier.width(200.dp).testTag("row"))
                }
            }

            val row = onNodeWithTag("row").getUnclippedBoundsInRoot()
            val button =
                onNodeWithContentDescription("Listen: ", substring = true).getUnclippedBoundsInRoot()
            // The centre of the 18 dp slot, 9 dp inside the row's right edge.
            val centre = (button.left.value + button.right.value) / 2
            assertThat(centre).isBetween(row.right.value - 10f, row.right.value - 8f)
        }

    @Test
    fun aTenseCardReportsTheRowThatWasTapped() =
        runComposeUiTest {
            val taps = mutableListOf<Int>()
            setContent {
                VerbeClairTheme {
                    TenseCard(
                        tense = "Présent",
                        rows = listOf(regular, listOf(ConjugationPart("tu vas", ConjugationPartKind.Stem))),
                        onListen = { taps += it },
                    )
                }
            }

            onNodeWithContentDescription("Listen: tu vas").performClick()

            assertThat(taps).containsExactly(1)
        }

    @Test
    fun onlyTheEndingPartIsBoldInTheEndingColour() =
        runComposeUiTest {
            var ending = Color.Unspecified
            var context = Color.Unspecified
            var stem = Color.Unspecified
            setContent {
                VerbeClairTheme(darkTheme = false) {
                    ending = VerbeClairTheme.extendedColors.ending
                    context = MaterialTheme.colorScheme.onSurfaceVariant
                    stem = MaterialTheme.colorScheme.onSurface
                    ConjugationRow(parts = regular)
                }
            }
            val spans = spansOf("je termine")
            assertThat(spans.map { Triple(it.first, it.second.color, it.second.fontWeight) })
                .containsExactly(
                    Triple("je ", context, FontWeight.Normal),
                    Triple("termin", stem, FontWeight.Normal),
                    Triple("e", ending, FontWeight.Bold),
                )
        }

    @Test
    fun aRowWithoutAnEndingHasNoHighlight() =
        runComposeUiTest {
            setContent { VerbeClairTheme { ConjugationRow(parts = irregular) } }
            assertThat(spansOf("je vais").filter { it.second.fontWeight == FontWeight.Bold }).isEmpty()
        }

    @Test
    fun tenseCardShowsTheTenseThenEachRowAsOneText() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme { TenseCard(tense = "Présent", rows = listOf(regular, irregular)) }
            }
            assertTextNodes("Présent", "je termine", "je vais")
        }

    // Text keeps the full Figma line height, also on a single line.

    @Test
    fun moodHeaderIsAsHighAsInFigma() =
        runComposeUiTest {
            setContent { VerbeClairTheme { MoodHeader(mood = "Indicatif", modifier = Modifier.testTag(TAG)) } }
            onNodeWithTag(TAG).assertHeightIsEqualTo(64.dp)
        }

    @Test
    fun conjugationRowIsAsHighAsInFigma() =
        runComposeUiTest {
            setContent { VerbeClairTheme { ConjugationRow(parts = regular, modifier = Modifier.testTag(TAG)) } }
            onNodeWithTag(TAG).assertHeightIsEqualTo(28.dp)
        }

    @Test
    fun tenseCardIsAsHighAsInFigma() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    TenseCard(tense = "Présent", rows = List(3) { regular }, modifier = Modifier.testTag(TAG))
                }
            }
            onNodeWithTag(TAG).assertHeightIsEqualTo(142.dp)
        }

    // Synonym chip

    @Test
    fun synonymChipRunsItsClickActionOnce() =
        runComposeUiTest {
            var clicks = 0
            setContent { VerbeClairTheme { SynonymChip(label = "finir", onClick = { clicks++ }) } }
            onNodeWithText("finir")
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .performClick()
            assertThat(clicks).isEqualTo(1)
        }

    @Test
    fun synonymChipHasA48DpTouchTarget() =
        runComposeUiTest {
            setContent { VerbeClairTheme { SynonymChip(label = "finir", onClick = {}) } }
            onNodeWithText("finir").assertTouchHeightIsEqualTo(48.dp)
        }

    // Language fallback tag

    @Test
    fun languageFallbackTagIsReadAsInEnglish() =
        runComposeUiTest {
            setContent { VerbeClairTheme { LanguageFallbackTag() } }
            onNodeWithContentDescription("in English").assertExists()
            onNodeWithText("EN").assertDoesNotExist()
        }

    /** The texts a screen reader meets, one per node, in order. */
    private fun ComposeUiTest.assertTextNodes(vararg expected: String) {
        val texts =
            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
                .fetchSemanticsNodes()
                .map { node -> node.config[SemanticsProperties.Text].joinToString("|") { it.text } }
        assertThat(texts).containsExactly(*expected)
    }

    private fun ComposeUiTest.spansOf(text: String): List<Pair<String, SpanStyle>> {
        val written = onNodeWithText(text).fetchSemanticsNode().config[SemanticsProperties.Text].single()
        return written.spanStyles.map { written.text.substring(it.start, it.end) to it.item }
    }

    private companion object {
        const val TAG = "component"
        val regular =
            listOf(
                ConjugationPart("je ", ConjugationPartKind.Context),
                ConjugationPart("termin", ConjugationPartKind.Stem),
                ConjugationPart("e", ConjugationPartKind.Ending),
            )
        val irregular =
            listOf(
                ConjugationPart("je ", ConjugationPartKind.Context),
                ConjugationPart("vais", ConjugationPartKind.Stem),
            )
    }
}
