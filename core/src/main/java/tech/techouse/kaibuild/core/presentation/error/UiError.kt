package tech.techouse.kaibuild.core.presentation.error

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed interface UiError {
    @get:StringRes
    val messageRes: Int?   // For local errors (string resources)
    val message: String?   // For backend errors (raw string)

    data class Res(
        override val messageRes: Int
    ) : UiError {
        override val message: String? = null
    }

    data class Text(
        override val message: String?
    ) : UiError {
        override val messageRes: Int? = null
    }
}

@Composable
fun getErrorMessage(error: UiError): String? {
    return when (error) {
        is UiError.Res -> stringResource(error.messageRes)
        is UiError.Text -> error.message
    }
}