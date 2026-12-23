package tech.techouse.kaibuild.core.presentation.error

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import tech.techouse.kaibuild.core.data.model.error.ApiError

enum class ErrorKind(
    val retryable: Boolean = false,
) {
    NoConnection(retryable = true),
    Timeout(retryable = true),
    UntrustedConnection,
    Unauthorized,
    Blocked,
    Validation,
    Rejected,
    RateLimited(retryable = true),
    Server(retryable = true),
    Storage,
    Device,
    Unknown,
}

data class ErrorMessageUiPresenter(
    val kind: ErrorKind,
    val message: List<UiText> = emptyList(),
    val fields: Map<String, List<UiText>> = emptyMap(),
) {

    val areAllEmpty: Boolean
        get() = message.isEmpty() && fields.isEmpty()

    val areFields: Boolean
        get() = fields.isNotEmpty()

    val areGeneral: Boolean
        get() = message.isNotEmpty()

    /**
     * All errors associated with a specific field.
     */
    fun fieldMessages(name: String): List<UiText> =
        fields[ApiError.normalize(name)].orEmpty()

    fun singleFieldMessage(name: String): UiText? =
        fields[ApiError.normalize(name)]?.singleOrNull()

    /**
     * First error associated with a specific field.
     */
    fun fieldMessage(name: String): UiText? =
        fieldMessages(name).firstOrNull()

    val allFieldErrors: Map<String, List<UiText>>
        get() = fields

    val allFieldMessages: List<UiText>
        get() = fields.values.flatten().distinct()

    /**
     * Field errors take priority over general messages.
     */
    val toastText: List<UiText>
        get() = allFieldMessages.ifEmpty { message }

    /**
     * Clears the edited field and the previous request-level message.
     */
    fun clearFor(field: String): ErrorMessageUiPresenter? =
        copy(
            message = emptyList(),
            fields = fields - ApiError.normalize(field),
        ).takeUnless { it.areAllEmpty }

    companion object {

        fun of(
            kind: ErrorKind,
            @StringRes res: Int,
        ) = ErrorMessageUiPresenter(
            kind = kind,
            message = listOf(UiText.Res(res)),
        )

        fun of(
            kind: ErrorKind,
            message: UiText,
        ) = ErrorMessageUiPresenter(
            kind = kind,
            message = listOf(message),
        )
    }
}

/**
 * First backend error for a field, resolved for UI presentation.
 */
@Composable
fun ErrorMessageUiPresenter?.fieldErrorText(name: String): String? =
    this?.fieldMessage(name)?.asString()

/**
 * All backend errors for a field, resolved for UI presentation.
 */
@Composable
fun ErrorMessageUiPresenter?.fieldErrorTexts(name: String): List<String> =
    this?.fieldMessages(name)?.map { it.asString() }.orEmpty()


@Composable
fun ErrorMessageUiPresenter?.singleFieldErrorText(
    name: String,
): String? = this?.singleFieldMessage(name)?.asString()