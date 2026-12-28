package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
/**
 * Returns animation progress from 0f to 1f.
 *
 * Animation starts when the composable is placed.
 * Changing [restartKey] resets and replays the animation.
 */
@Composable
fun rememberReveal(
    durationMillis: Int = 1200,
    restartKey: Int = 0,
): Pair<State<Float>, Modifier> {
    var placed by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(placed, restartKey) {
        progress.snapTo(0f)

        if (placed) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = durationMillis,
                    easing = LinearEasing,
                ),
            )
        }
    }

    val revealModifier = Modifier.onGloballyPositioned {
        placed = true
    }

    return progress.asState() to revealModifier
}

/**
 * Draws the part of the line reached at [progress]
 * and returns the current position of its tip.
 */
internal fun DrawScope.walkingLine(
    points: List<Offset>,
    progress: Float,
    color: Color,
    width: Dp,
): Offset {
    if (points.isEmpty()) return Offset.Zero

    if (points.size == 1) return points.first()

    val line = Path().apply {
        moveTo(points.first().x, points.first().y)

        points.drop(1).forEach { point ->
            lineTo(point.x, point.y)
        }
    }

    val measure = PathMeasure().apply {
        setPath(line, false)
    }

    val distance = measure.length * progress.coerceIn(0f, 1f)

    val drawn = Path().also {
        measure.getSegment(
            startDistance = 0f,
            stopDistance = distance,
            destination = it,
            startWithMoveTo = true,
        )
    }

    drawPath(
        path = drawn,
        color = color,
        style = Stroke(width = width.toPx()),
    )

    return if (distance > 0f && measure.length > 0f) {
        measure.getPosition(distance)
    } else {
        points.first()
    }
}