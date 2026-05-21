import com.google.firebase.appdistribution.gradle.AppDistributionExtension
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions.jvmTarget = "11"
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.bundles.koin.common)
            implementation(libs.bundles.kotlinx.common)

            // Core
            implementation(project(":core:common"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:di"))
            implementation(project(":core:platform"))

            // Features: api + di + presentation for each
            implementation(project(":feature:catalog:api"))
            implementation(project(":feature:catalog:di"))
            implementation(project(":feature:catalog:presentation"))

            implementation(project(":feature:auth:api"))
            implementation(project(":feature:auth:di"))
            implementation(project(":feature:auth:presentation"))

            implementation(project(":feature:album:api"))
            implementation(project(":feature:album:di"))
            implementation(project(":feature:album:presentation"))

            implementation(project(":feature:duplicates:api"))
            implementation(project(":feature:duplicates:di"))
            implementation(project(":feature:duplicates:presentation"))

            implementation(project(":feature:friends:api"))
            implementation(project(":feature:friends:di"))
            implementation(project(":feature:friends:presentation"))

            implementation(project(":feature:compare:api"))
            implementation(project(":feature:compare:di"))
            implementation(project(":feature:compare:presentation"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.lifecycle.runtime.ktx)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.activity.compose)
            implementation(libs.koin.android)
            implementation(libs.kotlinx.coroutines.android)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// Fix the generated Compose-resources package so we can import `Res` with a
// stable, namespace-aligned path from `AppModule.kt`.
compose.resources {
    publicResClass = true
    packageOfResClass = "dev.klonima.panini2026.app.resources"
}

// ─── Release signing config ──────────────────────────────────────────────────
//
// Reads from `composeApp/release.keystore.properties` (gitignored). Both the
// keystore file path and credentials live OUTSIDE the repo. If the properties
// file is missing the release variant falls back to the debug keystore —
// `assembleDebug` always works, only `assembleRelease` / App Distribution
// uploads require the real keystore.
val keystorePropsFile = file("release.keystore.properties")
val keystoreProps: Properties? = if (keystorePropsFile.exists()) {
    Properties().apply { keystorePropsFile.inputStream().use { load(it) } }
} else null

android {
    namespace = "dev.klonima.panini2026.app"
    compileSdk = 35

    defaultConfig {
        // Must match the package_name in composeApp/google-services.json and the
        // Apple bundle id `dev.klonima.panini2026`. The Kotlin namespace stays
        // at `.app` because that's the package of MainActivity / R.
        applicationId = "dev.klonima.panini2026"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    sourceSets["main"].apply {
        manifest.srcFile("src/androidMain/AndroidManifest.xml")
        res.srcDirs("src/androidMain/res")
    }

    signingConfigs {
        if (keystoreProps != null) {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            // Use the real release signing if configured, otherwise fall back
            // to the debug keystore so `assembleRelease` still succeeds during
            // local testing.
            signingConfig = signingConfigs.findByName("release")
                ?: signingConfigs.getByName("debug")
        }
    }
}

// Apply google-services plugin only when the JSON config is present so the
// project still builds without Firebase set up.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// ─── Firebase App Distribution ───────────────────────────────────────────────
//
// Gated on the keystore existing — there's no point uploading an unsigned APK
// or one signed with the debug key. Once the keystore is in place, run
// `./gradlew :composeApp:appDistributionUploadRelease` to ship a build.
if (keystoreProps != null) {
    apply(plugin = "com.google.firebase.appdistribution")

    extensions.configure<AppDistributionExtension>("firebaseAppDistribution") {
        // App ID from composeApp/google-services.json → client → mobilesdk_app_id.
        appId = "1:1050083469371:android:41719e63b98caf4398141e"
        artifactType = "APK"
        // Tester groups configured in the Firebase Console:
        //   https://console.firebase.google.com/project/klonimapanini2026/appdistribution
        // Create a group called "amigos" (or rename below). Empty string disables.
        groups = "amigos"
        // Inline release notes; alternatively use `releaseNotesFile =
        // "release_notes.txt"` and let CI fill that file from git log.
        releaseNotes = "Build interna — Panini 2026"
    }
}
