package com.vamvisions.verbeclair

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme
import com.vamvisions.verbeclair.core.presentation.window.WindowLayout
import com.vamvisions.verbeclair.core.presentation.window.currentWindowLayout
import com.vamvisions.verbeclair.feature.verbtest.presentation.VerbTestRoot

/**
 * The app root: the shell in the VerbeClair theme, following the system appearance (N-5). [startVerbSlug] is a verb
 * to open at launch, used when the app restarted itself from that verb; [onRestartApp] is the platform's restart,
 * which the screen calls with the verb to come back to (null where the platform cannot restart the app).
 */
@Composable
fun App(
    darkTheme: Boolean = isSystemInDarkTheme(),
    startVerbSlug: String? = null,
    onRestartApp: ((slug: String) -> Unit)? = null,
) {
    VerbeClairTheme(darkTheme = darkTheme) {
        AppHost(startVerbSlug = startVerbSlug, onRestartApp = onRestartApp)
    }
}

private const val SHELL_STATE_KEY = "shell"

/**
 * The shell, or the test of a verb over all of it, without bar or rail (NV-3). What the shell shows is kept above the
 * switch, so closing the test returns to the same place.
 */
@Composable
internal fun AppHost(
    layout: WindowLayout = currentWindowLayout(),
    navigator: ThreePaneScaffoldNavigator<String> = rememberVerbsNavigator(layout),
    startVerbSlug: String? = null,
    onRestartApp: ((slug: String) -> Unit)? = null,
) {
    var testSlug by rememberSaveable { mutableStateOf<String?>(null) }
    val slug = testSlug

    val gridState = rememberLazyGridState()
    val scrolls = rememberSaveable(saver = DetailScrollStates.Saver) { DetailScrollStates() }
    val shellState = rememberSaveableStateHolder()

    if (slug == null) {
        shellState.SaveableStateProvider(SHELL_STATE_KEY) {
            AppShell(layout = layout, navigator = navigator) { contentModifier ->
                VerbsPanes(
                    navigator = navigator,
                    layout = layout,
                    onTestClick = { testSlug = it },
                    gridState = gridState,
                    scrolls = scrolls,
                    modifier = contentModifier,
                    startVerbSlug = startVerbSlug,
                    onRestartApp = onRestartApp,
                )
            }
        }
    } else {
        VerbTestRoot(slug = slug, onClose = { testSlug = null })
    }
}
