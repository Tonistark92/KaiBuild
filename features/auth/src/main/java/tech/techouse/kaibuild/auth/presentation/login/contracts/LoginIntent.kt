package tech.techouse.kaibuild.auth.presentation.login.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiIntent

sealed interface LoginIntent : UiIntent {

    data class EmailChanged(val value: String) : LoginIntent

    data class PasswordChanged(val value: String) : LoginIntent

    data object Submit : LoginIntent
    data object ErrorTryAgain : LoginIntent
}