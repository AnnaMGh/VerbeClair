package com.vamvisions.verbeclair.konsist

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoParameterDeclaration
import com.lemonappdev.konsist.api.declaration.KoPropertyDeclaration
import com.lemonappdev.konsist.api.provider.KoBaseProvider
import com.lemonappdev.konsist.api.provider.KoNameProvider
import org.junit.jupiter.api.Test

/**
 * A closed set is an enum, not a string (R26).
 *
 * The API sends its codes (mood, tense) as strings; the data layer keeps them as strings and its
 * mappers turn them into enums. Past the data layer, a `code` or `…Code` typed `String` means the
 * mapping was skipped and any typo compiles. The subjects are every property and parameter with
 * such a name outside the data layer; matching none fails, since the domain has codes.
 */
class ClosedSetRulesTest {
    @Test
    fun `codes outside the data layer are not strings`() {
        val files = ProjectScope.productionFiles.filterNot { it.isInDataLayer() }
        val properties = files.flatMap { it.properties(includeNested = true) }
        val functionParameters =
            files.flatMap { it.functions(includeNested = true, includeLocal = true) }.flatMap { it.parameters }
        val constructorParameters =
            files.flatMap { it.classes(includeNested = true) }.flatMap { it.primaryConstructor?.parameters.orEmpty() }

        val subjects: List<KoBaseProvider> =
            (properties + functionParameters + constructorParameters).filter { declaration ->
                (declaration as KoNameProvider).name.let { it == CODE || it.endsWith(CODE_SUFFIX) }
            }

        subjects.assertAll(
            rule = "codes outside the data layer are enums",
            requirement =
                "a property or parameter named `code` or `…Code` outside the data, database, dto and entity " +
                    "packages has an enum type; the data layer's mapper turns the API's string into it",
        ) { declaration -> !declaration.isString() }
    }

    private fun KoFileDeclaration.isInDataLayer(): Boolean =
        packagee
            ?.name
            .orEmpty()
            .split('.')
            .any { it in DATA_LAYER_PACKAGES }

    private fun KoBaseProvider.isString(): Boolean {
        val type =
            when (this) {
                is KoPropertyDeclaration -> type?.text
                is KoParameterDeclaration -> type.text
                else -> null
            } ?: return false
        return type.removeSuffix("?").trim() in STRING_TYPES
    }

    private companion object {
        const val CODE = "code"
        const val CODE_SUFFIX = "Code"
        val DATA_LAYER_PACKAGES = setOf("data", "database", "dto", "entity")
        val STRING_TYPES = setOf("String", "kotlin.String")
    }
}
