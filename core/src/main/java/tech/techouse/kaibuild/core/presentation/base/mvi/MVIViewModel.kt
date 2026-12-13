package tech.techouse.kaibuild.core.presentation.base.mvi

import tech.techouse.kaibuild.core.presentation.base.BaseViewModel
import com.kaitech.core.presentation.base.CoroutineExecutor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/**
 * Base MVI (Model - View - Intent) ViewModel implementation.
 *
 * This class provides a complete foundation for managing:
 * - UI state
 * - User intents
 * - One-time side effects
 * - Coroutine execution
 *
 * ## Responsibilities
 *
 * ### State
 * Holds and exposes the current UI state using [StateFlow].
 *
 * ### Intent
 * Receives and emits user interactions or actions from the UI layer.
 *
 * ### Effect
 * Emits one-time events such as:
 * - Navigation
 * - Toast/Snackbar messages
 * - Dialog triggers
 * - External actions
 *
 * ### Coroutine Utilities
 * Inherits coroutine helpers from [CoroutineExecutor].
 *
 * ---
 *
 * @param S UI state type.
 * Must implement [UiState].
 *
 * @param I UI intent type.
 * Must implement [UiIntent].
 *
 * @param E UI effect type.
 * Must implement [UiEffect].
 *
 * @property initialState The initial state of the screen.
 */
abstract class MVIViewModel<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S
) : BaseViewModel(), CoroutineExecutor {

    /**
     * Main coroutine scope used inside the ViewModel.
     *
     * Uses the ViewModel scope with global exception handling.
     */
    override val coroutineScope: CoroutineScope
        get() = viewModelScopeWithHandler

    // ------------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------------

    /**
     * Internal mutable state holder.
     */
    private val _uiState = MutableStateFlow(initialState)

    /**
     * Immutable state exposed to the UI layer.
     *
     * Observe this flow to render UI updates.
     */
    val uiState: StateFlow<S> = _uiState

    /**
     * Returns the latest state synchronously.
     */
    val currentState: S
        get() = _uiState.value

    // ------------------------------------------------------------------------
    // Intent
    // ------------------------------------------------------------------------

    /**
     * Public immutable stream of user intents.
     */
    protected open suspend fun handleIntent(intent: I) {
    }


    /**
     * Sends a new intent to the ViewModel.
     *
     * Typically called from the UI layer when:
     * - User clicks a button
     * - User types input
     * - Screen events occur
     *
     * @param intent User action to process.
     */
    fun onIntent(intent: I) {
        launchCoroutine {
            handleIntent(intent)
        }
    }

    // ------------------------------------------------------------------------
    // Effect
    // ------------------------------------------------------------------------

    /**
     * Internal channel used for one-time effects.
     *
     * Buffered to avoid losing events when no collector is active temporarily.
     */
    private val _effect = Channel<E>(Channel.BUFFERED)

    /**
     * Immutable stream of one-time UI effects.
     *
     * Used for actions that should not be stored in state.
     */
    val effect: Flow<E>
        get() = _effect.receiveAsFlow()

    /**
     * Emits a one-time effect to the UI layer.
     *
     * Common use cases:
     * - Navigation
     * - Toast/Snackbar
     * - Open dialog
     * - Launch external screen
     *
     * @param effect Effect to emit.
     */
    protected fun sendEffect(effect: E) {
        launchCoroutine {
            _effect.send(effect)
        }
    }

    /**
     * Optional callback for handling effects externally.
     *
     * Override only if the screen needs additional effect processing.
     *
     * Default implementation does nothing.
     *
     * @param effect Effect to handle.
     */
    open fun onEffect(effect: E) = Unit

    // ------------------------------------------------------------------------
    // State Reducer
    // ------------------------------------------------------------------------

    /**
     * Updates the current UI state using a reducer function.
     *
     * Example:
     * ```
     * updateState {
     *     copy(
     *         isLoading = true
     *     )
     * }
     * ```
     *
     * @param reduce State transformation lambda.
     */
    protected fun updateState(reduce: S.() -> S) {
        _uiState.update { currentState ->
            currentState.reduce()
        }
    }
}