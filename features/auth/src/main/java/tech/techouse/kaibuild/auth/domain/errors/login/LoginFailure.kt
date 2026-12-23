package tech.techouse.kaibuild.auth.domain.errors.login

import tech.techouse.kaibuild.core.data.model.error.ApiError
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.FieldValidation
import kotlin.reflect.KClass

sealed class LoginFailure(
    message: String?,
    cause: Throwable? = null,
) : AppException.Business(message, cause) {

    class InvalidCredentials(
        override val apiError: ApiError,
    ) : LoginFailure(
        message = "Invalid login credentials.",
    )

    class Validation(
        val fields: Map<String, FieldValidation>,
        val requestClass: KClass<*>,
    ) : LoginFailure(
        message = "Login input validation failed.",
    )

    class AccountLocked(
        override val apiError: ApiError,
    ) : LoginFailure(
        message = "Account locked.",
    )

    class EmailNotVerified(
        override val apiError: ApiError,
    ) : LoginFailure(
        message = "Email not verified.",
    )
}