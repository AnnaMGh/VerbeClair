package com.vamvisions.verbeclair.core.database.bundle

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.useReaderConnection
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.vamvisions.verbeclair.core.database.dataset.BundledFiles
import com.vamvisions.verbeclair.core.database.dataset.BundledMetadata
import com.vamvisions.verbeclair.core.database.dataset.DatasetJson
import com.vamvisions.verbeclair.core.database.inMemoryVerbDatabase
import com.vamvisions.verbeclair.core.database.verb.BUNDLE_BUILD
import com.vamvisions.verbeclair.core.database.verb.VERB_SCHEMA_VERSION
import com.vamvisions.verbeclair.core.database.verb.VerbDatabase
import com.vamvisions.verbeclair.core.database.verb.entity.MetadataKeys
import com.vamvisions.verbeclair.core.database.verb.toDetails
import com.vamvisions.verbeclair.core.database.verb.toEntities
import com.vamvisions.verbeclair.core.database.verb.toRecord
import com.vamvisions.verbeclair.core.domain.verb.VerbForm
import com.vamvisions.verbeclair.core.domain.verb.VerbMood
import com.vamvisions.verbeclair.core.domain.verb.formText
import com.vamvisions.verbeclair.core.domain.verb.speakableText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.util.zip.GZIPInputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

/** Checks the output of `buildBundledVerbDatabase` (design D3), which Gradle runs before this test. */
class BundledVerbDatabaseTest {
    private val filesDir =
        File(
            requireNotNull(System.getProperty("bundledVerbDatabaseDir")) {
                "bundledVerbDatabaseDir is not set; run the test through Gradle's jvmTest task"
            },
        )

    /** The shipped gzip, decompressed to a temporary file. */
    private val databaseFile: File =
        File.createTempFile("verbs", ".db").also { copy ->
            copy.deleteOnExit()
            GZIPInputStream(File(filesDir, BundledFiles.COMPRESSED_DATABASE).inputStream().buffered()).use { gzip ->
                copy.outputStream().use { gzip.copyTo(it) }
            }
        }

    @Test
    fun holdsEveryVerbOfDatasetV5() =
        runTest {
            val database =
                Room
                    .databaseBuilder<VerbDatabase>(name = databaseFile.absolutePath)
                    .setDriver(BundledSQLiteDriver())
                    .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                    .setQueryCoroutineContext(Dispatchers.IO)
                    .build()
            try {
                assertEquals(7_091, database.verbDao().count())
                val metadata = database.metadataDao()
                assertEquals("2026-12-01T17:06:44Z", metadata.get(MetadataKeys.LAST_UPDATED_AT))
                assertEquals(VERB_SCHEMA_VERSION.toString(), metadata.get(MetadataKeys.SCHEMA_VERSION))
                assertEquals(BUNDLE_BUILD.toString(), metadata.get(MetadataKeys.BUNDLE_BUILD))
                assertEquals("2026-12-01T17:06:44Z", metadata.get(MetadataKeys.CHECKPOINT))
            } finally {
                database.close()
            }
        }

    /** Every form the app can show, read and written as the app does it (design D1, D2). */
    @Test
    fun everyFormOfTheDatasetIsWrittenCleanly() =
        runTest(timeout = 5.minutes) {
            val slugs = bundledStrings("SELECT slug FROM verbs")
            val storedForms = bundledStrings("SELECT COUNT(*) FROM forms").single().toInt()

            val written = writeEveryForm(slugs) { form, mood -> formText(form, mood).text }

            assertThat(written.filterNot { (_, text) -> text.isClean() }.take(BAD_ROWS_SHOWN)).isEmpty()
            assertThat(written.size).isEqualTo(storedForms)
        }

    /** Every form the voice can be asked to say (D-13). */
    @Test
    fun everyFormOfTheDatasetCanBeSpoken() =
        runTest(timeout = 5.minutes) {
            val slugs = bundledStrings("SELECT slug FROM verbs")
            val storedForms = bundledStrings("SELECT COUNT(*) FROM forms").single().toInt()

            val spoken = writeEveryForm(slugs, ::speakableText)

            assertThat(spoken.filterNot { (_, text) -> text.isClean() }.take(BAD_ROWS_SHOWN)).isEmpty()
            assertThat(spoken.size).isEqualTo(storedForms)
        }

