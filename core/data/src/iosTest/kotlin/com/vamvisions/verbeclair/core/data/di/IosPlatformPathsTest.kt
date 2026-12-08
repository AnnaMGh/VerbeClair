package com.vamvisions.verbeclair.core.data.di

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask
import kotlin.test.Test

/** The first steps flag must not be backed up, so a reinstall shows the first steps again (OB-1). */
class IosPlatformPathsTest {
    @Test
    fun firstStepsFileIsOutsideDocuments() {
        val firstSteps = IosPlatformPaths().firstStepsFile

        // Documents is backed up, so a file there would survive a reinstall.
        assertThat(firstSteps.startsWith("${documentsDirectory()}/"), name = firstSteps).isFalse()
    }

    @OptIn(ExperimentalForeignApi::class)
    @Test
    fun firstStepsFolderIsExcludedFromICloudBackup() {
        val folder = requireNotNull(IosPlatformPaths().firstStepsFile.toPath().parent).toString()
        // The simulator keeps the folder between runs: clear the flag so the next lookup has to set it again.
        NSURL.fileURLWithPath(folder).setResourceValue(false, forKey = NSURLIsExcludedFromBackupKey, error = null)
        IosPlatformPaths()

        // A fresh URL, so the value is read from the folder and not from a cached URL object.
        val values =
            NSURL
                .fileURLWithPath(folder)
                .resourceValuesForKeys(listOf(NSURLIsExcludedFromBackupKey), error = null)
        assertThat((values?.get(NSURLIsExcludedFromBackupKey) as? NSNumber)?.boolValue).isEqualTo(true)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun documentsDirectory(): String =
        requireNotNull(
            NSFileManager.defaultManager
                .URLForDirectory(
                    directory = NSDocumentDirectory,
                    inDomain = NSUserDomainMask,
                    appropriateForURL = null,
                    create = true,
                    error = null,
                )?.path,
        )
}
