package dev.klonima.panini2026.core.mvi

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Base MVI store.
 *
 * Subclass per-feature, implement [handle] to react to intents, then call [update]
 * to mutate state and [emit] for fire-and-forget side effects (navigation, snackbars).
 *
 * The [scope] is owned by the caller (typically an Android ViewModel's `viewModelScope`
 * or an iOS-side custom scope) — the store does not create or cancel it.
 */
abstract class Store<S : Any, I : Any, E : Any>(
    initialState: S,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effects = Channel<E>(Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    /** Public entry point: enqueue an intent to be processed on [scope]. */
    fun dispatch(intent: I) {
        scope.launch { handle(intent) }
    }

    /** Implement reducer + side-effect logic per intent. */
    protected abstract suspend fun handle(intent: I)

    /** Atomically replace the current state. */
    protected fun update(reducer: (S) -> S) {
        _state.update(reducer)
    }

    /** Send a one-shot effect to the UI layer. Suspends if the channel is full. */
    protected suspend fun emit(effect: E) {
        _effects.send(effect)
    }
}
