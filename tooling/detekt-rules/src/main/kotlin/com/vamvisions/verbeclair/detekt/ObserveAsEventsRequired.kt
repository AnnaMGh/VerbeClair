package com.vamvisions.verbeclair.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType

/**
 * Reports a `LaunchedEffect` that collects a flow.
 *
 * One-time events go through the project's `ObserveAsEvents` helper, which ties
 * collection to the lifecycle and drops nothing on the way. A bare
 * `LaunchedEffect` + `collect` keeps collecting while the screen is in the
 * background and delivers events no one is there to see.
 *
 * A flow built with `snapshotFlow` follows Compose state, such as a scroll position, and has no events to drop, so
 * collecting it inside the effect is the usual way to react to that state and is not reported.
 */
class ObserveAsEventsRequired(config: Config) :
    Rule(
        config,
        "One-time events are observed through ObserveAsEvents, not a LaunchedEffect that collects.",
    ) {
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeExpression?.text != LAUNCHED_EFFECT) return

        val collects =
            expression.lambdaArguments
                .flatMap { it.collectDescendantsOfType<KtDotQualifiedExpression>() }
                .any { it.selectorExpression?.let(::isCollectCall) == true && !it.isFlowOfComposeState() }
        if (!collects) return

        report(
            Finding(
                Entity.from(expression),
                "Collect this through ObserveAsEvents so collection " +
                    "follows the lifecycle.",
            ),
        )
    }

    /** True when the flow being collected starts from `snapshotFlow { }`, however many operators follow it. */
    private fun KtDotQualifiedExpression.isFlowOfComposeState(): Boolean {
        var receiver = receiverExpression
        while (receiver is KtDotQualifiedExpression) receiver = receiver.receiverExpression
        return (receiver as? KtCallExpression)?.calleeExpression?.text == SNAPSHOT_FLOW
    }

    private fun isCollectCall(selector: org.jetbrains.kotlin.psi.KtExpression): Boolean =
        (selector as? KtCallExpression)?.calleeExpression?.text in COLLECT_FUNCTIONS

    private companion object {
        const val LAUNCHED_EFFECT = "LaunchedEffect"
        const val SNAPSHOT_FLOW = "snapshotFlow"
        val COLLECT_FUNCTIONS = setOf("collect", "collectLatest")
    }
}
