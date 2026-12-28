
package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.runtime.derivedStateOf
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * [built] and [plan] are cumulative percentages.
 *
 * Both lists must have the same size, with at least two periods.
 */
@Composable
fun ProgressLineChart(
    built: List<Float>,
    plan: List<Float>,
    startLabel: String,
    endLabel: String,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    gapColor: Color = Color(0x1AD92D20),
    showBehindBadge: Boolean = true,
    restartKey: Int = 0,
) {
    val measurer = rememberTextMeasurer()
    require(built.size == plan.size && built.size >= 2) {
        "Built and plan must contain the same number of periods (at least 2)."
    }

    val safeBuilt = remember(built) {
        built.map { it.safeChartValue() }
    }

    val safePlan = remember(plan) {
        plan.map { it.safeChartValue() }
    }

    val maxValue = max(
        max(safeBuilt.max(), safePlan.max()),
        1f,
    )

    val windowInfo = LocalWindowInfo.current

    var visible by remember {
        mutableStateOf(false)
    }

    val reveal = remember {
        Animatable(0f)
    }

    LaunchedEffect(visible, restartKey) {
        if (visible) {
            reveal.snapTo(0f)

            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 2500,
                    easing = LinearEasing,
                ),
            )
        }
    }

    val arrived by remember {
        derivedStateOf {
            reveal.value >= 1f
        }
    }

    // The pulse animation only runs after the moving dot arrives.
    val pulse = remember {
        Animatable(0f)
    }

    LaunchedEffect(arrived) {
        if (arrived) {
            pulse.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200),
                    repeatMode = RepeatMode.Restart,
                ),
            )
        } else {
            pulse.snapTo(0f)
        }
    }

    val blue = Color(0xFF005A9E)
    val red = Color(0xFFD92D20)
    val gray = Color(0xFF5B6B75)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.chartHeight)
            .onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInWindow()
                val windowHeight = windowInfo.containerSize.height.toFloat()

                val visibleTop = bounds.top.coerceAtLeast(0f)
                val visibleBottom = bounds.bottom.coerceAtMost(windowHeight)

                val visibleHeight = (visibleBottom - visibleTop)
                    .coerceAtLeast(0f)

                val requiredVisibleHeight = coordinates.size.height * 0.5f

                if (visibleHeight >= requiredVisibleHeight) {
                    visible = true
                }
            },
    ) {
        val labelHeight = dimens.labelSize.toPx()
        val verticalPadding = dimens.rowHeight * 0.15f

        val top = labelHeight * 2f
        val bottom = size.height - labelHeight * 2f

        val markerRadius = dimens.markerRadius.toPx()
        val right = size.width - markerRadius * 2f - verticalPadding.toPx()

        if (right <= 0f || bottom <= top) return@Canvas

        fun point(index: Int, value: Float): Offset {
            val x = right * index / (safeBuilt.size - 1)

            val fraction = (value / maxValue).coerceIn(0f, 1f)
            val y = bottom - (bottom - top) * fraction

            return Offset(x, y)
        }

        fun Path.follow(values: List<Float>) {
            values.forEachIndexed { index, value ->
                val position = point(index, value)

                if (index == 0) {
                    moveTo(position.x, position.y)
                } else {
                    lineTo(position.x, position.y)
                }
            }
        }

        // Highlight the final 25% of the chart.
        val highlightWidth = right * 0.12f
        val bandStart = right - highlightWidth

        drawRect(
            color = Color(0xFFD6ECF8),
            topLeft = Offset(bandStart, top),
            size = Size(
                width = highlightWidth,
                height = bottom - top,
            ),
        )

        // Baseline.
        drawLine(
            color = Color(0xFFE4EAEE),
            start = Offset(0f, bottom),
            end = Offset(size.width, bottom),
            strokeWidth = dimens.axisWidth.toPx(),
        )

        // Measure the built line so the moving dot has constant speed.
        val builtPath = Path().apply {
            follow(safeBuilt)
        }

        val pathMeasure = PathMeasure().apply {
            setPath(builtPath, false)
        }

        val progress = reveal.value.coerceIn(0f, 1f)
        val distance = pathMeasure.length * progress

        val drawnPath = Path()

        if (distance > 0f) {
            pathMeasure.getSegment(
                startDistance = 0f,
                stopDistance = distance,
                destination = drawnPath,
                startWithMoveTo = true,
            )
        }

        val head = if (distance > 0f) {
            pathMeasure.getPosition(distance)
        } else {
            point(0, safeBuilt.first())
        }

        // Draw the plan line and the variance area only up to the moving dot.
        clipRect(
            right = if (progress >= 1f) size.width else head.x,
        ) {
            val gapPath = Path().apply {
                follow(safePlan)

                for (index in safeBuilt.indices.reversed()) {
                    val position = point(index, safeBuilt[index])
                    lineTo(position.x, position.y)
                }

                close()
            }

            drawPath(
                path = gapPath,
                color = gapColor,
            )

            val planPath = Path().apply {
                follow(safePlan)
            }

            drawPath(
                path = planPath,
                color = blue,
                style = Stroke(
                    width = dimens.lineWidth.toPx() * 0.6f,
                    pathEffect = androidx.compose.ui.graphics.PathEffect
                        .dashPathEffect(
                            floatArrayOf(
                                dimens.lineWidth.toPx() * 2f,
                                dimens.lineWidth.toPx() * 2f,
                            ),
                        ),
                ),
            )

            drawCircle(
                color = blue,
                radius = dimens.markerRadius.toPx() * 0.5f,
                center = point(
                    safePlan.lastIndex,
                    safePlan.last(),
                ),
            )
        }

        // Reveal the built line.
        drawPath(
            path = drawnPath,
            color = blue,
            style = Stroke(
                width = dimens.lineWidth.toPx(),
            ),
        )

        // Pulse outside the clipping region so the dot is never cut in half.
        if (arrived) {
            val pulseValue = pulse.value

            drawCircle(
                color = blue.copy(
                    alpha = 0.4f * (1f - pulseValue),
                ),
                radius = markerRadius * (1f + 1.75f * pulseValue),
                center = head,
            )
        }

        drawCircle(
            color = blue,
            radius = markerRadius,
            center = head,
        )

        val behind = (
                safePlan.last() - safeBuilt.last()
                ).roundToInt()

        // Plan label.
        label(
            measurer = measurer,
            text = "Plan ${CounterFormat.percent(safePlan.last())}",
            x = right - verticalPadding.toPx(),
            y = 0f,
            color = gray,
            anchor = 1f,
            fontSize = dimens.labelSize,
        )

        // Behind-plan badge.
        if (showBehindBadge && behind > 0) {
            label(
                measurer = measurer,
                text = "Plan ${CounterFormat.percent(safePlan.last())}",
                x = right - verticalPadding.toPx(),
                y = 0f,
                color = gray,
                anchor = 1f,
                fontSize = dimens.labelSize,
            )
        }

        // Built label.
        label(
            measurer = measurer,
            text = "Plan ${CounterFormat.percent(safePlan.last())}",
            x = right - verticalPadding.toPx(),
            y = 0f,
            color = gray,
            anchor = 1f,
            fontSize = dimens.labelSize,
        )

        // Timeline labels.
        label(
            measurer = measurer,
            text = "Plan ${CounterFormat.percent(safePlan.last())}",
            x = right - verticalPadding.toPx(),
            y = 0f,
            color = gray,
            anchor = 1f,
            fontSize = dimens.labelSize,
        )

        label(
            measurer = measurer,
            text = "Plan ${CounterFormat.percent(safePlan.last())}",
            x = right - verticalPadding.toPx(),
            y = 0f,
            color = gray,
            anchor = 1f,
            fontSize = dimens.labelSize,
        )
    }
}

