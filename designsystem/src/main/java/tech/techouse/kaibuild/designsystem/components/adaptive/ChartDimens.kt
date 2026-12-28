
package tech.techouse.kaibuild.designsystem.components.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Every chart size in one place.
 *
 * Override individual dimensions with:
 * ChartDefaults.dimens().copy(barHeight = 16.dp)
 */
@Immutable
data class ChartDimens(
    // Bars
    val barHeight: Dp,

    // Lines and markers
    val lineWidth: Dp,
    val markerRadius: Dp,

    // Gauge
    val gaugeStroke: Dp,
    val gaugeMaxWidth: Dp,
    val gaugeLabelSpace: Dp,
    val gaugeLabelOffset: Dp,
    val gaugeBandGap: Dp,

    // Donut
    val donutStroke: Dp,
    val donutSize: Dp,

    // General chart dimensions
    val chartHeight: Dp,
    val trendHeight: Dp,
    val columnHeight: Dp,

    // Timeline
    val timelineStroke: Dp,

    // Sparkline
    val sparklineWidth: Dp,
    val sparklineHeight: Dp,

    // Table and row layouts
    val rowHeight: Dp,

    // Typography
    val textSize: TextUnit,
    val labelSize: TextUnit,

    // Legend
    val legendMarkerSize: Dp,

    // Diverging bar chart
    val divergingLabelWidth: Dp,
    val divergingValueWidth: Dp,
    val axisWidth: Dp,

    // Heatmap
    val heatmapGap: Dp,
    val heatmapCellMinWidth: Dp,
    val heatmapCellHeight: Dp,
    val heatmapNameMinWidth: Dp,
    val heatmapNameMaxWidth: Dp,

    // Plan column chart
    val columnMinWidth: Dp,
    val columnGap: Dp,
)

object ChartDefaults {

    @Composable
    fun dimens(): ChartDimens = LocalKaiLayout.current.pick(
        compact = ChartDimens(
            // Bars
            barHeight = 8.dp,

            // Lines and markers
            lineWidth = 2.dp,
            markerRadius = 4.dp,

            // Gauge
            gaugeStroke = 9.dp,
            gaugeMaxWidth = 180.dp,
            gaugeLabelSpace = 18.dp,
            gaugeLabelOffset = 9.dp,
            gaugeBandGap = 1.5.dp,

            // Donut
            donutStroke = 6.dp,
            donutSize = 60.dp,

            // General chart dimensions
            chartHeight = 120.dp,
            trendHeight = 80.dp,
            columnHeight = 72.dp,

            // Timeline
            timelineStroke = 4.dp,

            // Sparkline
            sparklineWidth = 36.dp,
            sparklineHeight = 18.dp,

            // Table and row layouts
            rowHeight = 28.dp,

            // Typography
            textSize = 11.sp,
            labelSize = 9.sp,

            // Legend
            legendMarkerSize = 8.dp,

            // Diverging bar chart
            divergingLabelWidth = 76.dp,
            divergingValueWidth = 42.dp,
            axisWidth = 1.dp,

            // Heatmap
            heatmapGap = 3.dp,
            heatmapCellMinWidth = 40.dp,
            heatmapCellHeight = 34.dp,
            heatmapNameMinWidth = 80.dp,
            heatmapNameMaxWidth = 140.dp,

            // Plan column chart
            columnMinWidth = 56.dp,
            columnGap = 8.dp,
        ),

        regular = ChartDimens(
            // Bars
            barHeight = 10.dp,

            // Lines and markers
            lineWidth = 2.5.dp,
            markerRadius = 4.5.dp,

            // Gauge
            gaugeStroke = 11.dp,
            gaugeMaxWidth = 220.dp,
            gaugeLabelSpace = 22.dp,
            gaugeLabelOffset = 11.dp,
            gaugeBandGap = 1.5.dp,

            // Donut
            donutStroke = 8.dp,
            donutSize = 72.dp,

            // General chart dimensions
            chartHeight = 140.dp,
            trendHeight = 96.dp,
            columnHeight = 90.dp,

            // Timeline
            timelineStroke = 5.dp,

            // Sparkline
            sparklineWidth = 44.dp,
            sparklineHeight = 22.dp,

            // Table and row layouts
            rowHeight = 32.dp,

            // Typography
            textSize = 12.sp,
            labelSize = 10.sp,

            // Legend
            legendMarkerSize = 10.dp,

            // Diverging bar chart
            divergingLabelWidth = 100.dp,
            divergingValueWidth = 52.dp,
            axisWidth = 1.5.dp,

            // Heatmap
            heatmapGap = 4.dp,
            heatmapCellMinWidth = 44.dp,
            heatmapCellHeight = 40.dp,
            heatmapNameMinWidth = 100.dp,
            heatmapNameMaxWidth = 160.dp,

            // Plan column chart
            columnMinWidth = 72.dp,
            columnGap = 12.dp,
        ),

        spacious = ChartDimens(
            // Bars
            barHeight = 14.dp,

            // Lines and markers
            lineWidth = 3.5.dp,
            markerRadius = 6.dp,

            // Gauge
            gaugeStroke = 18.dp,
            gaugeMaxWidth = 300.dp,
            gaugeLabelSpace = 28.dp,
            gaugeLabelOffset = 14.dp,
            gaugeBandGap = 2.dp,

            // Donut
            donutStroke = 12.dp,
            donutSize = 104.dp,

            // General chart dimensions
            chartHeight = 200.dp,
            trendHeight = 140.dp,
            columnHeight = 140.dp,

            // Timeline
            timelineStroke = 7.dp,

            // Sparkline
            sparklineWidth = 72.dp,
            sparklineHeight = 32.dp,

            // Table and row layouts
            rowHeight = 44.dp,

            // Typography
            textSize = 14.sp,
            labelSize = 12.sp,

            // Legend
            legendMarkerSize = 12.dp,

            // Diverging bar chart
            divergingLabelWidth = 132.dp,
            divergingValueWidth = 64.dp,
            axisWidth = 2.dp,

            // Heatmap
            heatmapGap = 6.dp,
            heatmapCellMinWidth = 64.dp,
            heatmapCellHeight = 48.dp,
            heatmapNameMinWidth = 120.dp,
            heatmapNameMaxWidth = 180.dp,

            // Plan column chart
            columnMinWidth = 96.dp,
            columnGap = 16.dp,
        ),
    )
}
