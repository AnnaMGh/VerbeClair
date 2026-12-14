package com.vamvisions.verbeclair.core.data.speech

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionDuckOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechSynthesizerDelegateProtocol
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.setActive
import platform.darwin.NSObject

private const val FRENCH = "fr-FR"

/** `AVSpeechSynthesizer` with the `fr-FR` voice. Used from the main thread. */
@OptIn(BetaInteropApi::class)
internal class AvSpeechSynthesizer : Synthesizer {

    private var current: AVSpeechUtterance? = null
    private var onEnd: (() -> Unit)? = null

    private val delegate =
        object : NSObject(), AVSpeechSynthesizerDelegateProtocol {
            @ObjCSignatureOverride
            override fun speechSynthesizer(
                synthesizer: AVSpeechSynthesizer,
                didFinishSpeechUtterance: AVSpeechUtterance,
            ) = ended(didFinishSpeechUtterance)

            @ObjCSignatureOverride
            override fun speechSynthesizer(
                synthesizer: AVSpeechSynthesizer,
                didCancelSpeechUtterance: AVSpeechUtterance,
            ) = ended(didCancelSpeechUtterance)
        }

    private val synthesizer = AVSpeechSynthesizer().also { it.delegate = delegate }

    override val hasFrenchVoice: Boolean
        get() = AVSpeechSynthesisVoice.voiceWithLanguage(FRENCH) != null

    override fun speak(text: String, onEnd: () -> Unit) {
        if (synthesizer.speaking) synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)

        val utterance = AVSpeechUtterance(string = text)
        utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage(FRENCH)

        current = utterance
        this.onEnd = onEnd
        synthesizer.speakUtterance(utterance)
    }

    override fun stop() {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }

    /** The cancel of an older form arrives after the next one started: only the current one counts. */
    private fun ended(utterance: AVSpeechUtterance) {
        if (utterance !== current) return
        val callback = onEnd
        current = null
        onEnd = null
        callback?.invoke()
    }
}

/** Category `playback` is heard with the silent switch on; `duckOthers` lowers music instead of stopping it. */
@OptIn(ExperimentalForeignApi::class)
internal class AvSpeechAudioSession : SpeechAudioSession {

    override fun activate() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(
            AVAudioSessionCategoryPlayback,
            withOptions = AVAudioSessionCategoryOptionDuckOthers,
            error = null,
        )
        session.setActive(active = true, error = null)
    }

    override fun deactivate() {
        AVAudioSession.sharedInstance().setActive(
            active = false,
            withOptions = AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation,
            error = null,
        )
    }
}
