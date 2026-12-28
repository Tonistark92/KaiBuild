package tech.techouse.kaibuild.auth.presentation.otp

import android.util.Log
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tech.techouse.kaibuild.auth.data.model.request.VerifyOtpRequest
import tech.techouse.kaibuild.auth.data.model.response.ResendOtpDto
import tech.techouse.kaibuild.auth.domain.errors.otp.fromExceptionToOtpMessage
import tech.techouse.kaibuild.auth.domain.usecase.ResendOtpUseCase
import tech.techouse.kaibuild.auth.domain.usecase.VerifyOtpUseCase
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpEffect
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpFeedback
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpIntent
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpState
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.presentation.base.mvi.MVIViewModel
import tech.techouse.kaibuild.core.presentation.error.fromExceptionToMessage
import kotlin.time.Duration.Companion.milliseconds

class OtpViewModel(
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val resendOtpUseCase: ResendOtpUseCase,
) : MVIViewModel<OtpState, OtpIntent, OtpEffect>(
    initialState = OtpState(),
) {

    private var timerJob: Job? = null
    private var requestJob: Job? = null

    override suspend fun handleIntent(intent: OtpIntent) {
        when (intent) {
            is OtpIntent.Initialize -> initialize(intent)

            is OtpIntent.OtpChanged -> {
                val code = intent.value
                    .filter(Char::isDigit)
                    .take(OTP_LENGTH)

                updateState {
                    copy(
                        otpCode = code,
                        error = null,
                        feedback = OtpFeedback.Idle,
                        feedbackMessage = null,
                    )
                }
            }

            OtpIntent.Verify -> verifyOtp()

            OtpIntent.Resend -> resendOtp()

            OtpIntent.StopTimers -> stopTimers()
        }
    }

    private fun initialize(intent: OtpIntent.Initialize) {
        if (currentState.userId == intent.userId && currentState.email == intent.email) return
        stopTimers()
        requestJob?.cancel()

        updateState {
            OtpState(
                userId = intent.userId,
                email = intent.email,
            )
        }

        startTimers()
    }

    private fun startTimers() {
        timerJob?.cancel()

        timerJob = viewModelScopeWithHandler.launch {
            while (
                currentState.remainingExpirySeconds > 0 &&
                !currentState.isExpired
            ) {
                delay(ONE_SECOND.milliseconds)

                updateState {
                    val expiry = (remainingExpirySeconds - 1)
                        .coerceAtLeast(0)

                    val resend = (remainingResendSeconds - 1)
                        .coerceAtLeast(0)

                    copy(
                        remainingExpirySeconds = expiry,
                        remainingResendSeconds = resend,
                        canResend = resend == 0,
                        isExpired = expiry == 0,

                        feedback = if (expiry == 0) {
                            OtpFeedback.Expired
                        } else {
                            feedback
                        },

                        feedbackMessage = if (expiry == 0) {
                            "This verification code has expired. Request a new code."
                        } else {
                            feedbackMessage
                        },
                    )
                }
            }
        }
    }

    private fun stopTimers() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun verifyOtp() {
        val state = currentState

//        if (!state.canVerify || state.userId.isBlank()) return

        requestJob?.cancel()

        requestJob = viewModelScopeWithHandler.launch {
            verifyOtpUseCase(
                body = VerifyOtpRequest(
                    userId = state.userId,
                    otpCode = state.otpCode,
                ),
            ).collect { resource ->
                resource.handle(
                    showDefaultLoading = true,
                    showGlobalMessage = false,
                    errorMapper = { exception ->
                        exception.fromExceptionToMessage(
                            AppException::fromExceptionToOtpMessage,
                        )
                    },
                    onLoading = { loading ->
                        updateState {
                            copy(
                                isLoading = loading,
                                error = if (loading) null else error,
                            )
                        }
                    },
                    onFailure = { error ->
                        updateState {
                            val attempts = (remainingAttempts - 1)
                                .coerceAtLeast(0)

                            val locked = attempts == 0

                                if (!state.hasAttemptsLeft){
                                    stopTimers()
                                }

                            copy(
                                isLoading = false,
                                error = error,
                                remainingAttempts = attempts,
                                isLocked = locked,

                                feedback = if (locked) {
                                    OtpFeedback.Locked
                                } else {
                                    OtpFeedback.Error
                                },

                                feedbackMessage = if (locked) {
                                    "You have used all verification attempts. Request a new code."
                                } else {
                                    "Incorrect code. $attempts attempts remaining."
                                },
                            )
                        }
                    },
                ) { user ->
                    updateState {
                        copy(
                            isLoading = false,
                            error = null,
                            feedback = OtpFeedback.Success,
                            feedbackMessage = "Verification successful.",
                        )
                    }

                    // The access token and refresh cookie are already handled
                    // by the repository/network layer.
                    setUserIsLoggedIn(true)

//                    delay(SUCCESS_MESSAGE_DURATION)

                    stopTimers()
                    sendEffect(OtpEffect.VerificationSucceeded(user))
                }
            }
        }
    }

    private fun resendOtp() {
        val state = currentState

        if (
            state.userId.isBlank() ||
            !state.canResend ||
            state.isResending ||
            state.isLoading
        ) return

        requestJob?.cancel()

        requestJob = viewModelScopeWithHandler.launch {
            resendOtpUseCase(
                body = ResendOtpDto(
                    userId = state.userId,
                ),
            ).collect { resource ->
                resource.handle(
                    showDefaultLoading = false,
                    errorMapper = { exception ->
                        exception.fromExceptionToMessage(
                            AppException::fromExceptionToOtpMessage,
                        )
                    },
                    onLoading = { loading ->
                        updateState {
                            copy(isResending = loading)
                        }
                    },
                    onFailure = { error ->
                        updateState {
                            copy(
                                isResending = false,
                                error = error,
                                feedback = OtpFeedback.Error,
                                feedbackMessage = "We couldn't send a new code. Please try again.",
                            )
                        }
                    },
                ) {
                    updateState {
                        copy(
                            otpCode = "",
                            isResending = false,
                            error = null,
                            feedback = OtpFeedback.Idle,
                            feedbackMessage = "A new verification code has been sent to your email.",
                            remainingExpirySeconds = OTP_EXPIRY_SECONDS,
                            remainingResendSeconds = RESEND_INTERVAL_SECONDS,
                            canResend = false,
                            isExpired = false,
                            isLocked = false,
                            remainingAttempts = MAX_ATTEMPTS,
                        )
                    }

                    startTimers()
                }
            }
        }
    }

    private var otpResetJob: Job? = null

    private companion object {
        const val OTP_LENGTH = 6
        const val MAX_ATTEMPTS = 3

        const val OTP_EXPIRY_SECONDS = 10 * 60
        const val RESEND_INTERVAL_SECONDS = 30

        const val ONE_SECOND = 1_000L
        const val OTP_ERROR_DISPLAY_DURATION = 1_500L
    }
}