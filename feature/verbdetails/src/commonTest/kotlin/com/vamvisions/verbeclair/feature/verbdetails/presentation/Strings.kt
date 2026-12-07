package com.vamvisions.verbeclair.feature.verbdetails.presentation

import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

/**
 * The text of a string resource, read like the screen reads it. Tests look nodes up with this, so a change of
 * wording in the strings file does not break them; they only fail when the wrong string is shown.
 */
internal fun string(resource: StringResource, vararg args: Any): String = runBlocking { getString(resource, *args) }
