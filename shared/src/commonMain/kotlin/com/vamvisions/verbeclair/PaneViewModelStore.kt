package com.vamvisions.verbeclair

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

/**
 * Gives [content] its own ViewModel store for as long as [key] stays the same, and clears it when [key] changes or
 * [content] leaves the composition.
 *
 * The tablet pane is composed inside the list's navigation entry, which is the start destination and is never popped.
 * A ViewModel created there would stay in that entry's store for the whole session, one per verb opened, each one still
 * observing the database. With this store a ViewModel lives only while its verb is shown.
 */
@Composable
internal fun PaneViewModelStore(key: Any, content: @Composable () -> Unit) {
    val owner = remember(key) { PaneViewModelStoreOwner() }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner, content = content)
}

private class PaneViewModelStoreOwner : ViewModelStoreOwner {

    override val viewModelStore = ViewModelStore()
}
