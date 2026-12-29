package tech.techouse.kaibuild.auth.presentation.otp

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tech.techouse.kaibuild.auth.R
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
import tech.techouse.kaibuild.core.presentation.error.UiText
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
                if (currentState.isLocked || currentState.isExpired || currentState.isLoading) return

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
                            UiText.Res(R.string.verification_code_expired)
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

        if (
            state.userId.isBlank() ||
            state.otpCode.length != OTP_LENGTH ||
            state.isLoading ||
            state.isResending ||
            state.isLocked ||
            state.isExpired
        ) return

        requestJob?.cancel()

        requestJob = viewModelScopeWithHandler.launch {
            var countsAsAttempt = false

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
                        countsAsAttempt = exception.isRejectedCode()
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
                            val attempts = if (countsAsAttempt) {
                                (remainingAttempts - 1).coerceAtLeast(0)
                            } else {
                                remainingAttempts
                            }
                            val locked = attempts == 0

                            copy(
                                isLoading = false,
                                error = error,
                                remainingAttempts = attempts,
                                isLocked = locked,
                                feedback = if (locked) OtpFeedback.Locked else OtpFeedback.Error,
                                feedbackMessage = when {
                                    locked -> UiText.Res(
                                        R.string.verification_code_locked,
                                    )

                                    !countsAsAttempt -> UiText.Res(
                                        R.string.verification_code_failed,
                                    )

                                    else -> UiText.Plural(
                                        id = R.plurals.incorrect_code_attempts_left,
                                        quantity = attempts,
                                    )
                                }
                            )
                        }
                    },
                ) { user ->
                    Log.d("ISLAM", "verifyOtp: $user")
                    updateState {
                        copy(
                            isLoading = false,
                            error = null,
                            feedback = OtpFeedback.Success,
                            feedbackMessage = UiText.Res(
                                R.string.verification_successful,
                            )
                        )
                    }

                    // The access token and refresh cookie are already handled
                    // by the repository/network layer.
                    setUserIsLoggedIn(true)
                    stopTimers()
                    viewModelScopeWithHandler.launch {
                        delay(2_000.milliseconds) // success animation plays
                        sendEffect(OtpEffect.VerificationSucceeded(user))
                    }
                }
            }
        }
    }

    private fun AppException.isRejectedCode(): Boolean =
        this is AppException.Business || this is AppException.Remote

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
                                feedback = when {
                                    isLocked -> OtpFeedback.Locked
                                    isExpired -> OtpFeedback.Expired
                                    else -> OtpFeedback.Error
                                },
                                feedbackMessage = UiText.Res(
                                    R.string.auth_otp_resend_rejected,
                                ),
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
                            feedbackMessage = UiText.Res(R.string.verification_code_resent),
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


    private companion object {
        const val OTP_LENGTH = 6
        const val MAX_ATTEMPTS = 3

        const val OTP_EXPIRY_SECONDS = 10 * 60
        const val RESEND_INTERVAL_SECONDS = 30

        const val ONE_SECOND = 1_000L
    }
}