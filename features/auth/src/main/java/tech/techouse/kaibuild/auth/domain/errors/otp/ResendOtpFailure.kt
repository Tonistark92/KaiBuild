package tech.techouse.kaibuild.auth.domain.errors.otp


import tech.techouse.kaibuild.core.data.model.error.ApiError
import kotlin.reflect.KClass
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.FieldValidation

sealed class ResendOtpFailure(
    message: String?,
    cause: Throwable? = null,
) : AppException.Business(message, cause) {

    data class Validation(
        val fields: Map<String, FieldValidation>,
        val requestClass: KClass<*>,
    ) : ResendOtpFailure(
        "Input validation failed in ${requestClass.simpleName}",
    )

    data class Rejected(
        override val apiError: ApiError?,
    ) : ResendOtpFailure("")
}