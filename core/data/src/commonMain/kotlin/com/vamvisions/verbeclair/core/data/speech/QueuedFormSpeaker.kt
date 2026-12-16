package com.vamvisions.verbeclair.core.data.speech

import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker
import com.vamvisions.verbeclair.core.domain.speech.SpeechAvailability
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select

/** A platform voice that is not ready until it has called back. */
internal interface SpeechEngine {

    /** Whether the device has a French voice for this engine. Read again on every refresh. */
    fun hasFrenchVoice(): Boolean

    /** Says [text], dropping whatever is being said. */
    fun speak(text: String)

    fun stop()

    fun shutdown()
}

/**
 * [FormSpeaker] over an engine that starts asynchronously (design D7). The engine is started on the first tap or the
 * first [refreshAvailability] and kept. A tap or a stop made while it is starting waits for it, and only the last
 * one counts. An engine that could not start is dropped with what was waiting, so the next tap tries again, and the
 * speaker is [SpeechAvailability.Unavailable] until then. [speak], [stop] and [refreshAvailability] may be called from
 * any thread; the engine is only used from [scope]. [installVoice] opens the platform's voice installation when
 * [canInstallVoice].
 */
internal class QueuedFormSpeaker(
    private val startEngine: suspend () -> SpeechEngine?,
    scope: CoroutineScope,
    override val canInstallVoice: Boolean = false,
    private val openVoiceInstallation: () -> Unit = {},
) : FormSpeaker {

    private val _availability = MutableStateFlow(SpeechAvailability.Available)
    override val availability: StateFlow<SpeechAvailability> = _availability

    private class Tap(val text: String, val onNoFrenchVoice: () -> Unit)

    /** A tap to say, or null to stop. Conflated: only the latest request waits. */
    private val requests = Channel<Tap?>(Channel.CONFLATED)

    private val refreshes = Channel<Unit>(Channel.CONFLATED)

    init {
        scope.launch { serve() }
    }

    override fun speak(text: String, onNoFrenchVoice: () -> Unit) {
        requests.trySend(Tap(text, onNoFrenchVoice))
    }

    override fun stop() {
        requests.trySend(null)
    }

    override fun refreshAvailability() {
        refreshes.trySend(Unit)
    }

    override fun installVoice() {
        if (canInstallVoice) openVoiceInstallation()
    }

    private suspend fun serve() {
        var engine: SpeechEngine? = null
        while (true) {
            select<Unit> {
                refreshes.onReceive {
                    engine = engine ?: start()
                    engine?.let { publish(it) }
                }
                requests.onReceive { request ->
                    val running = engine
                    if (running != null) {
                        running.handle(request)
                    } else if (request != null) {
                        engine = start()
                        // Read after the start: it replaces the tap that started the engine.
                        val newer = requests.tryReceive()
                        engine?.handle(if (newer.isSuccess) newer.getOrNull() else request)
                    }
                }
            }
        }
    }

    private suspend fun start(): SpeechEngine? {
        val engine = startEngine()
        if (engine == null) _availability.update { SpeechAvailability.Unavailable }
        return engine
    }

    private fun publish(engine: SpeechEngine) {
        val voice = if (engine.hasFrenchVoice()) SpeechAvailability.Available else SpeechAvailability.NoFrenchVoice
        _availability.update { voice }
    }

    private fun SpeechEngine.handle(request: Tap?) {
        if (request == null) {
            stop()
        } else {
            publish(this)
            if (hasFrenchVoice()) speak(request.text) else request.onNoFrenchVoice()
        }
    }
}

/**
 * The engine made by [create], once it has reported through `onInit`, which it may do from inside [create]. An
 * engine that does not start, or whose start is abandoned, is shut down.
 */
internal suspend fun <E : SpeechEngine> startSpeechEngine(create: (onInit: (success: Boolean) -> Unit) -> E): E? {
    val report = CompletableDeferred<Boolean>()
    val engine = create { report.complete(it) }
    var started = false
    try {
        started = report.await()
    } finally {
        if (!started) engine.shutdown()
    }
    return engine.takeIf { started }
}
