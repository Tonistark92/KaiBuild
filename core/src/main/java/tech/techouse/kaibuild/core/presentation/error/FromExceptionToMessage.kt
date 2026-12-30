package tech.techouse.kaibuild.core.presentation.error

import androidx.annotation.StringRes
import tech.techouse.kaibuild.core.R
import tech.techouse.kaibuild.core.data.datasource.remote.util.StatusCodes
import tech.techouse.kaibuild.core.data.model.error.ApiError
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.FieldError
import tech.techouse.kaibuild.core.domain.model.error.FieldIssue
import tech.techouse.kaibuild.core.domain.model.error.FieldValidation
import tech.techouse.kaibuild.core.presentation.error.UiText.Dynamic
import tech.techouse.kaibuild.core.presentation.error.UiText.Res

fun AppException.fromExceptionToMessage(
    featureOverride: (AppException) -> ErrorMessageUiPresenter? = { null },
): ErrorMessageUiPresenter = featureOverride(this) ?: when (this) {

    // Network
    is AppException.Network -> when (this) {
        is AppException.Network.NoConnection ->
            ErrorMessageUiPresenter.of(
                ErrorKind.NoConnection,
                R.string.error_no_connection,
            )

        is AppException.Network.Timeout ->
            ErrorMessageUiPresenter.of(
                ErrorKind.Timeout,
                R.string.error_timeout,
            )

        is AppException.Network.UntrustedConnection ->
            ErrorMessageUiPresenter.of(
                ErrorKind.UntrustedConnection,
                R.string.error_untrusted_connection,
            )

        else ->
            ErrorMessageUiPresenter.of(
                ErrorKind.Unknown,
                R.string.error_network_failed,
            )

    }

    // Remote
    is AppException.Remote -> when (this) {
        is AppException.Remote.Unauthorized ->
            apiError.fromExceptionToMessage(
                ErrorKind.Unauthorized,
                R.string.error_unauthorized,
            )

        is AppException.Remote.Blocked ->
            apiError.fromExceptionToMessage(
                ErrorKind.Blocked,
                R.string.account_blocked_message,
            )

        is AppException.Remote.ValidationFailure ->
            apiError.fromExceptionToMessage(
                ErrorKind.Validation,
                R.string.error_check_input_general,
            )

        is AppException.Remote.RateLimited ->
            ErrorMessageUiPresenter.of(
                ErrorKind.RateLimited,
                R.string.error_too_many_requests,
            )

        // Never expose raw server or technical messages.
        is AppException.Remote.ServerFailure ->
            ErrorMessageUiPresenter.of(
                ErrorKind.Rejected,
                R.string.error_server,
            )

        is AppException.Remote.InvalidResponse ->
            ErrorMessageUiPresenter.of(
                ErrorKind.Server,
                R.string.error_server,
            )

        is AppException.Remote.ApiRejected -> when (statusCode) {
            StatusCodes.UN_AUTHORIZED ->
                apiError.fromExceptionToMessage(
                    ErrorKind.Unauthorized,
                    R.string.error_unauthorized,
                )

            StatusCodes.BLOCKED ->
                ErrorMessageUiPresenter.of(
                    ErrorKind.Blocked,
                    R.string.account_blocked_message,
                )

            else ->
                apiError.fromExceptionToMessage(
                    ErrorKind.Rejected,
                    R.string.error_generic,
                )
        }

        else ->
            apiError.fromExceptionToMessage(
                ErrorKind.Rejected,
                R.string.error_generic,
            )
    }

    // Business
    is AppException.Business -> when (this) {
        is AppException.Business.InputValidation ->
            fields.toValidationUi()

        // Feature-specific failures should be handled by featureOverride.
        else ->
            apiError.fromExceptionToMessage(
                ErrorKind.Rejected,
                R.string.error_generic,
            )
    }

    // Security
    is AppException.Security.DecryptionFailed ->
        ErrorMessageUiPresenter.of(
            ErrorKind.Storage,
            R.string.error_security_decryption_failed,
        )

    is AppException.Security.EncryptionFailed ->
        ErrorMessageUiPresenter.of(
            ErrorKind.Storage,
            R.string.error_security_encryption_failed,
        )

    is AppException.Security.KeyGenerationFailed ->
        ErrorMessageUiPresenter.of(
            ErrorKind.Storage,
            R.string.error_security_key_generation_failed,
        )

    is AppException.Security.KeyInvalidated ->
        ErrorMessageUiPresenter.of(
            ErrorKind.Storage,
            R.string.error_security_key_invalidated,
        )

    is AppException.Security.KeyUnavailable ->
        ErrorMessageUiPresenter.of(
            ErrorKind.Storage,
            R.string.error_security_key_unavailable,
        )

    // Storage
    is AppException.Storage ->
        ErrorMessageUiPresenter.of(
            ErrorKind.Storage,
            R.string.error_storage,
        )

    // Device
    is AppException.Device ->
        ErrorMessageUiPresenter.of(
            ErrorKind.Device,
            R.string.error_device,
        )

    // Programming / Unknown
    is AppException.Programming,
    is AppException.Unknown ->
        ErrorMessageUiPresenter.of(
            ErrorKind.Unknown,
            R.string.error_generic,
        )
}