    @Test
    fun schemaIdentityMatchesTheRuntimeDatabase() =
        runTest {
            val bundledHash = BundledSQLiteDriver().open(databaseFile.absolutePath).use { it.identityHash() }
            val runtime = inMemoryVerbDatabase()
            val runtimeHash =
                try {
                    runtime.verbDao().count() // opens the database, which writes Room's identity hash
                    runtime.useReaderConnection { connection ->
                        connection.usePrepared(IDENTITY_HASH_QUERY) {
                            it.step()
                            it.getText(0)
                        }
                    }
                } finally {
                    runtime.close()
                }
            assertEquals(runtimeHash, bundledHash)
        }

    /** The builder vacuums the database before compressing it (D3), so vacuuming it again saves nothing. */
    @Test
    fun shippedDatabaseIsVacuumed() {
        val vacuumed =
            File.createTempFile("verbs-vacuumed", ".db").apply {
                delete()
                deleteOnExit()
            }
        BundledSQLiteDriver().open(databaseFile.absolutePath).use { connection ->
            connection.execSQL("VACUUM INTO '${vacuumed.absolutePath}'")
        }

        assertEquals(vacuumed.length(), databaseFile.length())
    }

    @Test
    fun onlyTheBundledFilesAreShipped() {
        assertEquals(setOf(BundledFiles.COMPRESSED_DATABASE, BundledFiles.METADATA), filesDir.list()!!.toSet())
    }

    @Test
    fun metadataFileDescribesTheBundle() {
        val metadata = DatasetJson.decodeFromString<BundledMetadata>(File(filesDir, BundledFiles.METADATA).readText())
        assertEquals("2026-12-01T17:06:44Z", metadata.lastUpdatedAt)
        assertEquals(VERB_SCHEMA_VERSION, metadata.schemaVersion)
        assertEquals(BUNDLE_BUILD, metadata.bundleBuild)
        assertTrue(metadata.attribution.isNotBlank())
        assertEquals("https://creativecommons.org/licenses/by-sa/4.0/", metadata.datasetLicenseUrl)
        // The dataset's own sources, kept for the attribution screen.
        assertEquals(
            listOf("wiktionary", "frwiktionary", "lexique"),
            metadata.sources.jsonArray.map {
                it.jsonObject
                    .getValue("id")
                    .jsonPrimitive.content
            },
        )
    }

    /** Each form of [slugs] as "slug mood" to its written text. */
    private suspend fun writeEveryForm(
        slugs: List<String>,
        write: (VerbForm, VerbMood) -> String,
    ): List<Pair<String, String>> {
        val database =
            Room
                .databaseBuilder<VerbDatabase>(name = databaseFile.absolutePath)
                .setDriver(BundledSQLiteDriver())
                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()

        return try {
            slugs.flatMap { database.writtenForms(it, write) }
        } finally {
            database.close()
        }
    }

    private suspend fun VerbDatabase.writtenForms(
        slug: String,
        write: (VerbForm, VerbMood) -> String,
    ): List<Pair<String, String>> {
        val rows = requireNotNull(verbDao().observeVerbWithRows(slug).first()) { "$slug is not stored" }

        return rows.toEntities().toRecord().toDetails().moods.flatMap { mood ->
            mood.tenses.flatMap { it.forms }.map { "$slug ${mood.code}" to write(it, mood) }
        }
    }

    private fun String.isClean() = isNotBlank() && this == trim() && "  " !in this && "' " !in this && "’ " !in this

    private fun bundledStrings(query: String): List<String> =
        BundledSQLiteDriver().open(databaseFile.absolutePath).use { connection ->
            connection.prepare(query).use { statement ->
                buildList { while (statement.step()) add(statement.getText(0)) }
            }
        }

    private fun SQLiteConnection.identityHash(): String =
        prepare(IDENTITY_HASH_QUERY).use {
            it.step()
            it.getText(0)
        }

    private companion object {
        const val BAD_ROWS_SHOWN = 20
        const val IDENTITY_HASH_QUERY = "SELECT identity_hash FROM room_master_table"
    }
}
