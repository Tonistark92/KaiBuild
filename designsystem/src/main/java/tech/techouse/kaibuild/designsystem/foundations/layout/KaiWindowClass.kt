package tech.techouse.kaibuild.designsystem.foundations.layout

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class KaiHeightClass { Compact, Medium, Expanded }

@Immutable
data class KaiWindowClass(
    val width: KaiBuildWidthClass,
    val height: KaiHeightClass,
) {
    val isTablet get() = width >= KaiBuildWidthClass.Medium
    val isPhone get() = !isTablet
}

fun kaiWindowClassOf(width: Dp, height: Dp): KaiWindowClass {
    val widthClass = when {
        width < 360.dp -> KaiBuildWidthClass.SmallPhone
        width < 600.dp -> KaiBuildWidthClass.Compact
        height > width -> KaiBuildWidthClass.TabletPortrait // wide enough for a tablet, but portrait
        width < 840.dp -> KaiBuildWidthClass.Medium
        else -> KaiBuildWidthClass.Expanded
    }
    val heightClass = when {
        height < 480.dp -> KaiHeightClass.Compact
        height < 900.dp -> KaiHeightClass.Medium
        else -> KaiHeightClass.Expanded
    }
    return KaiWindowClass(widthClass, heightClass)
}