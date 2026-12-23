package tech.techouse.kaibuild.auth.domain.errors.login

import tech.techouse.kaibuild.core.presentation.error.UiText
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.FieldValidation
import tech.techouse.kaibuild.core.presentation.error.ErrorKind
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter
import tech.techouse.kaibuild.core.presentation.error.fromExceptionToMessage

fun AppException.fromExceptionToLoginMessage(): ErrorMessageUiPresenter? =
    when (this) {
        is LoginFailure.InvalidCredentials ->
            apiError.fromExceptionToMessage(
                kind = ErrorKind.Unauthorized,
                messageResource = R.string.auth_login_invalid_credentials,
            )

        is LoginFailure.Validation ->
            fields.toLoginValidationUi()

        else -> null
    }

private fun Map<String, FieldValidation>.toLoginValidationUi():
        ErrorMessageUiPresenter {

    val invalidFields = filterValues { !it.isValid }
        .mapKeys { (key, _) -> key.normalizeAuthFieldKey() }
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

private fun String.normalizeAuthFieldKey(): String =
    trim()
        .replace("-", "_")
        .lowercase()