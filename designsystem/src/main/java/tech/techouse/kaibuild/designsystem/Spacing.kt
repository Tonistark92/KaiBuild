package tech.techouse.kaibuild.designsystem

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class KaiBuildAppSpacing(
    val extraSmall: Dp,
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val extraLarge: Dp,
)

val KaiBuildSpacing = KaiBuildAppSpacing(
    extraSmall = 4.dp,
    small = 8.dp,
    medium = 16.dp,
    large = 24.dp,
    extraLarge = 32.dp,
)

internal val LocalKaiBuildAppSpacing =
    staticCompositionLocalOf { KaiBuildSpacing }
