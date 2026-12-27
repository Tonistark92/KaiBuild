package tech.techouse.kaibuild.designsystem.components.textfield

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.then
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import kotlin.math.PI
import kotlin.math.sin

private enum class FieldStatus { Idle, Valid, Error }

@Composable
fun KaiTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    isValid: Boolean = false,
    enabled: Boolean = true,
    maxLength: Int? = null,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onImeAction: () -> Unit = {},
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    textObfuscationMode: TextObfuscationMode? = null, // non-null = secure (password) field
    focusRequester: FocusRequester? = null,
    autofillType: ContentType? = null,
) {
    val colors = KaiBuildTheme.colors
    val typography = KaiBuildTheme.typography
    val spacing = KaiBuildTheme.spacing

    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    val status = when {
        errorText != null -> FieldStatus.Error
        isValid -> FieldStatus.Valid
        else -> FieldStatus.Idle
    }

    // One animated color drives the border for every state
    val borderColor by animateColorAsState(
        targetValue = when {
            status == FieldStatus.Error -> colors.status.error.main
            status == FieldStatus.Valid -> colors.status.success.main
            focused -> colors.border.focus
            else -> colors.border.unFocus
        },
        animationSpec = tween(KaiBuildMotion.Medium),
        label = "fieldBorder",
    )

    val iconTint by animateColorAsState(
        targetValue = when {
            status == FieldStatus.Error -> colors.status.error.main
            status == FieldStatus.Valid -> colors.status.success.main
            focused -> colors.icon.active
            else -> colors.icon.muted
        },
        animationSpec = tween(KaiBuildMotion.Short),
        label = "fieldIcon",
    )

    // Shake when an error appears
    val shake = remember { Animatable(0f) }
    LaunchedEffect(errorText) {
        if (errorText != null) {
            shake.snapTo(0f)
            shake.animateTo(1f, tween(380, easing = LinearEasing))
        }
    }

    // "Healed" halo: one expanding ring each time the field becomes valid
    val halo = remember { Animatable(0f) }
    val showValid = status == FieldStatus.Valid
    LaunchedEffect(showValid) {
        halo.snapTo(0f)
        if (showValid) halo.animateTo(1f,
            tween(700, easing = FastOutSlowInEasing))
    }
    val haloColor = colors.status.success.main
    val corner = spacing.small

    val effectiveInput = remember(maxLength, inputTransformation) {
        val length = maxLength?.let { InputTransformation.maxLengthReject(it) }
        when {
            length == null -> inputTransformation
            inputTransformation == null -> length
            else -> length.then(inputTransformation)
        }
    }

    // Keep the field and its error above the keyboard
    val bringIntoView = remember { BringIntoViewRequester() }
    val imeVisible = WindowInsets.isImeVisible
    LaunchedEffect(focused, imeVisible) {
        if (focused && imeVisible) bringIntoView.bringIntoView()
    }

    // Shared slots
    val fieldModifier = Modifier
        .fillMaxWidth()
        .graphicsLayer {
            translationX = sin(shake.value * 3f * PI.toFloat()) *
                    (1f - shake.value) * 10.dp.toPx()
        }
        .drawBehind {
            val p = halo.value
            if (p > 0f && p < 1f) {
                val spread = 8.dp.toPx() * p
                drawRoundRect(
                    color = haloColor.copy(alpha = 0.35f * (1f - p)),
                    topLeft = Offset(-spread, -spread),
                    size = Size(
                        size.width + spread * 2,
                        size.height + spread * 2,
                    ),
                    cornerRadius = CornerRadius(corner.toPx() + spread),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }
        .then(
            if (focusRequester != null) {
                Modifier.focusRequester(focusRequester)
            } else {
                Modifier
            }
        )
        .semantics {
            if (errorText != null) error(errorText)
            autofillType?.let { contentType = it }
        }

    val placeholderSlot: (@Composable () -> Unit)? =
        placeholder?.let { { Text(it, style = typography.bodyLarge) } }

    val leadingSlot: (@Composable () -> Unit)? = leadingIcon?.let {
        { Icon(it, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp)) }
    }

    // Callers can supply their own trailing content (the password toggle).
    // Otherwise a check pops in when valid. The slot is always composed, so
    // nothing jumps when the check appears.
    val trailingSlot: @Composable () -> Unit = trailingContent ?: {
        AnimatedVisibility(
            visible = showValid,
            enter = fadeIn(tween(KaiBuildMotion.Short)) + scaleIn(
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                initialScale = 0.4f,
            ),
            exit = fadeOut(tween(KaiBuildMotion.Quick)) + scaleOut(targetScale = 0.6f),
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = colors.status.success.main,
                modifier = Modifier.size(22.dp),
            )
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.text.primary,
        unfocusedTextColor = colors.text.primary,
        errorTextColor = colors.text.primary,
        disabledTextColor = colors.text.disabled,

        focusedContainerColor = colors.textField.container,
        unfocusedContainerColor = colors.textField.container,
        errorContainerColor = colors.textField.container,
        disabledContainerColor = colors.textField.disabledContainer,

        focusedBorderColor = borderColor,
        unfocusedBorderColor = borderColor,
        errorBorderColor = borderColor,
        disabledBorderColor = colors.border.subtle,

        focusedPlaceholderColor = colors.text.placeholder,
        unfocusedPlaceholderColor = colors.text.placeholder,
        errorPlaceholderColor = colors.text.placeholder,
        disabledPlaceholderColor = colors.text.disabled,

        cursorColor = colors.border.focus,
        errorCursorColor = colors.status.error.main,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoView),
    ) {
        Text(text = label, style = typography.titleSmall, color = colors.text.body)
        Spacer(Modifier.height(spacing.extraSmall))

        if (textObfuscationMode == null) {
            OutlinedTextField(
                state = state,
                modifier = fieldModifier,
                enabled = enabled,
                isError = status == FieldStatus.Error,
                textStyle = typography.bodyLarge,
                placeholder = placeholderSlot,
                leadingIcon = leadingSlot,
                trailingIcon = trailingSlot,
                inputTransformation = effectiveInput,
                outputTransformation = outputTransformation,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = { onImeAction() },
                lineLimits = TextFieldLineLimits.SingleLine,
                interactionSource = interaction,
                shape = RoundedCornerShape(corner),
                colors = fieldColors,
            )
        } else {
            OutlinedSecureTextField(
                state = state,
                modifier = fieldModifier,
                enabled = enabled,
                isError = status == FieldStatus.Error,
                textStyle = typography.bodyLarge,
                placeholder = placeholderSlot,
                leadingIcon = leadingSlot,
                trailingIcon = trailingSlot,
                inputTransformation = effectiveInput,
                textObfuscationMode = textObfuscationMode,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = { onImeAction() },
                interactionSource = interaction,
                shape = RoundedCornerShape(corner),
                colors = fieldColors,
            )
        }

        FieldErrorMessage(errorText)
    }
}

