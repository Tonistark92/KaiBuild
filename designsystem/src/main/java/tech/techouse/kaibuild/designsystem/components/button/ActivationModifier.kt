package tech.techouse.kaibuild.designsystem.components.button

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import kotlin.math.PI
import kotlin.math.sin

enum class ActivationStyle { Shine, Pulse, Pop }

@Composable
fun Modifier.activationEffect(
    enabled: Boolean,
    style: ActivationStyle = ActivationStyle.Shine,
): Modifier {
    val progress = remember { Animatable(1f) }
    var wasEnabled by remember { mutableStateOf(enabled) }
    val ringColor = KaiBuildTheme.colors.action.primary
    val corner = KaiBuildTheme.spacing.small // same as KaiButton's shape

    LaunchedEffect(enabled) {
        val activated = enabled && !wasEnabled
        wasEnabled = enabled
        if (activated) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        } else {
            progress.snapTo(1f)
        }
    }

    return this
        .graphicsLayer {
            if (style == ActivationStyle.Pop) {
                val scale = 1f + 0.06f * sin(progress.value * PI).toFloat()
                scaleX = scale
                scaleY = scale
            }
        }
        .drawWithContent {
            drawContent()
            val p = progress.value
            if (p >= 1f) return@drawWithContent
            val radius = CornerRadius(corner.toPx())

            when (style) {
                ActivationStyle.Shine -> {
                    val band = size.width * 0.3f
                    val x = -band + (size.width + band) * p
                    val path = Path().apply {
                        addRoundRect(RoundRect(size.toRect(), radius))
                    }
                    clipPath(path) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.45f),
                                    Color.Transparent,
                                ),
                                startX = x,
                                endX = x + band,
                            ),
                        )
                    }
                }

                ActivationStyle.Pulse -> {
                    val grow = 10.dp.toPx() * p
                    drawRoundRect(
                        color = ringColor.copy(alpha = 1f - p),
                        topLeft = Offset(-grow, -grow),
                        size = Size(size.width + grow * 2, size.height + grow * 2),
                        cornerRadius = CornerRadius(corner.toPx() + grow),
                        style = Stroke(2.dp.toPx()),
                    )
                }

                ActivationStyle.Pop -> Unit
            }
        }
}