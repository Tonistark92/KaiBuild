
package tech.techouse.kaibuild.designsystem.components.spinner

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun KaiSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    strokeWidth: Dp = 12.dp,
    color: Color = KaiBuildTheme.colors.action.primary,
) {
    val rotation by rememberInfiniteTransition(
        label = "spinner",
    ).animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1100,
                easing = LinearEasing,
            ),
        ),
        label = "spinnerRotation",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            },
    ) {
        val stroke = strokeWidth.toPx()

        // Keep the stroke entirely inside the canvas bounds.
        val arcDiameter = (this.size.minDimension - stroke).coerceAtLeast(0f)

        val arcSize = Size(
            width = arcDiameter,
            height = arcDiameter,
        )

        val topLeft = Offset(
            x = (this.size.width - arcDiameter) / 2f,
            y = (this.size.height - arcDiameter) / 2f,
        )

        // Faint full ring behind the animated arc.
        drawArc(
            color = color.copy(alpha = 0.10f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke),
        )

        rotate(rotation) {
            drawArc(
                brush = Brush.sweepGradient(
                    colorStops = arrayOf(
                        0f to color.copy(alpha = 0.05f),
                        0.83f to color,
                        1f to color,
                    ),
                    center = center,
                ),
                startAngle = 0f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(
                    width = stroke,
                    cap = StrokeCap.Round,
                ),
            )
        }
    }
}
