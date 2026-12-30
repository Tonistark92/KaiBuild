package tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiEffect

sealed interface ForgetPasswordEffect : UiEffect {
    data object TemporaryPasswordSent : ForgetPasswordEffect
}