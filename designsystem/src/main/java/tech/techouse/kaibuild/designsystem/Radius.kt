package tech.techouse.kaibuild.designsystem

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


data class KaiBuildAppRadius(
    val none: Dp,
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val extraLarge: Dp,
    val full: Dp,
)

val KaiBuildRadius = KaiBuildAppRadius(
    none = 0.dp,
    small = 4.dp,
    medium = 8.dp,
    large = 12.dp,
    extraLarge = 20.dp,
    full = 999.dp,
)

internal val LocalKaiBuildAppRadius =
    staticCompositionLocalOf { KaiBuildRadius }
