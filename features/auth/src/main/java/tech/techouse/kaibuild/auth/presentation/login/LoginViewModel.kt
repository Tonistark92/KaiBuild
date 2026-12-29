package tech.techouse.kaibuild.auth.presentation.login

import android.util.Log
import android.util.Patterns
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.auth.data.model.request.LoginRequest
import tech.techouse.kaibuild.auth.domain.errors.login.fromExceptionToLoginMessage
import tech.techouse.kaibuild.auth.domain.usecase.LoginUseCase
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginEffect
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginIntent
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginPhase
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginState
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.presentation.base.mvi.MVIViewModel
import tech.techouse.kaibuild.core.presentation.error.ErrorKind
import tech.techouse.kaibuild.core.presentation.error.UiText
import tech.techouse.kaibuild.core.presentation.error.fromExceptionToMessage
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
) : MVIViewModel<LoginState, LoginIntent, LoginEffect>(
    initialState = LoginState(),
) {

    override suspend fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> onEmailChanged(intent.value)

            is LoginIntent.PasswordChanged -> onPasswordChanged(intent.value)

            LoginIntent.Submit -> submitLogin()
            LoginIntent.ErrorTryAgain -> {
                updateState {
                    copy(error = null)
                }
            }
        }
    }

    private fun onEmailChanged(value: String) {
        updateState {
            val emailError = if (hasSubmitted) {
                validateEmail(value, required = true)
            } else {
                validateEmail(value, required = false)
            }

            copy(
                email = value,
                emailError = emailError,
                error = error?.clearFor("email"),
                isFormValid = isValidEmail(value) && password.isNotBlank(),
            )
        }
    }

    private fun onPasswordChanged(value: String) {
        updateState {
            val passwordError = if (hasSubmitted) {
                validatePassword(value)
            } else {
                null
            }

            copy(
                password = value,
                passwordError = passwordError,
                error = error?.clearFor("password"),
                isFormValid = isValidEmail(email) && value.isNotBlank(),
            )
        }
    }

    private fun submitLogin() {
        val state = currentState

        if (state.isLoading) return

        updateState {
            copy(hasSubmitted = true, isSendingCode = false)
        }

        cancelJobIfExist()

        job = viewModelScopeWithHandler.launch {
            loginUseCase(
                body = LoginRequest(
                    email = state.email.trim(),
                    password = state.password,
                ),
            ).collect { resource ->

                resource.handle(
                    showDefaultLoading = false,
                    showGlobalMessage = false,
                    errorMapper = { exception ->
                        Log.d("ISLAM", exception.toString())

                        exception.fromExceptionToMessage(
                            AppException::fromExceptionToLoginMessage,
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
                                isSendingCode = false,
                                error = error,
                            )
                        }
                    },
                ) { challenge ->
                    if (challenge.requiresOtpVerification) {
                        updateState {
                            copy(
                                isSendingCode = true,
                                error = null,
                                hasSubmitted = true
                            )
                        }

                        viewModelScopeWithHandler.launch {
                            delay(10.seconds)

                            updateState {
                                copy(
                                    isSendingCode = false,
                                    error = null,
                                )
                            }
                            sendEffect(
                                LoginEffect.NavigateToOtp(
                                    userId = challenge.userId,
                                    email = challenge.email,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }


    //    private fun retryLogin() {
//        val state = currentState
//
//        if (state.isLoading || state.isRetryCoolingDown) return
//        if (state.phase != LoginPhase.SendFailed) return
//
//        updateState {
//            copy(isRetryCoolingDown = true)
//        }
//
//        retryCooldownJob?.cancel()
//        retryCooldownJob = viewModelScopeWithHandler.launch {
//            delay(RETRY_COOLDOWN_MS)
//
//            updateState {
//                copy(isRetryCoolingDown = false)
//            }
//        }
//
//        submitLogin()
//    }
    private fun validateEmail(
        value: String,
        required: Boolean,
    ): UiText? {
        if (value.isBlank()) {
            return if (required) {
                UiText.Res(R.string.auth_email_required)
            } else {
                null
            }
        }

        return if (isValidEmail(value)) {
            null
        } else {
            UiText.Res(R.string.auth_email_invalid)
        }
    }

    private fun validatePassword(value: String): UiText? {
        return if (value.isBlank()) {
            UiText.Res(R.string.auth_password_required)
        } else {
            null
        }
    }

    private fun isValidEmail(value: String): Boolean {
        return value.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches()
    }
}
