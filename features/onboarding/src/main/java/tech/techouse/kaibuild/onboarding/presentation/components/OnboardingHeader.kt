package tech.techouse.kaibuild.onboarding.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import tech.techouse.kaibuild.onboarding.R

@Composable
fun OnboardingHeader(
    showSkip: Boolean,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = KaiBuildTheme.spacing.medium,
) {
    val slideSign =
        if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1

    val skipProgress by animateFloatAsState(
        targetValue = if (showSkip) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (showSkip) {
                KaiBuildMotion.Enter
            } else {
                KaiBuildMotion.Exit
            },
            easing = KaiBuildMotion.Emphasized,
        ),
        label = "skipProgress",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .heightIn(min = KaiBuildTheme.spacing.extraLarge),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(tech.techouse.kaibuild.core.R.drawable.kaibuild_img),
            contentDescription = null,
            modifier = Modifier.size(width = 120.dp, height = 25.dp),
            contentScale = ContentScale.Fit,
        )

        Text(
            text = stringResource(R.string.skip),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
            color = KaiBuildTheme.colorscheme.tertiary,
            modifier = Modifier
                // Fade + slide, but the space stays reserved
                .graphicsLayer {
                    alpha = skipProgress
                    translationX = (1f - skipProgress) * (size.width / 2f) * slideSign
                }
                .then(if (showSkip) Modifier else Modifier.clearAndSetSemantics {})
                .clip(RoundedCornerShape(KaiBuildTheme.spacing.extraSmall))
                .clickable(enabled = showSkip, onClick = onSkip)
                .minimumInteractiveComponentSize()
                .padding(horizontal = KaiBuildTheme.spacing.small),
        )
    }
}