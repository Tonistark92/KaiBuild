package tech.techouse.kaibuild.auth.presentation.login.contracts

import tech.techouse.kaibuild.auth.domain.validation.AuthRules
import tech.techouse.kaibuild.core.presentation.base.mvi.UiState
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter
import tech.techouse.kaibuild.core.presentation.error.UiText

data class LoginState(
    val email: String = "",
    val password: String = "",

    // Local validation.
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val hasSubmitted: Boolean = false,

    val isFormValid: Boolean = false,
    val isLoading: Boolean = false,

    // Backend/request errors.
    val error: ErrorMessageUiPresenter? = null,
) : UiState {

    val areAllValid: Boolean
        get() = AuthRules.validateEmail(email)
            .isEmpty() && AuthRules.validateLoginPassword(password).isEmpty()


    val isEmailValid: Boolean
        get() = AuthRules.validateEmail(email).isEmpty()


    val isPasswordValid: Boolean
        get() = AuthRules.validateLoginPassword(password).isEmpty()
}