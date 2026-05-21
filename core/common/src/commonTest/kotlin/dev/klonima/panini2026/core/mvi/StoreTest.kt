package dev.klonima.panini2026.core.mvi

import app.cash.turbine.test
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private data class CounterState(val value: Int)
private sealed interface CounterIntent {
    data object Increment : CounterIntent
}
private sealed interface CounterEffect

private class CounterStore(scope: CoroutineScope) :
    Store<CounterState, CounterIntent, CounterEffect>(CounterState(0), scope) {
    override suspend fun handle(intent: CounterIntent) {
        when (intent) {
            CounterIntent.Increment -> update { it.copy(value = it.value + 1) }
        }
    }
}

class StoreTest {
    @Test
    fun dispatchIncrementsState() = runTest {
        val store = CounterStore(TestScope(testScheduler))
        store.state.test {
            assertEquals(0, awaitItem().value)
            store.dispatch(CounterIntent.Increment)
            assertEquals(1, awaitItem().value)
        }
    }
}
