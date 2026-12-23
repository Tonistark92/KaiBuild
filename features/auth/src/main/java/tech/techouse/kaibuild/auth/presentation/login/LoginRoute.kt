package tech.techouse.kaibuild.auth.presentation.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.drop
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.auth.presentation.adaptutils.AuthScaffold
import tech.techouse.kaibuild.auth.presentation.components.OrganizationManagedNote
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginEffect
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginIntent
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginState
import tech.techouse.kaibuild.core.presentation.base.UIMessage
import tech.techouse.kaibuild.core.presentation.error.asString
import tech.techouse.kaibuild.core.presentation.utils.adaptive.KaiBuildAdaptivePreviews
import tech.techouse.kaibuild.designsystem.components.button.PrimaryButton
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusEmphasis
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusSurface
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusType
import tech.techouse.kaibuild.designsystem.components.text.BodyText
import tech.techouse.kaibuild.designsystem.components.text.TitleText
import tech.techouse.kaibuild.designsystem.components.textfield.EmailField
import tech.techouse.kaibuild.designsystem.components.textfield.PasswordField
import tech.techouse.kaibuild.designsystem.components.toolbar.AppLogo
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun LoginRoute(
    viewModel: LoginViewModel = koinViewModel(),
    toForgotPasswordScreen: () -> Unit,
    toOTPRoute: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // One-time events: navigation never lives in state
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { event ->
            when (event) {
                is LoginEffect.NavigateToOtp -> toOTPRoute()
            }
        }
    }

    LoginScreen(
        state = state,
        onAction = viewModel::onIntent,
        onForgotPassword = toForgotPasswordScreen,
    )
}

@Composable
fun LoginScreen(
    state: LoginState,
    onAction: (LoginIntent) -> Unit,
    onForgotPassword: () -> Unit,
) {
    val emailState = rememberTextFieldState(state.email)       // survives rotation
    val passwordState = rememberTextFieldState(state.password)
    val passwordFocus = remember { FocusRequester() }
    val spacing = KaiBuildTheme.spacing

    emailState.CollectTextChanges { onAction(LoginIntent.EmailChanged(it)) }
    passwordState.CollectTextChanges { onAction(LoginIntent.PasswordChanged(it)) }

    AuthScaffold(
        brand = { AppLogo() },
        footer = {
            PrimaryButton(
                text = stringResource(R.string.sign_in),
                onClick = { onAction(LoginIntent.Submit) },
                modifier = Modifier.fillMaxWidth(),
                loading = state.isLoading,
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            )
            OrganizationManagedNote()
        },
    ) {
        TitleText(stringResource(R.string.welcome))
        BodyText(stringResource(R.string.organization_account_description))

        Spacer(Modifier.height(KaiBuildTheme.spacing.large))


        EmailField(
            state = emailState,
            label = stringResource(R.string.work_email),
            placeholder = stringResource(R.string.email_hint),
            errorText = (
                    state.emailError
                        ?: state.error?.singleFieldMessage("email")
                    )?.asString(),
            isValid = state.isEmailValid,
            enabled = !state.isLoading,
            onNext = { passwordFocus.requestFocus() },
        )

        Spacer(Modifier.height(KaiBuildTheme.spacing.medium))

        PasswordField(
            state = passwordState,
            label = stringResource(R.string.password),
            placeholder = stringResource(R.string.password_hint),
            errorText = (
                    state.passwordError
                        ?: state.error?.singleFieldMessage("password")
                    )?.asString(),
            isValid = state.isPasswordValid,
            enabled = !state.isLoading,
            focusRequester = passwordFocus,
            onImeAction = { onAction(LoginIntent.Submit) },
        )

//        TextButton(
//            onClick = onForgotPassword,
//            modifier = Modifier.align(Alignment.End),
//        ) {
//            Text(stringResource(R.string.forgot_password))
//        }
        BodyText(
            stringResource(R.string.forgot_password),
            modifier = Modifier
                .clickable { onForgotPassword() }
                .align(Alignment.End),
            color = KaiBuildTheme.colors.action.primary
        )

        state.error?.let {
            StatusSurface(type = StatusType.Error, emphasis = StatusEmphasis.Strong) {
                UIMessage.Text(
                    it.message.toString()
                )
            }
        }
    }
}

@Composable
fun TextFieldState.CollectTextChanges(onChange: (String) -> Unit) {
    val latest by rememberUpdatedState(onChange)
    LaunchedEffect(this) {
        snapshotFlow { text.toString() }
            .drop(1) // skip the initial value
            .collect { latest(it) }
    }
}

@KaiBuildAdaptivePreviews
@Composable
private fun LoginScreenPreview() {
    KaiBuildTheme {
        LoginScreen(state = LoginState(), onAction = {}, onForgotPassword = {})
    }
}




