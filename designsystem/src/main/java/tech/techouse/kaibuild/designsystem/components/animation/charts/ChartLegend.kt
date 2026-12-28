package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens

@Composable
fun ChartLegend(
    items: List<Pair<String, Color>>,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    markerSize: Dp = dimens.labelSize.value.dp,
    horizontalSpacing: Dp = 10.dp,
    verticalSpacing: Dp = 6.dp,
    markerLabelSpacing: Dp = 4.dp,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
    ) {
        items.forEach { [label, color] ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(markerSize)
                        .background(color),
                )

                Spacer(Modifier.width(markerLabelSpacing))

                Text(
                    text = label,
                    fontSize = dimens.labelSize,
                )
            }
        }
    }
}

internal fun DrawScope.label(
    measurer: TextMeasurer,
    text: String,
    x: Float,
    y: Float,
    color: Color,
    anchor: Float = 0.5f,
    pill: Color? = null,
    fontSize: androidx.compose.ui.unit.TextUnit = 9.sp,
    pillPadding: Dp = 5.dp,
) {
    val layout = measurer.measure(
        text = text,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
        ),
    )

    val pad = pillPadding.toPx()
    val left = (x - layout.size.width * anchor)
        .coerceIn(
            0f,
            (size.width - layout.size.width).coerceAtLeast(0f),
        )

    if (pill != null) {
        val topLeft = Offset(left - pad, y - pad / 2)
        val box = Size(
            width = layout.size.width + pad * 2,
            height = layout.size.height + pad,
        )
        val corner = CornerRadius(box.height / 2)

        drawRoundRect(
            color = Color.White,
            topLeft = topLeft,
            size = box,
            cornerRadius = corner,
        )

        drawRoundRect(
            color = pill,
            topLeft = topLeft,
            size = box,
            cornerRadius = corner,
            style = Stroke(1.dp.toPx()),
        )
    }

    drawText(
        textLayoutResult = layout,
        topLeft = Offset(left, y),
    )
}
