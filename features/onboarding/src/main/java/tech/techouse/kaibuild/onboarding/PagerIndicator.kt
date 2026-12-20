package tech.techouse.kaibuild.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.KaiBuildTheme

@Composable
fun PagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier? = null,
    activeColor: Color = KaiBuildTheme.colorscheme.primary,
    inactiveColor: Color = KaiBuildTheme.colors.icon.primary,

    activeWidth: Dp = 35.dp,
    activeHeight: Dp = 8.dp,

    inActiveWidth: Dp = 16.dp,
    inActiveHeight: Dp = 6.dp,
    spacing: Dp = 2.dp
) {
    Row(
        modifier = modifier ?: Modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val isActive = index == currentPage

            val width by animateDpAsState(
                targetValue = if (isActive) activeWidth else inActiveWidth,
                label = "widthAnim"
            )

            val height by animateDpAsState(
                targetValue = if (isActive) activeHeight else inActiveHeight,
                label = "heightAnim"
            )

            val color by animateColorAsState(
                targetValue = if (isActive) activeColor else inactiveColor,
                label = "colorAnim"
            )

            Box(
                modifier = Modifier
                    .padding(horizontal = spacing)
                    .width(width)
                    .height(height)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Preview(name = "Pager Indicator", showBackground = true)
@Composable
private fun PagerIndicatorPreview() {
    KaiBuildTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            PagerIndicator(
                pageCount = 3,
                currentPage = 1
            )
        }
    }
}