@Composable
private fun FieldErrorMessage(errorText: String?) {
    val colors = KaiBuildTheme.colors
    val spacing = KaiBuildTheme.spacing

    // Keep the last message so the text stays visible while the space collapses
    var lastMessage by remember { mutableStateOf(errorText) }
    if (errorText != null) lastMessage = errorText

    AnimatedVisibility(
        visible = errorText != null,
        enter = fadeIn(tween(KaiBuildMotion.Medium)) +
                expandVertically(tween(KaiBuildMotion.Medium, easing = KaiBuildMotion.Emphasized)) +
                slideInVertically(tween(KaiBuildMotion.Medium)) { -it / 2 },
        exit = fadeOut(tween(KaiBuildMotion.Short)) +
                shrinkVertically(tween(KaiBuildMotion.Short)),
    ) {
        Row(
            modifier = Modifier
                .padding(top = spacing.extraSmall, start = spacing.small)
                .semantics { liveRegion = LiveRegionMode.Polite }, // TalkBack announces it
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = colors.status.error.main,
                modifier = Modifier.size(16.dp),
            )
            // If the message text changes while visible, it cross-fades
            Crossfade(
                targetState = lastMessage,
                animationSpec = tween(KaiBuildMotion.Short),
                label = "fieldErrorText",
            ) { message ->
                Text(
                    text = message.orEmpty(),
                    style = KaiBuildTheme.typography.bodySmall,
                    color = colors.status.error.main,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun KaiTextFieldPreview() {
    KaiBuildTheme {
        Column(Modifier.padding(16.dp)) {
            KaiTextField(
                state = androidx.compose.foundation.text.input.rememberTextFieldState(
                    initialText = "soloman@example.com",
                ),
                label = "Email address",
                placeholder = "Enter your email",
                keyboardOptions = KeyboardOptions.Default,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun KaiTextFieldErrorPreview() {
    KaiBuildTheme {
        Column(Modifier.padding(16.dp)) {
            KaiTextField(
                state = androidx.compose.foundation.text.input.rememberTextFieldState(
                    initialText = "invalid-email",
                ),
                label = "Email address",
                placeholder = "Enter your email",
                errorText = "Please enter a valid email address.",
            )
        }
    }
}
