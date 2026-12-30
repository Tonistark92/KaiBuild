package tech.techouse.kaibuild.auth.presentation.passwordreset.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiEffect

sealed interface ResetPasswordEffect : UiEffect {
    data object PasswordUpdated : ResetPasswordEffect
}