
package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun AnimationScreenTest() {

    // ---------------------------------------------------------
    // Adaptive dimensions
    // ---------------------------------------------------------

    val dimens = ChartDefaults.dimens()

    // ---------------------------------------------------------
    // Animation states
    // ---------------------------------------------------------

    var animationTarget by remember { mutableFloatStateOf(0f) }
    var bulletProgress by remember { mutableFloatStateOf(0f) }
    var bulletPlan by remember { mutableFloatStateOf(0f) }
    var donutPercent by remember { mutableFloatStateOf(0f) }
    var gaugeValue by remember { mutableFloatStateOf(0f) }

    var columnAnimation by remember { mutableIntStateOf(0) }
    var lineAnimation by remember { mutableIntStateOf(0) }

    var behindLineReplay by remember { mutableIntStateOf(0) }
    var onPlanLineReplay by remember { mutableIntStateOf(0) }
    var sparklineReplay by remember { mutableIntStateOf(0) }
    var trendReplay by remember { mutableIntStateOf(0) }
    var divergingReplay by remember { mutableIntStateOf(0) }
    var forecastReplay by remember { mutableIntStateOf(0) }
    var heatmapReplay by remember { mutableIntStateOf(0) }
    var invoiceReplay by remember { mutableIntStateOf(0) }
    var monthTableReplay by remember { mutableIntStateOf(0) }

    var selectedHeatmapCell by remember {
        mutableStateOf<Pair<Int, Int>?>(null)
    }

    var selectedInvoice by remember {
        mutableStateOf<InvoiceItem?>(null)
    }

    val animatedProgress by rememberChartAnimation(
        target = animationTarget,
        durationMillis = 1200,
    )

    // ---------------------------------------------------------
    // Sample chart data
    // ---------------------------------------------------------

    val columnItems = remember(columnAnimation) {
        listOf(
            ColumnItem(
                name = "Foundation",
                built = if (columnAnimation == 0) 65f else 85f,
                plan = 90f,
                color = Color(0xFF005A9E),
            ),
            ColumnItem(
                name = "Structure",
                built = if (columnAnimation == 0) 45f else 72f,
                plan = 80f,
                color = Color(0xFF16A36A),
            ),
            ColumnItem(
                name = "Finishing",
                built = if (columnAnimation == 0) 30f else 55f,
                plan = 70f,
                color = Color(0xFFDA8B22),
            ),
            ColumnItem(
                name = "Electrical",
                built = if (columnAnimation == 0) 20f else 48f,
                plan = 60f,
                color = Color(0xFF805AD5),
            ),
        )
    }

    val builtLine = remember(lineAnimation) {
        if (lineAnimation == 0) {
            listOf(10f, 20f, 32f, 40f, 52f, 61f)
        } else {
            listOf(10f, 25f, 38f, 55f, 68f, 82f)
        }
    }

    val planLine = remember {
        listOf(12f, 28f, 42f, 58f, 72f, 90f)
    }

    val nearPlanBuilt = remember {
        listOf(
            0f, 2f, 3f, 12f, 12f, 13f,
            17f, 19f, 24f, 25f, 25f, 25f,
        )
    }

    val nearPlanTarget = remember {
        listOf(
            0f, 2f, 3f, 14f, 18f, 21f,
            22f, 23f, 26f, 26f, 26f, 26f,
        )
    }

    val chartLegendItems = remember {
        listOf(
            "Built" to Color(0xFF005A9E),
            "Plan" to Color(0xFF7B8992),
        )
    }

    val sparklineValues = remember(sparklineReplay) {
        if (sparklineReplay % 2 == 0) {
            listOf(2f, 4f, 3f, 7f, 6f, 9f, 12f)
        } else {
            listOf(2f, 3f, 5f, 4f, 8f, 11f, 14f)
        }
    }

    val trendValues = remember {
        listOf(12f, 18f, 15f, 24f, 22f, 30f)
    }

    val trendLabels = remember {
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun")
    }

    val divergingItems = remember {
        listOf(
            "Schedule" to 18f,
            "Cost" to -12f,
            "Quality" to 8f,
            "Resources" to -20f,
        )
    }

    // ---------------------------------------------------------
    // Heatmap data
    // ---------------------------------------------------------

    val heatmapColumns = remember {
        listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
        )
    }

    val heatmapRows = remember {
        listOf(
            HeatRow(
                "Design",
                listOf(
                    HeatCell("92%", HeatLevel.Good),
                    HeatCell("85%", HeatLevel.Good),
                    HeatCell("78%", HeatLevel.Warning),
                    HeatCell("95%", HeatLevel.Good),
                    HeatCell("88%", HeatLevel.Good),
                    HeatCell("72%", HeatLevel.Warning),
                    HeatCell("90%", HeatLevel.Good),
                    HeatCell("94%", HeatLevel.Good),
                    HeatCell("65%", HeatLevel.Watch),
                    HeatCell("91%", HeatLevel.Good),
                    HeatCell("96%", HeatLevel.Good),
                    HeatCell("98%", HeatLevel.Good),
                ),
            ),
            HeatRow(
                "Development",
                listOf(
                    HeatCell("65%", HeatLevel.Warning),
                    HeatCell("72%", HeatLevel.Warning),
                    HeatCell("88%", HeatLevel.Good),
                    HeatCell("91%", HeatLevel.Good),
                    HeatCell("45%", HeatLevel.Bad),
                    HeatCell("52%", HeatLevel.Bad),
                    HeatCell("78%", HeatLevel.Warning),
                    HeatCell("82%", HeatLevel.Good),
                    HeatCell("90%", HeatLevel.Good),
                    HeatCell("93%", HeatLevel.Good),
                    HeatCell("95%", HeatLevel.Good),
                    HeatCell("97%", HeatLevel.Good),
                ),
            ),
            HeatRow(
                "Testing",
                listOf(
                    HeatCell("40%", HeatLevel.ActNow),
                    HeatCell("55%", HeatLevel.Bad),
                    HeatCell("68%", HeatLevel.Warning),
                    HeatCell("75%", HeatLevel.Warning),
                    HeatCell("82%", HeatLevel.Good),
                    HeatCell("91%", HeatLevel.Good),
                    HeatCell("87%", HeatLevel.Good),
                    HeatCell("92%", HeatLevel.Good),
                    HeatCell("96%", HeatLevel.Good),
                    HeatCell("98%", HeatLevel.Good),
                    HeatCell("99%", HeatLevel.Good),
                    HeatCell("99%", HeatLevel.Good),
                ),
            ),
            HeatRow(
                "Deployment",
                listOf(
                    HeatCell("30%", HeatLevel.Bad),
                    HeatCell("42%", HeatLevel.Bad),
                    HeatCell("50%", HeatLevel.Watch),
                    HeatCell("65%", HeatLevel.Warning),
                    HeatCell("70%", HeatLevel.Warning),
                    HeatCell("80%", HeatLevel.Good),
                    HeatCell("85%", HeatLevel.Good),
                    HeatCell("88%", HeatLevel.Good),
                    HeatCell("91%", HeatLevel.Good),
                    HeatCell("94%", HeatLevel.Good),
                    HeatCell("97%", HeatLevel.Good),
                    HeatCell("99%", HeatLevel.Good),
                ),
            ),
            HeatRow(
                "Documentation",
                listOf(
                    HeatCell("95%", HeatLevel.Good),
                    HeatCell("90%", HeatLevel.Good),
                    HeatCell("85%", HeatLevel.Good),
                    HeatCell("70%", HeatLevel.Warning),
                    HeatCell("60%", HeatLevel.Warning),
                    HeatCell("45%", HeatLevel.ActSoon),
                    HeatCell("55%", HeatLevel.Bad),
                    HeatCell("72%", HeatLevel.Warning),
                    HeatCell("85%", HeatLevel.Good),
                    HeatCell("90%", HeatLevel.Good),
                    HeatCell("95%", HeatLevel.Good),
                    HeatCell("98%", HeatLevel.Good),
                ),
            ),
        )
    }

    // ---------------------------------------------------------
    // Invoice data
    // ---------------------------------------------------------

    val invoiceItems = remember {
        listOf(
            InvoiceItem(
                name = "Structural Works",
                built = 65f,
                plan = 75f,
                invoiced = 72f,
            ),
            InvoiceItem(
                name = "Electrical Works",
                built = 48f,
                plan = 60f,
                invoiced = 35f,
            ),
            InvoiceItem(
                name = "Mechanical Works",
                built = 72f,
                plan = 65f,
                invoiced = 82f,
            ),
            InvoiceItem(
                name = "Finishing Works",
                built = 30f,
                plan = 55f,
                invoiced = 30f,
            ),
            InvoiceItem(
                name = "External Works",
                built = 58f,
                plan = 70f,
                invoiced = 76f,
            ),
        )
    }

    // ---------------------------------------------------------
    // Screen
    // ---------------------------------------------------------

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 24.dp,
                vertical = 20.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {

        // Header
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Animation Screen Test",
                style = MaterialTheme.typography.headlineMedium,
            )

            Text(
                text = "Interactive previews of the KaiBuild chart components.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // 1. Animated Linear Progress
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "1. Animated Linear Progress",
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
            ) {
                drawRoundRect(
                    color = Color.LightGray,
                    cornerRadius = CornerRadius(size.height / 2),
                )

                drawRoundRect(
                    color = Color(0xFFE53935),
                    size = size.copy(
                        width = size.width *
                                animatedProgress.coerceIn(0f, 1f),
                    ),
                    cornerRadius = CornerRadius(size.height / 2),
                )
            }

            Text(
                text = "${(animatedProgress * 100).toInt()}%",
                style = MaterialTheme.typography.headlineMedium,
            )

            Button(
                onClick = {
                    animationTarget =
                        if (animationTarget == 0f) 0.23f else 0f
                },
            ) {
                Text("Animate Progress")
            }
        }

        // 2. Bullet Progress Bar
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "2. Bullet Progress Bar",
                style = MaterialTheme.typography.titleMedium,
            )

            BulletProgressBar(
                progress = bulletProgress,
                plan = bulletPlan,
            )

            Text(
                text = "Built: ${(bulletProgress * 100).toInt()}% | " +
                        "Plan: ${(bulletPlan * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
            )

            Button(
                onClick = {
                    val activate = bulletProgress == 0f
                    bulletProgress = if (activate) 0.23f else 0f
                    bulletPlan = if (activate) 0.43f else 0f
                },
            ) {
                Text("Animate Bullet Progress")
            }
        }

        // 3. Donut Chart
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "3. Donut Chart",
                style = MaterialTheme.typography.titleMedium,
            )

            DonutChart(
                percent = donutPercent,
                color = Color(0xFFE53935),
                diameter = dimens.donutSize,
            )

            Button(
                onClick = {
                    donutPercent = if (donutPercent == 0f) 61f else 0f
                },
            ) {
                Text("Animate Donut Chart")
            }
        }

        // 4. Gauge Chart
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "4. Gauge Chart",
                style = MaterialTheme.typography.titleMedium,
            )

            GaugeChart(
                value = gaugeValue,
                bands = listOf(
                    GaugeBand(0f, 30f, Color(0xFFEF5350)),
                    GaugeBand(30f, 70f, Color(0xFFFFC107)),
                    GaugeBand(70f, 100f, Color(0xFF4CAF50)),
                ),
            )

            Text(
                text = "Current Value: ${gaugeValue.toInt()}",
                style = MaterialTheme.typography.bodyMedium,
            )

            Button(
                onClick = {
                    gaugeValue = if (gaugeValue == 0f) 78f else 0f
                },
            ) {
                Text("Animate Gauge")
            }
        }

        // 5. Plan Column Chart
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "5. Plan Column Chart",
                style = MaterialTheme.typography.titleMedium,
            )

            PlanColumnChart(items = columnItems)

            ChartLegend(
                items = listOf(
                    "Built" to Color(0xFF005A9E),
                    "Plan" to Color(0xFFFFCDCD),
                ),
            )

            Button(
                onClick = {
                    columnAnimation = 1 - columnAnimation
                },
            ) {
                Text("Animate Columns")
            }
        }

        // 6. Progress Line Chart - Behind Plan
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "6. Progress Line Chart - Behind Plan",
                style = MaterialTheme.typography.titleMedium,
            )

            ProgressLineChart(
                built = builtLine,
                plan = planLine,
                startLabel = "Jan",
                endLabel = "Jun",
                gapColor = Color(0x1AD92D20),
                showBehindBadge = true,
                restartKey = behindLineReplay,
            )

            ChartLegend(items = chartLegendItems)

            Button(
                onClick = {
                    lineAnimation = 1 - lineAnimation
                    behindLineReplay++
                },
            ) {
                Text("Change Data & Replay")
            }

            Button(
                onClick = {
                    behindLineReplay++
                },
            ) {
                Text("Replay Behind-Plan Animation")
            }
        }

        // 7. Progress Line Chart - Nearly on Plan
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "7. Progress Line Chart - Nearly on Plan",
                style = MaterialTheme.typography.titleMedium,
            )

            ProgressLineChart(
                built = nearPlanBuilt,
                plan = nearPlanTarget,
                startLabel = "Oct 2025",
                endLabel = "Sep 2026",
                gapColor = Color(0x22334A5C),
                showBehindBadge = false,
                restartKey = onPlanLineReplay,
            )

            ChartLegend(items = chartLegendItems)

            Button(
                onClick = {
                    onPlanLineReplay++
                },
            ) {
                Text("Replay Nearly-on-Plan Animation")
            }
        }

        // 8. Sparkline
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "8. Sparkline",
                style = MaterialTheme.typography.titleMedium,
            )

            Sparkline(
                values = sparklineValues,
                endColor = Color(0xFF16A36A),
                restartKey = sparklineReplay,
            )

            Button(
                onClick = {
                    sparklineReplay++
                },
            ) {
                Text("Change Data & Replay Sparkline")
            }
        }

        // 9. Trend Chart
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "9. Trend Chart",
                style = MaterialTheme.typography.titleMedium,
            )

            TrendChart(
                values = trendValues,
                labels = trendLabels,
                restartKey = trendReplay,
            )

            Button(
                onClick = {
                    trendReplay++
                },
            ) {
                Text("Replay Trend Chart")
            }
        }

        // 10. Diverging Bar Chart
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "10. Diverging Bar Chart",
                style = MaterialTheme.typography.titleMedium,
            )

            DivergingBarChart(
                items = divergingItems,
                restartKey = divergingReplay,
            )

            Button(
                onClick = {
                    divergingReplay++
                },
            ) {
                Text("Replay Diverging Bars")
            }
        }

        // 11. Forecast Timeline
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "11. Forecast Timeline",
                style = MaterialTheme.typography.titleMedium,
            )

            ForecastTimeline(
                start = LocalDate.of(2026, 1, 1),
                today = LocalDate.of(2026, 5, 15),
                contract = LocalDate.of(2026, 7, 1),
                forecast = LocalDate.of(2026, 8, 15),
                restartKey = forecastReplay,
            )

            ChartLegend(
                items = listOf(
                    "Completed" to Color(0xFF005A9E),
                    "Remaining" to Color(0xFFD5DEE4),
                    "Delay" to Color(0xFFD92D20),
                ),
            )

            Button(
                onClick = {
                    forecastReplay++
                },
            ) {
                Text("Replay Forecast Animation")
            }
        }

        // 12. Heatmap Table
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "12. Heatmap Table",
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = "Monthly performance and risk overview",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            HeatmapTable(
                columns = heatmapColumns,
                rows = heatmapRows,
                restartKey = heatmapReplay,
                onCellClick = { row, column ->
                    selectedHeatmapCell = row to column
                },
            )

            selectedHeatmapCell?.let { (row, column) ->
                Text(
                    text = "${heatmapRows[row].name} · " +
                            "${heatmapColumns[column]} · " +
                            heatmapRows[row].cells[column].text,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = {
                    heatmapReplay++
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Replay Heatmap Animation")
            }
        }

        // 13. Invoice Bullet Chart
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "13. Invoice Bullet Chart",
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = "Built progress compared with planned and invoiced values",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            InvoiceBulletChart(
                items = invoiceItems,
                scaleMax = 100f,
                restartKey = invoiceReplay,
                onClick = { item ->
                    selectedInvoice = item
                },
            )

            selectedInvoice?.let { item ->
                Text(
                    text = "${item.name}: " +
                            "Built ${item.built}%, " +
                            "Plan ${item.plan}%, " +
                            "Invoiced ${item.invoiced}%",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = {
                    invoiceReplay++
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Replay Invoice Animation")
            }
        }

        // 14. Month Table
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "14. Month Table",
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = "Monthly performance with staggered row and color animations",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            MonthTable(
                columns = heatmapColumns,
                rows = heatmapRows,
                restartKey = monthTableReplay,
                onCellClick = { row, column ->
                    selectedHeatmapCell = row to column
                },
            )

            Button(
                onClick = {
                    monthTableReplay++
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Replay Month Table Animation")
            }
        }
    }
}

// -------------------------------------------------------------
// Preview
// -------------------------------------------------------------

@Preview(
    name = "Animation Screen Test",
    showBackground = true,
    showSystemUi = true,
    widthDp = 400,
    heightDp = 900,
)
@Composable
private fun AnimationScreenTestPreview() {
    KaiBuildTheme {
        AnimationScreenTest()
    }
}
