package tech.techouse.kaibuild.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp




@Immutable
data class KaiBuildRadius(
    val extraSmall: Dp,
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val extraLarge: Dp,
)

val DefaultKaiBuildRadius = KaiBuildRadius(
    extraSmall = 10.dp,
    small = 20.dp,
    medium = 40.dp,
    large = 50.dp,
    extraLarge = 60.dp,
)

internal val LocalKaiBuildRadius = staticCompositionLocalOf { DefaultKaiBuildRadius }
