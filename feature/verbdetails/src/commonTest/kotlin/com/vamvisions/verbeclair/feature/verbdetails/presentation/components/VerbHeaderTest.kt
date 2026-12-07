package com.vamvisions.verbeclair.feature.verbdetails.presentation.components

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.containsExactly
import com.vamvisions.verbeclair.core.designsystem.generated.resources.favourite_add
import com.vamvisions.verbeclair.core.designsystem.generated.resources.favourite_remove
import com.vamvisions.verbeclair.core.designsystem.generated.resources.test_start
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.verb.VerbSynonym
import com.vamvisions.verbeclair.core.presentation.generated.resources.score_percent
import com.vamvisions.verbeclair.core.presentation.verb.META_SEPARATOR
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.Res
import com.vamvisions.verbeclair.feature.verbdetails.generated.resources.synonyms_title
import com.vamvisions.verbeclair.feature.verbdetails.presentation.PreviewData
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsUi
import com.vamvisions.verbeclair.feature.verbdetails.presentation.string
import com.vamvisions.verbeclair.feature.verbdetails.presentation.toUi
import kotlin.test.Test
import com.vamvisions.verbeclair.core.designsystem.generated.resources.Res as DsRes
import com.vamvisions.verbeclair.core.presentation.generated.resources.Res as CpRes

@OptIn(ExperimentalTestApi::class)
class VerbHeaderTest {
    private val clicks = mutableListOf<String>()

    private fun ComposeUiTest.show(
        verb: VerbDetailsUi = PreviewData.terminer.toUi(),
        isFavourite: Boolean = false,
        score: Int? = 80,
        appLanguage: String = "en",
    ) {
        setContent {
            VerbeClairTheme {
                VerbHeader(
                    verb = verb,
                    isFavourite = isFavourite,
                    score = score,
                    appLanguage = appLanguage,
                    onFavouriteClick = { clicks += "favourite" },
                    onTestClick = { clicks += "test" },
                    onSynonymClick = { clicks += it },
                )
            }
        }
    }

    @Test
    fun aFullHeaderShowsEveryLine() =
        runComposeUiTest {
            show()

            onNodeWithText("terminer").assertExists()
            onNodeWithText("to end").assertExists()
            onNodeWithText(
                PreviewData.terminer
                    .toUi()
                    .meta
                    .joinToString(META_SEPARATOR) { string(it) },
            ).assertExists()
            onNodeWithText("to end; to finish; to terminate").assertExists()
            onNodeWithText(string(Res.string.synonyms_title)).assertExists()
            onNodeWithText("achever").assertExists()
            onNodeWithText("finir").assertExists()
            onNodeWithText(string(CpRes.string.score_percent, 80)).assertExists()
            onNodeWithContentDescription(string(DsRes.string.favourite_add)).assertExists()
            onNodeWithContentDescription(string(DsRes.string.test_start)).assertExists()
        }

    @Test
    fun aVerbWithoutSynonymsOrScoreHidesBoth() =
        runComposeUiTest {
            show(verb = PreviewData.falloir.toUi(), score = null)

            onNodeWithText("falloir").assertExists()
            onNodeWithText(string(Res.string.synonyms_title)).assertDoesNotExist()
            onNodeWithText("%", substring = true).assertDoesNotExist()
        }

    @Test
    fun aZeroScoreIsShownAsZeroPercent() =
        runComposeUiTest {
            show(score = 0)

            onNodeWithText(string(CpRes.string.score_percent, 0)).assertExists()
        }

    @Test
    fun aVerbWithoutTranslationOrDefinitionHidesBothLines() =
        runComposeUiTest {
            show(
                verb = PreviewData.terminer.copy(translation = null, definition = null).toUi(),
                appLanguage = "ro",
            )

            onNodeWithText("to end").assertDoesNotExist()
            onNodeWithText("to end; to finish; to terminate").assertDoesNotExist()
            onAllNodesWithContentDescription("in English").assertCountEquals(0)
        }

    @Test
    fun aRomanianAppTagsTheEnglishTranslationAndDefinition() =
        runComposeUiTest {
            show(appLanguage = "ro")

            onAllNodesWithContentDescription("in English").assertCountEquals(2)
        }

    @Test
    fun aMissingDefinitionHasNoTag() =
        runComposeUiTest {
            show(verb = PreviewData.terminer.copy(definition = null).toUi(), appLanguage = "ro")

            onAllNodesWithContentDescription("in English").assertCountEquals(1)
        }

    @Test
    fun aRomanianAppDoesNotTagRomanianText() =
        runComposeUiTest {
            show(verb = PreviewData.terminer.copy(language = "ro").toUi(), appLanguage = "ro")

            onAllNodesWithContentDescription("in English").assertCountEquals(0)
        }

    @Test
    fun aFrenchAppHasNoTag() =
        runComposeUiTest {
            show(appLanguage = "fr")

            onAllNodesWithContentDescription("in English").assertCountEquals(0)
        }

    @Test
    fun anEnglishAppHasNoTag() =
        runComposeUiTest {
            show(appLanguage = "en")

            onAllNodesWithContentDescription("in English").assertCountEquals(0)
        }

    @Test
    fun aFavouriteOffersToBeRemoved() =
        runComposeUiTest {
            show(isFavourite = true)

            onNodeWithContentDescription(string(DsRes.string.favourite_remove)).assertExists()
            onNodeWithContentDescription(string(DsRes.string.favourite_add)).assertDoesNotExist()
        }

    @Test
    fun eachButtonReportsItsOwnTap() =
        runComposeUiTest {
            show()

            onNodeWithContentDescription(string(DsRes.string.favourite_add)).performClick()
            onNodeWithContentDescription(string(DsRes.string.test_start)).performClick()
            onNodeWithText("finir").performClick()

            assertThat(clicks).containsExactly("favourite", "test", "finir")
        }

    @Test
    fun aSynonymReportsItsSlugAndShowsItsInfinitive() =
        runComposeUiTest {
            show(verb = PreviewData.terminer.toUi().copy(synonyms = listOf(VerbSynonym("s-en-aller", "s'en aller"))))

            onNodeWithText("s'en aller").performClick()

            assertThat(clicks).containsExactly("s-en-aller")
        }
}
