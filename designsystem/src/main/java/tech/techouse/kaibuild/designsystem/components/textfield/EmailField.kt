package tech.techouse.kaibuild.designsystem.components.textfield

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

private val RemoveWhitespace = InputTransformation {
    // Paste "a@b.com " and the trailing space is dropped, not rejected
    val cleaned = asCharSequence().filterNot(Char::isWhitespace)
    if (cleaned.length != length) replace(0, length, cleaned)
}

@Composable
fun EmailField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    isValid: Boolean = false,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
    onNext: () -> Unit = {},
) {
    KaiTextField(
        state = state,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        errorText = errorText,
        isValid = isValid,
        enabled = enabled,
        maxLength = 254,
//        leadingIcon = Icons.Rounded.Email,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
        ),
        inputTransformation = RemoveWhitespace,
        onImeAction = onNext,
        focusRequester = focusRequester,
        autofillType = ContentType.EmailAddress + ContentType.Username,
    )
}