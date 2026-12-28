package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

/**
 * A small trend line with no axes.
 * [endColor] indicates whether the trend is positive or negative.
 */
@Composable
fun Sparkline(
    values: List<Float>,
    endColor: Color,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    restartKey: Int = 0,
) {
    if (values.size < 2) return

    val safeValues = remember(values) {
        values.map { it.safeChartValue() }
    }

    val [progress, reveal] = rememberReveal(
        restartKey = restartKey,
    )

    Canvas(
        modifier = modifier
            .size(
                width = dimens.sparklineWidth,
                height = dimens.sparklineHeight,
            )
            .then(reveal),
    ) {
        val inset = dimens.markerRadius.toPx()

        val minValue = safeValues.min()
        val maxValue = safeValues.max()

        val range = (maxValue - minValue)
            .takeIf { it > 0f } ?: 1f

        val points = safeValues.mapIndexed { index, value ->
            Offset(
                x = inset +
                        (size.width - inset * 2f) *
                        index / (safeValues.size - 1),

                y = size.height - inset -
                        (size.height - inset * 2f) *
                        (value - minValue) / range,
            )
        }

        val tip = walkingLine(
            points = points,
            progress = progress.value,
            color = Color(0xFF9AA8B2),
            width = dimens.lineWidth * 0.75f,
        )

        drawCircle(
            color = endColor,
            radius = inset,
            center = tip,
        )
    }
}

private fun Float.safeChartValue(): Float =
    if (isFinite()) this else 0f

@Preview(
    name = "Sparkline - Positive",
    showBackground = true,
)
@Composable
private fun SparklinePositivePreview() {
    KaiBuildTheme {
        Sparkline(
            values = listOf(12f, 18f, 15f, 25f, 22f, 35f, 42f),
            endColor = Color(0xFF12B76A),
        )
    }
}

@Preview(
    name = "Sparkline - Negative",
    showBackground = true,
)
@Composable
private fun SparklineNegativePreview() {
    KaiBuildTheme {
        Sparkline(
            values = listOf(42f, 38f, 35f, 28f, 31f, 20f, 15f),
            endColor = Color(0xFFD92D20),
        )
    }
}
