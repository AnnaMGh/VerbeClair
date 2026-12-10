package com.vamvisions.verbeclair.core.data.speech

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StartSpeechEngineTest {
    private val engine = FakeSpeechEngine()

    @Test
    fun theEngineIsReturnedOnceItReportsSuccess() =
        runTest(UnconfinedTestDispatcher()) {
            var report: (Boolean) -> Unit = {}
            val started =
                async {
                    startSpeechEngine { onInit ->
                        report = onInit
                        engine
                    }
                }

            report(true)

            assertThat(started.await()).isSameInstanceAs(engine)
            assertThat(engine.calls).isEmpty()
        }

    /** `TextToSpeech` may report a failure from inside its constructor. */
    @Test
    fun anEngineThatFailsWhileBeingCreatedIsShutDown() =
        runTest {
            val started =
                startSpeechEngine { onInit ->
                    onInit(false)
                    engine
                }

            assertThat(started).isNull()
            assertThat(engine.calls).containsExactly("shutdown")
        }

    @Test
    fun anAbandonedStartShutsTheEngineDown() =
        runTest(UnconfinedTestDispatcher()) {
            val start = launch { startSpeechEngine { engine } }

            start.cancelAndJoin()

            assertThat(engine.calls).containsExactly("shutdown")
        }
}
