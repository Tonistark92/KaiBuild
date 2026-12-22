
package tech.techouse.kaibuild.designsystem.components.button

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

/**
 * Visual configuration for PrimaryButton.
 *
 * Null colors use the corresponding KaiBuildTheme action colors.
 */
data class PrimaryButtonStyle(
    val height: Dp = 52.dp,
    val shape: Shape? = null,
    val containerColor: Color? = null,
    val contentColor: Color? = null,
    val pressedContainerColor: Color? = null,
    val disabledContainerColor: Color? = null,
    val disabledContentColor: Color? = null,
    val colorAnimationSpec: FiniteAnimationSpec<Color> =
        tween(KaiBuildMotion.Quick),
)

/**
 * A reusable primary button.
 *
 * By default, clicking does not disable the button.
 *
 * Set [disableAfterClick] to true if the button should become disabled
 * after its first click.
 *
 * [clickLockKey] can be changed to reset that one-click lock.
 */
@Composable
fun PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disableAfterClick: Boolean = false,
    clickLockKey: Any? = null,
    style: PrimaryButtonStyle = PrimaryButtonStyle(),
    content: @Composable RowScope.() -> Unit,
) {
    var hasBeenClicked by remember(clickLockKey) {
        mutableStateOf(false)
    }

    val effectiveEnabled = enabled &&
            (!disableAfterClick || !hasBeenClicked)

    val action = KaiBuildTheme.colors.action

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val pressed by interactionSource.collectIsPressedAsState()

    val targetContainerColor = when {
        !effectiveEnabled ->
            style.disabledContainerColor ?: action.disabledContainer

        pressed ->
            style.pressedContainerColor ?: action.primaryPressed

        else ->
            style.containerColor ?: action.primary
    }

    val containerColor by animateColorAsState(
        targetValue = targetContainerColor,
        animationSpec = style.colorAnimationSpec,
        label = "primaryButtonContainer",
    )

    Button(
        onClick = {
            if (disableAfterClick) {
                hasBeenClicked = true
            }
            onClick()
        },
        modifier = modifier.height(style.height),
        enabled = effectiveEnabled,
        interactionSource = interactionSource,
        shape = style.shape ?: RoundedCornerShape(KaiBuildTheme.spacing.small),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = style.contentColor ?: action.onPrimary,
            disabledContainerColor = containerColor,
            disabledContentColor = style.disabledContentColor ?: action.onDisabled,
        ),
        content = content,
    )
}

/**
 * Text-based overload.
 *
 * Crossfades automatically when the text changes.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disableAfterClick: Boolean = false,
    clickLockKey: Any? = null,
    style: PrimaryButtonStyle = PrimaryButtonStyle(),
    textAnimationSpec: FiniteAnimationSpec<Float> =
        tween(KaiBuildMotion.Short),
) {
    PrimaryButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        disableAfterClick = disableAfterClick,
        clickLockKey = clickLockKey,
        style = style,
    ) {
        Crossfade(
            targetState = text,
            animationSpec = textAnimationSpec,
            label = "primaryButtonText",
        ) { animatedText ->
            Text(text = animatedText)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
    KaiBuildTheme {
        Column {
            PrimaryButton(
                text = "Continue",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))

            PrimaryButton(
                text = "Get Started",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                style = PrimaryButtonStyle(
                    height = 60.dp,
                    shape = RoundedCornerShape(20.dp),
                    containerColor = Color(0xFF15382A),
                    contentColor = Color.White,
                    pressedContainerColor = Color(0xFF194B38),
                ),
            )

            Spacer(Modifier.height(12.dp))

            PrimaryButton(
                text = "Disabled",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
            )
        }
    }
}
