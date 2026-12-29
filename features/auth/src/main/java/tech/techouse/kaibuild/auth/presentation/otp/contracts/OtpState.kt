package tech.techouse.kaibuild.auth.presentation.otp.contracts

import tech.techouse.kaibuild.core.presentation.base.mvi.UiState
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter
import tech.techouse.kaibuild.core.presentation.error.UiText

enum class OtpFeedback {
    Idle,
    Error,
    Success,
    Expired,
    Locked,
}

data class OtpState(
    val userId: String = "",
    val email: String = "",
    val otpCode: String = "",

    val isLoading: Boolean = false,
    val isResending: Boolean = false,

    val error: ErrorMessageUiPresenter? = null,

    val feedback: OtpFeedback = OtpFeedback.Idle,
    val feedbackMessage: UiText? = null,

    val remainingExpirySeconds: Int = 600,
    val remainingResendSeconds: Int = 30,
    val remainingAttempts: Int = 3,

    val isExpired: Boolean = false,
    val isLocked: Boolean = false,
    val canResend: Boolean = false,
) : UiState {

    // --- Named rules: each one answers a single question ------------------------------------

    /** Exactly CODE_LENGTH digits. Deliberately explicit (no external rule object involved). */
    val isCodeComplete: Boolean
        get() = otpCode.length == CODE_LENGTH && otpCode.all(Char::isDigit)

    val hasAttemptsLeft: Boolean
        get() = remainingAttempts > 0 && !isLocked

    /** A request is running: verifying or resending. */
    val isBusy: Boolean
        get() = isLoading || isResending

    val isVerified: Boolean
        get() = feedback == OtpFeedback.Success

    // --- The button -------------------------------------------------------------------------

    /**
     * Verify is enabled only when ALL of these hold:
     *  - the 6 digits are filled
     *  - attempts are left (a successful resend restores them)
     *  - the code has not expired (a successful resend restarts it)
     *  - nothing is running
     *  - verification has not already succeeded
     */
    val canVerify: Boolean
        get() = isCodeComplete &&
                hasAttemptsLeft &&
                !isExpired &&
                !isBusy &&
                !isVerified

    companion object {
        const val CODE_LENGTH = 6
    }
}