package com.vamvisions.verbeclair.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtLambdaExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtParameter

/**
 * Reports a composable parameter named `onAction` or `on…Click` whose default is an empty lambda
 * (good practice "required callbacks").
 *
 * A caller that passes the state and forgets the handler then gets a button that does nothing
 * instead of a compile error. A caller that wants a no-op writes `{}` itself. Matched by name
 * because the rule cannot know which callbacks a component needs; click handlers and the MVI
 * `onAction` always are, while hooks such as `onTitleRowHeightChange` are optional by nature.
 */
class RequiredCallbackDefaultsToNoOp(config: Config) :
    Rule(
        config,
        "A click handler or onAction is required: never default it to an empty lambda.",
    ) {
    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)
        if (!function.isComposable()) return

        function.valueParameters
            .filter { parameter -> parameter.name?.let(::isRequiredCallbackName) == true }
            .filter { parameter -> parameter.defaultsToEmptyLambda() }
            .forEach { parameter ->
                report(
                    Finding(
                        Entity.from(parameter),
                        "'${parameter.name}' of '${function.name}' defaults to {}. Make it required, so a caller " +
                            "that forgets it gets a compile error; a caller that wants a no-op passes {} itself.",
                    ),
                )
            }
    }

    private fun KtParameter.defaultsToEmptyLambda(): Boolean {
        val lambda = defaultValue as? KtLambdaExpression ?: return false
        return lambda.bodyExpression?.statements?.isEmpty() == true
    }

    private fun isRequiredCallbackName(name: String): Boolean =
        name == ON_ACTION || (name.startsWith(ON) && name.endsWith(CLICK) && name.length > ON.length + CLICK.length)

    private companion object {
        const val ON_ACTION = "onAction"
        const val ON = "on"
        const val CLICK = "Click"
    }
}
