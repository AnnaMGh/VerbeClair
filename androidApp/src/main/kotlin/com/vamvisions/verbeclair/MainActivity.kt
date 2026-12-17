package com.vamvisions.verbeclair

import android.content.Intent
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

/** The verb the app restarted itself from, so the new process reopens it (X-08, speech that does not start). */
internal const val EXTRA_START_VERB_SLUG = "com.vamvisions.verbeclair.START_VERB_SLUG"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Only a fresh start opens the verb: a recreation (rotation) restores its own state.
        val startVerbSlug = intent.getStringExtra(EXTRA_START_VERB_SLUG).takeIf { savedInstanceState == null }
        setContent {
            App(startVerbSlug = startVerbSlug, onRestartApp = ::restartAt)
        }
    }

    /** Starts the app again in a new process on [slug]. A killed process takes its saved state with it. */
    private fun restartAt(slug: String) {
        val restart =
            Intent.makeRestartActivityTask(componentName).putExtra(EXTRA_START_VERB_SLUG, slug)
        startActivity(restart)
        Process.killProcess(Process.myPid())
    }
}
