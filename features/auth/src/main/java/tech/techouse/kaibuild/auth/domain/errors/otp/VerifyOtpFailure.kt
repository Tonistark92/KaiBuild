package tech.techouse.kaibuild.auth.domain.errors.otp

import tech.techouse.kaibuild.core.data.model.error.ApiError
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.FieldValidation
import kotlin.reflect.KClass

sealed class VerifyOtpFailure(
    message: String?,
    cause: Throwable? = null,
) : AppException.Business(message, cause) {

    class InvalidCode(
        override val apiError: ApiError,
    ) : VerifyOtpFailure(
        message = "The verification code is invalid.",
    )

    class ExpiredCode(
        override val apiError: ApiError,
    ) : VerifyOtpFailure(
        message = "The verification code has expired.",
    )

    class UserNotFound(
        override val apiError: ApiError,
    ) : VerifyOtpFailure(
        message = "The requested user could not be found.",
    )

    class Validation(
        val fields: Map<String, FieldValidation>,
        val requestClass: KClass<*>,
    ) : VerifyOtpFailure(
        message = "OTP verification input validation failed.",
    )

    class Rejected(
        override val apiError: ApiError,
    ) : VerifyOtpFailure(
        message = "OTP verification was rejected.",
    )
}