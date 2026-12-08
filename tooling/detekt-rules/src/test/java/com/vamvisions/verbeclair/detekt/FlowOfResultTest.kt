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

class FlowOfResultTest {
    private val rule = FlowOfResult(Config.empty)

    @Test
    fun `reports a Flow of Result as a return type`() {
        val findings = rule.lint("interface Repo { fun observe(): Flow<Result<Verb, DataError>> }")

        assertThat(findings).hasSize(1)
        assertThat(findings.first().message).contains("Result")
    }

    @Test
    fun `reports every stream type, read-only and mutable`() {
        listOf("Flow", "StateFlow", "SharedFlow", "MutableStateFlow", "MutableSharedFlow").forEach { stream ->
            val findings = rule.lint("class Holder { val values: $stream<Result<Int, DataError>> = TODO() }")

            assertThat(findings, name = stream).hasSize(1)
        }
    }

    @Test
    fun `reports an EmptyResult element`() {
        val findings = rule.lint("class Holder { val events: SharedFlow<EmptyResult<DataError>> = TODO() }")

        assertThat(findings).hasSize(1)
        assertThat(findings.single().message).contains("wraps each emission in EmptyResult.")
    }

    @Test
    fun `reports a nullable Result element`() {
        assertThat(rule.lint("interface Repo { fun observe(): Flow<Result<Verb, DataError>?> }")).hasSize(1)
    }

    @Test
    fun `reports a stream nested inside another type`() {
        val findings = rule.lint("interface Repo { fun observeAll(): List<Flow<Result<Verb, DataError>>> }")

        assertThat(findings).hasSize(1)
        assertThat(
            findings
                .single()
                .entity.ktElement
                ?.text,
        ).isEqualTo("Flow<Result<Verb, DataError>>")
    }

    @Test
    fun `points at the stream type and quotes it whole in the message`() {
        val finding = rule.lint("interface Repo { fun observe(): Flow<Result<Verb, DataError>> }").single()

        assertThat(finding.entity.ktElement?.text).isEqualTo("Flow<Result<Verb, DataError>>")
        assertThat(finding.message).contains("'Flow<Result<Verb, DataError>>' wraps each emission in Result.")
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
    fun `does not report a Result inside a type that is not a stream`() {
        listOf("List", "Deferred").forEach { wrapper ->
            val findings = rule.lint("interface Repo { fun all(): $wrapper<Result<Verb, DataError>> }")

            assertThat(findings, name = wrapper).isEmpty()
        }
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
