package tech.techouse.kaibuild.auth.presentation.login.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiEffect

sealed interface LoginEffect : UiEffect {

    data class NavigateToOtp(
        val userId: String,
        val email: String,
    ) : LoginEffect
}