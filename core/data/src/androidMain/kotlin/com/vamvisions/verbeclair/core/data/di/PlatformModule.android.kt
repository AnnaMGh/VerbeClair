package com.vamvisions.verbeclair.core.data.di

import android.content.Context
import com.vamvisions.verbeclair.core.data.bundle.AndroidResourceFileOpener
import com.vamvisions.verbeclair.core.data.bundle.ResourceFileOpener
import com.vamvisions.verbeclair.core.data.speech.AndroidSpeechEngine
import com.vamvisions.verbeclair.core.data.speech.QueuedFormSpeaker
import com.vamvisions.verbeclair.core.data.speech.installFrenchVoice
import com.vamvisions.verbeclair.core.data.speech.startSpeechEngine
import com.vamvisions.verbeclair.core.domain.speech.FormSpeaker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose
import java.io.File

class AndroidPlatformPaths(context: Context) : PlatformPaths {
    override val verbDatabaseFile: String = context.getDatabasePath(VERB_DATABASE_NAME).absolutePath
    override val userDatabaseFile: String = context.getDatabasePath(USER_DATABASE_NAME).absolutePath
    override val dataStoreFile: String =
        File(context.filesDir, "datastore/$DATA_STORE_FILE_NAME").absolutePath

    // noBackupFilesDir is never part of Auto Backup or device transfer.
    override val firstStepsFile: String =
        File(context.noBackupFilesDir, "datastore/$FIRST_STEPS_FILE_NAME").absolutePath
}

/** `TextToSpeech` is driven from the main thread. */
private val FormSpeakerScope = named("formSpeakerScope")

actual val platformModule: Module =
    module {
        single<PlatformPaths> { AndroidPlatformPaths(androidContext()) }
        single<ResourceFileOpener> { AndroidResourceFileOpener(androidContext()) }
        single(FormSpeakerScope) { CoroutineScope(Dispatchers.Main + SupervisorJob()) } onClose { it?.cancel() }
        single<FormSpeaker> {
            val context = androidContext()
            QueuedFormSpeaker(
                startEngine = { startSpeechEngine { onInit -> AndroidSpeechEngine(context, onInit) } },
                scope = get(FormSpeakerScope),
                canInstallVoice = true,
                openVoiceInstallation = { context.installFrenchVoice() },
            )
        }
    }
