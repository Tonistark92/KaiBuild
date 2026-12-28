package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.components.adaptive.LocalKaiLayout
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import kotlin.math.max

/**
 * [built] and [plan] are percentages of the contract.
 */
data class ColumnItem(
    val name: String,
    val built: Float,
    val plan: Float,
    val color: Color,
)

@Composable
fun PlanColumnChart(
    items: List<ColumnItem>,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    columnHeight: Dp = dimens.columnHeight,
    planColor: Color = Color(0xFFFFCDCD),
) {
    if (items.isEmpty()) return

    val layout = LocalKaiLayout.current

    val maxValue = items.maxOf { item ->
        max(
            item.built.safeChartValue(),
            item.plan.safeChartValue(),
        )
    }.coerceAtLeast(1f)

    BoxWithConstraints(
        modifier = modifier
            .widthIn(max = layout.contentMaxWidth)
            .fillMaxWidth(),
    ) {
        val gap = dimens.columnGap
        val minimumWidth = dimens.columnMinWidth

        val availableWidth = (
                maxWidth - gap * (items.size - 1)
                ).coerceAtLeast(0.dp)

        val naturalColumnWidth = availableWidth / items.size

        val needsScrolling = naturalColumnWidth < minimumWidth

        val rowWidth = if (needsScrolling) {
            minimumWidth * items.size + gap * (items.size - 1)
        } else {
            maxWidth
        }

        val scrollState = rememberScrollState()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (needsScrolling) {
                        Modifier.horizontalScroll(scrollState)
                    } else {
                        Modifier
                    },
                ),
            horizontalArrangement = Arrangement.Start,
        ) {
            Row(
                modifier = Modifier.width(rowWidth),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                items.forEachIndexed { index, item ->
                    key(item.name, index) {
                        val builtTarget = item.built.safeChartValue()
                        val planTarget = item.plan.safeChartValue()

                        val built by rememberChartAnimation(builtTarget)
                        val plan by rememberChartAnimation(planTarget)

                        Column(
                            modifier = if (needsScrolling) {
                                Modifier.width(minimumWidth)
                            } else {
                                Modifier.weight(1f)
                            },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(columnHeight),
                            ) {
                                val chartMax = maxValue
                                val builtValue = built.coerceIn(0f, chartMax)
                                val planValue = plan.coerceIn(0f, chartMax)

                                fun drawColumn(
                                    value: Float,
                                    color: Color,
                                ) {
                                    val fraction = (
                                            value / chartMax
                                            ).coerceIn(0f, 1f)

                                    val barHeight = size.height * fraction

                                    drawRect(
                                        color = color,
                                        topLeft = Offset(
                                            x = 0f,
                                            y = size.height - barHeight,
                                        ),
                                        size = Size(
                                            width = size.width,
                                            height = barHeight,
                                        ),
                                    )
                                }

                                // Planned progress is the background bar.
                                drawColumn(
                                    value = planValue,
                                    color = planColor,
                                )

                                // Built progress overlays the planned bar.
                                drawColumn(
                                    value = builtValue,
                                    color = item.color,
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(
                                    dimens.rowHeight * 0.15f,
                                ),
                            )

                            Text(
                                text = CounterFormat.percent(built),
                                style = LocalTextStyle.current.copy(
                                    fontSize = dimens.textSize,
                                    fontFeatureSettings = "tnum",
                                ),
                                fontWeight = FontWeight.Bold,
                            )


                            Spacer(
                                modifier = Modifier.height(
                                    dimens.rowHeight * 0.15f,
                                ),
                            )

                            Text(
                                text = "of ${CounterFormat.percent(plan)}",
                                style = LocalTextStyle.current.copy(
                                    fontSize = dimens.labelSize,
                                    color = Color(0xFF5B6B75),
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Float.safeChartValue(): Float =
    if (isFinite()) coerceAtLeast(0f) else 0f

@Preview(
    name = "Plan Columns - Compact",
    showBackground = true,
    widthDp = 360,
)
@Composable
private fun PlanColumnChartCompactPreview() {
    KaiBuildTheme {
        PlanColumnChart(
            items = previewColumnItems.take(3),
        )
    }
}

@Preview(
    name = "Plan Columns - Many Items",
    showBackground = true,
    widthDp = 360,
)
@Composable
private fun PlanColumnChartManyItemsPreview() {
    KaiBuildTheme {
        PlanColumnChart(
            items = previewColumnItems,
        )
    }
}

@Preview(
    name = "Plan Columns - Expanded",
    showBackground = true,
    widthDp = 840,
)
@Composable
private fun PlanColumnChartExpandedPreview() {
    KaiBuildTheme {
        PlanColumnChart(
            items = previewColumnItems,
        )
    }
}

private val previewColumnItems = listOf(
    ColumnItem(
        name = "Design",
        built = 85f,
        plan = 90f,
        color = Color(0xFF005A9E),
    ),
    ColumnItem(
        name = "Development",
        built = 65f,
        plan = 75f,
        color = Color(0xFF00875A),
    ),
    ColumnItem(
        name = "Testing",
        built = 40f,
        plan = 55f,
        color = Color(0xFF7B61A8),
    ),
    ColumnItem(
        name = "Deployment",
        built = 25f,
        plan = 35f,
        color = Color(0xFFE09B32),
    ),
    ColumnItem(
        name = "Documentation",
        built = 15f,
        plan = 30f,
        color = Color(0xFF008C95),
    ),
)
