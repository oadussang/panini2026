package dev.klonima.panini2026.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * Placeholder theme. Phase 0 just delegates to Material 3 defaults — Phase 5 (or
 * later) will swap in real color schemes, typography, and shapes.
 */
@Composable
fun PaniniTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}
