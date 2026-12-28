
package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.components.adaptive.ProvideKaiLayout

/**
 * [percent] is in the range 0..100.
 */
@Composable
fun DonutChart(
    percent: Float,
    color: Color,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    diameter: Dp = dimens.donutSize,
    trackColor: Color = Color(0xFFE4EAEE),
) {
    val targetPercent = percent.coerceIn(0f, 100f)
    val animated = rememberChartAnimation(targetPercent)

    Box(
        modifier = modifier.size(diameter),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize(),
        ) {
            val stroke = dimens.donutStroke
                .toPx()
                .coerceAtMost(size.minDimension / 2f)

            val topLeft = Offset(
                x = stroke / 2f,
                y = stroke / 2f,
            )

            val arcSize = Size(
                width = (size.width - stroke).coerceAtLeast(0f),
                height = (size.height - stroke).coerceAtLeast(0f),
            )

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke),
            )

            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = animated.value * 3.6f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke),
            )
        }

        AnimatedCounter(
            target = targetPercent,
            style = MaterialTheme.typography.labelMedium,
            format = CounterFormat.percent,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DonutChartCompactPreview() {
    ProvideKaiLayout(
        width = 360.dp,
        height = 800.dp,
    ) {
        DonutChart(
            percent = 68f,
            color = Color(0xFF005A9E),
        )
    }
}

@Preview(showBackground = true, widthDp = 800)
@Composable
private fun DonutChartExpandedPreview() {
    ProvideKaiLayout(
        width = 800.dp,
        height = 1000.dp,
    ) {
        DonutChart(
            percent = 68f,
            color = Color(0xFF005A9E),
        )
    }
}
