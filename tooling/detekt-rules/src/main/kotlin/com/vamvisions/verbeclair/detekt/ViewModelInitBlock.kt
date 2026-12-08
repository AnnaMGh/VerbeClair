package com.vamvisions.verbeclair.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtClass

/**
 * Reports an `init` block in a class that extends `ViewModel` (good practice "no work in `init`").
 *
 * Work started in `init` runs as soon as the ViewModel is created, even when nothing is shown,
 * and a test cannot set anything up before it runs. Derive the state from the flows with
 * `stateIn(…, WhileSubscribed(5_000))`, or start the loads from `.onStart { }` on the exposed
 * state, guarded by a flag so they run once.
 */
class ViewModelInitBlock(config: Config) :
    Rule(
        config,
        "A ViewModel starts no work in init: derive the state from flows or start it in onStart.",
    ) {
    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        if (!klass.extendsViewModel()) return

        klass.getAnonymousInitializers().forEach { initializer ->
            report(
                Finding(
                    Entity.from(initializer),
                    "'${klass.name}' does work in init. Derive the state with stateIn(…, WhileSubscribed(5_000)), " +
                        "or start the loads from .onStart { } on the exposed state, guarded so they run once.",
                ),
            )
        }
    }

    private fun KtClass.extendsViewModel(): Boolean =
        superTypeListEntries.any { entry ->
            entry.typeReference
                ?.text
                ?.substringBefore('<')
                ?.substringAfterLast('.') == VIEW_MODEL
        }

    private companion object {
        const val VIEW_MODEL = "ViewModel"
    }
}
