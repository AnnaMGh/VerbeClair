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

class ViewModelInitBlockTest {
    private val rule = ViewModelInitBlock(Config.empty)

    @Test
    fun `reports an init block in a ViewModel`() {
        val code =
            """
            class VerbListViewModel(private val repo: Repo) : ViewModel() {
                init {
                    viewModelScope.launch { repo.load() }
                }
            }
            """.trimIndent()

        val findings = rule.lint(code)

        assertThat(findings).hasSize(1)
        assertThat(findings.first().message).contains("VerbListViewModel")
    }

    @Test
    fun `reports a ViewModel named by its qualified name and each of its init blocks`() {
        val code =
            """
            class DetailsViewModel : androidx.lifecycle.ViewModel() {
                init { println("a") }
                val state = 1
                init { println("b") }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(2)
    }

    @Test
    fun `reports at the init block, not at the class`() {
        val code =
            """
            class VerbListViewModel : ViewModel() {
                val state = 1

                init { println("a") }
            }
            """.trimIndent()

        val findings = rule.lint(code)

        assertThat(findings).hasSize(1)
        val initLine =
            findings
                .first()
                .entity.location.source.line
        assertThat(initLine).isEqualTo(4)
    }

    @Test
    fun `reports a ViewModel with a generic supertype`() {
        val code =
            """
            class DetailsViewModel : ViewModel<DetailsState>() {
                init { println("a") }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `reports a ViewModel that also implements an interface`() {
        val code =
            """
            class DetailsViewModel : ViewModel(), Closeable {
                init { println("a") }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `reports a ViewModel listed after an interface`() {
        val code =
            """
            class DetailsViewModel : Closeable, ViewModel() {
                init { println("a") }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `does not report a supertype whose name only ends in ViewModel`() {
        val code =
            """
            class DetailsViewModel(app: Application) : AndroidViewModel(app) {
                init { println("a") }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `reports a ViewModel nested in another class`() {
        val code =
            """
            class Outer {
                class InnerViewModel : ViewModel() {
                    init { println("a") }
                }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).hasSize(1)
    }

    @Test
    fun `does not report an init block in a class without a supertype`() {
        val code =
            """
            class Cache {
                init { println("ready") }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report a ViewModel without an init block`() {
        val code =
            """
            class VerbListViewModel(repo: Repo) : ViewModel() {
                val state = repo.observe().stateIn(viewModelScope, WhileSubscribed(5_000), null)
            }
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report an init block in a class that is not a ViewModel`() {
        val code =
            """
            class Cache : BaseViewModelHelper() {
                init { println("ready") }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `does not report a supertype whose name only starts with ViewModel`() {
        val code =
            """
            class Owner : ViewModelStoreOwner {
                init { println("ready") }
            }
            """.trimIndent()

        assertThat(rule.lint(code)).isEmpty()
    }

    @Test
    fun `fires in a main source and is excluded in test sources`(
        @TempDir root: Path,
    ) {
        val scoped = ViewModelInitBlock(TestConfig(*MAIN_SOURCES_ONLY))
        val code = "class AViewModel : ViewModel() { init { println(1) } }"

        assertThat(scoped.lintAt(root, MAIN_SOURCE_PATH, code)).hasSize(1)
        assertThat(scoped.lintAt(root, UNIT_TEST_PATH, code)).isEmpty()
    }
}
