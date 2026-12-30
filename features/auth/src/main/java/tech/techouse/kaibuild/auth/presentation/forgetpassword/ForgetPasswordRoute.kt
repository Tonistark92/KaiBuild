package tech.techouse.kaibuild.auth.presentation.forgetpassword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts.ForgetPasswordEffect
import tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts.ForgetPasswordIntent
import tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts.ForgetPasswordState
import tech.techouse.kaibuild.auth.presentation.login.CollectTextChanges
import tech.techouse.kaibuild.auth.presentation.passwordreset.adaptutil.PasswordScaffold
import tech.techouse.kaibuild.designsystem.components.button.PrimaryButton
import tech.techouse.kaibuild.designsystem.components.text.BodyText
import tech.techouse.kaibuild.designsystem.components.text.TitleText
import tech.techouse.kaibuild.designsystem.components.textfield.EmailField
import tech.techouse.kaibuild.designsystem.components.toolbar.AppLogo
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun ForgetPasswordRoute(
    onPasswordSent: () -> Unit,
    viewModel: ForgetPasswordViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onSent by rememberUpdatedState(onPasswordSent)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ForgetPasswordEffect.TemporaryPasswordSent -> onSent()
            }
        }
    }
    CompositionLocalProvider(
        LocalAutofillHighlightBrush provides SolidColor(
            KaiBuildTheme.colors.status.info.main.copy(alpha = 0.12f),
        ),
    ) {
        ForgetPasswordScreen(state, viewModel::onIntent)
    }
}

@Composable
fun ForgetPasswordScreen(
    state: ForgetPasswordState,
    onIntent: (ForgetPasswordIntent) -> Unit,
) {
    val emailState = remember { TextFieldState(state.email) }

    emailState.CollectTextChanges { onIntent(ForgetPasswordIntent.EmailChanged(it)) }

    PasswordScaffold(
        brand = { AppLogo() },
        header = {
            Column(verticalArrangement = Arrangement.spacedBy(KaiBuildTheme.spacing.extraSmall)) {
                TitleText(stringResource(R.string.get_temporary_password))
                BodyText(stringResource(R.string.temporary_password_description))
            }
        },
        footer = {
            PrimaryButton(
                text = stringResource(R.string.update_password),
                onClick = { onIntent(ForgetPasswordIntent.Submit) },
                enabled = state.canSubmit,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        EmailField(
            state = emailState,
            label = stringResource(R.string.email),
            placeholder = stringResource(R.string.email_reset_hint),
            errorText = null,
            isValid = state.isEmailValid,
            enabled = !state.isLoading,
            onNext = { onIntent(ForgetPasswordIntent.Submit) },
        )
    }
}

@Preview(
    name = "Forget Password",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
)
@Composable
private fun ForgetPasswordScreenPreview() {
    KaiBuildTheme {
        ForgetPasswordScreen(
            state = ForgetPasswordState(
                email = "",
                isLoading = false,
            ),
            onIntent = {},
        )
    }
}