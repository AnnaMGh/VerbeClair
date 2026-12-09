package com.vamvisions.verbeclair.core.data.verb

import androidx.room.useWriterConnection
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.vamvisions.verbeclair.core.data.bundle.inMemoryVerbDatabaseBuilder
import com.vamvisions.verbeclair.core.database.dataset.FormRecord
import com.vamvisions.verbeclair.core.database.dataset.MoodRecord
import com.vamvisions.verbeclair.core.database.dataset.SynonymRecord
import com.vamvisions.verbeclair.core.database.dataset.TenseRecord
import com.vamvisions.verbeclair.core.database.dataset.VerbDetailsRecord
import com.vamvisions.verbeclair.core.database.verb.VerbDatabase
import com.vamvisions.verbeclair.core.database.verb.toEntities
import com.vamvisions.verbeclair.core.domain.verb.Auxiliary
import com.vamvisions.verbeclair.core.domain.verb.VerbDetails
import com.vamvisions.verbeclair.core.domain.verb.VerbForm
import com.vamvisions.verbeclair.core.domain.verb.VerbGroup
import com.vamvisions.verbeclair.core.domain.verb.VerbMood
import com.vamvisions.verbeclair.core.domain.verb.VerbMoodCode
import com.vamvisions.verbeclair.core.domain.verb.VerbPerson
import com.vamvisions.verbeclair.core.domain.verb.VerbSynonym
import com.vamvisions.verbeclair.core.domain.verb.VerbTense
import com.vamvisions.verbeclair.core.domain.verb.VerbTenseCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

/** The *Verb details* scenarios of verb-data. */
class ObserveVerbTest {
    private val database: VerbDatabase =
        inMemoryVerbDatabaseBuilder()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    private val catalog = RoomVerbCatalog(database)

    @Test
    fun anExistingVerbHasEveryFieldInTheApiOrder() =
        runDatabaseTest {
            store(TERMINER)

            catalog.observeVerb("terminer").test {
                assertThat(awaitItem()).isEqualTo(TERMINER_DETAILS)
            }
        }

    @Test
    fun anUnknownSlugIsAbsent() =
        runDatabaseTest {
            store(TERMINER)

            catalog.observeVerb("xyzzy").test {
                assertThat(awaitItem()).isNull()
            }
        }

    @Test
    fun aReplacedVerbIsReportedWhole() =
        runDatabaseTest {
            store(TERMINER)

            catalog.observeVerb("terminer").test {
                awaitItem()
                store(
                    TERMINER.copy(
                        translation = "to finish",
                        synonyms = emptyList(),
                        mood = TERMINER.mood.take(1),
                    ),
                )

                assertThat(awaitItem()).isEqualTo(
                    TERMINER_DETAILS.copy(
                        translation = "to finish",
                        synonyms = emptyList(),
                        moods = TERMINER_DETAILS.moods.take(1),
                    ),
                )
            }
        }

    @Test
    fun aReplaceThatKeepsTheVerbRowValuesIsStillReported() =
        runDatabaseTest {
            store(TERMINER)

            catalog.observeVerb("terminer").test {
                awaitItem()
                store(TERMINER.copy(definition = "to come to an end"))

                assertThat(awaitItem()?.definition).isEqualTo("to come to an end")
            }
        }

    @Test
    fun aDeletedVerbBecomesAbsent() =
        runDatabaseTest {
            store(TERMINER)

            catalog.observeVerb("terminer").test {
                awaitItem()
                database.verbDao().deleteVerbs(listOf("terminer"))

                assertThat(awaitItem()).isNull()
            }
        }

    @Test
    fun aFailedReadEndsTheFlowWithItsException() =
        runDatabaseTest {
            store(TERMINER)
            database.useWriterConnection { connection -> connection.usePrepared("DROP TABLE forms") { it.step() } }

            catalog.observeVerb("terminer").test {
                assertThat(awaitError()).isInstanceOf(SQLiteException::class)
            }
        }

    @Test
    fun aDatabaseThatCannotBeOpenedEndsTheFlowWithItsException() =
        runDatabaseTest {
            val broken = RoomVerbCatalog { throw SQLiteException("cannot open") }

            broken.observeVerb("terminer").test {
                assertThat(awaitError().message).isEqualTo("cannot open")
            }
        }

    @Test
    fun aRowTheMapperRejectsEndsTheFlowWithAnError() =
        runDatabaseTest {
            store(TERMINER.copy(group = "IV"))

            catalog.observeVerb("terminer").test {
                awaitError()
            }
        }

    @Test
    fun aVerbWithoutATranslationRowEndsTheFlowWithAnError() =
        runDatabaseTest {
            store(TERMINER)
            database.useWriterConnection { connection ->
                connection.usePrepared("DELETE FROM translations") { it.step() }
            }

            catalog.observeVerb("terminer").test {
                awaitError()
            }
        }

    @Test
    fun aCancellationStaysACancellation() =
        runDatabaseTest {
            val cancelled = RoomVerbCatalog { throw CancellationException("cancelled") }

            val failure = runCatching { cancelled.observeVerb("terminer").toList() }.exceptionOrNull()

            assertThat(failure).isNotNull().isInstanceOf(CancellationException::class)
        }

