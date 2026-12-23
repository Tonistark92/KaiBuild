package tech.techouse.kaibuild.designsystem.components.textfield

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion

/**
 * Swaps between two or more icons with a fade and scale.
 * Tints from LocalContentColor, so it follows the surrounding button or field.
 */
@Composable
fun <S> IconSwap(
    state: S,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    contentDescription: String? = null,
    icon: (S) -> ImageVector,
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(tween(KaiBuildMotion.Short, delayMillis = KaiBuildMotion.Quick)) +
                    scaleIn(tween(KaiBuildMotion.Short, delayMillis = KaiBuildMotion.Quick), initialScale = 0.6f))
                .togetherWith(
                    fadeOut(tween(KaiBuildMotion.Quick)) +
                            scaleOut(tween(KaiBuildMotion.Quick), targetScale = 0.6f),
                )
        },
        label = "iconSwap",
    ) { current ->
        Icon(
            imageVector = icon(current),
            contentDescription = contentDescription,
            modifier = Modifier.size(size),
        )
    }
}