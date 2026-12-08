package com.vamvisions.verbeclair.detekt

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import dev.detekt.api.Config
import dev.detekt.test.TestConfig
import dev.detekt.test.lint
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class PositionalLiteralArgumentTest {
    private val rule = PositionalLiteralArgument(Config.empty)

    @Test
    fun `reports a positional boolean in a call with several arguments`() {
        val findings = rule.lint("val task = registerVerification(name, true)")

        assertThat(findings).hasSize(1)
        assertThat(findings.first().message).contains("registerVerification")
    }

    @Test
    fun `reports a positional null and a positional empty string standing for none`() {
        val code =
            """
            val anchor = ScrollAnchor(code, null)
            val label = Label(text, "")
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(2)
    }

    @Test
    fun `reports each positional literal of one call`() {
        assertThat(rule.lint("val item = Item(slug, false, null)")).hasSize(2)
    }

    @Test
    fun `points at the argument and quotes the literal in the message`() {
        listOf("true", "null", "\"\"").forEach { literal ->
            val finding = rule.lint("val task = registerVerification(name, $literal)").single()

            assertThat(finding.entity.ktElement?.text, name = literal).isEqualTo(literal)
            assertThat(finding.message, name = literal)
                .isEqualTo(
                    "The positional $literal passed to 'registerVerification' does not say what it means. " +
                        "Name the argument (for example `name = $literal`).",
                )
        }
    }

    @Test
    fun `reports a literal in a call nested inside another call's arguments`() {
        val findings = rule.lint("val result = outer(inner(x, true))")

        assertThat(findings).hasSize(1)
        assertThat(findings.single().message).contains("'inner'")
    }

    @Test
    fun `does not report a positional number or character`() {
        val code =
            """
            val size = Box(width, 1)
            val mark = Glyph(font, 'c')
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report named literals`() {
        assertThat(rule.lint("val task = registerVerification(name, deviceTask = true)")).isEmpty()
    }

    @Test
    fun `does not report the only argument of a call`() {
        assertThat(rule.lint("val flag = MutableStateFlow(false)")).isEmpty()
    }

    @Test
    fun `does not count a trailing lambda as an argument`() {
        assertThat(rule.lint("val text = parts.joinToString(\"\") { it.text }")).isEmpty()
    }

    @Test
    fun `does not report a variable or a non-empty string`() {
        assertThat(rule.lint("val label = Label(text, enabled, \"none\")")).isEmpty()
    }

    @Test
    fun `does not report the elements of a collection builder`() {
        assertThat(rule.lint("val choices = listOf(true, false)")).isEmpty()
    }

    @Test
    fun `does not report any callee of the default ignored list`() {
        listOf(
            "listOf",
            "listOfNotNull",
            "mutableListOf",
            "arrayListOf",
            "setOf",
            "setOfNotNull",
            "mutableSetOf",
            "hashSetOf",
            "linkedSetOf",
            "arrayOf",
            "arrayOfNulls",
            "booleanArrayOf",
            "sequenceOf",
            "persistentListOf",
            "persistentSetOf",
            "Pair",
            "Triple",
        ).forEach { callee ->
            assertThat(rule.lint("val values = $callee(true, null)"), name = callee).isEmpty()
        }
    }

    @Test
    fun `quotes a raw empty string as an empty string`() {
        val finding = rule.lint("val task = registerVerification(name, \"\"\"\"\"\")").single()

        assertThat(finding.message).contains("The positional \"\" passed to 'registerVerification'")
    }

    @Test
    fun `does not report a callee listed as ignored, such as a Java constructor`() {
        val scoped = PositionalLiteralArgument(TestConfig("ignoredCallees" to listOf("FileOutputStream")))

        assertThat(scoped.lint("val out = FileOutputStream(file, true)")).isEmpty()
        assertThat(rule.lint("val out = FileOutputStream(file, true)")).hasSize(1)
    }

    @Test
    fun `fires in a main source and is excluded in test sources`(
        @TempDir root: Path,
    ) {
        val scoped = PositionalLiteralArgument(TestConfig(*MAIN_SOURCES_ONLY))
        val code = "val task = registerVerification(name, true)"

        assertThat(scoped.lintAt(root, MAIN_SOURCE_PATH, code)).hasSize(1)
        assertThat(scoped.lintAt(root, UNIT_TEST_PATH, code)).isEmpty()
        assertThat(scoped.lintAt(root, INSTRUMENTATION_TEST_PATH, code)).isEmpty()
    }
}
