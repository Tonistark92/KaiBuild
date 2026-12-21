package tech.techouse.kaibuild.onboarding.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.core.presentation.utils.adaptive.KaiBuildPhonePreviews
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun GlowBackground(
    modifier: Modifier = Modifier,
    bloom: () -> Float = { 1f }, // 0f..1f, read during draw, so no recomposition
    content: @Composable BoxScope.() -> Unit = {},
) {
    val pulse = rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )

    Box(
        modifier = modifier.drawBehind {
            val b = bloom().coerceIn(0f, 1f)
            if (b <= 0f) return@drawBehind

            fun glow(color: Color, center: Offset, pulseScale: Float) {
                val radius = size.width * 0.40f * pulseScale * b

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = 0.30f * b),
                            color.copy(alpha = 0f),
                        ),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }

            // yellow, top-left
            glow(
                color = Color(0xFFFFD54F),
                center = Offset(size.width * 0.15f, size.height * 0.13f),
                pulseScale = pulse.value,
            )
            // blue, bottom-right
            glow(
                color = Color(0xFF42A5F5),
                center = Offset(size.width * 0.85f, size.height * 0.87f),
                pulseScale = 2f - pulse.value,
            )
        },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@KaiBuildPhonePreviews
@Composable
private fun GlowBackgroundPreview() {
    KaiBuildTheme {
        GlowBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Welcome to KaiBuild",
                    style = KaiBuildTheme.typography.headlineLarge,
                    color = KaiBuildTheme.colorscheme.onBackground,
                )
                Text(
                    text = "Build, organize, and track your projects.",
                    style = KaiBuildTheme.typography.bodyLarge,
                    color = KaiBuildTheme.colorscheme.onBackground,
                )
                Button(onClick = {}) { Text("Get Started") }
            }
        }
    }
}