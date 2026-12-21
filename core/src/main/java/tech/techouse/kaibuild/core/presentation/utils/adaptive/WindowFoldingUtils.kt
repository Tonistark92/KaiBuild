package tech.techouse.kaibuild.core.presentation.utils.adaptive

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


