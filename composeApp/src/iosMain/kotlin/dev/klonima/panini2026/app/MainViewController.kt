package dev.klonima.panini2026.app

import androidx.compose.ui.window.ComposeUIViewController

/**
 * Entry point consumed by `iosApp/ContentView.swift` via a `UIViewControllerRepresentable`.
 *
 * Exposed to Swift as `MainViewControllerKt.MainViewController()` once the Kotlin
 * framework (`ComposeApp.framework`) is embedded by Xcode.
 */
fun MainViewController() = ComposeUIViewController { App() }
