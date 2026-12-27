package tech.techouse.kaibuild.designsystem.components.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun RollingDigit(
    digit: Char,
    modifier: Modifier = Modifier,
    style: TextStyle = KaiBuildTheme.typography.bodySmall,
    color: androidx.compose.ui.graphics.Color = KaiBuildTheme.colors.text.body,
    enterDurationMillis: Int = KaiBuildMotion.Short,
    exitDurationMillis: Int = 120,
) {
    AnimatedContent(
        targetState = digit,
        modifier = modifier,
        transitionSpec = {
            // A larger digit rolls upward; a smaller digit rolls downward.
            val movingUp = targetState > initialState

            val enter = slideInVertically(
                animationSpec = tween(enterDurationMillis),
            ) { height ->
                if (movingUp) height else -height
            } + fadeIn(
                animationSpec = tween(enterDurationMillis),
            )

            val exit = slideOutVertically(
                animationSpec = tween(enterDurationMillis),
            ) { height ->
                if (movingUp) -height else height
            } + fadeOut(
                animationSpec = tween(exitDurationMillis),
            )

            enter togetherWith exit using SizeTransform(clip = false)
        },
        label = "rollingDigit",
    ) { animatedDigit ->
        Text(
            text = animatedDigit.toString(),
            style = style,
            color = color,
        )
    }
}


@Composable
fun OtpCountdown(
    remainingSeconds: Int,
    modifier: Modifier = Modifier,
) {
    val totalSeconds = remainingSeconds.coerceAtLeast(0)

    val minutes = (totalSeconds / 60)
        .toString()
        .padStart(2, '0')

    val seconds = (totalSeconds % 60)
        .toString()
        .padStart(2, '0')

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Code expires in",
            style = KaiBuildTheme.typography.bodySmall,
            color = KaiBuildTheme.colors.text.secondary,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            (minutes + ":" + seconds).forEach { digit ->
                RollingDigit(
                    digit = digit,
                    style = KaiBuildTheme.typography.bodySmall,
                    color = KaiBuildTheme.colors.text.primary,
                )
            }
        }
    }
}
