package tech.techouse.kaibuild.designsystem.components.otp

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import kotlin.time.Duration.Companion.milliseconds

enum class OtpUiStatus { Idle, Error, Success }

@Composable
fun OtpField(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    status: OtpUiStatus = OtpUiStatus.Idle,
    locked: Boolean = false,
    autoFocus: Boolean = true,
    showKeyboard: Boolean = true,
    onComplete: (String) -> Unit = {},
) {
    val focusRequester = remember { FocusRequester() }
    var hasFocus by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val shakeX = remember { Animatable(0f) }
    val amp = with(LocalDensity.current) { 10.dp.toPx() }

    val enabled = !locked && status == OtpUiStatus.Idle

    val textFieldState = rememberTextFieldState(
        initialText = code,
    )

// Keep the internal state synchronized with the external value.
    LaunchedEffect(code) {
        if (textFieldState.text.toString() != code) {
            textFieldState.setTextAndPlaceCursorAtEnd(code)
        }
    }

// Report changes to the external state holder.
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .distinctUntilChanged()
            .drop(1)
            .collect { newCode ->
                onCodeChange(newCode)

                if (newCode.length == length) {
                    onComplete(newCode)
                }
            }
    }

    if (autoFocus && showKeyboard && enabled) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    // Shake + haptic when the status becomes Error
    LaunchedEffect(status) {
        when (status) {
            OtpUiStatus.Error -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                shakeX.animateTo(
                    0f,
                    keyframes {
                        durationMillis = 420
                        (-amp) at 60
                        amp at 120
                        (-amp * .7f) at 180
                        (amp * .7f) at 240
                        (-amp * .4f) at 300
                        (amp * .4f) at 360
                        0f at 420
                    },
                )
            }

            OtpUiStatus.Success -> {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }

            else -> { Unit }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr,
    ) {
        BasicTextField(
            state = textFieldState,
            modifier = modifier
                .focusRequester(focusRequester)
                .onFocusChanged {
                    hasFocus = it.isFocused
                },
            enabled = enabled,
            readOnly = !enabled,
            inputTransformation =  {
                val currentText = asCharSequence()
                val filteredText = currentText
                    .filter(Char::isDigit)
                    .take(length)

                if (filteredText.toString() != currentText.toString()) {
                    replace(
                        start = 0,
                        end = currentText.length,
                        text = filteredText,
                    )
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
            ),
            textStyle = TextStyle(
                color = Color.Transparent,
            ),
            cursorBrush = SolidColor(Color.Transparent),
            decorator = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Required for BasicTextField input and focus handling.
                    innerTextField()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                translationX = shakeX.value
                            },
                        horizontalArrangement = Arrangement.spacedBy(
                            8.dp,
                            Alignment.CenterHorizontally,
                        ),
                    ) {
                        repeat(length) { index ->
                            OtpBox(
                                index = index,
                                char = textFieldState.text.getOrNull(index),
                                isActive = hasFocus &&
                                        status == OtpUiStatus.Idle &&
                                        index == textFieldState.text.length
                                    .coerceAtMost(length - 1),
                                status = status,
                            )
                        }
                    }
                }
            },
        )
    }}

@Composable
private fun OtpBox(
    index: Int,
    char: Char?,
    isActive: Boolean,
    status: OtpUiStatus,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(KaiBuildTheme.radius.extraSmall)

    val lift = remember { Animatable(0f) } // success wave
    val pop = remember { Animatable(1f) } // digit pop-in
    val appear = remember { Animatable(0f) } // entrance
    val liftPx = with(LocalDensity.current) { 8.dp.toPx() }

    // 4. Staggered entrance: each box starts 50 ms after the previous one
    LaunchedEffect(Unit) {
         delay((index * 50L).milliseconds)
        appear.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
    }

    // 1. Digit pop-in: runs every time the digit in this box changes
    LaunchedEffect(char) {
        if (char != null) {
            pop.snapTo(0.6f)
            pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
        }
    }

    // Success wave (unchanged)
    LaunchedEffect(status) {
        if (status == OtpUiStatus.Success) {
            delay((index * 70L).milliseconds)
            lift.animateTo(-liftPx, tween(140, easing = FastOutSlowInEasing))
            lift.animateTo(0f, spring(Spring.DampingRatioMediumBouncy))
        }
    }

    val colors = KaiBuildTheme.colors
    val error = colors.status.error
    val success = colors.status.success

    val targetBorder = when {
        status == OtpUiStatus.Error -> error.main              // #B42318
        status == OtpUiStatus.Success -> success.main          // #147D4D
        isActive -> colors.border.focus
        char != null -> colors.border.focus.copy(alpha = 0.6f)
        else -> colors.border.unFocus                          // #D5E0E7
    }
    val borderColor by animateColorAsState(targetBorder, tween(200), label = "otpBorder")

    val targetContainer = when {
        status == OtpUiStatus.Error -> error.container   // #FECACA
        status == OtpUiStatus.Success -> success.container
        char != null -> colors.background.surface
        else -> colors.textField.container
    }
    val container by animateColorAsState(targetContainer, tween(200), label = "otpContainer")

    val textColor = when (status) {
        OtpUiStatus.Error -> error.main                        // #B42318, your "code color"
        OtpUiStatus.Success -> success.main
        else -> colors.text.primary
    }

    Box(
        modifier =
            modifier
                .graphicsLayer {
                    alpha = appear.value
                    translationY = lift.value + (1f - appear.value) * 24.dp.toPx()
                }.size(width = 50.dp, height = 50.dp)
                .background(container, shape)
                .border(if (isActive) 2.dp else 1.dp, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        when {
            char != null -> {
                Text(
                    text = char.toString(),
                    modifier =
                        Modifier.graphicsLayer {
                            scaleX = pop.value
                            scaleY = pop.value
                        },
                    color = textColor,
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            // 2. Blinking caret in the box waiting for the next digit
            isActive -> {
                BlinkingCaret(color = KaiBuildTheme.colors.action.primary)
            }

            else -> {
                Text(
                    text = "0",
                    color = KaiBuildTheme.colors.text.placeholder, // #6D818F
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun BlinkingCaret(color: Color) {
    val alpha by rememberInfiniteTransition(label = "caret").animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(530), RepeatMode.Reverse),
        label = "caretAlpha",
    )
    Box(
        Modifier
            .size(2.dp, 24.dp)
            .graphicsLayer { this.alpha = alpha }
            .background(color, RoundedCornerShape(1.dp)),
    )
}

@Preview(
    name = "OTP - All States",
    showBackground = true,
    widthDp = 380,
    heightDp = 880,
)
@Composable
private fun OtpFieldAllStatesPreview() {
    KaiBuildTheme {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            OtpPreviewItem(
                title = "Idle - Empty",
                code = "000000",
                status = OtpUiStatus.Idle,
            )

            OtpPreviewItem(
                title = "Idle - Partially Filled",
                code = "123555",
                status = OtpUiStatus.Idle,
            )

            OtpPreviewItem(
                title = "Idle - Completed",
                code = "123456",
                status = OtpUiStatus.Idle,
            )

            OtpPreviewItem(
                title = "Error",
                code = "123456",
                status = OtpUiStatus.Error,
            )

            OtpPreviewItem(
                title = "Success",
                code = "123456",
                status = OtpUiStatus.Success,
            )
        }
    }
}

@Composable
private fun OtpPreviewItem(
    title: String,
    code: String,
    status: OtpUiStatus,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
        )

        OtpField(
            code = code,
            onCodeChange = {},
            autoFocus = false,
            showKeyboard = false,
            locked = true,
            status = status,
        )
    }
}