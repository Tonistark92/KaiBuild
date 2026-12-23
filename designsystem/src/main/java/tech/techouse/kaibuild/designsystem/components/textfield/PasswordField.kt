package tech.techouse.kaibuild.designsystem.components.textfield

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import tech.techouse.kaibuild.designsystem.R
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun PasswordField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    isValid: Boolean = false,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done, // Next on "New password", Done on "Confirm"
    focusRequester: FocusRequester? = null,
    onImeAction: () -> Unit = {},
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val colors = KaiBuildTheme.colors

    KaiTextField(
        state = state,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        errorText = errorText,
        isValid = isValid,
        enabled = enabled,
//        leadingIcon = Icons.Rounded.Lock,
        trailingContent = {
//            val description = stringResource(
//                if (visible) R.string.kai_password_hide else R.string.kai_password_show,
//            )
            val description = stringResource(
                if (visible) R.string.kai_password_hide else R.string.kai_password_show,
            )
            IconButton(
                onClick = { visible = !visible },
                colors = IconButtonDefaults.iconButtonColors(contentColor = colors.icon.muted),
            ) {
                IconSwap(
                    state = visible,
                    contentDescription = description,
                ) { if (it) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility }
            }
        },
        textObfuscationMode = if (visible) {
            TextObfuscationMode.Visible
        } else {
            TextObfuscationMode.Hidden
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
        ),
        onImeAction = {
            if (imeAction == ImeAction.Done) {
                keyboard?.hide()
                focusManager.clearFocus()
            }
            onImeAction()
        },
        focusRequester = focusRequester,
        autofillType = ContentType.Password,
    )
}