
package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.components.adaptive.LocalKaiLayout
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * All values are percentages of the contract.
 */
@Immutable
data class InvoiceItem(
    val name: String,
    val built: Float,
    val plan: Float,
    val invoiced: Float,
)

@Composable
fun InvoiceBulletChart(
    items: List<InvoiceItem>,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    restartKey: Int = 0,
    scaleMax: Float = 75f,
    onClick: (InvoiceItem) -> Unit = {},
) {
    require(scaleMax.isFinite() && scaleMax > 0f) {
        "scaleMax must be a finite value greater than zero."
    }

    if (items.isEmpty()) return

    val layout = LocalKaiLayout.current

    val fontSize = dimens.textSize
    val gap = dimens.rowHeight * 0.35f

    val (progress, reveal) = rememberReveal(
        durationMillis = 1200,
        restartKey = restartKey,
    )

    val pulse by rememberInfiniteTransition(
        label = "invoice_ahead_transition",
    ).animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "invoice_ahead_pulse",
    )

    val blue = Color(0xFF005A9E)
    val red = Color(0xFFD92D20)
    val ink = Color(0xFF102A3A)
    val track = Color(0xFFEEF2F4)
    val plannedTrack = Color(0xFFFFCDCD)
    val secondaryText = Color(0xFF5B6B75)

    Column(
        modifier = modifier
            .widthIn(max = layout.contentMaxWidth)
            .fillMaxWidth()
            .then(reveal),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        items.forEach { item ->
            val built = item.built.coerceFiniteIn(0f, scaleMax)
            val plan = item.plan.coerceFiniteIn(0f, scaleMax)
            val invoiced = item.invoiced.coerceFiniteIn(0f, scaleMax)

            val ahead = invoiced > built

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick(item) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.name,
                        modifier = Modifier.weight(1f),
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        color = ink,
                    )

                    Text(
                        text = "Built ${built.roundToInt()}%, " +
                                "invoiced ${invoiced.roundToInt()}%  ›",
                        fontSize = dimens.labelSize,
                        color = if (ahead) red else secondaryText,
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimens.markerRadius * 4.5f),
                ) {
                    val markerRadius = dimens.markerRadius.toPx()
                    val edge = markerRadius * 2.25f

                    val availableWidth = (size.width - edge * 2)
                        .coerceAtLeast(0f)

                    val centerY = size.height / 2f
                    val barHeight = (dimens.barHeight * 0.6f).toPx()
                    val markerStroke = dimens.axisWidth.toPx()

                    fun x(value: Float): Float {
                        val fraction = (value / scaleMax)
                            .coerceIn(0f, 1f)

                        return edge +
                                availableWidth * fraction * progress.value
                    }

                    fun segment(
                        from: Float,
                        to: Float,
                        color: Color,
                    ) {
                        val left = min(from, to)
                        val right = max(from, to)

                        drawRect(
                            color = color,
                            topLeft = Offset(
                                x = left,
                                y = centerY - barHeight / 2f,
                            ),
                            size = Size(
                                width = (right - left).coerceAtLeast(0f),
                                height = barHeight,
                            ),
                        )
                    }

                    val builtX = x(built)
                    val planX = x(plan)
                    val invoicedX = x(invoiced)

                    // Full chart track.
                    segment(
                        from = edge,
                        to = edge + availableWidth,
                        color = track,
                    )

                    // Difference between built and planned progress.
                    segment(
                        from = builtX,
                        to = planX,
                        color = plannedTrack,
                    )

                    // Actual built progress.
                    segment(
                        from = edge,
                        to = builtX,
                        color = blue,
                    )

                    // Planned progress marker.
                    drawLine(
                        color = ink,
                        start = Offset(
                            x = planX,
                            y = centerY - markerRadius * 1.5f,
                        ),
                        end = Offset(
                            x = planX,
                            y = centerY + markerRadius * 1.5f,
                        ),
                        strokeWidth = markerStroke,
                    )

                    val invoiceMarker = Offset(
                        x = invoicedX,
                        y = centerY,
                    )

                    // Pulse only after the reveal animation completes.
                    if (ahead && progress.value >= 1f) {
                        drawCircle(
                            color = red.copy(
                                alpha = 0.4f * (1f - pulse),
                            ),
                            radius = markerRadius * (1f + 1.25f * pulse),
                            center = invoiceMarker,
                        )
                    }

                    // Invoiced progress marker.
                    drawCircle(
                        color = if (ahead) red else Color.White,
                        radius = markerRadius,
                        center = invoiceMarker,
                    )

                    if (!ahead) {
                        drawCircle(
                            color = ink,
                            radius = markerRadius,
                            center = invoiceMarker,
                            style = Stroke(markerStroke),
                        )
                    }
                }
            }
        }
    }
}

private fun Float.coerceFiniteIn(
    minimum: Float,
    maximum: Float,
): Float = if (isFinite()) {
    coerceIn(minimum, maximum)
} else {
    minimum
}

@Preview(
    name = "Invoice Bullet Chart - Compact",
    showBackground = true,
    widthDp = 360,
)
@Composable
private fun InvoiceBulletChartCompactPreview() {
    InvoiceBulletChart(
        items = previewInvoiceItems,
        scaleMax = 75f,
    )
}

@Preview(
    name = "Invoice Bullet Chart - Expanded",
    showBackground = true,
    widthDp = 840,
)
@Composable
private fun InvoiceBulletChartExpandedPreview() {
    InvoiceBulletChart(
        items = previewInvoiceItems,
        scaleMax = 75f,
    )
}

private val previewInvoiceItems = listOf(
    InvoiceItem(
        name = "Foundation Works",
        built = 45f,
        plan = 55f,
        invoiced = 48f,
    ),
    InvoiceItem(
        name = "Structural Works",
        built = 62f,
        plan = 58f,
        invoiced = 68f,
    ),
    InvoiceItem(
        name = "Finishing Works",
        built = 25f,
        plan = 40f,
        invoiced = 22f,
    ),
)
