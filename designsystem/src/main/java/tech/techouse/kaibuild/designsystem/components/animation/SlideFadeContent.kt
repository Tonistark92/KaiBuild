package tech.techouse.kaibuild.designsystem.components.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.foundations.motion.verticalSlideFadeSpec

@Composable
fun <S> SlideFadeContent(
    targetState: S,
    modifier: Modifier = Modifier,
    enterMillis: Int = KaiBuildMotion.Short,
    exitMillis: Int = KaiBuildMotion.Quick,
    reverse: Boolean = false,
    label: String = "SlideFadeContent",
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = verticalSlideFadeSpec(
            enterMillis = enterMillis,
            exitMillis = exitMillis,
            reverse = reverse,
        ),
        label = label,
        content = content,
    )
}



