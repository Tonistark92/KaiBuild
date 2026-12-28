
package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.components.adaptive.ProvideKaiLayout
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Displays project progress against its contract and forecast dates.
 *
 * [start]     Project timeline start.
 * [today]     Current progress date.
 * [contract]  Original expected completion date.
 * [forecast]  Forecast completion date.
 */
@Composable
fun ForecastTimeline(
    start: LocalDate,
    today: LocalDate,
    contract: LocalDate,
    forecast: LocalDate,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    restartKey: Int = 0,
) {
    val (progress, reveal) = rememberReveal(
        durationMillis = 1400,
        restartKey = restartKey,
    )

    val measurer = rememberTextMeasurer()
    val layoutDirection = LocalLayoutDirection.current

    val blue = Color(0xFF005A9E)
    val red = Color(0xFFD92D20)
    val dark = Color(0xFF102A3A)
    val track = Color(0xFFD5DEE4)

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern(
            "d MMM yyyy",
            Locale.getDefault(),
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.chartHeight)
            .then(reveal),
    ) {
        val inset = 8.dp.toPx()
        val availableWidth = (size.width - inset * 2).coerceAtLeast(0f)

        val timelineY = size.height * 0.48f
        val todayLabelY = size.height * 0.12f
        val lateLabelY = size.height * 0.34f
        val bottomLabelY = size.height * 0.68f
        val bottomDateY = size.height * 0.83f

        val endDate = maxOf(today, contract, forecast)

        val totalDays = ChronoUnit.DAYS
            .between(start, endDate)
            .coerceAtLeast(1L)
            .toFloat()

        fun fraction(date: LocalDate): Float {
            return (
                    ChronoUnit.DAYS.between(start, date).toFloat() / totalDays
                    ).coerceIn(0f, 1f)
        }

        fun x(date: LocalDate): Float {
            val dateFraction = fraction(date)

            val visualFraction = if (
                layoutDirection == LayoutDirection.Rtl
            ) {
                1f - dateFraction
            } else {
                dateFraction
            }

            return inset + availableWidth * visualFraction
        }

        fun xFromFraction(value: Float): Float {
            val visualFraction = if (
                layoutDirection == LayoutDirection.Rtl
            ) {
                1f - value
            } else {
                value
            }

            return inset + availableWidth * visualFraction
        }

        val todayFraction = fraction(today)
        val contractFraction = fraction(contract)
        val forecastFraction = fraction(forecast)

        /**
         * Reveal segments in chronological order.
         * Works in both LTR and RTL because dates are mapped separately.
         */
        fun segment(
            from: Float,
            to: Float,
            color: Color,
        ) {
            val visibleEnd = minOf(to, progress.value)

            if (visibleEnd <= from) return

            drawLine(
                color = color,
                start = Offset(
                    xFromFraction(from),
                    timelineY,
                ),
                end = Offset(
                    xFromFraction(visibleEnd),
                    timelineY,
                ),
                strokeWidth = dimens.timelineStroke.toPx(),
            )
        }

        // Base timeline.
        drawLine(
            color = track,
            start = Offset(x(start), timelineY),
            end = Offset(x(endDate), timelineY),
            strokeWidth = dimens.timelineStroke.toPx(),
        )

        // Actual progress.
        segment(
            from = 0f,
            to = todayFraction,
            color = blue,
        )

        // Remaining contract period.
        segment(
            from = todayFraction,
            to = contractFraction,
            color = track,
        )

        // Forecast delay or extension.
        if (forecastFraction > contractFraction) {
            segment(
                from = contractFraction,
                to = forecastFraction,
                color = red,
            )
        }

        // Today marker.
        drawCircle(
            color = Color.White,
            radius = dimens.markerRadius.toPx() + 1.dp.toPx(),
            center = Offset(x(today), timelineY),
        )

        drawCircle(
            color = blue,
            radius = dimens.markerRadius.toPx() + 1.dp.toPx(),
            center = Offset(x(today), timelineY),
            style = Stroke(2.dp.toPx()),
        )

        // Contract marker.
        drawLine(
            color = dark,
            start = Offset(
                x(contract),
                timelineY - 8.dp.toPx(),
            ),
            end = Offset(
                x(contract),
                timelineY + 8.dp.toPx(),
            ),
            strokeWidth = dimens.axisWidth.toPx(),
        )

        // Forecast marker appears when the reveal reaches its date.
        if (progress.value >= forecastFraction) {
            drawCircle(
                color = red,
                radius = dimens.markerRadius.toPx(),
                center = Offset(x(forecast), timelineY),
            )
        }

        // Today label.
        label(
            measurer = measurer,
            text = "Today, ${today.format(
                DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
            )}",
            x = x(today),
            y = todayLabelY,
            color = blue,
            fontSize = dimens.labelSize,
        )

        // Delay label.
        val lateDays = ChronoUnit.DAYS.between(
            contract,
            forecast,
        )

        if (lateDays > 0) {
            label(
                measurer = measurer,
                text = "$lateDays days late",
                x = (x(contract) + x(forecast)) / 2f,
                y = lateLabelY,
                color = red,
                pill = Color(0xFFFFCDCD),
                fontSize = dimens.labelSize,
            )
        }

        // Contract and forecast descriptions.
        // Fixed opposing anchors prevent their labels from colliding
        // when their dates are close together.
        val startX = if (
            layoutDirection == LayoutDirection.Ltr
        ) inset else size.width - inset

        val endX = if (
            layoutDirection == LayoutDirection.Ltr
        ) size.width - inset else inset

        val startAnchor = if (
            layoutDirection == LayoutDirection.Ltr
        ) 0f else 1f

        val endAnchor = if (
            layoutDirection == LayoutDirection.Ltr
        ) 1f else 0f

        label(
            measurer = measurer,
            text = "Contract",
            x = startX,
            y = bottomLabelY,
            color = dark,
            anchor = startAnchor,
            fontSize = dimens.labelSize,
        )

        label(
            measurer = measurer,
            text = contract.format(dateFormatter),
            x = startX,
            y = bottomDateY,
            color = dark,
            anchor = startAnchor,
            fontSize = dimens.labelSize,
        )

        label(
            measurer = measurer,
            text = "Forecast",
            x = endX,
            y = bottomLabelY,
            color = red,
            anchor = endAnchor,
            fontSize = dimens.labelSize,
        )

        label(
            measurer = measurer,
            text = forecast.format(dateFormatter),
            x = endX,
            y = bottomDateY,
            color = red,
            anchor = endAnchor,
            fontSize = dimens.labelSize,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ForecastTimelineCompactPreview() {
    ProvideKaiLayout(
        width = 360.dp,
        height = 800.dp,
    ) {
        ForecastTimeline(
            start = LocalDate.of(2026, 1, 1),
            today = LocalDate.of(2026, 5, 15),
            contract = LocalDate.of(2026, 7, 1),
            forecast = LocalDate.of(2026, 8, 15),
        )
    }
}

@Preview(showBackground = true, widthDp = 800)
@Composable
private fun ForecastTimelineExpandedPreview() {
    ProvideKaiLayout(
        width = 800.dp,
        height = 1000.dp,
    ) {
        ForecastTimeline(
            start = LocalDate.of(2026, 1, 1),
            today = LocalDate.of(2026, 5, 15),
            contract = LocalDate.of(2026, 7, 1),
            forecast = LocalDate.of(2026, 8, 15),
        )
    }
}
