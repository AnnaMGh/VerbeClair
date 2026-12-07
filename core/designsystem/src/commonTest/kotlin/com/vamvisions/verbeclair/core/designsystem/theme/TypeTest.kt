package com.vamvisions.verbeclair.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Density
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNotNull
import kotlin.test.Test
import kotlin.test.assertEquals

/** Figma text styles (design.md D3): weight, size / line height / letter spacing in sp. */
@OptIn(ExperimentalTestApi::class)
class TypeTest {

    private val fullLineHeight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

    private fun assertStyle(
        name: String,
        style: TextStyle,
        weight: FontWeight,
        size: Float,
        line: Float,
        tracking: Float,
    ) {
        assertEquals(weight, style.fontWeight, "$name weight")
        assertEquals(size, style.fontSize.value, "$name size")
        assertEquals(line, style.lineHeight.value, "$name line height")
        assertEquals(tracking, style.letterSpacing.value, "$name letter spacing")
        assertEquals(fullLineHeight, style.lineHeightStyle, "$name keeps its whole line height")
        assertEquals(true, style.fontSize.isSp && style.lineHeight.isSp && style.letterSpacing.isSp, "$name uses sp")
    }

    @Test
    fun frauncesStyles() {
        assertStyle("Display/Verb Large", TypeTokens.DisplayVerbLarge, FontWeight.SemiBold, 34f, 40f, -0.5f)
        assertStyle("Headline/Small", TypeTokens.HeadlineSmall, FontWeight.SemiBold, 24f, 32f, 0f)
        assertStyle("Title/Verb", TypeTokens.TitleVerb, FontWeight.SemiBold, 20f, 26f, 0f)
    }

    @Test
    fun dmSansStyles() {
        assertStyle("Title/Large", TypeTokens.TitleLarge, FontWeight.SemiBold, 22f, 28f, 0f)
        assertStyle("Title/Medium", TypeTokens.TitleMedium, FontWeight.SemiBold, 16f, 24f, 0.1f)
        assertStyle("Title/Small", TypeTokens.TitleSmall, FontWeight.SemiBold, 14f, 20f, 0.1f)
        assertStyle("Label/Overline", TypeTokens.LabelOverline, FontWeight.Bold, 12f, 16f, 1.2f)
        assertStyle("Label/Large", TypeTokens.LabelLarge, FontWeight.Medium, 14f, 20f, 0.1f)
        assertStyle("Label/Medium", TypeTokens.LabelMedium, FontWeight.Medium, 12f, 16f, 0.4f)
        assertStyle("Body/Large", TypeTokens.BodyLarge, FontWeight.Normal, 16f, 24f, 0.2f)
        assertStyle("Body/Medium", TypeTokens.BodyMedium, FontWeight.Normal, 14f, 20f, 0.2f)
        assertStyle("Body/Small", TypeTokens.BodySmall, FontWeight.Normal, 12f, 16f, 0.3f)
        assertStyle("Conjugation/Form", TypeTokens.ConjugationForm, FontWeight.Normal, 16f, 24f, 0f)
        assertStyle("Conjugation/Ending", TypeTokens.ConjugationEnding, FontWeight.Bold, 16f, 24f, 0f)
    }

    @Test
    fun fontAxesMatchFigma() {
        assertEquals(1f, TypeTokens.FRAUNCES_WONK)
        assertEquals(0f, TypeTokens.FRAUNCES_SOFT)
        assertEquals(14f, TypeTokens.DM_SANS_OPTICAL_SIZE)
    }

    @Test
    fun theThemeMapsEachTokenToItsMaterialRole() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    val typography = MaterialTheme.typography
                    val roles =
                        mapOf(
                            typography.displaySmall to TypeTokens.DisplayVerbLarge,
                            typography.headlineSmall to TypeTokens.HeadlineSmall,
                            typography.titleLarge to TypeTokens.TitleLarge,
                            typography.titleMedium to TypeTokens.TitleMedium,
                            typography.titleSmall to TypeTokens.TitleSmall,
                            typography.labelLarge to TypeTokens.LabelLarge,
                            typography.labelMedium to TypeTokens.LabelMedium,
                            typography.bodyLarge to TypeTokens.BodyLarge,
                            typography.bodyMedium to TypeTokens.BodyMedium,
                            typography.bodySmall to TypeTokens.BodySmall,
                        )
                    roles.forEach { (role, token) ->
                        assertEquals(token.fontSize, role.fontSize)
                        assertEquals(token.lineHeight, role.lineHeight)
                        assertEquals(token.letterSpacing, role.letterSpacing)
                        assertEquals(token.fontWeight, role.fontWeight)
                    }
                }
            }
            waitForIdle()
        }

    @OptIn(ExperimentalTextApi::class)
    @Test
    fun frauncesTakesItsOpticalSizeAndWeightFromTheStyle() {
        val axes =
            frauncesVariations(TypeTokens.TitleVerb).settings.associate {
                it.axisName to it.toVariationValue(Density(1f))
            }

        assertThat(axes).isEqualTo(mapOf("wght" to 600f, "opsz" to 20f, "WONK" to 1f, "SOFT" to 0f))
    }

    @Test
    fun everyDmSansRoleUsesTheDmSansFamily() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    val typography = MaterialTheme.typography
                    val dmSans = typography.bodyMedium.fontFamily
                    assertThat(dmSans).isNotNull()
                    listOf(typography.titleLarge, typography.titleMedium, typography.labelLarge).forEach {
                        assertThat(it.fontFamily).isEqualTo(dmSans)
                    }
                    assertThat(typography.headlineSmall.fontFamily).isNotEqualTo(dmSans)
                }
            }
            waitForIdle()
        }

    @Test
    fun theExtendedStylesAreTheirTokensWithAFamily() =
        runComposeUiTest {
            setContent {
                VerbeClairTheme {
                    val extended = VerbeClairTheme.typography
                    val styles =
                        mapOf(
                            extended.titleVerb to TypeTokens.TitleVerb,
                            extended.labelOverline to TypeTokens.LabelOverline,
                            extended.conjugationForm to TypeTokens.ConjugationForm,
                            extended.conjugationEnding to TypeTokens.ConjugationEnding,
                        )
                    styles.forEach { (style, token) ->
                        assertThat(style.copy(fontFamily = null)).isEqualTo(token)
                        assertThat(style.fontFamily).isNotNull()
                    }
                }
            }
            waitForIdle()
        }
}

