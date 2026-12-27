package tech.techouse.kaibuild.auth.domain.errors.otp

import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.FieldValidation
import tech.techouse.kaibuild.core.presentation.error.ErrorKind
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter
import tech.techouse.kaibuild.core.presentation.error.UiText
import tech.techouse.kaibuild.core.presentation.error.fromExceptionToMessage

fun AppException.fromExceptionToOtpMessage(): ErrorMessageUiPresenter? =
    when (this) {
        is VerifyOtpFailure.InvalidCode ->
            apiError.fromExceptionToMessage(
                kind = ErrorKind.Unauthorized,
                messageResource = R.string.auth_otp_invalid_code,
            )

        is VerifyOtpFailure.Rejected ->
            apiError.fromExceptionToMessage(
                kind = ErrorKind.Rejected,
                messageResource = R.string.auth_otp_verification_rejected,
            )

        is VerifyOtpFailure.Validation ->
            fields.toOtpValidationUi()

        is ResendOtpFailure.Rejected ->
            apiError?.fromExceptionToMessage(
                kind = ErrorKind.Rejected,
                messageResource = R.string.auth_otp_resend_rejected,
            )

        is ResendOtpFailure.Validation ->
            ErrorMessageUiPresenter(
                kind = ErrorKind.Validation,
                message = listOf(
                    UiText.Dynamic(
                        message ?: "Invalid resend OTP request.",
                    ),
                ),

                )

        else -> null
    }

private fun Map<String, FieldValidation>.toOtpValidationUi():
        ErrorMessageUiPresenter {
    val invalidFields = filterValues { !it.isValid }
        .mapKeys { (key, _) -> key.normalizeOtpFieldKey() }
        .mapValues { (_, validation) ->
            validation.issues
                .distinct()
                .map(UiText::Dynamic)
        }

    return ErrorMessageUiPresenter(
        kind = ErrorKind.Validation,
        fields = invalidFields,
    )
}

private fun String.normalizeOtpFieldKey(): String =
    trim()
        .replace("-", "_")
        .lowercase()