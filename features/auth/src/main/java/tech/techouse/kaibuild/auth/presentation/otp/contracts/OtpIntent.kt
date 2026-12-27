package tech.techouse.kaibuild.auth.presentation.otp.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiIntent

sealed interface OtpIntent : UiIntent {

    data class Initialize(
        val userId: String,
        val email: String,
    ) : OtpIntent

    data class OtpChanged(
        val value: String,
    ) : OtpIntent

    data object Verify : OtpIntent

    data object Resend : OtpIntent

    data object StopTimers : OtpIntent
}