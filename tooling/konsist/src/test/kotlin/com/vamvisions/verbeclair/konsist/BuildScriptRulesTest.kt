package com.vamvisions.verbeclair.konsist

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.isEmpty
import assertk.assertions.isFalse
import assertk.assertions.isNotEmpty
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test
import java.io.File

/**
 * Build scripts use the type-safe accessors (R12 and good practice "type-safe accessors"): modules
 * through `projects.…`, libraries and plugins through the version catalog (`libs.…`).
 *
 * Konsist parses `.kt` files only, so the `*.gradle.kts` scripts and the `build-logic` sources are
 * read as text. The guard test fails when the walk finds no scripts, so a broken walk cannot pass.
 */
class BuildScriptRulesTest {
    @Test
    fun `the walk reads the root script, a module script and build-logic`() {
        val paths = buildScripts().map { it.relativeTo(repoRoot()).invariantSeparatorsPath }

        assertThat(paths).contains("build.gradle.kts")
        assertThat(paths).contains("shared/build.gradle.kts")
        assertThat(paths.any { it.startsWith("build-logic/") && it.endsWith(".kt") }).isTrue()
    }

    @Test
    fun `no build script names a module by its path string`() {
        assertThat(violations(PROJECT_PATH)).isEmpty()
    }

    @Test
    fun `no build script declares a dependency by its coordinates`() {
        assertThat(violations(COORDINATES)).isEmpty()
    }

    @Test
    fun `every allowed coordinate still exists in its script`() {
        ALLOWED_COORDINATES.forEach { (path, coordinates) ->
            assertThat(File(repoRoot(), path).readText()).contains(coordinates)
        }
    }

    @Test
    fun `the patterns match the forms they forbid and nothing else`() {
        assertThat(PROJECT_PATH.containsMatchIn("""implementation(project(":core:domain"))""")).isTrue()
        assertThat(PROJECT_PATH.containsMatchIn("""bundle(project(path = ":core:database", configuration = "x"))""")).isTrue()
        assertThat(PROJECT_PATH.containsMatchIn("implementation(projects.core.domain)")).isFalse()
        assertThat(PROJECT_PATH.containsMatchIn("""bundle(project(projects.core.database.path, "x"))""")).isFalse()
        assertThat(COORDINATES.containsMatchIn(""""io.ktor:ktor-client-core:3.1.0"""")).isTrue()
        assertThat(COORDINATES.containsMatchIn(""""io.ktor:ktor-client-core:${'$'}ktorVersion"""")).isTrue()
        assertThat(COORDINATES.containsMatchIn(""""io.ktor:ktor-client-core:${'$'}{libs.versions.ktor.get()}"""")).isTrue()
        assertThat(COORDINATES.containsMatchIn("implementation(libs.ktor.client.core)")).isFalse()
        assertThat(COORDINATES.containsMatchIn(""""verbeclair:ktlint"""")).isFalse()
    }

    private fun violations(pattern: Regex): List<String> {
        val scripts = buildScripts()
        assertThat(scripts).isNotEmpty()
        return scripts.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                "${file.relativeTo(repoRoot())}:${index + 1}: ${line.trim()}".takeIf {
                    pattern.containsMatchIn(line) && !line.isAllowed(file)
                }
            }
        }
    }

    private fun String.isAllowed(file: File): Boolean {
        val path = file.relativeTo(repoRoot()).invariantSeparatorsPath
        return ALLOWED_COORDINATES.any { (allowedPath, coordinates) -> path == allowedPath && contains(coordinates) }
    }

    private fun buildScripts(): List<File> =
        repoRoot()
            .walkTopDown()
            .onEnter { it.name !in SKIPPED_DIRECTORIES }
            .filter { it.isFile }
            .filter { file ->
                val path = file.relativeTo(repoRoot()).invariantSeparatorsPath
                file.name.endsWith(".gradle.kts") || (path.startsWith("build-logic/") && file.extension == "kt")
            }.toList()

    private fun repoRoot(): File =
        generateSequence(File(System.getProperty("user.dir")).absoluteFile) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }

    private companion object {
        val SKIPPED_DIRECTORIES = setOf("build", ".git", ".gradle", ".claude", ".kotlin")
        val PROJECT_PATH = Regex("""project\(\s*(path\s*=\s*)?":""")
        val COORDINATES = Regex(""""[A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+:[^"\s]+"""")

        // build-logic names the two AGP and Kotlin plugin jars by coordinates on purpose: a catalog alias for
        // them clashes with the accessor other projects already generate (see the comment in that script).
        val ALLOWED_COORDINATES =
            listOf(
                "build-logic/build.gradle.kts" to "com.android.tools.build:gradle:",
                "build-logic/build.gradle.kts" to "org.jetbrains.kotlin:kotlin-gradle-plugin:",
            )
    }
}
