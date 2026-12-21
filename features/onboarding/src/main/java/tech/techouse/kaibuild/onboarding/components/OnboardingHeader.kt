package tech.techouse.kaibuild.onboarding.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import tech.techouse.kaibuild.onboarding.R

@Composable
fun OnboardingHeader(
    showSkip: Boolean,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = KaiBuildTheme.spacing.medium,
) {
    // Flip the slide direction manually for RTL.
    val slideSign =
        if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .heightIn(min = KaiBuildTheme.spacing.extraLarge),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(
                tech.techouse.kaibuild.core.R.drawable.kaibuild_img
            ),
            contentDescription = null,
            modifier = Modifier.size(
                width = 120.dp,
                height = 25.dp,
            ),
            contentScale = ContentScale.Fit,
        )

        AnimatedVisibility(
            visible = showSkip,
            enter = fadeIn(tween(300)) + slideInHorizontally(
                animationSpec = tween(
                    350,
                    easing = FastOutSlowInEasing,
                ),
                initialOffsetX = { it / 2 * slideSign },
            ),
            exit = fadeOut(tween(250)) + slideOutHorizontally(
                animationSpec = tween(
                    350,
                    easing = FastOutSlowInEasing,
                ),
                targetOffsetX = { it / 2 * slideSign },
            ),
        ) {
            Text(
                text = stringResource(R.string.skip),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Medium,
                ),
                color = KaiBuildTheme.colorscheme.tertiary,
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            KaiBuildTheme.spacing.extraSmall
                        )
                    )
                    .clickable(onClick = onSkip)
                    .minimumInteractiveComponentSize()
                    .padding(
                        horizontal = KaiBuildTheme.spacing.small,
                    ),
            )
        }
    }
}
