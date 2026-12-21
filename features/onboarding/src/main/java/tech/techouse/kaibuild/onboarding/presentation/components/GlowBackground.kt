package tech.techouse.kaibuild.onboarding.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(Color(0xFFF6F9FC))
            .drawBehind {
                val radius = size.width * 0.35f

                fun glow(color: Color, center: Offset) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(color, color.copy(alpha = 0f)),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }

                // yellow, top-left
                glow(
                    color = Color(0xFFFFD54F).copy(alpha = 0.30f),
                    center = Offset(size.width * 0.15f, size.height * 0.13f)
                )
                // blue, bottom-right
                glow(
                    color = Color(0xFF42A5F5).copy(alpha = 0.30f),
                    center = Offset(size.width * 0.85f, size.height * 0.87f)
                )
            }
            .padding(horizontal = 36.dp, vertical = 72.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@KaiBuildPhonePreviews
@Composable
private fun GlowBackgroundPreview() {
    KaiBuildTheme {
        GlowBackground(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Welcome to KaiBuild",
                    style = KaiBuildTheme.typography.headlineLarge,
                    color = KaiBuildTheme.colorscheme.onBackground
                )

                Text(
                    text = "Build, organize, and track your projects.",
                    style = KaiBuildTheme.typography.bodyLarge,
                    color = KaiBuildTheme.colorscheme.onBackground
                )

                Button(onClick = {}) {
                    Text("Get Started")
                }
            }
        }
    }
}