/**
 * Maps language-independent field validation issues
 * to localized UI text.
 */
private fun Map<String, FieldValidation>.toValidationUi():
        ErrorMessageUiPresenter {

    val invalidFields = filterValues { !it.isValid }
        .mapKeys { (key, _) -> ApiError.normalize(key) }
        .mapValues { (_, validation) ->
            validation.issues
                .distinct()
                .map(FieldIssue::toUiText)
        }
        .filterValues { it.isNotEmpty() }

    if (invalidFields.isEmpty()) {
        return ErrorMessageUiPresenter.of(
            ErrorKind.Validation,
            R.string.error_check_input_general,
        )
    }

    return ErrorMessageUiPresenter(
        kind = ErrorKind.Validation,
        message = invalidFields.values.flatten().distinct(),
        fields = invalidFields,
    )
}

/**
 * Server messages remain dynamic because they are external text.
 * App-defined validation messages use localized string resources.
 */
fun ApiError?.fromExceptionToMessage(
    kind: ErrorKind,
    @StringRes messageResource: Int,
): ErrorMessageUiPresenter {

    if (this == null) {
        return ErrorMessageUiPresenter.of(kind, messageResource)
    }

    val fields = fieldErrors
        .mapValues { (_, messages) ->
            messages.distinct().map(::Dynamic)
        }
        .filterValues { it.isNotEmpty() }

    if (fields.isNotEmpty()) {
        return ErrorMessageUiPresenter(
            kind = kind,
            fields = fields,
        )
    }

    val text = firstMessage()?.let(::Dynamic)

    return if (text != null) {
        ErrorMessageUiPresenter(
            kind = kind,
            message = listOf(text),
        )
    } else {
        ErrorMessageUiPresenter.of(kind, messageResource)
    }
}

@StringRes
internal fun FieldError.stringRes(): Int = when (this) {
    FieldError.Required ->
        R.string.error_field_required

    FieldError.Invalid ->
        R.string.error_field_invalid

    FieldError.InvalidEmail ->
        R.string.error_invalid_email

    FieldError.InvalidPhone ->
        R.string.error_invalid_phone

    FieldError.InvalidName ->
        R.string.error_invalid_name

    FieldError.InvalidUsername ->
        R.string.error_invalid_username

    FieldError.InvalidOtp ->
        R.string.error_invalid_otp

    FieldError.TooShort ->
        R.string.error_field_too_short

    FieldError.TooLong ->
        R.string.error_field_too_long

    FieldError.Weak ->
        R.string.error_field_weak

    FieldError.Mismatch ->
        R.string.error_field_mismatch

    FieldError.MissingLetter ->
        R.string.error_password_missing_letter

    FieldError.MissingNumber ->
        R.string.error_password_missing_number

    FieldError.MissingSpecialCharacter ->
        R.string.error_password_missing_special_character
}

fun FieldIssue.toUiText(): UiText.Res =
    UiText.Res(
        id = code.stringRes(),
        args = arguments,
    )
