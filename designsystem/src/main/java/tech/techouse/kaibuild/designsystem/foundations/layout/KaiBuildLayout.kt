package tech.techouse.kaibuild.designsystem.foundations.layout

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.spacing.KaiBuildSpacing

@Immutable
data class KaiBuildLayout(
    val screenPadding: Dp,
    val contentMaxWidth: Dp,
)

fun kaiBuildLayout(
    widthClass: KaiBuildWidthClass,
    spacing: KaiBuildSpacing,
): KaiBuildLayout = when (widthClass) {

    KaiBuildWidthClass.SmallPhone -> KaiBuildLayout(
        screenPadding = spacing.medium,
        contentMaxWidth = 480.dp,
    )

    KaiBuildWidthClass.Compact -> KaiBuildLayout(
        screenPadding = spacing.large,
        contentMaxWidth = 480.dp,
    )

    KaiBuildWidthClass.Medium -> KaiBuildLayout(
        screenPadding = spacing.extraLarge,
        contentMaxWidth = 560.dp,
    )

    KaiBuildWidthClass.TabletPortrait -> KaiBuildLayout(
        screenPadding = spacing.extraLarge,
        contentMaxWidth = 680.dp,
    )

    KaiBuildWidthClass.Expanded -> KaiBuildLayout(
        screenPadding = spacing.huge,
        contentMaxWidth = 960.dp,
    )
}