package com.vamvisions.verbeclair.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtNullableType
import org.jetbrains.kotlin.psi.KtUserType

/**
 * Reports a stream type whose element is a `Result` (Notion rule R5).
 *
 * A one-shot call that can fail returns `Result<T, DataError>`; a stream does not wrap each
 * emission in one. `Flow<Result<…>>` gives the stream two failure channels, the wrapped error
 * and the flow's own exception, and it defeats `catch` and `retry`. A read failure ends the flow
 * with its exception and the boundary (the ViewModel) handles it once with `catch`; a failure
 * that must not end the stream is modelled in the state type instead.
 *
 * Matched by name: `Flow`, `StateFlow`, `SharedFlow` and their mutable forms whose first type
 * argument is `Result` or `EmptyResult` (the project's own and `kotlin.Result` alike), nullable
 * or not.
 */
class FlowOfResult(config: Config) :
    Rule(
        config,
        "A stream ends with its exception; it does not wrap each emission in a Result.",
    ) {
    override fun visitUserType(type: KtUserType) {
        super.visitUserType(type)
        if (type.referencedName !in STREAM_TYPES) return

        val argument =
            type.typeArguments
                .firstOrNull()
                ?.typeReference
                ?.typeElement
        val element = (argument as? KtNullableType)?.innerType ?: argument
        if (element !is KtUserType) return
        val elementName = element.referencedName ?: return
        if (elementName !in RESULT_TYPES) return

        report(
            Finding(
                Entity.from(type),
                "'${type.text}' wraps each emission in $elementName. Emit the value itself, let a " +
                    "read failure end the flow and handle it once with catch at the boundary, or model " +
                    "a failure that must not end the stream in the state type.",
            ),
        )
    }

    private companion object {
        val STREAM_TYPES = setOf("Flow", "StateFlow", "SharedFlow", "MutableStateFlow", "MutableSharedFlow")
        val RESULT_TYPES = setOf("Result", "EmptyResult")
    }
}
