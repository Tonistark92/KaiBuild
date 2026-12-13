package tech.techouse.kaibuild.core.presentation.base.mvvm

import tech.techouse.kaibuild.core.presentation.base.BaseViewModel
import com.kaitech.core.presentation.base.CoroutineExecutor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Base MVVM (Model - View - ViewModel) implementation.
 *
 * Provides a common foundation for managing:
 * - UI state
 * - State updates
 * - Coroutine execution
 * - Error handling
 *
 * ## Responsibilities
 *
 * ### State
 * Holds and exposes the current UI state using [StateFlow].
 *
 * The ViewModel updates the state, and the UI observes it
 * to render the latest screen content.
 *
 * ### Actions
 * Exposes a straightforward approach for handling UI events
 * through ViewModel functions.
 *
 * Examples:
 * - loadData()
 * - onLoginClicked()
 * - onEmailChanged(email)
 *
 * ### Coroutine Utilities
 * Inherits coroutine helpers from [CoroutineExecutor].
 *
 * ### Error Handling
 * Inherits shared error handling from [BaseViewModel].
 *
 * @param S UI state type.
 * @param initialState The initial state of the screen.
 */
abstract class MVVMViewModel<S : Any>(
    initialState: S
) : BaseViewModel(), CoroutineExecutor {

    /**
     * Main coroutine scope used inside the ViewModel.
     *
     * Uses the ViewModel scope with shared exception handling.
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
     * The UI observes this flow to render state changes.
     */
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    /**
     * Returns the latest state synchronously.
     */
    val currentState: S
        get() = _uiState.value

    // ------------------------------------------------------------------------
    // State Updates
    // ------------------------------------------------------------------------

    /**
     * Updates the current UI state using a reducer function.
     *
     * Example:
     * ```
     * updateState {
     *     copy(isLoading = true)
     * }
     * ```
     *
     * @param reduce State transformation lambda.
     */
    protected fun updateState(reduce: S.() -> S) {
        _uiState.update { current ->
            current.reduce()
        }
    }
}