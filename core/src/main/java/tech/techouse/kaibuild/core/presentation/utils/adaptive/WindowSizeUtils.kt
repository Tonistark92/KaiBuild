package tech.techouse.kaibuild.core.presentation.utils.adaptive

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration

/**
 * Adaptive window width categories.
 *
 * SmallPhone: width < 360dp
 * Compact:    width < 600dp
 * Medium:     width < 840dp
 * Expanded:   width >= 840dp
 */
enum class KaiBuildWindowSize {
    SmallPhone,
    Compact,
    Medium,
    Expanded,
}

data class KaiBuildWindowInfo(
    val widthDp: Int,
    val heightDp: Int,
    val windowSize: KaiBuildWindowSize,
    val isLandscape: Boolean,
) {
    val isSmallPhone: Boolean
        get() = windowSize == KaiBuildWindowSize.SmallPhone

    val isCompact: Boolean
        get() = windowSize == KaiBuildWindowSize.Compact

    val isMedium: Boolean
        get() = windowSize == KaiBuildWindowSize.Medium

    val isExpanded: Boolean
        get() = windowSize == KaiBuildWindowSize.Expanded

    val isMediumOrWider: Boolean
        get() = windowSize >= KaiBuildWindowSize.Medium

    val isExpandedOrWider: Boolean
        get() = windowSize == KaiBuildWindowSize.Expanded
}

private fun calculateKaiBuildWindowSize(widthDp: Int): KaiBuildWindowSize =
    when {
        widthDp < 360 -> KaiBuildWindowSize.SmallPhone
        widthDp < 600 -> KaiBuildWindowSize.Compact
        widthDp < 840 -> KaiBuildWindowSize.Medium
        else -> KaiBuildWindowSize.Expanded
    }

/**
 * Returns adaptive information about the current app window.
 *
 * Recalculates when the window configuration changes,
 * including rotation and multi-window resizing.
 */
@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun rememberKaiBuildWindowInfo(): KaiBuildWindowInfo {
    val configuration = LocalConfiguration.current

    val widthDp = configuration.screenWidthDp
    val heightDp = configuration.screenHeightDp

    return remember(widthDp, heightDp) {
        KaiBuildWindowInfo(
            widthDp = widthDp,
            heightDp = heightDp,
            windowSize = calculateKaiBuildWindowSize(widthDp),
            isLandscape = widthDp > heightDp,
        )
    }
}

@Composable
fun rememberKaiBuildWindowSize(): KaiBuildWindowSize =
    rememberKaiBuildWindowInfo().windowSize

@Composable
fun rememberIsLandscape(): Boolean =
    rememberKaiBuildWindowInfo().isLandscape

@Composable
fun rememberIsSmallPhone(): Boolean =
    rememberKaiBuildWindowInfo().isSmallPhone

@Composable
fun rememberIsCompact(): Boolean =
    rememberKaiBuildWindowInfo().isCompact

@Composable
fun rememberIsMediumOrWider(): Boolean =
    rememberKaiBuildWindowInfo().isMediumOrWider

@Composable
fun rememberIsExpandedOrWider(): Boolean =
    rememberKaiBuildWindowInfo().isExpandedOrWider
