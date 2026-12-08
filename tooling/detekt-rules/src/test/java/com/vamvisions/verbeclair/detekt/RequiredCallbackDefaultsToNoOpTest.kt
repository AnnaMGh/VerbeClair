package com.vamvisions.verbeclair.detekt

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import dev.detekt.api.Config
import dev.detekt.test.TestConfig
import dev.detekt.test.lint
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class RequiredCallbackDefaultsToNoOpTest {
    private val rule = RequiredCallbackDefaultsToNoOp(Config.empty)

    @Test
    fun `reports onAction defaulting to an empty lambda`() {
        val code =
            """
            @Composable
            fun VerbListScreen(state: VerbListState, onAction: (VerbListAction) -> Unit = {}) {}
            """.trimIndent()

        val findings = rule.lint(code)

        assertThat(findings).hasSize(1)
        assertThat(findings.first().message).contains("onAction")
        assertThat(findings.first().message).contains("VerbListScreen")
    }

    @Test
    fun `reports at the parameter, not at the function`() {
        val code =
            """
            @Composable
            fun Row(title: String, onRowClick: () -> Unit = {}) {}
            """.trimIndent()

        val findings = rule.lint(code)

        assertThat(findings).hasSize(1)
        assertThat(
            findings
                .first()
                .entity.ktElement
                ?.text,
        ).isEqualTo("onRowClick: () -> Unit = {}")
    }

    @Test
    fun `reports each callback that defaults to an empty lambda`() {
        val code =
            """
            @Composable
            fun Row(onEditClick: () -> Unit = {}, onDeleteClick: () -> Unit = {}) {}
            """.trimIndent()

        val findings = rule.lint(code)

        assertThat(findings).hasSize(2)
        assertThat(findings.map { it.entity.ktElement?.text })
            .containsExactly("onEditClick: () -> Unit = {}", "onDeleteClick: () -> Unit = {}")
    }

    @Test
    fun `reports a click handler with a one-letter name between on and Click`() {
        val code =
            """
            @Composable
            fun Row(onXClick: () -> Unit = {}) {}
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `reports a composable declared inside another function`() {
        val code =
            """
            fun host() {
                @Composable
                fun Row(onRowClick: () -> Unit = {}) {}
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `does not report a click name that does not start with on`() {
        val code =
            """
            @Composable
            fun Row(handleRowClick: () -> Unit = {}) {}
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report a click name with on only in the middle`() {
        // "buttonClick" contains "on" ("butt-on"), but not as its prefix.
        val code =
            """
            @Composable
            fun Row(buttonClick: () -> Unit = {}) {}
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report a name that only starts with onAction`() {
        val code =
            """
            @Composable
            fun Row(onActionDone: () -> Unit = {}) {}
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report a click handler of a function that is not composable`() {
        assertThat(rule.lint("fun helper(onRowClick: () -> Unit = {}) {}")).isEmpty()
    }

    @Test
    fun `reports a click handler defaulting to an empty lambda`() {
        val code =
            """
            @Composable
            fun TenseCard(title: String, onSpeakerClick: () -> Unit = {}, modifier: Modifier = Modifier) {}
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `does not report required callbacks`() {
        val code =
            """
            @Composable
            fun TenseCard(onSpeakerClick: () -> Unit, onAction: (Action) -> Unit) {}
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report an optional hook that is not a click handler`() {
        val code =
            """
            @Composable
            fun Header(onTitleRowHeightChange: (Int) -> Unit = {}, onClickable: () -> Unit = {}) {}
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report a default that does something`() {
        val code =
            """
            @Composable
            fun Row(onRowClick: () -> Unit = { println("tap") }) {}
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report a function that is not composable`() {
        assertThat(rule.lint("fun helper(onClick: () -> Unit = {}) {}")).isEmpty()
    }

    @Test
    fun `does not report a bare onClick`() {
        // "onClick" alone has no name between "on" and "Click"; Material's own wrappers use it.
        val code =
            """
            @Composable
            fun Wrapper(onClick: () -> Unit = {}) {}
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `fires in a main source and is excluded in test sources`(
        @TempDir root: Path,
    ) {
        val scoped = RequiredCallbackDefaultsToNoOp(TestConfig(*MAIN_SOURCES_ONLY))
        val code = "@Composable\nfun Row(onRowClick: () -> Unit = {}) {}"

        assertThat(scoped.lintAt(root, MAIN_SOURCE_PATH, code)).hasSize(1)
        assertThat(scoped.lintAt(root, UNIT_TEST_PATH, code)).isEmpty()
    }
}
