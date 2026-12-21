package tech.techouse.kaibuild.core.presentation.utils


import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.window.core.layout.WindowSizeClass
import androidx.window.layout.DisplayFeature
import androidx.window.layout.FoldingFeature

/**
 * Returns the first folding feature in the display features list.
 */
fun List<DisplayFeature>.findFoldingFeature(): FoldingFeature? =
    firstOrNull { it is FoldingFeature } as? FoldingFeature

/**
 * True when the folding feature separates the display into regions.
 */
val FoldingFeature.isSeparating: Boolean
    get() = this.isSeparating

/**
 * True when the device is in a half-opened posture.
 */
val FoldingFeature.isHalfOpened: Boolean
    get() = state == FoldingFeature.State.HALF_OPENED

/**
 * True when the device is flat.
 */
val FoldingFeature.isFlat: Boolean
    get() = state == FoldingFeature.State.FLAT

/**
 * True when the hinge or fold is vertical.
 */
val FoldingFeature.isVertical: Boolean
    get() = orientation == FoldingFeature.Orientation.VERTICAL

/**
 * True when the hinge or fold is horizontal.
 */
val FoldingFeature.isHorizontal: Boolean
    get() = orientation == FoldingFeature.Orientation.HORIZONTAL


enum class KaiBuildWidthClass { SmallPhone, Compact, Medium, Expanded }  // replaces KaiBuildTypographySize

@Composable
fun rememberKaiBuildWidthClass(): KaiBuildWidthClass {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val widthClass by remember(windowInfo, density) {
        derivedStateOf {
            val widthDp = windowInfo.containerSize.width / density.density
            when {
                widthDp < 360 -> KaiBuildWidthClass.SmallPhone
                widthDp < WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND -> KaiBuildWidthClass.Compact
                widthDp < WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND -> KaiBuildWidthClass.Medium
                else -> KaiBuildWidthClass.Expanded
            }
        }
    }
    return widthClass
}