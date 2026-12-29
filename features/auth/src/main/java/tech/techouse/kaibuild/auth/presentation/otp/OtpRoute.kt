package tech.techouse.kaibuild.auth.presentation.otp


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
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
import tech.techouse.kaibuild.core.presentation.error.asString
import tech.techouse.kaibuild.designsystem.components.button.ActivationStyle
import tech.techouse.kaibuild.designsystem.components.button.activationEffect
import tech.techouse.kaibuild.designsystem.components.adaptive.ProvideKaiLayout
import tech.techouse.kaibuild.designsystem.components.animation.OtpCountdown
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
                is OtpEffect.VerificationSucceeded -> {
                    onSucceeded()
                }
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
    val buttonAlpha by animateFloatAsState(if (state.isVerified) 0f else 1f, label = "buttonAlpha")
    OtpScaffold(
        modifier = modifier,
        brand = { AppLogo() },

        header = {
            TitleText(stringResource(R.string.check_your_email))
            BodyText(
                text = stringResource(R.string.verification_code_description, state.email),
                overflow = TextOverflow.StartEllipsis,
            )
        },

        content = {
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
                        onIntent(OtpIntent.Verify)
                    },
                )

                val countdownState = remember { MutableTransitionState(false) }
                countdownState.targetState = state.remainingExpirySeconds > 0 &&
                        !state.isLocked &&
                        state.feedback != OtpFeedback.Success

                AnimatedVisibility(
                    visibleState = countdownState,
                    enter = fadeIn(tween(350, delayMillis = 150)) +
                            expandVertically(tween(350, delayMillis = 150)) +
                            scaleIn(tween(350, delayMillis = 150), initialScale = 0.85f),
                    exit = fadeOut(tween(200)) +
                            scaleOut(tween(200), targetScale = 0.85f) +
                            shrinkVertically(tween(300, delayMillis = 150)),
                ) {
                    OtpCountdown(
                        remainingSeconds = state.remainingExpirySeconds,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            OtpNoticeSurface(state)

            AnimatedVisibility(
                visible = !state.isVerified,
                exit = fadeOut(tween(200)) + shrinkVertically(tween(300, delayMillis = 150)),
            ) {
                ResendOtpRow(state = state, onResend = { onIntent(OtpIntent.Resend) })
            }
        },

        footer = {
            PrimaryButton(
                text = stringResource(
                    if (state.isLoading) R.string.verifying else R.string.verify
                ),
                onClick = { onIntent(OtpIntent.Verify) },
                enabled = state.canVerify,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = buttonAlpha }
                    .activationEffect(state.canVerify, ActivationStyle.Pulse),
            )
        },
    )
}

@Composable
private fun OtpNoticeSurface(state: OtpState) {
    AnimatedContent(
        targetState = state,
        modifier = Modifier.fillMaxWidth(),
        // The countdown changes state every second; only feedback changes animate
        contentKey = { it.feedback },
        transitionSpec = {
            (fadeIn(tween(220, delayMillis = 90)) +
                    slideInVertically(tween(300)) { it / 3 }) togetherWith
                    fadeOut(tween(90)) using SizeTransform(clip = false)
        },
        label = "OtpNotice",
    ) { target ->
        OtpNotice(target)
    }
}

@Composable
private fun OtpNotice(state: OtpState) {
    val message = state.feedbackMessage?.asString()
        ?: when (state.feedback) {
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

    StatusSurface(type = type, modifier = Modifier.fillMaxWidth()) {
        Text(text = message, style = KaiBuildTheme.typography.bodySmall)
    }
}

private enum class ResendMode { Waiting, Ready, Sending }

/** "Didn't get it?" on the start side, the resend action or its countdown on the end side. */
@Composable
private fun ResendOtpRow(
    state: OtpState,
    onResend: () -> Unit,
) {
    val mode = when {
        state.isResending -> ResendMode.Sending
        state.canResend -> ResendMode.Ready
        else -> ResendMode.Waiting
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp), // no height jump between states
        horizontalArrangement = Arrangement.spacedBy(KaiBuildTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.didnt_receive_code),
            modifier = Modifier.weight(1f), // takes the free space, pushing the action to the end
            style = KaiBuildTheme.typography.labelLarge,
            color = KaiBuildTheme.colors.text.heading,
        )

        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                (slideInVertically { it } + fadeIn() + scaleIn(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    initialScale = 0.7f,
                )) togetherWith (slideOutVertically { -it } + fadeOut()) using
                        SizeTransform(clip = false)
            },
            contentAlignment = Alignment.CenterEnd,
            label = "resendMode",
        ) { current ->
            when (current) {
                ResendMode.Ready -> ResendAction(
                    text = stringResource(R.string.send_code),
                    modifier = Modifier
                        .clip(RoundedCornerShape(KaiBuildTheme.radius.extraSmall))
                        .clickable(role = Role.Button, onClick = onResend)
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = KaiBuildTheme.spacing.small),
                )

                ResendMode.Sending -> Row(
                    modifier = Modifier.padding(end = KaiBuildTheme.spacing.small),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(KaiBuildTheme.spacing.small),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                    )
                    BodyText(text = stringResource(R.string.sending_code))
                }

                ResendMode.Waiting -> ResendCountdown(
                    seconds = state.remainingResendSeconds,
                    modifier = Modifier.padding(end = KaiBuildTheme.spacing.small),
                )
            }
        }
    }
}

@Composable
private fun ResendCountdown(
    seconds: Int,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val full = pluralStringResource(R.plurals.resend_in_seconds, seconds, seconds)
    val number = String.format(locale, "%d", seconds) // matches localized digits
    val start = full.indexOf(number)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.swap_ic),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = KaiBuildTheme.colors.text.body,
        )
        Spacer(Modifier.size(KaiBuildTheme.spacing.extraSmall))

        if (start < 0) {
            // Some plural forms have no number in them (common in Arabic)
            BodyText(text = full)
        } else {
            BodyText(text = full.substring(0, start))

            AnimatedContent(
                targetState = number,
                transitionSpec = {
                    (slideInVertically { it } + fadeIn()) togetherWith
                            (slideOutVertically { -it } + fadeOut())
                },
                label = "resendSeconds",
            ) { value ->
                BodyText(text = value)
            }

            BodyText(text = full.substring(start + number.length))
        }
    }
}

@Composable
private fun ResendAction(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KaiBuildTheme.spacing.extraSmall),
    ) {
        Icon(
            painter = painterResource(R.drawable.swap_ic),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = KaiBuildTheme.colors.text.body,
        )
        BodyText(text = text)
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
//    feedbackMessage = "Incorrect code. 2 attempts left before entry is locked.",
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