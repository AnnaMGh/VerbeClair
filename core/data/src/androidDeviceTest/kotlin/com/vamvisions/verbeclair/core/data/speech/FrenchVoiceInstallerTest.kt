package com.vamvisions.verbeclair.core.data.speech

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.IntentFilter
import android.speech.tts.TextToSpeech
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import kotlin.test.Test

/** The "Install" action of the no-French-voice snackbar (X-08) on a real device. */
class FrenchVoiceInstallerTest {

    @Test
    fun theVoiceDataInstallationIsSentToTheSystem() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        // The monitor takes the intent and does not start the system screen.
        val monitor =
            instrumentation.addMonitor(IntentFilter(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA), null, true)
        try {
            instrumentation.targetContext.installFrenchVoice()

            assertThat(monitor.hits).isEqualTo(1)
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }

    @Test
    fun theInstallationIsStartedInANewTask() {
        val sent = mutableListOf<Intent>()

        installFrenchVoice { sent += it }

        assertThat(sent.map { it.action }).containsExactly(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
        assertThat(sent.single().flags and Intent.FLAG_ACTIVITY_NEW_TASK).isEqualTo(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    @Test
    fun withoutAnInstallationScreenTheTextToSpeechSettingsOpen() {
        val sent = mutableListOf<String?>()

        installFrenchVoice { intent ->
            sent += intent.action
            if (intent.action == TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA) throw ActivityNotFoundException()
        }

        assertThat(sent).containsExactly(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA, "com.android.settings.TTS_SETTINGS")
    }

    @Test
    fun withNoScreenAtAllNothingHappensAndTheAppDoesNotCrash() {
        val sent = mutableListOf<String?>()

        installFrenchVoice { intent ->
            sent += intent.action
            throw ActivityNotFoundException()
        }

        assertThat(sent).hasSize(2)
    }
}
