package tech.techouse.kaibuild.auth.presentation.otp


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.auth.presentation.otp.adaptutils.OtpScaffold
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpEffect
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpFeedback
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpIntent
import tech.techouse.kaibuild.auth.presentation.otp.contracts.OtpState
import tech.techouse.kaibuild.designsystem.components.adaptive.ProvideKaiLayout
import tech.techouse.kaibuild.designsystem.components.animation.OtpCountdown
import tech.techouse.kaibuild.designsystem.components.animation.RollingDigit
import tech.techouse.kaibuild.designsystem.components.button.PrimaryButton
import tech.techouse.kaibuild.designsystem.components.otp.OtpField
import tech.techouse.kaibuild.designsystem.components.otp.OtpUiStatus
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusSurface
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusType
import tech.techouse.kaibuild.designsystem.components.text.BodyText
import tech.techouse.kaibuild.designsystem.components.text.TitleText
import tech.techouse.kaibuild.designsystem.components.toolbar.AppLogo
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun OtpRoute(
    userId: String,
    email: String,
    viewModel: OtpViewModel = koinViewModel(),
    toForceResetPassword: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onSucceeded by rememberUpdatedState(toForceResetPassword)

    LaunchedEffect(userId, email) {
        viewModel.onIntent(OtpIntent.Initialize(userId = userId, email = email))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is OtpEffect.VerificationSucceeded -> onSucceeded()
            }
        }
    }

    OtpScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun OtpScreen(
    state: OtpState,
    onIntent: (OtpIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = KaiBuildTheme.spacing

    OtpScaffold(
        modifier = modifier,
        brand = { AppLogo() },

        // Title + description live in `header`, so the split-pane layout can show them
        // next to the logo instead of leaving that pane empty.
        header = {
            TitleText(stringResource(R.string.check_your_email))
            BodyText(
                text = stringResource(R.string.verification_code_description, state.email),
                overflow = TextOverflow.StartEllipsis,
            )
        },

        content = {
            // Field and timer are one visual group; the notice and resend row follow.
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                OtpField(
                    code = state.otpCode,
                    onCodeChange = { onIntent(OtpIntent.OtpChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    length = 6,
                    status = when (state.feedback) {
                        OtpFeedback.Error,
                        OtpFeedback.Locked,
                        OtpFeedback.Expired -> OtpUiStatus.Error

                        OtpFeedback.Success -> OtpUiStatus.Success
                        OtpFeedback.Idle -> OtpUiStatus.Idle
                    },
                    locked = state.isLoading ||
                            state.isResending ||
                            state.isExpired ||
                            state.isLocked,
                    onComplete = {
                        // Deliberately do not auto-submit: the user taps Verify.
                        onIntent(OtpIntent.Verify)
                    },
                )

                OtpCountdown(
                    remainingSeconds = state.remainingExpirySeconds,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            OtpNoticeSurface(state)

            ResendOtpRow(
                state = state,
                onResend = { onIntent(OtpIntent.Resend) },
            )
        },

        footer = {
            PrimaryButton(
                text = if (state.isLoading) "Verifying..." else "Verify",
                onClick = { onIntent(OtpIntent.Verify) },
                enabled = state.canVerify,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
}

/**
 * Idle: the static security notice (design states 1 and 2).
 * Error / success: the feedback message (design states 3 and 4).
 *
 * Needs a new string:
 *   otp_security_notice = "For your security, the code expires in 10 minutes.
 *                          This session can stay signed in for up to 7 days."
 * The separate "N attempts remaining" line is gone: the error message already says it
 * (design state 3), so showing both duplicated the information.
 */
@Composable
private fun OtpNoticeSurface(state: OtpState) {
    val message = state.feedbackMessage ?: when (state.feedback) {
        OtpFeedback.Idle -> stringResource(R.string.verification_code_security_notice)
        else -> return
    }

    val type = when (state.feedback) {
        OtpFeedback.Error,
        OtpFeedback.Locked,
        OtpFeedback.Expired -> StatusType.Error

        OtpFeedback.Success -> StatusType.Success
        OtpFeedback.Idle -> StatusType.Info
    }

    StatusSurface(
        type = type,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            style = KaiBuildTheme.typography.bodySmall,
        )
    }
}


/** "Didn't get it?" on the start side, the resend action or its countdown on the end side. */
@Composable
private fun ResendOtpRow(
    state: OtpState,
    onResend: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Didn't get it?",
            style = KaiBuildTheme.typography.labelLarge,
            color = KaiBuildTheme.colors.text.heading,
        )

        if (state.canResend && !state.isResending) {
            Text(
                text = "Send Code",
                style = KaiBuildTheme.typography.labelLarge,
                color = KaiBuildTheme.colors.text.heading,
                modifier = Modifier
                    .clip(RoundedCornerShape(KaiBuildTheme.radius.extraSmall))
                    .clickable(role = Role.Button, onClick = onResend)
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = KaiBuildTheme.spacing.small),
            )
        } else {
            Text(
                text = if (state.isResending) {
                    "Sending..."
                } else {
                    "Resend in ${state.remainingResendSeconds}s"
                },
                style = KaiBuildTheme.typography.bodySmall,
                color = KaiBuildTheme.colors.text.body,
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Previews
// ProvideKaiLayout fixes the window size the layout spec sees, so each preview is deterministic.
// -----------------------------------------------------------------------------

@Composable
private fun OtpPreview(
    widthDp: Int,
    heightDp: Int,
    state: OtpState,
) {
    KaiBuildTheme {
        ProvideKaiLayout(width = widthDp.dp, height = heightDp.dp) {
            OtpScreen(state = state, onIntent = {})
        }
    }
}

private val PreviewIdleState = OtpState(
    userId = "user-123",
    email = "radwa@example.com",
    otpCode = "47",
    remainingExpirySeconds = 562,
    remainingResendSeconds = 26,
    remainingAttempts = 3,
)

private val PreviewErrorState = OtpState(
    userId = "user-123",
    email = "radwa@example.com",
    otpCode = "475521",
    feedback = OtpFeedback.Error,
    feedbackMessage = "Incorrect code. 2 attempts left before entry is locked.",
    remainingExpirySeconds = 116,
    remainingResendSeconds = 0,
    remainingAttempts = 2,
    canResend = true,
)

@Preview(name = "OTP - Idle", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun OtpIdlePreview() = OtpPreview(393, 852, PreviewIdleState)

@Preview(name = "OTP - Error", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun OtpErrorPreview() = OtpPreview(393, 852, PreviewErrorState)

@Preview(name = "OTP - Small phone", showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun OtpSmallPhonePreview() = OtpPreview(320, 640, PreviewErrorState)

@Preview(name = "OTP - Tablet portrait", showBackground = true, widthDp = 800, heightDp = 1280)
@Composable
private fun OtpTabletPreview() = OtpPreview(800, 1280, PreviewIdleState)

@Preview(name = "OTP - Landscape", showBackground = true, widthDp = 852, heightDp = 393)
@Composable
private fun OtpLandscapePreview() = OtpPreview(852, 393, PreviewIdleState)