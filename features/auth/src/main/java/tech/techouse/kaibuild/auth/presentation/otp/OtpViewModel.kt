package tech.techouse.kaibuild.auth.presentation.otp


import kotlinx.coroutines.launch
import tech.techouse.kaibuild.auth.data.model.request.VerifyOtpRequest
import tech.techouse.kaibuild.auth.domain.errors.otp.fromExceptionToOtpMessage
import tech.techouse.kaibuild.auth.domain.usecase.VerifyOtpUseCase
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpEffect
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpIntent
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpState
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.presentation.base.mvi.MVIViewModel
import tech.techouse.kaibuild.core.presentation.error.fromExceptionToMessage

class OtpViewModel(
    private val verifyOtpUseCase: VerifyOtpUseCase,
) : MVIViewModel<OtpState, OtpIntent, OtpEffect>(
    initialState = OtpState()
) {

    override suspend fun handleIntent(intent: OtpIntent) {
        when (intent) {

            is OtpIntent.Initialize -> {
                updateState {
                    copy(
                        userId = intent.userId,
                        email = intent.email,
                        otpCode = "",
                        error = null,
                    )
                }
            }

            is OtpIntent.OtpChanged -> {
                val code = intent.value
                    .filter(Char::isDigit)
                    .take(OTP_LENGTH)

                updateState {
                    copy(
                        otpCode = code,
                        error = null,
                    )
                }
            }

            OtpIntent.Verify -> {
                verifyOtp()
            }
        }
    }

    private fun verifyOtp() {
        val state = currentState

        if (!state.isOtpValid || state.userId.isBlank() || state.isLoading) {
            return
        }

        cancelJobIfExist()

        job = viewModelScopeWithHandler.launch {
            verifyOtpUseCase(
                body = VerifyOtpRequest(
                    userId = state.userId,
                    otpCode = state.otpCode,
                )
            ).collect { resource ->

                resource.handle(
                    showDefaultLoading = true,

                    errorMapper = { exception ->
                        exception.fromExceptionToMessage(
                            AppException::fromExceptionToOtpMessage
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
                            copy(
                                isLoading = false,
                                error = error,
                            )
                        }
                    },
                ) {user ->

                    updateState {
                        copy(isLoading = false)
                    }

                    // AuthRepositoryImpl / TokenStore must have saved
                    // the access token, and HeaderInterceptor must have
                    // captured the refresh cookie from Set-Cookie.
                    setUserIsLoggedIn(true)

                    sendEffect(
                        OtpEffect.VerificationSucceeded(user)
                    )
                }
            }
        }
    }

    private companion object {
        const val OTP_LENGTH = 6
    }
}