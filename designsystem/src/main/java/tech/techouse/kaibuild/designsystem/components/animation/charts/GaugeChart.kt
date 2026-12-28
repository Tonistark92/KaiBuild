
package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.components.adaptive.ProvideKaiLayout
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class GaugeBand(
    val start: Float,
    val end: Float,
    val color: Color,
)

/**
 * Displays a semicircular gauge with colored ranges and an animated needle.
 *
 * [value] is clamped to the range defined by the supplied bands.
 */
@Composable
fun GaugeChart(
    value: Float,
    bands: List<GaugeBand>,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    needleColor: Color = Color(0xFF102A3A),
) {
    // An empty list has no meaningful gauge range.
    val minValue = bands.minOfOrNull { it.start } ?: return
    val maxValue = bands.maxOfOrNull { it.end } ?: return

    // Avoid division by zero and invalid angular calculations.
    if (maxValue <= minValue) return

    val orderedBands = remember(bands) {
        bands.sortedBy { it.start }
    }

    val animated = rememberChartAnimation(
        target = value.coerceIn(minValue, maxValue),
        from = minValue,
    )

    val measurer = rememberTextMeasurer()

    val labelStyle = TextStyle(
        fontSize = dimens.labelSize,
        color = Color(0xFF5B6B75),
    )

    Canvas(
        modifier = modifier
            .widthIn(max = dimens.gaugeMaxWidth)
            .fillMaxWidth()
            .aspectRatio(1.7f),
    ) {
        val stroke = dimens.gaugeStroke.toPx()
        val pivot = dimens.markerRadius.toPx() + dimens.axisWidth.toPx()

        val labelHeight = dimens.labelSize.toPx()
        val labelSpace = labelHeight * 1.8f

        val center = Offset(
            x = size.width / 2f,
            y = size.height - pivot,
        )

        val radius = min(
            size.width / 2f - stroke / 2f,
            center.y - labelSpace - stroke / 2f,
        ).coerceAtLeast(0f)

        if (radius <= 0f) return@Canvas

        fun angleOf(v: Float): Float {
            val fraction = ((v - minValue) / (maxValue - minValue))
                .coerceIn(0f, 1f)

            return 180f + fraction * 180f
        }

        fun pointAt(
            degrees: Float,
            distance: Float,
        ): Offset {
            val radians = degrees * PI.toFloat() / 180f

            return center + Offset(
                x = cos(radians) * distance,
                y = sin(radians) * distance,
            )
        }

        fun drawBandLabel(
            text: String,
            angle: Float,
        ) {
            val layout = measurer.measure(
                text = text,
                style = labelStyle,
            )

            val labelRadius = radius + stroke / 2f +
                    dimens.markerRadius.toPx()

            val point = pointAt(angle, labelRadius)

            // Keep labels inside the Canvas bounds.
            val left = (point.x - layout.size.width / 1.5f)
                .coerceIn(
                    0f,
                    (size.width - layout.size.width).coerceAtLeast(0f),
                )

            val top = (point.y - layout.size.height * 2f)
                .coerceIn(
                    0f,
                    (size.height - layout.size.height).coerceAtLeast(0f),
                )

            drawText(
                textLayoutResult = layout,
                topLeft = Offset(left, top),
            )
        }

        // Draw colored gauge bands.
        orderedBands.forEachIndexed { index, band ->
            val bandStart = band.start.coerceIn(minValue, maxValue)
            val bandEnd = band.end.coerceIn(minValue, maxValue)

            if (bandEnd <= bandStart) return@forEachIndexed

            val gap = 1.2f
            val gapBefore = if (index == 0) 0f else gap
            val gapAfter = if (index == orderedBands.lastIndex) 0f else gap

            val startAngle = angleOf(bandStart) + gapBefore
            val endAngle = angleOf(bandEnd) - gapAfter
            val sweepAngle = (endAngle - startAngle).coerceAtLeast(0f)

            drawArc(
                color = band.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = center - Offset(radius, radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(
                    width = stroke,
                ),
            )

            // Display each intermediate range boundary.
            if (index != orderedBands.lastIndex) {
                drawBandLabel(
                    text = CounterFormat.decimal(band.end),
                    angle = angleOf(band.end),
                )
            }
        }

        // Animated needle.
        val tip = pointAt(
            degrees = angleOf(animated.value),
            distance = radius - stroke / 2f,
        )

        drawLine(
            color = needleColor,
            start = center,
            end = tip,
            strokeWidth = dimens.lineWidth.toPx(),
            cap = StrokeCap.Round,
        )

        // Center pivot.
        drawCircle(
            color = needleColor,
            radius = pivot,
            center = center,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun GaugeChartCompactPreview() {
    ProvideKaiLayout(
        width = 360.dp,
        height = 800.dp,
    ) {
        GaugeChart(
            value = 65f,
            bands = listOf(
                GaugeBand(0f, 30f, Color(0xFFD92D20)),
                GaugeBand(30f, 70f, Color(0xFFFFCD4D)),
                GaugeBand(70f, 100f, Color(0xFF12A66A)),
            ),
        )
    }
}

@Preview(showBackground = true, widthDp = 800)
@Composable
private fun GaugeChartExpandedPreview() {
    ProvideKaiLayout(
        width = 800.dp,
        height = 1000.dp,
    ) {
        GaugeChart(
            value = 65f,
            bands = listOf(
                GaugeBand(0f, 30f, Color(0xFFD92D20)),
                GaugeBand(30f, 70f, Color(0xFFFFCD4D)),
                GaugeBand(70f, 100f, Color(0xFF12A66A)),
            ),
        )
    }
}
