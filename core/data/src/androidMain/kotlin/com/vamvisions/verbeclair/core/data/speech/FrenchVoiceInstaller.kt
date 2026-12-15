package com.vamvisions.verbeclair.core.data.speech

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech

private const val TTS_SETTINGS_ACTION = "com.android.settings.TTS_SETTINGS"

/**
 * Opens the system's voice-data installation (X-08 "Install"). A device with no screen for it gets the text-to-speech
 * settings instead; with neither, nothing happens. [startActivity] is told to start a new task, as it may be the
 * application context. `resolveActivity` is not used: Android 11+ would need one more `<queries>` entry for it.
 */
internal fun installFrenchVoice(startActivity: (Intent) -> Unit) {
    val install = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        startActivity(install)
    } catch (_: ActivityNotFoundException) {
        val settings = Intent(TTS_SETTINGS_ACTION).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(settings)
        } catch (_: ActivityNotFoundException) {
            // No screen to open: the snackbar stays and the user can install a voice from the system settings.
        }
    }
}

internal fun Context.installFrenchVoice() = installFrenchVoice(::startActivity)
