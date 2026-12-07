package com.vamvisions.verbeclair.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType

/**
 * Reports a preview that does not call a composable declared in its own file.
 *
 * A preview is documentation of the composable beside it. Kept in a separate
 * `*Previews.kt` file it drifts from what it shows: the composable changes, the
 * file nobody opens does not. The preview must call at least one non-preview
 * composable that this file declares; calling only wrappers and helpers from
 * other files (a theme, a preview frame) does not count, and neither does a
 * private helper that only previews call and that calls no such composable: that
 * is a preview frame kept in the same file, not the composable being previewed.
 * A private helper that does call a composable of this file, directly or through
 * another helper, counts: the preview shows that composable, and the helper only
 * saves repeating its arguments.
 */
class PreviewInSameFileAsComposable(config: Config) :
    Rule(
        config,
        "A preview lives in the file of the composable it previews.",
    ) {
    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)
        if (!function.isPreview()) return

        val production =
            function.containingKtFile
                .collectDescendantsOfType<KtNamedFunction>()
                .filter { it.isComposable() && !it.isPreview() }
        val calledByProduction =
            production
                .flatMap { it.collectDescendantsOfType<KtCallExpression>() }
                .mapNotNull { it.calleeExpression?.text }
                .toSet()
        val declaredHere = production.filter { !it.isPrivate() || it.name in calledByProduction }
        val previewed = declaredHere.mapNotNull { it.name }.toMutableSet()
        // A private helper joins them once it calls one of them, so a chain of helpers reaches the composable too.
        do {
            val before = previewed.size
            production
                .filter { helper -> helper.isPrivate() && helper.callNames().any { it in previewed } }
                .mapNotNullTo(previewed) { it.name }
        } while (previewed.size > before)
        if (function.callNames().any { it in previewed }) return

        report(
            Finding(
                Entity.from(function),
                "Move '${function.name}' into the file that declares the composable it previews. " +
                    "A preview that calls no composable of its own file drifts from what it shows.",
            ),
        )
    }

    private fun KtNamedFunction.isPrivate() = hasModifier(KtTokens.PRIVATE_KEYWORD)

    private fun KtNamedFunction.callNames(): List<String> =
        collectDescendantsOfType<KtCallExpression>().mapNotNull { it.calleeExpression?.text }
}
