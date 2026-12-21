package tech.techouse.kaibuild.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.core.presentation.utils.KaiBuildWidthClass
import tech.techouse.kaibuild.core.presentation.utils.rememberIsExpandedOrWider
import tech.techouse.kaibuild.core.presentation.utils.rememberIsMediumOrWider

@Immutable
data class KaiBuildSpacing(
    val extraSmall: Dp,
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val extraLarge: Dp,
    val huge: Dp,
)

val DefaultKaiBuildSpacing = KaiBuildSpacing(
    extraSmall = 4.dp,
    small = 8.dp,
    medium = 16.dp,
    large = 24.dp,
    extraLarge = 32.dp,
    huge = 64.dp,
)

internal val LocalKaiBuildSpacing =
    staticCompositionLocalOf {
        DefaultKaiBuildSpacing
    }

@Immutable
data class KaiBuildLayout(
    val screenPadding: Dp,
    val contentMaxWidth: Dp,
)

private val CompactLayout = KaiBuildLayout(
    screenPadding = DefaultKaiBuildSpacing.large,
    contentMaxWidth = 480.dp,
)

private val MediumLayout = KaiBuildLayout(
    screenPadding = DefaultKaiBuildSpacing.extraLarge,
    contentMaxWidth = 560.dp,
)

private val ExpandedLayout = KaiBuildLayout(
    screenPadding = DefaultKaiBuildSpacing.huge,
    contentMaxWidth = 640.dp,
)

internal val LocalKaiBuildLayout =
    staticCompositionLocalOf {
        CompactLayout
    }

fun kaiBuildLayout(size: KaiBuildWidthClass): KaiBuildLayout = when (size) {
    KaiBuildWidthClass.SmallPhone -> KaiBuildLayout(
        DefaultKaiBuildSpacing.medium,
        480.dp
    )

    KaiBuildWidthClass.Compact -> CompactLayout
    KaiBuildWidthClass.Medium -> MediumLayout
    KaiBuildWidthClass.Expanded -> ExpandedLayout
}

@Composable
internal fun rememberKaiBuildLayout(): KaiBuildLayout {
    val mediumOrWider = rememberIsMediumOrWider()
    val expandedOrWider = rememberIsExpandedOrWider()

    return when {
        expandedOrWider -> ExpandedLayout
        mediumOrWider -> MediumLayout
        else -> CompactLayout
    }
}
