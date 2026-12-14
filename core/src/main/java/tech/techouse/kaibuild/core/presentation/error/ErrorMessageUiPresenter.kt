package tech.techouse.kaibuild.core.presentation.error


import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import com.kaitech.core.presentation.error.UiText
import com.kaitech.core.presentation.error.asString
import tech.techouse.kaibuild.core.data.model.error.ApiError

/** Coarse category. Lets a screen react (retry button, blocking dialog) without checking exception classes. */
enum class ErrorKind(val retryable: Boolean = false) {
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

//val ErrorKind.isRetryable: Boolean
//    get() = when (this) {
//        ErrorKind.NoConnection,
//        ErrorKind.Timeout,
//        ErrorKind.Server,
//        ErrorKind.RateLimited,
//        ErrorKind.Unknown -> true
//        else -> false          // Validation, Rejected, Unauthorized, UntrustedConnection...
//    }

data class ErrorMessageUiPresenter(
    val kind: ErrorKind,
    val message: List<UiText>? = emptyList(),
    val fields: Map<String, List<UiText>> = emptyMap(),
) {
    val areAllEmpty: Boolean
        get() = message?.isEmpty() == true && fields.isEmpty()

    val areFields: Boolean
        get() = fields.isEmpty()

    val areGeneral: Boolean
        get() = message?.isEmpty() ?: false

    /**
     * Returns errors for a specific field.
     * Falls back to general errors if the field has no errors.
     */
    fun field(name: String): List<UiText> =
        fields[ApiError.normalize(name)]
            .orEmpty()
            .ifEmpty { message.orEmpty() }

    /**
     * All field errors grouped by their field names.
     */
    val allFieldErrors: Map<String, List<UiText>>
        get() = fields

    /**
     * All field messages flattened into one list.
     */
    val allFieldMessages: List<UiText>
        get() = fields.values.flatten().distinct()

    /**
     * A single message suitable for a toast.
     * Field errors take priority over general errors.
     */
    val toastText: List<UiText>
        get() = allFieldMessages
            .ifEmpty { message.orEmpty() }

    /**
     * Called when the user edits [field]: drops that field's messages and the banner,
     * since the banner described the previous attempt. Returns null when nothing is left.
     */
    fun clearFor(field: String): ErrorMessageUiPresenter? =
        copy(message = emptyList(), fields = fields - ApiError.normalize(field)).takeUnless { it.areAllEmpty }

    companion object {
        fun of(
            kind: ErrorKind,
            @StringRes res: Int,
        ) = ErrorMessageUiPresenter(
            kind = kind,
            message = listOf(UiText.Res(res)),
        )
    }
}

/** First message for [name] only (no fallback to general), ready for a field's errorText. */
@Composable
fun ErrorMessageUiPresenter?.fieldText(name: String): String? =
    this?.fields?.get(ApiError.normalize(name))?.firstOrNull()?.asString()
