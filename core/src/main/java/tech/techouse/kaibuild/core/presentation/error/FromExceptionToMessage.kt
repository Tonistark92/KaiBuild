package tech.techouse.kaibuild.core.presentation.error

import androidx.annotation.StringRes
import tech.techouse.kaibuild.core.R
import tech.techouse.kaibuild.core.data.datasource.remote.util.StatusCodes
import tech.techouse.kaibuild.core.data.model.error.ApiError
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.FieldError

fun AppException.fromExceptionToMessage(
    featureOverride: (AppException) -> ErrorMessageUiPresenter? = { null },
): ErrorMessageUiPresenter = featureOverride(this) ?: when (this) {

    is AppException.Network -> when (this) {
        is AppException.Network.NoConnection ->
            ErrorMessageUiPresenter.of(ErrorKind.NoConnection, R.string.error_no_connection)

        is AppException.Network.Timeout ->
            ErrorMessageUiPresenter.of(ErrorKind.Timeout, R.string.error_timeout)

        is AppException.Network.UntrustedConnection ->
            ErrorMessageUiPresenter.of(
                ErrorKind.UntrustedConnection,
                R.string.error_untrusted_connection
            )

        else ->
            ErrorMessageUiPresenter.of(ErrorKind.NoConnection, R.string.error_network_failed)
    }

    is AppException.Remote -> when (this) {
        is AppException.Remote.Unauthorized ->
            apiError.fromExceptionToMessage(ErrorKind.Unauthorized, R.string.error_unauthorized)
        is AppException.Remote.Blocked ->
            apiError.fromExceptionToMessage(ErrorKind.Blocked, R.string.account_blocked_message)
        is AppException.Remote.ValidationFailure ->
            apiError.fromExceptionToMessage(
                ErrorKind.Validation,
                R.string.error_check_input_general
            )

        is AppException.Remote.RateLimited ->
            ErrorMessageUiPresenter.of(ErrorKind.RateLimited, R.string.error_too_many_requests)
        // Never show raw 5xx or contract-violation text to users.
        is AppException.Remote.ServerFailure -> {
            ErrorMessageUiPresenter(
                kind = ErrorKind.Rejected,
                message = listOf(
                    UiText.Dynamic(
                        message?.removePrefix("User creation failed:")!!.trim()
                    )
                ),
            )
        }

        is AppException.Remote.InvalidResponse ->
            ErrorMessageUiPresenter.of(ErrorKind.Server, R.string.error_server)
        // ApiRejected, Forbidden, NotFound, Conflict, HttpFailure: show what the server said
        is AppException.Remote.ApiRejected -> when (statusCode) {
            StatusCodes.UN_AUTHORIZED ->
                apiError.fromExceptionToMessage(ErrorKind.Unauthorized, R.string.error_unauthorized)
            StatusCodes.BLOCKED ->
                ErrorMessageUiPresenter.of(ErrorKind.Blocked, R.string.account_blocked_message)
            else ->
                apiError.fromExceptionToMessage(ErrorKind.Rejected, R.string.error_generic)
        }
        else ->
            apiError.fromExceptionToMessage(ErrorKind.Rejected, R.string.error_generic)
    }

    is AppException.Business -> when (this) {
        is AppException.Business.InputValidation -> {
            val invalidFields = fields
                .filterValues { !it.isValid }
                .mapKeys { (key, _) -> ApiError.normalize(key) }
                .mapValues { (_, validation) ->
                    validation.issues
                        .distinct()
                        .map(UiText::Dynamic)
                }

            ErrorMessageUiPresenter(
                kind = ErrorKind.Validation,
                message = invalidFields.values.flatten().distinct(),
                fields = invalidFields,
            )
        }
        // A feature's own failure that its toXUi() did not handle
        else -> apiError.fromExceptionToMessage(ErrorKind.Rejected, R.string.error_generic)
    }

    is AppException.Storage -> ErrorMessageUiPresenter.of(ErrorKind.Storage, R.string.error_storage)

    is AppException.Device -> ErrorMessageUiPresenter.of(ErrorKind.Device, R.string.error_device)

    is AppException.Programming,
    is AppException.Unknown -> ErrorMessageUiPresenter.of(ErrorKind.Unknown, R.string.error_generic)
}

/**
 * Server text, all of it, any number of messages. Falls back to a string resource if the server sent nothing.
 * Field keys are already normalized by ApiError, so "Email" and "$.email" both arrive as "email".
 */
fun ApiError?.fromExceptionToMessage(
    kind: ErrorKind,
    @StringRes messageResource: Int
): ErrorMessageUiPresenter {
    if (this == null) return ErrorMessageUiPresenter.of(kind, messageResource)
    val fields = fieldErrors.mapValues { (_, t) -> t.distinct().map(UiText::Dynamic) }
    if (fields.isNotEmpty()) return ErrorMessageUiPresenter(kind, fields = fields)
    val text = firstMessage()?.let(UiText::Dynamic)
    return if (text != null) ErrorMessageUiPresenter(kind, message = listOf(text))
    else ErrorMessageUiPresenter.of(kind, messageResource)
}

@StringRes
private fun FieldError.stringRes(): Int = when (this) {
    FieldError.Required -> R.string.error_field_required
    FieldError.Invalid -> R.string.error_field_invalid
    FieldError.TooShort -> R.string.error_field_too_short
    FieldError.TooLong -> R.string.error_field_too_long
    FieldError.Weak -> R.string.error_field_weak
    FieldError.Mismatch -> R.string.error_field_mismatch
}