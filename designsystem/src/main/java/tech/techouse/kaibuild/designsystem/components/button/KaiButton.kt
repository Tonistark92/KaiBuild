package tech.techouse.kaibuild.designsystem.components.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
internal fun KaiButton(
    onClick: () -> Unit,
    colors: KaiButtonColors,
    size: KaiButtonSize = KaiButtonSizeDefaults.medium(),
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    disableAfterClick: Boolean = false,
    clickLockKey: Any? = null,
    height: Dp = 52.dp,
    shape: Shape = RoundedCornerShape(KaiBuildTheme.spacing.small),
    motion: KaiButtonMotion = KaiButtonMotionDefaults.standard(),
    loadingContent: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    var hasBeenClicked by remember(clickLockKey) {
        mutableStateOf(false)
    }

    val locked = disableAfterClick && hasBeenClicked
    val visuallyEnabled = enabled && !locked
    val clickable = visuallyEnabled && !loading

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val container by animateColorAsState(
        targetValue = when {
            !visuallyEnabled -> colors.disabledContainer
            pressed -> colors.pressedContainer
            else -> colors.container
        },
        animationSpec = motion.color,
        label = "buttonContainer",
    )

    val contentColor by animateColorAsState(
        targetValue = if (visuallyEnabled) {
            colors.content
        } else {
            colors.disabledContent
        },
        animationSpec = motion.color,
        label = "buttonContent",
    )

    val borderColor by animateColorAsState(
        targetValue = (
                if (visuallyEnabled) colors.border
                else colors.disabledBorder
                ) ?: Color.Transparent,
        animationSpec = motion.color,
        label = "buttonBorder",
    )

    val loadingProgress by animateFloatAsState(
        targetValue = if (loading) 1f else 0f,
        animationSpec = motion.loading,
        label = "buttonLoading",
    )

    Button(
        onClick = {
            if (disableAfterClick) hasBeenClicked = true
            onClick()
        },
        modifier = modifier
            .heightIn(min = size.minHeight)   // was .height(height): can now grow with the font
            .semantics { if (loading) stateDescription = "Loading" },
        contentPadding = size.contentPadding,
        enabled = clickable,
        interactionSource = interaction,
        shape = shape,
        border = BorderStroke(1.dp, borderColor),
        elevation = null,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = contentColor,
            disabledContainerColor = container,
            disabledContentColor = contentColor,
        ),
    ) {
        ProvideTextStyle(size.textStyle) {
            Box(contentAlignment = Alignment.Center) {

                // The label determines the button's measured size.
                Row(
                    modifier = Modifier.graphicsLayer {
                        alpha = 1f - loadingProgress
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        KaiBuildTheme.spacing.extraSmall
                    ),
                    content = content,
                )

                // Overlay: loading content cannot change the label's size.
                if (loadingProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                alpha = loadingProgress
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (loadingContent != null) {
                            loadingContent()
                        } else {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Immutable
data class KaiButtonSize(
    val minHeight: Dp,
    val textStyle: TextStyle,
    val contentPadding: PaddingValues,
)

object KaiButtonSizeDefaults {
    @Composable
    fun medium() = KaiButtonSize(
        minHeight = 52.dp,
        textStyle = KaiBuildTheme.typography.bodyMedium,
        contentPadding = PaddingValues(horizontal = KaiBuildTheme.spacing.large, vertical = 12.dp),
    )

    @Composable
    fun small() = KaiButtonSize(
        minHeight = 40.dp,
        textStyle = KaiBuildTheme.typography.bodySmall,
        contentPadding = PaddingValues(horizontal = KaiBuildTheme.spacing.medium, vertical = 8.dp),
    )
}
@Composable
fun LabelText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,           // inherits LocalContentColor
    style: TextStyle = LocalTextStyle.current,  // inherits from the button
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = 2,                          // wraps at large font sizes, then ellipsizes
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = style,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
