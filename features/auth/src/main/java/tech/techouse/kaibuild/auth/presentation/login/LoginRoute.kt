package tech.techouse.kaibuild.auth.presentation.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.auth.presentation.components.OrganizationManagedNote
import tech.techouse.kaibuild.auth.presentation.login.adaptutils.LoginScaffold
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginEffect
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginIntent
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginPhase
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginState
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter
import tech.techouse.kaibuild.core.presentation.error.asString
import tech.techouse.kaibuild.core.presentation.utils.adaptive.KaiBuildAdaptivePreviews
import tech.techouse.kaibuild.designsystem.components.adaptive.LocalKaiLayout
import tech.techouse.kaibuild.designsystem.components.adaptive.pick
import tech.techouse.kaibuild.designsystem.components.animation.AnimatedPresence
import tech.techouse.kaibuild.designsystem.components.animation.StateContent
import tech.techouse.kaibuild.designsystem.components.animation.screenEntrance
import tech.techouse.kaibuild.designsystem.components.button.ActivationStyle
import tech.techouse.kaibuild.designsystem.components.button.ButtonContentTransition
import tech.techouse.kaibuild.designsystem.components.button.KaiButtonMotionDefaults
import tech.techouse.kaibuild.designsystem.components.button.PrimaryButton
import tech.techouse.kaibuild.designsystem.components.button.activationEffect
import tech.techouse.kaibuild.designsystem.components.spinner.KaiSpinner
import tech.techouse.kaibuild.designsystem.components.statusbanner.StatusBanner
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusEmphasis
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusSurface
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusType
import tech.techouse.kaibuild.designsystem.components.text.BodyText
import tech.techouse.kaibuild.designsystem.components.text.TitleText
import tech.techouse.kaibuild.designsystem.components.textfield.EmailField
import tech.techouse.kaibuild.designsystem.components.textfield.PasswordField
import tech.techouse.kaibuild.designsystem.components.toolbar.AppLogo
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LoginRoute(
    viewModel: LoginViewModel = koinViewModel(),
    toForgotPasswordScreen: () -> Unit,
    toOTPRoute: (userId: String, email: String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { event ->
            when (event) {
                is LoginEffect.NavigateToOtp -> {
                    toOTPRoute(
                        event.userId,
                        event.email,
                    )
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalAutofillHighlightBrush provides SolidColor(
            KaiBuildTheme.colors.status.info.main.copy(alpha = 0.12f),
        ),
    ) {
        LoginScreen(
            state = state,
            onAction = viewModel::onIntent,
            onForgotPassword = toForgotPasswordScreen,
            onContactSupport = {},
        )
    }
}

private val FooterMotion = KaiButtonMotionDefaults.standard().copy(
    text = ButtonContentTransition.SlideUp,
    icon = ButtonContentTransition.Fade,
)

@Composable
fun LoginScreen(
    state: LoginState,
    onAction: (LoginIntent) -> Unit,
    onForgotPassword: () -> Unit,
    onContactSupport: () -> Unit,
) {
    val emailState = rememberTextFieldState(state.email)
    val passwordState = rememberTextFieldState(state.password)
    val passwordFocus = remember { FocusRequester() }

    val layout = LocalKaiLayout.current
    val spacing = KaiBuildTheme.spacing

    val phase = state.phase

    emailState.CollectTextChanges {
        onAction(LoginIntent.EmailChanged(it))
    }

    passwordState.CollectTextChanges {
        onAction(LoginIntent.PasswordChanged(it))
    }

    BackHandler(enabled = phase == LoginPhase.SendFailed) {
        onAction(LoginIntent.ErrorTryAgain)
    }

    LoginScaffold(
        centerContent = phase != LoginPhase.Form,
        brand = {
            AppLogo()
        },
        header = {
            StateContent(
                phase,
                "loginHeader",
                Modifier.screenEntrance(1),
            ) { currentPhase ->
                when (currentPhase) {
                    LoginPhase.Form -> Column {
                        TitleText(
                            stringResource(R.string.welcome),
                        )

                        BodyText(
                            stringResource(
                                R.string.organization_account_description,
                            ),
                        )
                    }

                    LoginPhase.Sending -> Unit

                    LoginPhase.SendFailed -> Column {
                        TitleText(
                            stringResource(
                                R.string.verification_code_send_failed,
                            ),
                        )

                        BodyText(
                            stringResource(
                                R.string.connection_error_message,
                            ),
                        )
                    }
                }
            }
        },
        footer = {
            LoginFooter(
                phase = phase,
                state = state,
                onSubmit = {
                    onAction(LoginIntent.Submit)
                },
                retry = {
                    onAction(LoginIntent.ErrorTryAgain)
                },
                onContactSupport = onContactSupport,
            )
        },
    ) {
        StateContent(
            phase,
            "loginContent",
            Modifier.screenEntrance(2),
        ) { currentPhase ->
            when (currentPhase) {
                LoginPhase.Form -> Column {
                    Spacer(
                        Modifier.height(
                            layout.pick(
                                compact = spacing.medium,
                                regular = spacing.large,
                                spacious = spacing.large,
                            ),
                        ),
                    )

                    EmailField(
                        state = emailState,
                        label = stringResource(R.string.work_email),
                        placeholder = stringResource(R.string.email_hint),
                        errorText = state.emailError?.asString(),
                        isValid = state.isEmailValid,
                        enabled = !state.isLoading,
                        onNext = {
                            passwordFocus.requestFocus()
                        },
                    )

                    Spacer(
                        Modifier.height(
                            layout.pick(
                                compact = spacing.medium,
                                regular = spacing.medium,
                                spacious = spacing.large,
                            ),
                        ),
                    )

                    PasswordField(
                        state = passwordState,
                        label = stringResource(R.string.password),
                        placeholder = stringResource(R.string.password_hint),
                        errorText = state.passwordError?.asString(),
                        isValid = state.isPasswordValid,
                        enabled = !state.isLoading,
                        focusRequester = passwordFocus,
                        onImeAction = {
                            onAction(LoginIntent.Submit)
                        },
                    )

                    Spacer(
                        Modifier.height(spacing.medium),
                    )

                    BodyText(
                        text = stringResource(R.string.forgot_password),
                        modifier = Modifier
                            .clickable(onClick = onForgotPassword)
                            .align(Alignment.End),
                        color = KaiBuildTheme.colors.action.primary,
                    )

                    FormError(state.error)
                }

                LoginPhase.Sending -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center

                    ) {
                        SendingCode(
                            email = state.email,
                        )
                    }
                }

                LoginPhase.SendFailed -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        StatusBanner(

                            text = stringResource(
                                R.string.connection_retry_message,
                            ),
                            type = StatusType.Error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SendingCode(email: String) {
    val spacing = KaiBuildTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.huge)
            .semantics { liveRegion = LiveRegionMode.Polite }, // announced by TalkBack
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.large),
    ) {
        KaiSpinner()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            TitleText(
                stringResource(R.string.sending_verification_code),
                textAlign = TextAlign.Center
            )
            BodyText(
                text = stringResource(R.string.verification_code_sending_to, email),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LoginFooter(
    phase: LoginPhase,
    state: LoginState,
    onSubmit: () -> Unit,
    retry: () -> Unit,
    onContactSupport: () -> Unit,
) {
    val failed = phase == LoginPhase.SendFailed

    var isNavigationPending by remember {
        mutableStateOf(false)
    }

    var retryCoolingDown by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(retryCoolingDown) {
        if (retryCoolingDown) {
            delay(3_500L.milliseconds)
            retryCoolingDown = false
        }
    }
    val buttonEnabled = when (phase) {
        LoginPhase.Form ->
            state.areAllValid &&
                    !state.isLoading &&
                    !isNavigationPending

        LoginPhase.Sending -> false

        LoginPhase.SendFailed ->
            !retryCoolingDown &&
                    !state.isLoading &&
                    !isNavigationPending
    }

    PrimaryButton(
        text = stringResource(
            if (failed) R.string.try_again else R.string.sign_in,
        ),
        onClick = {
            if (failed) {
                if (!retryCoolingDown) {
                    retryCoolingDown = true
                    retry()
                }
            } else {
                isNavigationPending = true
                onSubmit()
            }
        },
        enabled = buttonEnabled,
        modifier = Modifier
            .fillMaxWidth()
            .activationEffect(buttonEnabled, ActivationStyle.Pulse),
        leadingIcon = if (failed) Icons.Rounded.Refresh else null,
        trailingIcon = if (failed) {
            null
        } else {
            Icons.AutoMirrored.Rounded.ArrowForward
        },
        motion = FooterMotion,
    )
    Spacer(Modifier.height(KaiBuildTheme.spacing.small))

    // Keyed on "failed" so Form and Sending share the note and it doesn't blink between them
    StateContent(failed, "loginFooterNote") { isFailed ->
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (isFailed) {
                TextButton(
                    onClick = onContactSupport,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = KaiBuildTheme.colors.text.body,
                    ),
                ) {
                    Icon(
                        Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(KaiBuildTheme.spacing.extraSmall))
                    Text(stringResource(R.string.contact_support))
                }
            } else {
                OrganizationManagedNote()
            }
        }
    }
}

@Composable
private fun FormError(error: ErrorMessageUiPresenter?) {
    AnimatedPresence(error) { shown ->
        StatusSurface(
            type = StatusType.Error,
            emphasis = StatusEmphasis.Strong,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = KaiBuildTheme.spacing.medium),
        ) {
            shown.message.forEach { message ->
                Text(message.asString(), style = KaiBuildTheme.typography.bodyMedium)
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
        LoginScreen(
            state = LoginState(),
            onAction = {},
            onForgotPassword = {},
            onContactSupport = {},
        )
    }
}




