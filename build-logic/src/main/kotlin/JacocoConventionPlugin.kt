import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.file.FileCollection
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoReport

/**
 * Sets up JaCoCo coverage for whichever module applies this plugin:
 *
 *  - applies the `jacoco` plugin and pins its tool version from the version catalog
 *    (`[versions] jacoco`), so reports use a known JaCoCo release;
 *  - for Android library/application modules, enables unit-test AND
 *    instrumentation-test coverage on the `debug` build type. Those flags are what
 *    make AGP instrument the bytecode and generate the coverage report tasks
 *    (`createDebugUnitTestCoverageReport`, the androidTest coverage report, etc.).
 *
 * Pure Kotlin/JVM modules just get the `jacoco` plugin (its default `test` +
 * `jacocoTestReport` wiring), since the AGP build-type flags don't apply to them.
 *
 * Kotlin Multiplatform modules also get `jacocoXmlReport`, which runs the module's JVM or
 * Android host tests and writes one JaCoCo XML report to `build/reports/jacoco/coverage.xml`.
 * That one path is what a coverage gate reads for every module.
 *
 * Every measured module also gets `jacocoCoverageVerification`, which fails when line coverage is below
 * the module's floor. A `@Preview` function is not counted (see [PreviewAwareCoverageVerification]). The floor is set in the module's build file (`coverageFloor { linePercent = 58 }`)
 * and only goes up: lowering it shows in the diff and needs a reason in the pull request. The
 * target percent is the same for every module. Modules in the exempt list have nothing to measure yet.
 *
 * A module with no JVM or Android host test target but with device tests (Compose UI tests) is measured from
 * the device-test run instead (`enableCoverage` on its device test builder). Its floor is checked by
 * `jacocoDeviceCoverageVerification`, and `jacocoCoverageVerification` skips it, so that task needs no emulator.
 * The device task does not run the tests: the gate that owns the emulator runs `connectedAndroidDeviceTest`
 * first (with `ANDROID_SERIAL`) and then this task, which fails when no coverage data exists.
 */
abstract class CoverageFloorExtension {
    /** Minimum line coverage, in whole percent, of the measured variant. */
    abstract val linePercent: Property<Int>
}

class JacocoConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply("jacoco")
            pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") { registerReports() }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
            extensions.configure<JacocoPluginExtension> {
                toolVersion = libs.findVersion("jacoco").get().requiredVersion
            }

            pluginManager.withPlugin("com.android.library") {
                extensions.configure<LibraryExtension> {
                    buildTypes.getByName("debug") {
                        enableUnitTestCoverage = true
                        enableAndroidTestCoverage = true
                    }
                }
            }
            pluginManager.withPlugin("com.android.application") {
                extensions.configure<ApplicationExtension> {
                    buildTypes.getByName("debug") {
                        enableUnitTestCoverage = true
                        enableAndroidTestCoverage = true
                    }
                }
            }
        }

    private fun Project.registerReports() {
        val coverageDir = layout.buildDirectory.dir("jacoco")

        // A module with both a JVM and an Android target compiles commonMain twice, to two class
        // trees with the same class names. JaCoCo refuses two classes of one name, and merging them
        // would report whichever compilation the tests did not run on as uncovered. So the report
        // measures one variant: the first whose test task the module declares. It is chosen from the
        // declared tasks and never from files on disk: the configuration cache resolves this before any
        // test has run, so a check for the execution data file would find none on a fresh build and the
        // coverage tasks would be skipped, passing without measuring anything.
        val variant =
            provider {
                VARIANTS.firstOrNull { candidate ->
                    tasks.names.contains(candidate.testTask) && (!candidate.onDevice || path !in EXEMPT)
                }
            }

        // Names, not task references: the Android host-test task is registered after this plugin
        // is applied, and a module only has the tasks of the targets it declares.
        val hostTestTasks = provider { TEST_TASKS.filter { name -> tasks.names.contains(name) } }
        // The report runs whichever tests produce the measured data; the verification tasks never start a device.
        val reportTasks =
            provider {
                variant.orNull
                    ?.takeIf { chosen -> chosen.onDevice }
                    ?.let { chosen -> listOf(chosen.testTask) }
                    ?: hostTestTasks.get()
            }
        val onDevice = provider { variant.orNull?.onDevice == true }
        // Empty, not absent, for a module with no tests: JaCoCo then skips the task and writes
        // no report, which is how a coverage gate learns the module has nothing to measure.
        val classDirs =
            provider<Any> {
                variant.orNull?.let { chosen ->
                    fileTree(layout.buildDirectory.dir(chosen.classesDir)) { exclude(COVERAGE_EXCLUDES) }
                } ?: emptyList<Any>()
            }
        val execData =
            provider<Any> {
                variant.orNull?.let { chosen ->
                    if (chosen.onDevice) {
                        // One coverage.ec per device the tests ran on; ANDROID_SERIAL keeps it to ours.
                        fileTree(layout.buildDirectory.dir(DEVICE_COVERAGE_DIR)) { include("**/coverage.ec") }
                    } else {
                        val execFile = checkNotNull(chosen.execFile) { "${chosen.testTask} has no exec file" }
                        coverageDir.get().file(execFile).asFile
                    }
                } ?: emptyList<Any>()
            }

        val floor = extensions.create("coverageFloor", CoverageFloorExtension::class.java)
        if (path !in EXEMPT) {
            // A separate task: JaCoCo skips a task with no execution data before any of its own actions run,
            // so a missing device run would pass instead of failing.
            tasks.register(DEVICE_DATA_CHECK) {
                onlyIf { onDevice.get() }
                doLast {
                    if (execData.get().let { data -> (data as? FileCollection)?.isEmpty != false }) {
                        throw GradleException(
                            "No device coverage data in build/$DEVICE_COVERAGE_DIR. " +
                                "Run connectedAndroidDeviceTest first (with ANDROID_SERIAL set).",
                        )
                    }
                }
            }
            registerVerification(
                name = DEVICE_VERIFICATION,
                floor = floor,
                hostTestTasks = hostTestTasks,
                classDirs = classDirs,
                execData = execData,
                onDevice = onDevice,
                deviceTask = true,
            )
            registerVerification(
                name = VERIFICATION,
                floor = floor,
                hostTestTasks = hostTestTasks,
                classDirs = classDirs,
                execData = execData,
                onDevice = onDevice,
                deviceTask = false,
            )
        }

        tasks.register("jacocoXmlReport", JacocoReport::class.java) {
            group = "verification"
            description = "Runs the unit tests and writes a JaCoCo XML report for the measured variant."

            dependsOn(reportTasks)
            sourceDirectories.setFrom(files(SOURCE_DIRS))
            classDirectories.setFrom(classDirs)
            executionData.setFrom(execData)

            reports {
                xml.required.set(true)
                html.required.set(false)
                csv.required.set(false)
                xml.outputLocation.set(layout.buildDirectory.file(REPORT_FILE))
            }
        }
    }

    private fun Project.registerVerification(
        name: String,
        floor: CoverageFloorExtension,
        hostTestTasks: Provider<List<String>>,
        classDirs: Provider<Any>,
        execData: Provider<Any>,
        onDevice: Provider<Boolean>,
        deviceTask: Boolean,
    ) {
        // The report is the measured data; the verification reads it, leaving the preview functions out.
        val reportFile = layout.buildDirectory.file("reports/jacoco/$name.xml")
        val report =
            tasks.register("${name}Report", JacocoReport::class.java) {
                group = "verification"
                description = "The JaCoCo XML report that $name reads."

                // Each module has one of the two tasks active: the one that matches how its coverage is measured.
                onlyIf { onDevice.get() == deviceTask }
                if (!deviceTask) dependsOn(hostTestTasks)
                sourceDirectories.setFrom(files(SOURCE_DIRS))
                classDirectories.setFrom(classDirs)
                executionData.setFrom(execData)
                reports {
                    xml.required.set(true)
                    html.required.set(false)
                    csv.required.set(false)
                    xml.outputLocation.set(reportFile)
                }
                if (deviceTask) {
                    dependsOn(DEVICE_DATA_CHECK)
                    // Order only, never a dependency: the gate that owns the emulator runs the device tests itself.
                    mustRunAfter(
                        provider {
                            listOf("connectedAndroidDeviceTest").filter { name ->
                                tasks.names.contains(name)
                            }
                        },
                    )
                    // It reads the compiled classes, so Gradle needs the compile task in the graph.
                    dependsOn(provider { listOf("compileAndroidMain").filter { name -> tasks.names.contains(name) } })
                }
            }
        tasks.register(name, PreviewAwareCoverageVerification::class.java) {
            group = "verification"
            description =
                if (deviceTask) {
                    "For a module measured from its device tests: fails when line coverage is below the floor " +
                        "(target $TARGET_PERCENT %), without the @Preview functions. Run connectedAndroidDeviceTest " +
                        "first; it is not started here."
                } else {
                    "Fails when line coverage of the measured variant is below the module's floor " +
                        "(target $TARGET_PERCENT %), without the @Preview functions. Skips a module measured from " +
                        "device tests."
                }

            // No report means JaCoCo found nothing to measure (a module with no tests), as before.
            onlyIf {
                onDevice.get() == deviceTask &&
                    this.report
                        .get()
                        .asFile
                        .exists()
            }
            dependsOn(report)
            this.report.set(reportFile)
            minimumPercent.set(floor.linePercent.orElse(0))
        }
    }

    private class Variant(
        val testTask: String,
        /** The JaCoCo `.exec` file of the test task, or null when the data comes from the device tests. */
        val execFile: String?,
        val classesDir: String,
        /** True when the execution data comes from the device tests (a `.ec` file per device run). */
        val onDevice: Boolean = false,
    )

    private companion object {
        /** The coverage every module is working towards; floors rise to it and never fall. */
        const val TARGET_PERCENT = 80

        /**
         * Modules with no unit-test coverage to measure: no JVM or Android host test target, or `:tooling:*`
         * build tooling, which the spec exempts by name.
         */
        val EXEMPT =
            mapOf(
                ":androidApp" to "application entry point with only main sources; no jvm() or host test target",
                ":core:designsystem" to "Compose UI only; tested as device tests, no jvm() or host test target",
                ":core:data" to
                    "wraps Room and DataStore for the platforms; tested as device tests, no jvm() or host test target",
                ":core:presentation" to "only commonMain and commonTest; no jvm() or host test target",
                ":feature:verblist" to
                    "only commonMain, commonTest and device tests; no jvm() or host test target",
                ":tooling:detekt-rules" to
                    "kotlin.jvm build tooling; this plugin measures multiplatform modules only, so it is not wired yet",
                ":tooling:konsist" to
                    "kotlin.jvm build tooling; this plugin measures multiplatform modules only, so it is not wired yet",
            )

        const val REPORT_FILE = "reports/jacoco/coverage.xml"

        val VARIANTS =
            listOf(
                Variant(testTask = "jvmTest", execFile = "jvmTest.exec", classesDir = "classes/kotlin/jvm/main"),
                Variant(
                    testTask = "testAndroidHostTest",
                    execFile = "testAndroidHostTest.exec",
                    classesDir = "classes/kotlin/android/main",
                ),
                // Last resort, for a module whose tests run only on a device (Compose UI tests, no Robolectric).
                Variant(
                    testTask = "connectedAndroidDeviceTest",
                    execFile = null,
                    classesDir = "classes/kotlin/android/main",
                    onDevice = true,
                ),
            )

        const val DEVICE_DATA_CHECK = "checkDeviceCoverageData"
        const val VERIFICATION = "jacocoCoverageVerification"
        const val DEVICE_VERIFICATION = "jacocoDeviceCoverageVerification"

        const val DEVICE_COVERAGE_DIR = "outputs/code_coverage/androidDeviceTest/connected"

        val TEST_TASKS = listOf("jvmTest", "testAndroidHostTest")

        val SOURCE_DIRS = listOf("src/commonMain/kotlin", "src/jvmMain/kotlin", "src/androidMain/kotlin")

        // Generated code, so the numbers match what a person would call their own code.
        val COVERAGE_EXCLUDES =
            listOf(
                "**/R.class",
                "**/R$*.class",
                "**/BuildConfig.*",
                "**/generated/**",
                "**/*ComposableSingletons*.*",
                "**/*\$\$serializer.*",
                "**/*_Impl.*",
                "**/*_Impl\$*.*",
            )
    }
}
