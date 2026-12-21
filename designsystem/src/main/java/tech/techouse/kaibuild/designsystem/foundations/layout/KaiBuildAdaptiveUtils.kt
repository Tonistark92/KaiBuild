package tech.techouse.kaibuild.designsystem.foundations.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.window.core.layout.WindowSizeClass

@Composable
fun rememberKaiBuildWidthClass(): KaiBuildWidthClass {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current

    val widthClass by remember(windowInfo, density) {
        derivedStateOf {
            val widthDp = with(density) {
                windowInfo.containerSize.width.toDp().value
            }

            when {
                widthDp < 360 -> KaiBuildWidthClass.SmallPhone

                widthDp < WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND ->
                    KaiBuildWidthClass.Compact

                widthDp < WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND ->
                    KaiBuildWidthClass.Medium

                else -> KaiBuildWidthClass.Expanded
            }
        }
    }

    return widthClass
}