package com.vamvisions.verbeclair

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import kotlin.test.Test

/**
 * The tablet pane's ViewModel lives only as long as its verb is shown (the pane sits in the list's entry, which is
 * never popped, so without its own store every verb opened would stay alive and keep observing the database).
 */
@OptIn(ExperimentalTestApi::class)
class PaneViewModelStoreTest {
    private class Probe : ViewModel() {
        var cleared = false

        override fun onCleared() {
            cleared = true
        }
    }

    @Test
    fun anotherKeyClearsTheViewModelOfTheVerbThatWasShown() =
        runComposeUiTest {
            var key by mutableStateOf("terminer")
            val probes = mutableMapOf<String, Probe>()
            setContent {
                PaneViewModelStore(key) { probes[key] = viewModel(key = key) { Probe() } }
            }
            waitForIdle()
            val terminer = probes.getValue("terminer")

            key = "finir"
            waitForIdle()

            assertThat(terminer.cleared).isTrue()
            assertThat(probes.getValue("finir").cleared).isFalse()
        }

    @Test
    fun onlyTheViewModelOfTheShownVerbIsLeftAfterSeveralSelections() =
        runComposeUiTest {
            var key by mutableStateOf("terminer")
            val probes = mutableMapOf<String, Probe>()
            setContent {
                PaneViewModelStore(key) { probes[key] = viewModel(key = key) { Probe() } }
            }
            waitForIdle()
            for (next in listOf("finir", "falloir", "aller")) {
                key = next
                waitForIdle()
            }

            assertThat(probes.filterValues { !it.cleared }.keys.toList()).isEqualTo(listOf("aller"))
        }

    @Test
    fun theSameKeyKeepsItsViewModelWhenTheContentRecomposes() =
        runComposeUiTest {
            var tick by mutableIntStateOf(0)
            val seen = mutableListOf<Probe>()
            setContent {
                PaneViewModelStore("terminer") {
                    tick.let { seen += viewModel(key = "terminer") { Probe() } }
                }
            }
            waitForIdle()
            tick = 1
            waitForIdle()

            assertThat(seen.last()).isSameInstanceAs(seen.first())
            assertThat(seen.first().cleared).isFalse()
        }

    @Test
    fun leavingTheCompositionClearsTheViewModel() =
        runComposeUiTest {
            var shown by mutableStateOf(true)
            var probe: Probe? = null
            setContent {
                if (shown) PaneViewModelStore("terminer") { probe = viewModel(key = "terminer") { Probe() } }
            }
            waitForIdle()

            shown = false
            waitForIdle()

            assertThat(probe).isNotNull()
            assertThat(checkNotNull(probe).cleared).isTrue()
        }
}
