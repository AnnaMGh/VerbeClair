package com.vamvisions.verbeclair.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression

/**
 * Reports an `items(…)` or `itemsIndexed(…)` call that passes no `key` (good practice "lists use
 * stable keys").
 *
 * Without a key, a lazy list identifies an item by its position: an insertion or a removal moves
 * the scroll position and the remembered state to the wrong item. A call that passes only a named
 * `count` (skeleton placeholders) has no data to key on and is not reported.
 */
class LazyItemsWithoutKey(config: Config) :
    Rule(
        config,
        "Lazy list and grid items pass a stable key.",
    ) {
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val callee = expression.calleeExpression?.text ?: return
        if (callee !in ITEMS_CALLS) return

        val argumentNames = expression.valueArguments.mapNotNull { it.getArgumentName()?.asName?.asString() }
        if (KEY in argumentNames) return
        if (COUNT in argumentNames) return
        // items(key = …) passed positionally is the second argument after the data.
        val positional =
            expression.valueArgumentList
                ?.arguments
                .orEmpty()
                .filterNot { it.isNamed() }
        if (positional.size >= POSITIONAL_KEY_ARGUMENTS) return

        report(
            Finding(
                Entity.from(expression),
                "'$callee' passes no key. Pass key = { it.id } (a stable, unique value), so a change in the " +
                    "list keeps the scroll position and each item's state.",
            ),
        )
    }

    private companion object {
        val ITEMS_CALLS = setOf("items", "itemsIndexed")
        const val KEY = "key"
        const val COUNT = "count"
        const val POSITIONAL_KEY_ARGUMENTS = 2
    }
}
