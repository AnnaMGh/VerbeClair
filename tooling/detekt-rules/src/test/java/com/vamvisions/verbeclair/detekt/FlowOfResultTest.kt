package com.vamvisions.verbeclair.detekt

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import dev.detekt.api.Config
import dev.detekt.test.TestConfig
import dev.detekt.test.lint
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class FlowOfResultTest {
    private val rule = FlowOfResult(Config.empty)

    @Test
    fun `reports a Flow of Result as a return type`() {
        val findings = rule.lint("interface Repo { fun observe(): Flow<Result<Verb, DataError>> }")

        assertThat(findings).hasSize(1)
        assertThat(findings.first().message).contains("Result")
    }

    @Test
    fun `reports StateFlow, SharedFlow and EmptyResult too`() {
        val code =
            """
            class Holder {
                val state: StateFlow<Result<Int, DataError>> = TODO()
                val events: MutableSharedFlow<EmptyResult<DataError>> = TODO()
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(2)
    }

    @Test
    fun `does not report a Flow of a plain value`() {
        assertThat(rule.lint("interface Repo { fun observe(): Flow<List<Verb>> }")).isEmpty()
    }

    @Test
    fun `does not report a one-shot Result`() {
        assertThat(rule.lint("interface Repo { suspend fun load(): Result<Verb, DataError> }")).isEmpty()
    }

    @Test
    fun `fires in a main source and is excluded in test sources`(
        @TempDir root: Path,
    ) {
        val scoped = FlowOfResult(TestConfig(*MAIN_SOURCES_ONLY))
        val code = "interface Repo { fun observe(): Flow<Result<Verb, DataError>> }"

        assertThat(scoped.lintAt(root, MAIN_SOURCE_PATH, code)).hasSize(1)
        assertThat(scoped.lintAt(root, UNIT_TEST_PATH, code)).isEmpty()
    }
}
