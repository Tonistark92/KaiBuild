package tech.techouse.kaibuild.onboarding.presentation.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.cornerGlows(
    progress: () -> Float,
    imageAspectRatio: Float,            // image width / height
    imagePadding: Dp = 10.dp,           // same as the pager's horizontal padding
    topColor: Color = Color(0xFFFF9800),
    bottomColor: Color = Color(0xFF2196F3),
) = drawBehind {
    val p = progress()
    if (p <= 0f) return@drawBehind

    // Where the image sits: centered in the pager
    val imageWidth = size.width - imagePadding.toPx() * 2
    val imageHeight = imageWidth / imageAspectRatio
    val left = center.x - imageWidth / 2
    val top = center.y - imageHeight / 2

    val radius = imageWidth * (0.2f + 0.35f * p)

    fun glow(color: Color, corner: Offset, alpha: Float) {
        val current = lerp(center, corner, p) // center -> corner
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = alpha * p), Color.Transparent),
                center = current,
                radius = radius,
            ),
            radius = radius,
            center = current,
        )
    }

    glow(topColor, Offset(left, top), alpha = 0.35f)
    glow(bottomColor, Offset(left + imageWidth, top + imageHeight), alpha = 0.22f)
}