    /** Closes the in-memory database after [body]. */
    private fun runDatabaseTest(body: suspend () -> Unit) =
        runTest {
            try {
                body()
            } finally {
                database.close()
            }
        }

    private suspend fun store(record: VerbDetailsRecord) = database.verbDao().replace(listOf(record.toEntities()))

    private companion object {
        // A cut-down terminer; the mood and tense order is the API's, which is not alphabetical.
        val JE =
            FormRecord(
                person = "FIRST_SINGULAR",
                conjugation = listOf("termine"),
                root = "termin",
                suffix = listOf("e"),
                auxiliary = null,
                semiAuxiliary = null,
                infinitivePreposition = null,
                reflexivePronoun = null,
                conjunction = null,
                preposition = null,
                pronoun = listOf("je"),
                spokenText = null,
            )
        val TU = JE.copy(person = "SECOND_SINGULAR", conjugation = listOf("termines"), pronoun = listOf("tu"))

        // Every part set, to check that none is lost on the way.
        val EVERY_PART =
            FormRecord(
                person = null,
                conjugation = listOf("a", "b"),
                root = "r",
                suffix = listOf("s", "t"),
                auxiliary = "aux",
                semiAuxiliary = "semi",
                infinitivePreposition = "inf",
                reflexivePronoun = "refl",
                conjunction = "conj",
                preposition = "prep",
                pronoun = listOf("il", "elle"),
                spokenText = "spoken",
            )

        val TERMINER =
            VerbDetailsRecord(
                slug = "terminer",
                name = "terminer",
                group = "I",
                reflexive = false,
                auxiliary = "AVOIR",
                frequency = 142.38,
                updatedAt = "2026-10-08T09:26:22Z",
                language = "en",
                definition = "to end; to finish; to terminate",
                translation = "to end",
                synonyms = listOf(SynonymRecord("finir", "finir"), SynonymRecord("achever", "achever")),
                mood =
                    listOf(
                        MoodRecord(
                            "INFINITIF",
                            "Infinitif",
                            listOf(TenseRecord("PRESENT", "Présent", listOf(EVERY_PART))),
                        ),
                        MoodRecord(
                            "INDICATIF",
                            "Indicatif",
                            listOf(
                                TenseRecord("PRESENT", "Présent", listOf(JE, TU)),
                                TenseRecord("IMPARFAIT", "Imparfait", listOf(JE)),
                            ),
                        ),
                        MoodRecord(
                            "CONDITIONNEL",
                            "Conditionnel",
                            listOf(TenseRecord("PRESENT", "Présent", listOf(TU))),
                        ),
                    ),
            )

        val JE_FORM =
            VerbForm(
                conjugation = listOf("termine"),
                person = VerbPerson.FIRST_SINGULAR,
                root = "termin",
                suffix = listOf("e"),
                pronoun = listOf("je"),
            )
        val TU_FORM =
            JE_FORM.copy(
                conjugation = listOf("termines"),
                person = VerbPerson.SECOND_SINGULAR,
                pronoun = listOf("tu"),
            )

        val TERMINER_DETAILS =
            VerbDetails(
                slug = "terminer",
                infinitive = "terminer",
                group = VerbGroup.I,
                reflexive = false,
                auxiliary = Auxiliary.AVOIR,
                frequency = 142.38,
                updatedAt = "2026-10-08T09:26:22Z",
                language = "en",
                definition = "to end; to finish; to terminate",
                translation = "to end",
                synonyms = listOf(VerbSynonym("finir", "finir"), VerbSynonym("achever", "achever")),
                moods =
                    listOf(
                        VerbMood(
                            VerbMoodCode.INFINITIF,
                            "Infinitif",
                            listOf(
                                VerbTense(
                                    VerbTenseCode.PRESENT,
                                    "Présent",
                                    listOf(
                                        VerbForm(
                                            conjugation = listOf("a", "b"),
                                            root = "r",
                                            suffix = listOf("s", "t"),
                                            auxiliary = "aux",
                                            semiAuxiliary = "semi",
                                            infinitivePreposition = "inf",
                                            reflexivePronoun = "refl",
                                            conjunction = "conj",
                                            preposition = "prep",
                                            pronoun = listOf("il", "elle"),
                                            spokenText = "spoken",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                        VerbMood(
                            VerbMoodCode.INDICATIF,
                            "Indicatif",
                            listOf(
                                VerbTense(VerbTenseCode.PRESENT, "Présent", listOf(JE_FORM, TU_FORM)),
                                VerbTense(VerbTenseCode.IMPARFAIT, "Imparfait", listOf(JE_FORM)),
                            ),
                        ),
                        VerbMood(
                            VerbMoodCode.CONDITIONNEL,
                            "Conditionnel",
                            listOf(VerbTense(VerbTenseCode.PRESENT, "Présent", listOf(TU_FORM))),
                        ),
                    ),
            )
    }
}
