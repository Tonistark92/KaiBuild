package tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts

import tech.techouse.kaibuild.auth.domain.validation.AuthRules
import tech.techouse.kaibuild.core.domain.model.error.FieldValidation
import tech.techouse.kaibuild.core.presentation.base.mvi.UiState

data class ForgetPasswordState(
    val email: String = "",
    val isLoading: Boolean = false,
) : UiState {
    val isEmailValid: Boolean
        get() = FieldValidation.fromIssues(AuthRules.validateEmail(email)).isValid

    val canSubmit: Boolean
        get() = isEmailValid && !isLoading
}