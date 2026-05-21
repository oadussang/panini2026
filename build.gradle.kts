// Root build script — keeps configuration empty. Plugins are declared per-module
// (or in pluginManagement of settings.gradle.kts) so we do not leak unused plugin
// classpath into every subproject.

plugins {
    // Declared here only so Gradle resolves them once and modules can reference them via
    // `alias(libs.plugins.xxx)` with `apply false`.
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.googleServices) apply false
    alias(libs.plugins.firebaseAppDistribution) apply false
}
