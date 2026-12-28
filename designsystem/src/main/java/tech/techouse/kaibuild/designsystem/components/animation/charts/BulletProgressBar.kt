package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens

/**
 * Actual vs plan.
 *
 * [progress] and [plan] are fractions in the range 0..1.
 *
 * Dimensions are provided by [ChartDimens], which adapts to the
 * current KaiLayout density.
 */
@Composable
fun BulletProgressBar(
    progress: Float,
    plan: Float,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    color: Color = Color(0xFFD92D20),
    planColor: Color = Color(0xFFFFCDCD),
) {
    val built = rememberChartAnimation(progress.coerceIn(0f, 1f))
    val planned = rememberChartAnimation(plan.coerceIn(0f, 1f))

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.barHeight),
    ) {
        fun drawBar(
            fraction: Float,
            barColor: Color,
        ) {
            val width = size.width * fraction

            val x = if (layoutDirection == LayoutDirection.Rtl) {
                size.width - width
            } else {
                0f
            }

            drawRect(
                color = barColor,
                topLeft = Offset(x, 0f),
                size = Size(width, size.height),
            )
        }

        drawBar(planned.value, planColor)
        drawBar(built.value, color)
    }
}