plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
}

kotlin {
    androidTarget {
        // GitLive Firebase 2.x ships its KMP klibs with JVM 17 bytecode. The
        // inline reified `DataSnapshot.value<T>()` and `DatabaseReference.setValue(...)`
        // helpers are unusable from a JVM 11 consumer, so this module bumps to 17.
        compilations.all {
            kotlinOptions.jvmTarget = "17"
        }
    }
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":feature:duplicates:api"))
            implementation(project(":feature:duplicates:domain"))

            implementation(libs.kotlinx.coroutines.core)

            // GitLive Firebase Database for the remote duplicates source.
            implementation(libs.gitlive.firebase.common)
            implementation(libs.gitlive.firebase.database)

            implementation(libs.napier)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}

android {
    namespace = "dev.klonima.panini2026.feature.duplicates.data"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
