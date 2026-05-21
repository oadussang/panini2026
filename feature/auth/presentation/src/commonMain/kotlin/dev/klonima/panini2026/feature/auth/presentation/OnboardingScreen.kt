package dev.klonima.panini2026.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.klonima.panini2026.feature.auth.presentation.resources.Res
import dev.klonima.panini2026.feature.auth.presentation.resources.onboarding_copy_code
import dev.klonima.panini2026.feature.auth.presentation.resources.onboarding_retry
import dev.klonima.panini2026.feature.auth.presentation.resources.onboarding_title
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun OnboardingScreen(store: OnboardingStore) {
    val state by store.state.collectAsState()
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(Unit) { store.dispatch(OnboardingIntent.Init) }

    OnboardingScreen(
        state = state,
        onCopy = { code ->
            clipboard.setText(AnnotatedString(code))
            store.dispatch(OnboardingIntent.Copy)
        },
        onRetry = { store.dispatch(OnboardingIntent.Retry) },
    )
}

@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onCopy: (code: String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(Res.string.onboarding_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(16.dp))

        when {
            state.loading -> CircularProgressIndicator()
            state.error != null -> {
                Text(
                    text = state.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onRetry) {
                    Text(stringResource(Res.string.onboarding_retry))
                }
            }
            state.code != null -> {
                val code = state.code ?: ""
                Text(
                    text = code,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(24.dp))
                OutlinedButton(onClick = { onCopy(code) }) {
                    Text(stringResource(Res.string.onboarding_copy_code))
                }
            }
        }
    }
}

@Preview
@Composable
fun OnboardingScreenPreview_Loading() {
    OnboardingScreen(state = OnboardingState(loading = true), onCopy = {}, onRetry = {})
}

@Preview
@Composable
fun OnboardingScreenPreview_Code() {
    OnboardingScreen(state = OnboardingState(loading = false, code = "9GTXFZ"), onCopy = {}, onRetry = {})
}

@Preview
@Composable
fun OnboardingScreenPreview_Error() {
    OnboardingScreen(
        state = OnboardingState(loading = false, error = "Conexión perdida"),
        onCopy = {},
        onRetry = {},
    )
}
