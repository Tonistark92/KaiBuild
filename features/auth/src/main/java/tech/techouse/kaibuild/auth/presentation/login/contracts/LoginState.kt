package tech.techouse.kaibuild.auth.presentation.login.contracts

import tech.techouse.kaibuild.auth.domain.validation.AuthRules
import tech.techouse.kaibuild.core.presentation.base.mvi.UiState
import tech.techouse.kaibuild.core.presentation.error.ErrorKind
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter
import tech.techouse.kaibuild.core.presentation.error.UiText

data class LoginState(
    val email: String = "",
    val password: String = "",

    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val hasSubmitted: Boolean = false,

    val isFormValid: Boolean = false,
    val isSendingCode: Boolean = false,
    val isLoading: Boolean = false,
    val isRetryCoolingDown: Boolean = false,
    val error: ErrorMessageUiPresenter? = null,
) : UiState {

    val phase: LoginPhase
        get() = when {
            isSendingCode -> LoginPhase.Sending
            isLoading -> LoginPhase.Sending
            error?.kind.isConnectivity() -> LoginPhase.SendFailed
            else -> LoginPhase.Form
        }

    val isEmailValid: Boolean
        get() = AuthRules.validateEmail(email).isEmpty()

    val isPasswordValid: Boolean
        get() = AuthRules.validateLoginPassword(password).isEmpty()

    val areAllValid: Boolean
        get() = isEmailValid && isPasswordValid


    val canSubmit: Boolean
        get() = when (phase) {
            LoginPhase.Form -> areAllValid && !isLoading
            LoginPhase.Sending -> false
            LoginPhase.SendFailed -> !isRetryCoolingDown
        }
}

enum class LoginPhase {
    Form,
    Sending,
    SendFailed,
}

internal fun ErrorKind?.isConnectivity(): Boolean =
    this == ErrorKind.NoConnection ||
            this == ErrorKind.Timeout ||
            this == ErrorKind.UntrustedConnection