private fun Float.safeChartValue(): Float =
    if (isFinite()) coerceAtLeast(0f) else 0f
//
//@Preview(
//    name = "Progress Line - Compact",
//    showBackground = true,
//    widthDp = 360,
//)
//@Composable
//private fun ProgressLineChartCompactPreview() {
//    KaiBuildTheme {
//        ProgressLineChart(
//            built = listOf(5f, 12f, 20f, 32f, 45f, 58f, 72f),
//            plan = listOf(8f, 18f, 30f, 42f, 55f, 68f, 85f),
//            startLabel = "Jan 01",
//            endLabel = "Last 30 days",
//        )
//    }
//}
//
//@Preview(
//    name = "Progress Line - Expanded",
//    showBackground = true,
//    widthDp = 840,
//)
//@Composable
//private fun ProgressLineChartExpandedPreview() {
//    KaiBuildTheme {
//        ProgressLineChart(
//            built = listOf(5f, 12f, 20f, 32f, 45f, 58f, 72f),
//            plan = listOf(8f, 18f, 30f, 42f, 55f, 68f, 85f),
//            startLabel = "Jan 01",
//            endLabel = "Last 30 days",
//            dimens = ChartDefaults.dimens().copy(
//                chartHeight = 200.dp,
//            ),
//        )
//    }
//}
