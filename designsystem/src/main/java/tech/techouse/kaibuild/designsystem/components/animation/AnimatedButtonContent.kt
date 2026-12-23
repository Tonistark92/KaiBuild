package tech.techouse.kaibuild.designsystem.components.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import tech.techouse.kaibuild.designsystem.components.button.ButtonContentTransition
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion


@Composable
internal fun <S> AnimatedButtonContent(
    state: S,
    transition: ButtonContentTransition,
    label: String,
    content: @Composable (S) -> Unit,
) {
    when (transition) {
        ButtonContentTransition.None -> content(state)

        ButtonContentTransition.Fade ->
            FadeContent(state, durationMillis = KaiBuildMotion.Short, label = label) { content(it) }

        // New text rises in, old text moves up and out
        ButtonContentTransition.SlideUp ->
            SlideFadeContent(state, label = label) { content(it) }

        // New content comes from the left, old content leaves to the right
        ButtonContentTransition.SlideHorizontal ->
            AnimatedContent(
                targetState = state,
                transitionSpec = {
                    (fadeIn(tween(KaiBuildMotion.Short, delayMillis = KaiBuildMotion.Quick)) +
                            slideInHorizontally(
                                tween(KaiBuildMotion.Short, delayMillis = KaiBuildMotion.Quick),
                            ) { -it / 2 })
                        .togetherWith(
                            fadeOut(tween(KaiBuildMotion.Quick)) +
                                    slideOutHorizontally(tween(KaiBuildMotion.Quick)) { it / 2 },
                        )
                },
                label = label,
            ) { content(it) }
    }
}