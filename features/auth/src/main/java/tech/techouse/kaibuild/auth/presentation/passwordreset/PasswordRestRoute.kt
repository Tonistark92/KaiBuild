package tech.techouse.kaibuild.auth.presentation.passwordreset

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.auth.presentation.components.PasswordRequirement
import tech.techouse.kaibuild.auth.presentation.components.PasswordRequirementsChecklist
import tech.techouse.kaibuild.auth.presentation.login.CollectTextChanges
import tech.techouse.kaibuild.auth.presentation.passwordreset.adaptutil.PasswordScaffold
import tech.techouse.kaibuild.auth.presentation.passwordreset.contracts.ResetPasswordEffect
import tech.techouse.kaibuild.auth.presentation.passwordreset.contracts.ResetPasswordIntent
import tech.techouse.kaibuild.auth.presentation.passwordreset.contracts.ResetPasswordState
import tech.techouse.kaibuild.designsystem.components.button.PrimaryButton
import tech.techouse.kaibuild.designsystem.components.text.BodyText
import tech.techouse.kaibuild.designsystem.components.textfield.PasswordField
import tech.techouse.kaibuild.designsystem.components.toolbar.AppLogo
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun ResetPasswordRoute(
    onPasswordUpdated: () -> Unit,
    viewModel: ResetPasswordViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onUpdated by rememberUpdatedState(onPasswordUpdated)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ResetPasswordEffect.PasswordUpdated -> onUpdated()
            }
        }
    }
    CompositionLocalProvider(
        LocalAutofillHighlightBrush provides SolidColor(
            KaiBuildTheme.colors.status.info.main.copy(alpha = 0.12f),
        ),
    ) {
        ResetPasswordScreen(state, viewModel::onIntent)
    }
}

@Composable
fun ResetPasswordScreen(
    state: ResetPasswordState,
    onIntent: (ResetPasswordIntent) -> Unit,
) {
    val spacing = KaiBuildTheme.spacing
    val passwordState = remember { TextFieldState(state.password) }
    val confirmState = remember { TextFieldState(state.confirmPassword) }
    val passwordFocus = remember { FocusRequester() }
    val confirmFocus = remember { FocusRequester() }

    passwordState.CollectTextChanges { onIntent(ResetPasswordIntent.PasswordChanged(it)) }
    confirmState.CollectTextChanges { onIntent(ResetPasswordIntent.ConfirmPasswordChanged(it)) }

    PasswordScaffold(
        brand = { AppLogo() },
        header = { ResetHeader() },
        footer = {
            PrimaryButton(
                text = stringResource(R.string.update_password),
                onClick = { onIntent(ResetPasswordIntent.Submit) },
                enabled = state.canSubmit,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) { spec ->
        Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
            PasswordField(
                state = passwordState,
                label = stringResource(R.string.new_password),
                placeholder = stringResource(R.string.password_hint),
                errorText = null,
                isValid = false,
                enabled = !state.isLoading,
                focusRequester = passwordFocus,
                onImeAction = { confirmFocus.requestFocus() },
            )
            PasswordField(
                state = confirmState,
                label = stringResource(R.string.confirm_password),
                placeholder = stringResource(R.string.confirm_password_hint),
                errorText = null,
                isValid = state.passwordsMatch,
                enabled = !state.isLoading,
                focusRequester = confirmFocus,
                onImeAction = { onIntent(ResetPasswordIntent.Submit) },
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
            ) {
                PasswordRequirementsChecklist(
                    requirements = listOf(
                        PasswordRequirement(
                            stringResource(R.string.req_length),
                            state.hasMinLength
                        ),
                        PasswordRequirement(stringResource(R.string.req_number), state.hasNumber),
                        PasswordRequirement(stringResource(R.string.req_upper), state.hasUppercase),
                        PasswordRequirement(stringResource(R.string.req_symbol), state.hasSymbol),
                        PasswordRequirement(stringResource(R.string.req_lower), state.hasLowercase),
                        PasswordRequirement(
                            stringResource(R.string.req_match),
                            state.passwordsMatch
                        ),
                    ),
                    modifier = Modifier.padding(spacing.medium),
                    minItemWidth = 130.dp,
                    maxColumns = spec.checklistColumns,
                )
            }
        }
    }
}

@Composable
private fun ResetHeader() {
    val brandColor = KaiBuildTheme.colors.action.primary
    val prefix = stringResource(R.string.welcome_to)

    Column(verticalArrangement = Arrangement.spacedBy(KaiBuildTheme.spacing.extraSmall)) {
        Text(
            text = buildAnnotatedString {
                append("$prefix ")
                withStyle(SpanStyle(color = brandColor)) { append("KAIDOC") }
            },
            style = KaiBuildTheme.typography.titleLarge,
            color = KaiBuildTheme.colors.text.heading,
        )
        BodyText(stringResource(R.string.password_reset_description))
    }
}

@Preview(
    name = "Reset Password",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
)
@Composable
private fun ResetPasswordScreenPreview() {
    KaiBuildTheme {
        ResetPasswordScreen(
            state = ResetPasswordState(
                password = "",
                confirmPassword = "",
                isLoading = false,
            ),
            onIntent = {},
        )
    }
}