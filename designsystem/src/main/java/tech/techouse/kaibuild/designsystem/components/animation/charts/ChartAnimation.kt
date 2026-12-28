package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Animates from [from] to [target] once, then animates again
 * whenever the target or animation duration changes.
 *
 * Preserves the last completed target across configuration changes
 * and LazyColumn disposal/restoration.
 */
@Composable
fun rememberChartAnimation(
    target: Float,
    from: Float = 0f,
    durationMillis: Int = 1000,
): State<Float> {

    var settled by rememberSaveable {
        mutableFloatStateOf(from)
    }

    val animatable = remember {
        Animatable(settled)
    }

    LaunchedEffect(target, durationMillis) {
        animatable.animateTo(
            targetValue = target,
            animationSpec = tween(
                durationMillis = durationMillis,
                easing = FastOutSlowInEasing,
            ),
        )

        settled = target
    }

    return animatable.asState()
}
