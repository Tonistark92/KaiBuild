package tech.techouse.kaibuild.designsystem.components.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion

@Composable
fun <S> FadeContent(
    targetState: S,
    modifier: Modifier = Modifier,
    durationMillis: Int = KaiBuildMotion.Medium,
    label: String = "FadeContent",
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            fadeIn(
                animationSpec = tween(
                    durationMillis = durationMillis,
                    easing = KaiBuildMotion.Emphasized,
                ),
            ) togetherWith fadeOut(
                animationSpec = tween(
                    durationMillis = durationMillis,
                    easing = KaiBuildMotion.Emphasized,
                ),
            )
        },
        label = label,
        content = content,
    )
}