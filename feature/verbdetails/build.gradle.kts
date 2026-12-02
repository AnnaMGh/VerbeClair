import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    id("verbeclair.ktlint")
    id("verbeclair.detekt")
    id("verbeclair.jacoco")
}

// A new module starts at the 80 % target. Its tests run on a device, so the report reads their coverage.
coverageFloor {
    linePercent = 80
}

kotlin {
    iosArm64()
    iosSimulatorArm64()

    android {
        namespace = "com.vamvisions.verbeclair.feature.verbdetails"
        compileSdk =
            libs.versions.android.compileSdk
                .get()
                .toInt()
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        // commonTest holds Compose UI tests, so on Android it runs as an instrumented test
        // (no Robolectric): ./gradlew :feature:verbdetails:connectedAndroidDeviceTest
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            enableCoverage = true
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:presentation"))
            implementation(project(":core:designsystem"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.bundles.koin.compose)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            // The real catalogue over an in-memory verb database, for the Root integration test (task 4.8).
            implementation(project(":core:data"))
            implementation(project(":core:database"))
            implementation(libs.kotlin.test)
            implementation(libs.assertk)
            implementation(libs.compose.uiTest)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
            implementation(libs.androidx.compose.uiTestManifest)
            implementation(libs.androidx.espresso.core)
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.vamvisions.verbeclair.feature.verbdetails.generated.resources"
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
