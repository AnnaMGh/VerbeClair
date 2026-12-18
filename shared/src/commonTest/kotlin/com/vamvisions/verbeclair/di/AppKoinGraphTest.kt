package com.vamvisions.verbeclair.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vamvisions.verbeclair.core.data.di.PlatformPaths
import com.vamvisions.verbeclair.core.data.preferences.createAppSettingsDataStore
import com.vamvisions.verbeclair.core.domain.favourite.FavouritesRepository
import com.vamvisions.verbeclair.core.domain.preferences.FirstStepsPreferences
import com.vamvisions.verbeclair.core.domain.preferences.ListPreferences
import com.vamvisions.verbeclair.core.domain.score.TestScoreRepository
import com.vamvisions.verbeclair.core.domain.sync.DataSyncTrigger
import com.vamvisions.verbeclair.core.domain.verb.VerbCatalog
import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsViewModel
import com.vamvisions.verbeclair.feature.verblist.presentation.VerbListViewModel
import com.vamvisions.verbeclair.feature.verbtest.presentation.VerbTestViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toPath
import okio.SYSTEM
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

/**
 * Resolves every public binding of [appModules] on the platform the test runs on (Android device
 * and iOS simulator), so a missing or mistyped definition fails before the app starts.
 */
class AppKoinGraphTest {

    private lateinit var directory: String
    private lateinit var app: KoinApplication

    @BeforeTest
    fun setUp() {
        directory = createTestDirectory()
        val testOverrides =
            module {
                single<PlatformPaths> {
                    object : PlatformPaths {
                        override val verbDatabaseFile = "$directory/verbs.db"
                        override val userDatabaseFile = "$directory/user.db"
                        override val dataStoreFile = "$directory/app_settings.preferences_pb"
                        override val firstStepsFile = "$directory/first_steps.preferences_pb"
                    }
                }
            }
        app =
            koinApplication {
                allowOverride(true)
                withTestPlatform()
                modules(appModules + testOverrides)
            }
    }

    @AfterTest
    fun tearDown() {
        app.close()
        deleteTestDirectory(directory)
    }

    /**
     * Closes the card through the real [FirstStepsPreferences] binding. The flag must be read back through it
     * (so `close()` stores something in the store it reads), it must be saved in the first steps file, and it
     * must not land in the backed-up app-settings store (OB-1).
     */
    @Test
    fun closedFlagLandsInItsOwnStoreAndNotInTheAppSettingsStore() =
        runTest {
            val preferences = app.koin.get<FirstStepsPreferences>()
            assertFalse(preferences.closed.first())

            preferences.close()

            assertTrue(preferences.closed.first())
            assertTrue(savedClosedFlag("$directory/first_steps.preferences_pb"))
            val appSettings =
                app.koin
                    .get<DataStore<Preferences>>()
                    .data
                    .first()
            assertTrue(appSettings.asMap().isEmpty())
        }

    /**
     * The closed flag as saved in the file at [path]. It reads a copy, because only one DataStore may be active on
     * a file and the app's is still open. The copy fails when the file does not exist.
     */
    private suspend fun savedClosedFlag(path: String): Boolean {
        val copy = "$directory/saved_first_steps.preferences_pb"
        FileSystem.SYSTEM.copy(path.toPath(), copy.toPath())
        val job = Job()
        return try {
            val saved = createAppSettingsDataStore(copy, CoroutineScope(Dispatchers.IO + job)).data.first()
            saved[booleanPreferencesKey("firstSteps.closed")] == true
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun resolvesTheDataLayer() {
        app.koin.get<VerbCatalog>()
        app.koin.get<FavouritesRepository>()
        app.koin.get<TestScoreRepository>()
        app.koin.get<ListPreferences>()
        app.koin.get<FirstStepsPreferences>()
        app.koin.get<DataSyncTrigger>()
    }

    /**
     * The ViewModel is created in a [ViewModelStore] that is cleared before the temp directory is
     * deleted, so it stops reading the databases. Clearing cancels its coroutines, but an install of the
     * bundled verb database is blocking file work that a cancel does not stop, so the test also waits
     * until the verb database is open ([awaitVerbDatabase]).
     */
    @Test
    fun resolvesTheVerbListViewModel() =
        runTest(timeout = 3.minutes) {
            val store = ViewModelStore()
            try {
                ViewModelProvider.create(
                    store,
                    viewModelFactory { initializer { app.koin.get<VerbListViewModel>() } },
                )[VerbListViewModel::class]
            } finally {
                store.clear()
                awaitVerbDatabase()
            }
        }

    /** The ViewModel is cleared and the verb database awaited before the temp directory is deleted, as above. */
    @Test
    fun resolvesTheVerbDetailsViewModel() =
        runTest(timeout = 3.minutes) {
            val store = ViewModelStore()
            try {
                ViewModelProvider.create(
                    store,
                    viewModelFactory { initializer { app.koin.get<VerbDetailsViewModel>() } },
                )[VerbDetailsViewModel::class]
            } finally {
                store.clear()
                awaitVerbDatabase()
            }
        }

    @Test
    fun resolvesTheVerbTestViewModel() =
        runTest(timeout = 3.minutes) {
            val store = ViewModelStore()
            try {
                ViewModelProvider.create(
                    store,
                    viewModelFactory { initializer { app.koin.get<VerbTestViewModel>() } },
                )[VerbTestViewModel::class]
            } finally {
                store.clear()
                awaitVerbDatabase()
            }
        }

    /**
     * Waits until the verb database is open, by reading it through [VerbCatalog]. The database is opened by one
     * provider that runs one install at a time, so this returns only once no install is still writing
     * `verbs.db.tmp` into the temp directory, which [tearDown] deletes. An install still writing then would fail
     * with ENOENT, and `runTest` would report that failure in the next test, not in the one that started it.
     */
    private suspend fun awaitVerbDatabase() {
        app.koin
            .get<VerbCatalog>()
            .isEmpty()
            .first()
    }

    /** The verb database opens only after the bundled one is installed from the packed resources (D4). */
    @Test
    fun verbCatalogReadsTheInstalledBundledDatabase() =
        runTest(timeout = 3.minutes) {
            assertFalse(
                app.koin
                    .get<VerbCatalog>()
                    .isEmpty()
                    .first(),
            )
        }
}
