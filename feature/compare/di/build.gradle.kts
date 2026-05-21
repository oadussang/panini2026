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
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(project(":feature:catalog:api"))
            implementation(project(":feature:friends:api"))
            implementation(project(":feature:album:api"))
            implementation(project(":feature:duplicates:api"))
            implementation(project(":feature:compare:domain"))
            implementation(project(":feature:compare:presentation"))
        }
    }
}

android {
    namespace = "dev.klonima.panini2026.feature.compare.di"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
