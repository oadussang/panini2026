plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions.jvmTarget = "11"
        }
    }
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            // GitLive Firebase common: brings the multiplatform `Firebase` facade
            // used by other modules. Android/iOS specific initialization is
            // delegated to platform actuals below.
            implementation(libs.gitlive.firebase.common)
            implementation(libs.napier)
        }
        androidMain.dependencies {
            // Android-side Firebase needs the native SDK to satisfy GitLive's
            // androidMain delegates and provide `FirebaseApp.initializeApp`.
            // Pulled in via the GitLive common artifact (transitive on Android).
        }
    }
}

android {
    namespace = "dev.klonima.panini2026.core.platform"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
