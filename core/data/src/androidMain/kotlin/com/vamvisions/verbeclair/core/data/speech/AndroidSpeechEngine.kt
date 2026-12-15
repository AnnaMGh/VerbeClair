package com.vamvisions.verbeclair.core.data.speech

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * The device's `TextToSpeech` voice in `fr-FR` (D-13). It reports a failed start only when there is no engine; a
 * missing French voice is [hasFrenchVoice] being false, so the engine stays to be asked again after an install. The
 * app manifest declares the TTS service, without which Android 11+ hides every engine.
 */
internal class AndroidSpeechEngine(context: Context, onInit: (success: Boolean) -> Unit) : SpeechEngine {

    private val textToSpeech: TextToSpeech =
        TextToSpeech(context) { status -> onInit(status == TextToSpeech.SUCCESS) }

    override fun hasFrenchVoice(): Boolean = textToSpeech.setLanguage(Locale.FRANCE) >= TextToSpeech.LANG_AVAILABLE

    override fun speak(text: String) {
        // The older flags for "synthesize on the device", which keep the default voice (D-13: no network call).
        @Suppress("DEPRECATION")
        val parameters =
            Bundle().apply {
                putString(TextToSpeech.Engine.KEY_FEATURE_EMBEDDED_SYNTHESIS, "true")
                putString(TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS, "false")
            }
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, parameters, text)
    }

    override fun stop() {
        textToSpeech.stop()
    }

    override fun shutdown() {
        textToSpeech.shutdown()
    }
}
