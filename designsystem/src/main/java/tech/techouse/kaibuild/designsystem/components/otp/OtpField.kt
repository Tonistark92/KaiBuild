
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import kotlin.time.Duration.Companion.milliseconds

enum class OtpUiStatus {
    Idle,
    Error,
    Success,
}

// Design size of a cell and the gap between cells.
// When the row does not fit, BOTH are scaled down by the same factor.
private val OtpBoxSize = 50.dp
private val OtpBoxGap = 8.dp

/**
 * Bookkeeping for the two-way sync between the text field and external state.
 *
 * pendingEchoes: Values reported that the ViewModel has not echoed back yet.
 * lastApplied: Value written INTO the field from outside.
 */
private class OtpSyncState {
    val pendingEchoes = ArrayDeque<String>()
    var lastApplied: String? = null
}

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

    var hasFocus by remember {
        mutableStateOf(false)
    }

    val haptic = LocalHapticFeedback.current
    val shakeX = remember { Animatable(0f) }

    val amp = with(LocalDensity.current) {
        10.dp.toPx()
    }

    // Error stays editable so the user can correct the code.
    // locked covers loading, expired and too-many-attempts.
    val enabled = !locked && status != OtpUiStatus.Success

    val textFieldState = rememberTextFieldState(
        initialText = code
    )

    // Always use the latest callbacks inside long-running effects.
    val latestOnCodeChange by rememberUpdatedState(onCodeChange)
    val latestOnComplete by rememberUpdatedState(onComplete)

    val sync = remember { OtpSyncState() }

    val keyboard = LocalSoftwareKeyboardController.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    var pasteCandidate by remember {
        mutableStateOf<String?>(null)
    }

    // Close the popup if the text changes or the field gets locked.
    LaunchedEffect(enabled, textFieldState.text.toString()) {
        pasteCandidate = null
    }

    // External -> field.
    LaunchedEffect(code) {
        val echoIndex = sync.pendingEchoes.indexOf(code)

        if (echoIndex >= 0) {
            // The ViewModel is catching up with something the user
            // already typed. Only acknowledge it.
            repeat(echoIndex + 1) {
                sync.pendingEchoes.removeFirst()
            }
        } else if (textFieldState.text.toString() != code) {
            // A real external change: resend, restored state, etc.
            sync.pendingEchoes.clear()
            sync.lastApplied = code
            textFieldState.setTextAndPlaceCursorAtEnd(code)
        }
    }

    // Field -> external (user input only).
    LaunchedEffect(textFieldState) {
        snapshotFlow {
            textFieldState.text.toString()
        }
            .distinctUntilChanged()
            .drop(1)
            .collect { newCode ->

                // Ignore changes applied from outside.
                val appliedFromOutside = newCode == sync.lastApplied
                sync.lastApplied = null

                if (appliedFromOutside) return@collect

                sync.pendingEchoes.addLast(newCode)

                while (sync.pendingEchoes.size > 16) {
                    sync.pendingEchoes.removeFirst()
                }

                latestOnCodeChange(newCode)

                if (newCode.length == length) {
                    latestOnComplete(newCode)
                }
            }
    }

    // Focus whenever the field becomes usable.
    LaunchedEffect(enabled) {
        if (autoFocus && showKeyboard && enabled) {
            focusRequester.requestFocus()
        }
    }

    // Shake + haptic when the status becomes Error.
    LaunchedEffect(status) {
        when (status) {
            OtpUiStatus.Error -> {
                haptic.performHapticFeedback(
                    HapticFeedbackType.LongPress
                )

                shakeX.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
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
                haptic.performHapticFeedback(
                    HapticFeedbackType.TextHandleMove
                )
            }

            else -> Unit
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr
    ) {
        BoxWithConstraints(
            modifier = modifier
        ) {
            val preferredWidth =
                OtpBoxSize * length + OtpBoxGap * (length - 1)

            val scale = (maxWidth / preferredWidth)
                .coerceAtMost(1f)

            val boxSize = OtpBoxSize * scale
            val gap = OtpBoxGap * scale

            BasicTextField(
                state = textFieldState,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        hasFocus = it.isFocused
                    },
                enabled = enabled,
                readOnly = !enabled,
                inputTransformation = {
                    val currentText = asCharSequence()

                    val filteredText = currentText
                        .filter(Char::isDigit)
                        .take(length)

                    if (filteredText.toString() != currentText.toString()) {
                        placeCursorAtEnd()

                        replace(
                            start = 0,
                            end = currentText.length,
                            text = filteredText,
                        )
                    }
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword
                ),
                textStyle = TextStyle(
                    color = Color.Transparent
                ),
                cursorBrush = SolidColor(Color.Transparent),
                decorator = { innerTextField ->

                    Box(
                        modifier = Modifier.fillMaxWidth()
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
                                gap,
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
                                    size = boxSize,
                                )
                            }
                        }
                    }
                },
            )

            // ---------------------------------------------------------
            // Touch layer and clipboard paste detection.
            // Positioned above BasicTextField, outside its decorator.
            // ---------------------------------------------------------

            Box(
                Modifier
                    .matchParentSize()
                    .pointerInput(enabled, length) {
                        if (!enabled) return@pointerInput

                        fun focusAtEnd() {
                            focusRequester.requestFocus()

                            textFieldState.edit {
                                placeCursorAtEnd()
                            }

                            keyboard?.show()
                        }

                        detectTapGestures(
                            onTap = {
                                pasteCandidate = null
                                focusAtEnd()
                            },
                            onLongPress = {
                                focusAtEnd()

                                scope.launch {
                                    val text = clipboard.getClipEntry()
                                        ?.clipData
                                        ?.takeIf { it.itemCount > 0 }
                                        ?.getItemAt(0)
                                        ?.text
                                        ?.toString()
                                        ?.trim()

                                    pasteCandidate = text?.takeIf { value ->
                                        value.length == length &&
                                                value.all { it in '0'..'9' }
                                    }

                                    if (pasteCandidate != null) {
                                        haptic.performHapticFeedback(
                                            HapticFeedbackType.LongPress
                                        )
                                    }
                                }
                            },
                        )
                    },
            )

            // Clipboard paste popup.
            pasteCandidate?.let { candidate ->
                PastePopup(
                    code = candidate,
                    onPaste = {
                        // Existing snapshotFlow handles ViewModel updates
                        // and onComplete.
                        textFieldState.setTextAndPlaceCursorAtEnd(candidate)
                        pasteCandidate = null
                    },
                    onDismiss = {
                        pasteCandidate = null
                    },
                )
            }
        }
    }
}



