package tech.techouse.kaibuild.auth.presentation.login

import android.util.Log
import android.util.Patterns
import kotlinx.coroutines.launch
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.auth.data.model.request.LoginRequest
import tech.techouse.kaibuild.auth.domain.errors.login.fromExceptionToLoginMessage
import tech.techouse.kaibuild.auth.domain.usecase.LoginUseCase
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginEffect
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginIntent
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginState
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.presentation.base.mvi.MVIViewModel
import tech.techouse.kaibuild.core.presentation.error.UiText
import tech.techouse.kaibuild.core.presentation.error.fromExceptionToMessage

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
                isFormValid = isValidEmail(value) &&
                        password.isNotBlank(),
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
                isFormValid = isValidEmail(email) &&
                        value.isNotBlank(),
            )
        }
    }

    private fun submitLogin() {
        val state = currentState

        if (state.isLoading) return

        val emailError = validateEmail(
            value = state.email,
            required = true,
        )

        val passwordError = validatePassword(state.password)

        val isValid = emailError == null && passwordError == null

        updateState {
            copy(
                hasSubmitted = true,
                emailError = emailError,
                passwordError = passwordError,
                isFormValid = isValid,
            )
        }

        if (!isValid) return

        cancelJobIfExist()

        job = viewModelScopeWithHandler.launch {
            loginUseCase(
                body = LoginRequest(
                    email = state.email.trim(),
                    password = state.password,
                )
            ).collect { resource ->

                resource.handle(
                    showDefaultLoading = true,

                    errorMapper = { exception ->
                        Log.d("ISLAM", exception.toString())
                        exception.fromExceptionToMessage(
                            AppException::fromExceptionToLoginMessage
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
                ) { challenge ->

                    updateState {
                        copy(isLoading = false)
                    }

                    if (challenge.requiresOtpVerification) {
                        sendEffect(
                            LoginEffect.NavigateToOtp(
                                userId = challenge.userId,
                                email = challenge.email,
                            )
                        )
                    }
                }
            }
        }
    }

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
        return value.isNotBlank() &&
                Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches()
    }
}
