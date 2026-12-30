package tech.techouse.kaibuild.auth.presentation.passwordreset.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiState

data class ResetPasswordState(
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
) : UiState {
    val hasMinLength get() = password.length >= 8
    val hasNumber get() = password.any(Char::isDigit)
    val hasUppercase get() = password.any(Char::isUpperCase)
    val hasLowercase get() = password.any(Char::isLowerCase)
    val hasSymbol get() = password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    val passwordsMatch get() = password.isNotEmpty() && password == confirmPassword

    val canSubmit: Boolean
        get() = hasMinLength && hasNumber && hasUppercase && hasLowercase &&
                hasSymbol && passwordsMatch && !isLoading

    // Never let passwords reach the logs.
    override fun toString() = "ResetPasswordState(isLoading=$isLoading)"
}