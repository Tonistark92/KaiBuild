
package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

/**
 * One value per month; the last two are marked and labelled.
 */
@Composable
fun TrendChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    restartKey: Int = 0,
) {
    require(values.size == labels.size && values.size >= 2) {
        "Values and labels must have the same size (at least 2)."
    }

    val safeValues = remember(values) {
        values.map { it.safeTrendValue() }
    }

    val [progress, reveal] = rememberReveal(
        restartKey = restartKey,
    )

    val measurer = rememberTextMeasurer()

    val gray = Color(0xFF5B6B75)
    val red = Color(0xFFB42318)
    val lineColor = Color(0xFF9AA8B2)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.trendHeight)
            .then(reveal),
    ) {
        val labelHeight = dimens.labelSize.toPx()
        val markerRadius = dimens.markerRadius.toPx()

        val inset = markerRadius * 2f

        val top = labelHeight * 2f
        val bottom = size.height - labelHeight * (24f / 9f)

        if (bottom <= top || size.width <= inset * 2f) {
            return@Canvas
        }

        val minValue = safeValues.min()
        val maxValue = safeValues.max()

        val range = (maxValue - minValue)
            .takeIf { it > 0f } ?: 1f

        val points = safeValues.mapIndexed { index, value ->
            Offset(
                x = inset +
                        (size.width - inset * 2f) *
                        index / (safeValues.size - 1),

                y = bottom -
                        (bottom - top) *
                        (value - minValue) / range,
            )
        }

        // Horizontal axis.
        val axis = size.height - labelHeight * (16f / 9f)

        drawLine(
            color = Color(0xFFE4EAEE),
            start = Offset(0f, axis),
            end = Offset(size.width, axis),
            strokeWidth = dimens.axisWidth.toPx(),
        )

        // Period labels.
        labels.forEachIndexed { index, text ->
            label(
                measurer,
                text,
                points[index].x,
                axis + labelHeight / 3f,
                gray,
                fontSize = dimens.labelSize,
            )
        }

        // Animated trend line.
        val tip = walkingLine(
            points,
            progress.value,
            lineColor,
            dimens.lineWidth * 0.75f,
        )

        drawCircle(
            color = if (progress.value >= 1f) red else gray,
            radius = markerRadius,
            center = tip,
        )

        // Highlight the last two data points as they are reached.
        for (index in safeValues.size - 2..safeValues.lastIndex) {
            if (tip.x < points[index].x - 0.5f) continue

            val color = if (index == safeValues.lastIndex) red else gray

            drawCircle(
                color = color,
                radius = markerRadius,
                center = points[index],
            )

            label(
                measurer,
                CounterFormat.integer(safeValues[index]),
                points[index].x,
                points[index].y - labelHeight * (17f / 9f),
                color,
                fontSize = dimens.textSize,
            )
        }
    }
}

private fun Float.safeTrendValue(): Float =
    if (isFinite()) this else 0f

@Preview(
    name = "Trend Chart - Compact",
    showBackground = true,
    widthDp = 360,
)
@Composable
private fun TrendChartCompactPreview() {
    KaiBuildTheme {
        TrendChart(
            values = listOf(12f, 18f, 15f, 25f, 22f, 35f, 42f),
            labels = listOf(
                "Jan", "Feb", "Mar", "Apr",
                "May", "Jun", "Jul",
            ),
        )
    }
}

@Preview(
    name = "Trend Chart - Expanded",
    showBackground = true,
    widthDp = 840,
)
@Composable
private fun TrendChartExpandedPreview() {
    KaiBuildTheme {
        TrendChart(
            values = listOf(12f, 18f, 15f, 25f, 22f, 35f, 42f),
            labels = listOf(
                "Jan", "Feb", "Mar", "Apr",
                "May", "Jun", "Jul",
            ),
            dimens = ChartDefaults.dimens().copy(
                trendHeight = 140.dp,
            ),
        )
    }
}
