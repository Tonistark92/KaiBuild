package tech.techouse.kaibuild.designsystem.components.statusbanner

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import tech.techouse.kaibuild.designsystem.components.adaptive.LocalKaiLayout
import tech.techouse.kaibuild.designsystem.components.adaptive.pick
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusSurface
import tech.techouse.kaibuild.designsystem.components.statusurface.StatusType
import tech.techouse.kaibuild.designsystem.components.text.BodyText
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun StatusBanner(
    text: String,
    type: StatusType,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
) {
    val layout = LocalKaiLayout.current
    val spacing = KaiBuildTheme.spacing

    val iconSize = layout.pick(
        compact = 18.dp,
        regular = 20.dp,
        spacious = 22.dp,
    )

    val horizontalSpacing = layout.pick(
        compact = spacing.small,
        regular = spacing.medium,
        spacious = spacing.medium,
    )

    val pulse = remember {
        Animatable(1f)
    }

    LaunchedEffect(Unit) {
        delay(KaiBuildMotion.Medium.toLong().milliseconds)

        pulse.animateTo(
            targetValue = 1.3f,
            animationSpec = tween(KaiBuildMotion.Short),
        )

        pulse.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
            ),
        )
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        StatusSurface(
            type = type,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = layout.contentMaxWidth)
                        .fillMaxWidth()
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                    horizontalArrangement = Arrangement.spacedBy(
                        horizontalSpacing,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(iconSize)
                            .graphicsLayer {
                                scaleX = pulse.value
                                scaleY = pulse.value
                            },
                    )

                    Box(
                        modifier = Modifier.weight(1f),
                    ) {
                        BodyText(
                            text = text,
                            color = KaiBuildTheme.colors.status.warning.onContainer,
                        )
                    }
                }
            }
        }
    }
}


@Preview(
    name = "Status Banners - Light",
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
)
@Composable
private fun StatusBannerLightPreview() {
    KaiBuildTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatusBanner(
                text = "Operation completed successfully.",
                type = StatusType.Success,
            )

            StatusBanner(
                text = "Please review the information before continuing.",
                type = StatusType.Warning,
            )

            StatusBanner(
                text = "Your account information has been updated.",
                type = StatusType.Info,
            )

            StatusBanner(
                text = "Something went wrong. Please try again.",
                type = StatusType.Error,
            )

            StatusBanner(
                text = "Your request is being processed.",
                type = StatusType.Loading,
            )

            StatusBanner(
                text = "No additional information is available.",
                type = StatusType.Neutral,
            )
        }
    }
}

@Preview(
    name = "Status Banners - Dark",
    showBackground = true,
    backgroundColor = 0xFF121212,
)
@Composable
private fun StatusBannerDarkPreview() {
    KaiBuildTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatusBanner(
                text = "Operation completed successfully.",
                type = StatusType.Success,
            )

            StatusBanner(
                text = "Please review the information before continuing.",
                type = StatusType.Warning,
            )

            StatusBanner(
                text = "Your account information has been updated.",
                type = StatusType.Info,
            )

            StatusBanner(
                text = "Something went wrong. Please try again.",
                type = StatusType.Error,
            )

            StatusBanner(
                text = "Your request is being processed.",
                type = StatusType.Loading,
            )

            StatusBanner(
                text = "No additional information is available.",
                type = StatusType.Neutral,
            )
        }
    }
}

