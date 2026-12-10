package com.vamvisions.verbeclair.core.data.speech

import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

/** A platform voice that is not ready until it has called back. */
internal interface SpeechEngine {

    /** Says [text], dropping whatever is being said. */
    fun speak(text: String)

    fun stop()

    fun shutdown()
}

/**
 * [FormSpeaker] over an engine that starts asynchronously (design D7). The engine is started on the first tap and
 * kept. A tap or a stop made while it is starting waits for it, and only the last one counts. An engine that could
 * not start is dropped with what was waiting, so the next tap tries again. [speak] and [stop] may be called from
 * any thread; the engine is only used from [scope].
 */
internal class QueuedFormSpeaker(private val startEngine: suspend () -> SpeechEngine?, scope: CoroutineScope) :
    FormSpeaker {

    /** A text to say, or null to stop. Conflated: only the latest request waits. */
    private val requests = Channel<String?>(Channel.CONFLATED)

    init {
        scope.launch { serve() }
    }

    override fun speak(text: String) {
        requests.trySend(text)
    }

    override fun stop() {
        requests.trySend(null)
    }

    private suspend fun serve() {
        var engine: SpeechEngine? = null
        for (request in requests) {
            if (engine != null) {
                engine.handle(request)
            } else if (request != null) {
                engine = startEngine()
                // Read after the start: it replaces the tap that started the engine.
                val newer = requests.tryReceive()
                engine?.handle(if (newer.isSuccess) newer.getOrNull() else request)
            }
        }
    }

    private fun SpeechEngine.handle(request: String?) {
        if (request == null) stop() else speak(request)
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
