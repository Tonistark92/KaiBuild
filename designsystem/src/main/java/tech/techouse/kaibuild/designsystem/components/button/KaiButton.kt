package tech.techouse.kaibuild.designsystem.components.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
internal fun KaiButton(
    onClick: () -> Unit,
    colors: KaiButtonColors,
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
            .height(height)
            .semantics { if (loading) stateDescription = "Loading" },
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
