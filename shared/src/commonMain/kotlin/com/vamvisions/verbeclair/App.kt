package com.vamvisions.verbeclair

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.vamvisions.verbeclair.core.designsystem.theme.VerbeClairTheme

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
        AppShell(startVerbSlug = startVerbSlug, onRestartApp = onRestartApp)
    }
}
