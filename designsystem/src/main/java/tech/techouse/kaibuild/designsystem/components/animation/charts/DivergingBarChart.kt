package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Positive bars go right of zero in LTR and left in RTL.
 * Negative bars go in the opposite direction.
 */
@Composable
fun DivergingBarChart(
    items: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    restartKey: Int = 0,
    positiveColor: Color = Color(0xFFD92D20),
    negativeColor: Color = Color(0xFF93A4B0),
    axisColor: Color = Color(0xFF102A3A),
    valueColor: Color = Color.Unspecified,
) {
    if (items.isEmpty()) return

    val maxAbs = items.maxOf { abs(it.second) }
        .takeIf { it > 0f }
        ?: return

    val (progress, reveal) = rememberReveal(
        durationMillis = 1000,
        restartKey = restartKey,
    )

    val layoutDirection = LocalLayoutDirection.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(reveal),
    ) {
        items.forEach { (name, target) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimens.rowHeight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = name,
                    modifier = Modifier.width(dimens.divergingLabelWidth),
                    fontSize = dimens.textSize,
                    maxLines = 1,
                )

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    val zero = size.width / 2f
                    val length = zero * abs(target) / maxAbs * progress.value
                    val barHeight = dimens.barHeight.toPx()
                    val isPositive = target > 0f

                    val extendsRight = if (
                        layoutDirection == LayoutDirection.Ltr
                    ) {
                        isPositive
                    } else {
                        !isPositive
                    }

                    val left = if (extendsRight) {
                        zero
                    } else {
                        zero - length
                    }

                    if (target != 0f) {
                        drawRect(
                            color = if (isPositive) positiveColor else negativeColor,
                            topLeft = Offset(
                                x = left,
                                y = (size.height - barHeight) / 2f,
                            ),
                            size = Size(
                                width = length,
                                height = barHeight,
                            ),
                        )
                    }

                    drawLine(
                        color = axisColor,
                        start = Offset(zero, 0f),
                        end = Offset(zero, size.height),
                        strokeWidth = dimens.axisWidth.toPx(),
                    )
                }

                val shown = (target * progress.value).roundToInt()

                Text(
                    text = when {
                        shown > 0 -> "+$shown"
                        shown < 0 -> "−${-shown}"
                        else -> "0"
                    },
                    modifier = Modifier.width(dimens.divergingValueWidth),
                    textAlign = TextAlign.End,
                    color = if (target > 0f) positiveColor else valueColor,
                    fontSize = dimens.textSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
}
