package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.techouse.kaibuild.designsystem.components.adaptive.LocalKaiLayout
import tech.techouse.kaibuild.designsystem.components.adaptive.pick

private val Ink = Color(0xFF102A3A)

// Animation timing in milliseconds.
private const val STAGGER = 70f   // delay between rows
private const val SLIDE = 350f
private const val COLOR_DELAY = 250f
private const val DIAGONAL = 60f  // delay between color diagonals
private const val COLOR = 350f

enum class HeatLevel(
    val color: Color,
    val textColor: Color = Ink,
    val pulses: Boolean = false,
) {
    None(Color(0xFFEEF2F4)),
    Good(Color(0xFFD3EBDF)),
    Warning(Color(0xFFFFEDC7)),
    Bad(Color(0xFFFFCDCD)),
    Watch(Color(0xFFFADB8F)),
    ActSoon(Color(0xFFB7770D)),
    ActNow(Color(0xFFD92D20), textColor = Color.White, pulses = true),
}

data class HeatCell(
    val text: String = "",
    val level: HeatLevel = HeatLevel.None,
)

data class HeatRow(
    val name: String,
    val cells: List<HeatCell>,
)

@Composable
fun HeatmapTable(
    columns: List<String>,
    rows: List<HeatRow>,
    modifier: Modifier = Modifier,
    showRowArrow: Boolean = true,
    restartKey: Int = 0,
    onRowClick: (row: Int) -> Unit = {},
    onCellClick: (row: Int, column: Int) -> Unit = { _, _ -> },
) {
    if (columns.isEmpty()) return

    require(rows.all { it.cells.size == columns.size }) {
        "Every HeatRow must contain exactly ${columns.size} cells."
    }

    val layout = LocalKaiLayout.current
    val gap = layout.pick(compact = 3.dp, regular = 4.dp, spacious = 6.dp)
    val cellHeight = layout.pick(compact = 34.dp, regular = 40.dp, spacious = 48.dp)
    val minCellWidth = layout.pick(compact = 40.dp, regular = 44.dp, spacious = 64.dp)
    val fontSize = layout.pick(compact = 11.sp, regular = 12.sp, spacious = 14.sp)

    val total = maxOf(
        (rows.size - 1).coerceAtLeast(0) * STAGGER + SLIDE,
        COLOR_DELAY + (rows.size + columns.size - 2).coerceAtLeast(0) * DIAGONAL + COLOR,
    )
    val [progress, reveal] = rememberReveal(
        durationMillis = total.toInt(),
        restartKey = restartKey,
    )
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f

    fun phase(delay: Float, duration: Float): Float = FastOutSlowInEasing.transform(
        ((progress.value * total - delay) / duration).coerceIn(0f, 1f),
    )

    // side: -1 slides in from the start, +1 from the end.
    fun Modifier.slideIn(row: Int, side: Float): Modifier = graphicsLayer {
        val t = phase(row * STAGGER, SLIDE)
        translationX = side * direction * 40.dp.toPx() * (1f - t)
        alpha = t
    }

    val pulse by rememberInfiniteTransition(label = "heat").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "heat",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = layout.contentMaxWidth)
            .fillMaxWidth()
            .then(reveal),
    ) {
        val nameWidth = (maxWidth * 0.3f).coerceIn(80.dp, 180.dp)
        val cellWidth = ((maxWidth - nameWidth - gap * columns.size) / columns.size)
            .coerceAtLeast(minCellWidth)

        Column(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.Bottom,
            ) {
                Spacer(Modifier.width(nameWidth))
                columns.forEach { column ->
                    BasicText(
                        text = column,
                        modifier = Modifier.width(cellWidth),
                        style = TextStyle(
                            fontSize = fontSize * 0.85f,
                            lineHeight = fontSize,
                            textAlign = TextAlign.Center,
                            color = Ink,
                        ),
                        maxLines = 2,
                    )
                }
            }

            rows.forEachIndexed { rowIndex, row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .width(nameWidth)
                            .heightIn(min = cellHeight)
                            .slideIn(rowIndex, -1f)
                            .clickable { onRowClick(rowIndex) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText(
                            text = row.name,
                            modifier = Modifier.weight(1f),
                            style = TextStyle(fontSize = fontSize, color = Ink),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (showRowArrow) {
                            BasicText(text = "›", style = TextStyle(fontSize = fontSize * 1.4f))
                        }
                    }

                    row.cells.forEachIndexed { columnIndex, cell ->
                        fun fill() = phase(COLOR_DELAY + (rowIndex + columnIndex) * DIAGONAL, COLOR)

                        Box(
                            modifier = Modifier
                                .width(cellWidth)
                                .heightIn(min = cellHeight)
                                .slideIn(rowIndex, 1f)
                                .clip(RoundedCornerShape(4.dp))
                                .drawBehind {
                                    val t = fill()
                                    var color = lerp(HeatLevel.None.color, cell.level.color, t)
                                    if (cell.level.pulses && t >= 1f) {
                                        color = lerp(color, Color.White, 0.3f * pulse)
                                    }
                                    drawRect(color)
                                }
                                .clickable { onCellClick(rowIndex, columnIndex) },
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                text = cell.text,
                                style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.Bold),
                                color = { lerp(Ink, cell.level.textColor, fill()) },
                            )
                        }
                    }
                }
            }
        }
    }
}