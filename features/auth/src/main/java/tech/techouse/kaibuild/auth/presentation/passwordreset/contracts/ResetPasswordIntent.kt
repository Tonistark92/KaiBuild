package tech.techouse.kaibuild.auth.presentation.passwordreset.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiIntent

sealed interface ResetPasswordIntent : UiIntent {
    class PasswordChanged(val value: String) : ResetPasswordIntent
    class ConfirmPasswordChanged(val value: String) : ResetPasswordIntent
    data object Submit : ResetPasswordIntent
}