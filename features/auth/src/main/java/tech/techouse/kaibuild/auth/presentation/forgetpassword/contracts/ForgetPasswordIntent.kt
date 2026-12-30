package tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiIntent

sealed interface ForgetPasswordIntent : UiIntent {
    data class EmailChanged(val value: String) : ForgetPasswordIntent
    data object Submit : ForgetPasswordIntent
}