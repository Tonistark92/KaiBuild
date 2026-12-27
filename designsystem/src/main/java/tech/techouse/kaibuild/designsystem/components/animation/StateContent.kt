package tech.techouse.kaibuild.designsystem.components.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion


/** Cross-fades between states: the old one leaves quickly, the new one rises in, size animates. */
@Composable
fun <S> StateContent(
    state: S,
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = {
            (fadeIn(tween(KaiBuildMotion.Medium, delayMillis = KaiBuildMotion.Quick)) +
                    slideInVertically(
                        tween(KaiBuildMotion.Medium, delayMillis = KaiBuildMotion.Quick,
                            easing = KaiBuildMotion.Emphasized),
                    ) { it / 10 })
                .togetherWith(fadeOut(tween(KaiBuildMotion.Quick)))
                .using(SizeTransform(clip = false))
        },
        label = label,
        content = content,
    )
}

/**
 * Fade and rise when a screen first appears. Index staggers the pieces.
 * Plays once: rotating the device or coming back doesn't replay it.
 */
@Composable
fun Modifier.screenEntrance(index: Int, stepMillis: Int = 70): Modifier {
    var played by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (played) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (!played) {
            delay((index * stepMillis).toLong())
            progress.animateTo(1f, tween(450, easing = KaiBuildMotion.Emphasized))
            played = true
        }
    }

    // Read in the draw phase only: no recomposition while animating
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 20.dp.toPx()
    }
}