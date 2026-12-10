package com.vamvisions.verbeclair.feature.verbdetails.presentation

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import java.util.Locale
import kotlin.test.Test

/**
 * The screen in French and Romanian, with the app language the Root reads itself (D-16, N-6): the common tests
 * cannot change the language, so the device language is set here.
 */
@OptIn(ExperimentalTestApi::class)
class VerbDetailsLanguageTest {
    private val original = Locale.getDefault()

    /** Runs [assertions] on the Root over [verb] in [language], and puts the device language back afterwards. */
    private fun runIn(
        language: String,
        verb: VerbDetails?,
        assertions: AndroidComposeUiTest<ComponentActivity>.() -> Unit,
    ) {
        try {
            val catalog = FakeDetailsCatalog().apply { emit(verb) }
            val viewModel =
                VerbDetailsViewModel(catalog, FakeFavouritesRepository(), FakeTestScoreRepository(), FakeFormSpeaker())
            runAndroidComposeUiTest<ComponentActivity> {
                // Set once the activity is up: launching it resets the default locale to the device's.
                val locale = Locale.forLanguageTag(language)
                Locale.setDefault(locale)
                val configuration = Configuration(activity!!.resources.configuration).apply { setLocale(locale) }
                setContent {
                    CompositionLocalProvider(LocalConfiguration provides configuration) {
                        VerbeClairTheme {
                            VerbDetailsRoot(
                                slug = "terminer",
                                onBackClick = {},
                                onSynonymClick = {},
                                onBackToListClick = {},
                                onTestClick = {},
                                layout = WindowLayout.Compact,
                                viewModel = viewModel,
                            )
                        }
                    }
                }
                waitForIdle()
                assertions()
            }
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun aRomanianAppTagsTheEnglishText() =
        runIn("ro", PreviewData.terminer) {
            onNodeWithText("Sinonime").assertExists()
            onAllNodesWithContentDescription("în engleză").assertCountEquals(2)
        }

    @Test
    fun aFrenchAppHasNoTag() =
        runIn("fr", PreviewData.terminer) {
            onNodeWithText("Synonymes").assertExists()
            onAllNodesWithContentDescription("en anglais").assertCountEquals(0)
        }

    @Test
    fun theListenLabelIsFrenchOrRomanian() {
        runIn("fr", PreviewData.terminer) {
            onNodeWithContentDescription("Écouter : je termine").assertExists()
        }
        runIn("ro", PreviewData.terminer) {
            onNodeWithContentDescription("Ascultă: je termine").assertExists()
        }
    }

    @Test
    fun theUnavailableStateIsFrench() =
        runIn("fr", verb = null) {
            onNodeWithText("Ce verbe n’est plus disponible").assertExists()
            onNodeWithText("Retour à la liste").assertExists()
        }
}
