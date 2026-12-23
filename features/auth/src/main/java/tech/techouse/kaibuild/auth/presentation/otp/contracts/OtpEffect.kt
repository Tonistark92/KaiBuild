package tech.techouse.kaibuild.auth.presentation.otp.contracts

import tech.techouse.kaibuild.auth.domain.model.AuthenticatedUser
import tech.techouse.kaibuild.core.presentation.base.mvi.UiEffect

sealed interface OtpEffect : UiEffect {

    data class VerificationSucceeded(
        val user: AuthenticatedUser,
    ) : OtpEffect
}