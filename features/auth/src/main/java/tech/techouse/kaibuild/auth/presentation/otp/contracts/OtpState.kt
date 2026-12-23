package tech.techouse.kaibuild.auth.presentation.otp.contracts

import tech.techouse.kaibuild.auth.domain.validation.AuthRules
import tech.techouse.kaibuild.core.presentation.base.mvi.UiState
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter

data class OtpState(
    val userId: String = "",
    val email: String = "",
    val otpCode: String = "",
    val isLoading: Boolean = false,
    val error: ErrorMessageUiPresenter? = null,
) : UiState {

    val isOtpValid: Boolean
        get() = AuthRules.validateOtpCode(otpCode).isEmpty()
}