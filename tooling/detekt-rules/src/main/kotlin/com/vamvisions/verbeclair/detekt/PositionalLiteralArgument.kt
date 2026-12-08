package com.vamvisions.verbeclair.detekt

import dev.detekt.api.Config
import dev.detekt.api.Configuration
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import dev.detekt.api.config
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtStringTemplateExpression

/**
 * Reports a positional `true`, `false`, `null` or `""` argument in a call that takes two or more
 * arguments inside its parentheses (Notion rule R25). A trailing lambda does not count, so
 * `joinToString("") { it.text }` is a one-argument call.
 *
 * At the call site such a value says nothing about what it means: `register(task, true)` or
 * `ScrollAnchor(code, null)` forces the reader to open the callee. Naming it
 * (`register(task, deviceTask = true)`) costs a few characters and removes the question. A call
 * with a single argument is left alone, because the function name usually says what the one
 * value is (`MutableStateFlow(false)`), and so are the vararg builders in [ignoredCallees],
 * whose arguments are elements rather than options.
 *
 * The rule reads syntax only, so it does not know whether the callee is Kotlin or Java. Kotlin
 * forbids named arguments on a Java callee, so a Java callee that takes such a literal (for
 * example `FileOutputStream(file, true)`) is listed in [ignoredCallees] rather than reported.
 * The rule cannot be resolution-backed: the type-resolving detekt tasks do not run on the
 * Kotlin Multiplatform modules, where most of the code lives.
 */
class PositionalLiteralArgument(config: Config) :
    Rule(
        config,
        "A true, false, null or empty-string argument says nothing at the call site: name it.",
    ) {
    @Configuration("simple names of callees whose positional literal arguments are not reported")
    private val ignoredCallees: List<String> by config(DEFAULT_IGNORED_CALLEES)

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val arguments = expression.valueArgumentList?.arguments.orEmpty()
        if (arguments.size < MIN_ARGUMENTS) return

        val callee = expression.calleeExpression?.text ?: return
        if (callee in ignoredCallees) return

        arguments
            .filter { !it.isNamed() }
            .forEach { argument ->
                val value = argument.getArgumentExpression() ?: return@forEach
                val literal = value.literalText() ?: return@forEach
                report(
                    Finding(
                        Entity.from(argument),
                        "The positional $literal passed to '$callee' does not say what it means. " +
                            "Name the argument (for example `name = $literal`).",
                    ),
                )
            }
    }

    private fun KtExpression.literalText(): String? =
        when {
            this is KtConstantExpression && text in BOOLEAN_OR_NULL -> text
            this is KtStringTemplateExpression && entries.isEmpty() -> "\"\""
            else -> null
        }

    private companion object {
        const val MIN_ARGUMENTS = 2
        val BOOLEAN_OR_NULL = setOf("true", "false", "null")

        val DEFAULT_IGNORED_CALLEES =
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
            )
    }
}
