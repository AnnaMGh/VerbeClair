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

class LazyItemsWithoutKeyTest {
    private val rule = LazyItemsWithoutKey(Config.empty)

    @Test
    fun `reports items without a key`() {
        val code =
            """
            fun content(scope: LazyListScope, verbs: List<Verb>) {
                scope.items(verbs) { verb -> Row(verb) }
            }
            """.trimIndent()

        val findings = rule.lint(code)

        assertThat(findings).hasSize(1)
        assertThat(findings.first().message).contains("items")
        assertThat(findings.first().message).contains("key = { it.id }")
    }

    @Test
    fun `reports at the items call`() {
        val code =
            """
            fun content(scope: LazyListScope, verbs: List<Verb>) {
                scope.items(verbs) { verb -> Row(verb) }
            }
            """.trimIndent()

        val findings = rule.lint(code)

        assertThat(findings).hasSize(1)
        assertThat(
            findings
                .first()
                .entity.ktElement
                ?.text,
        ).isEqualTo("items(verbs) { verb -> Row(verb) }")
    }

    @Test
    fun `reports itemsIndexed without a key`() {
        val code =
            """
            fun content(scope: LazyListScope, verbs: List<Verb>) {
                scope.itemsIndexed(items = verbs) { index, verb -> Row(verb) }
            }
            """.trimIndent()

        val findings = rule.lint(code)

        assertThat(findings).hasSize(1)
        assertThat(findings.first().message).contains("'itemsIndexed'")
    }

    @Test
    fun `reports items inside a LazyColumn content lambda`() {
        val code =
            """
            @Composable
            fun VerbList(verbs: List<Verb>) {
                LazyColumn { items(verbs) { verb -> Row(verb) } }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `reports items whose only other argument is a named contentType`() {
        val code =
            """
            fun content(scope: LazyListScope, verbs: List<Verb>) {
                scope.items(verbs, contentType = { "verb" }) { verb -> Row(verb) }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `does not report items with a named key`() {
        val code =
            """
            fun content(scope: LazyListScope, verbs: List<Verb>) {
                scope.items(verbs, key = { it.id }) { verb -> Row(verb) }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report items with a positional key`() {
        val code =
            """
            fun content(scope: LazyListScope, verbs: List<Verb>) {
                scope.items(verbs, { it.id }) { verb -> Row(verb) }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report count-only placeholders`() {
        val code =
            """
            fun skeleton(scope: LazyListScope) {
                scope.items(count = 6) { SkeletonRow() }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `fires in a main source and is excluded in test sources`(
        @TempDir root: Path,
    ) {
        val scoped = LazyItemsWithoutKey(TestConfig(*MAIN_SOURCES_ONLY))
        val code = "fun content(scope: LazyListScope, verbs: List<Verb>) { scope.items(verbs) { Row(it) } }"

        assertThat(scoped.lintAt(root, MAIN_SOURCE_PATH, code)).hasSize(1)
        assertThat(scoped.lintAt(root, UNIT_TEST_PATH, code)).isEmpty()
    }
}