@Composable
private fun PastePopup(
    code: String,
    onPaste: () -> Unit,
    onDismiss: () -> Unit,
) {
    val gapPx = with(LocalDensity.current) {
        8.dp.roundToPx()
    }

    val positionProvider = remember(gapPx) {
        object : PopupPositionProvider {

            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ) = IntOffset(
                x = anchorBounds.left +
                        (anchorBounds.width - popupContentSize.width) / 2,
                y = (anchorBounds.top - popupContentSize.height - gapPx)
                    .coerceAtLeast(0),
            )
        }
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismiss,
    ) {
        Surface(
            onClick = onPaste,
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.inverseSurface,
            shadowElevation = 4.dp,
        ) {
            Text(
                text = "Paste $code",
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 10.dp,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.inverseOnSurface,
            )
        }
    }
}

@Composable
private fun OtpBox(
    index: Int,
    char: Char?,
    isActive: Boolean,
    status: OtpUiStatus,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(
        KaiBuildTheme.radius.extraSmall
    )

    val lift = remember { Animatable(0f) }
    val pop = remember { Animatable(1f) }
    val appear = remember { Animatable(0f) }

    val liftPx = with(LocalDensity.current) {
        8.dp.toPx()
    }

    // Staggered entrance.
    LaunchedEffect(Unit) {
        delay((index * 50L).milliseconds)

        appear.animateTo(
            1f,
            tween(300, easing = FastOutSlowInEasing)
        )
    }

    // Digit pop-in.
    LaunchedEffect(char) {
        if (char != null) {
            pop.snapTo(0.6f)

            pop.animateTo(
                1f,
                spring(
                    Spring.DampingRatioMediumBouncy,
                    Spring.StiffnessMedium,
                )
            )
        }
    }

    // Success wave.
    LaunchedEffect(status) {
        if (status == OtpUiStatus.Success) {
            delay((index * 70L).milliseconds)

            lift.animateTo(
                -liftPx,
                tween(140, easing = FastOutSlowInEasing)
            )

            lift.animateTo(
                0f,
                spring(Spring.DampingRatioMediumBouncy)
            )
        }
    }

    val colors = KaiBuildTheme.colors
    val error = colors.status.error
    val success = colors.status.success

    val targetBorder = when {
        status == OtpUiStatus.Error -> error.main
        status == OtpUiStatus.Success -> success.main
        isActive -> colors.border.focus
        char != null -> colors.border.focus.copy(alpha = 0.6f)
        else -> colors.border.unFocus
    }

    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = tween(200),
        label = "otpBorder",
    )

    val targetContainer = when {
        status == OtpUiStatus.Error -> error.container
        status == OtpUiStatus.Success -> success.container
        char != null -> colors.background.surface
        else -> colors.textField.container
    }

    val container by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = tween(200),
        label = "otpContainer",
    )

    val textColor = when (status) {
        OtpUiStatus.Error -> error.main
        OtpUiStatus.Success -> success.main
        else -> colors.text.primary
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = appear.value
                translationY = lift.value +
                        (1f - appear.value) * 24.dp.toPx()
            }
            .size(size)
            .background(container, shape)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = borderColor,
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            char != null -> {
                Text(
                    text = char.toString(),
                    modifier = Modifier.graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                    },
                    color = textColor,
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            isActive -> {
                BlinkingCaret(
                    color = KaiBuildTheme.colors.action.primary,
                    height = size * 0.48f,
                )
            }

            else -> {
                Text(
                    text = "0",
                    color = KaiBuildTheme.colors.text.placeholder,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun BlinkingCaret(
    color: Color,
    height: Dp,
) {
    val alpha by rememberInfiniteTransition(
        label = "caret"
    ).animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            tween(530),
            RepeatMode.Reverse,
        ),
        label = "caretAlpha",
    )

    Box(
        Modifier
            .size(2.dp, height)
            .graphicsLayer {
                this.alpha = alpha
            }
            .background(
                color,
                RoundedCornerShape(1.dp),
            ),
    )
}

// -----------------------------------------------------------------------------
// Previews
// -----------------------------------------------------------------------------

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
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            OtpPreviewItem(
                "Idle - Empty",
                "000000",
                OtpUiStatus.Idle,
            )

            OtpPreviewItem(
                "Idle - Partially Filled",
                "123555",
                OtpUiStatus.Idle,
            )

            OtpPreviewItem(
                "Idle - Completed",
                "123456",
                OtpUiStatus.Idle,
            )

            OtpPreviewItem(
                "Error",
                "123456",
                OtpUiStatus.Error,
            )

            OtpPreviewItem(
                "Success",
                "123456",
                OtpUiStatus.Success,
            )
        }
    }
}

/**
 * 280dp is narrower than the 340dp the cells prefer:
 * all six cells must stay equal and visible.
 */
@Preview(
    name = "OTP - Narrow (280dp)",
    showBackground = true,
    widthDp = 320,
    heightDp = 200,
)
@Composable
private fun OtpFieldNarrowPreview() {
    KaiBuildTheme {
        Column(
            Modifier.padding(16.dp)
        ) {
            OtpPreviewItem(
                title = "Narrow",
                code = "123456",
                status = OtpUiStatus.Idle,
                modifier = Modifier.width(280.dp),
            )
        }
    }
}

@Composable
private fun OtpPreviewItem(
    title: String,
    code: String,
    status: OtpUiStatus,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
        )

        OtpField(
            code = code,
            onCodeChange = {},
            modifier = Modifier.fillMaxWidth(),
            autoFocus = false,
            showKeyboard = false,
            locked = true,
            status = status,
        )
    }
}
