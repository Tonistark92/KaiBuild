package tech.techouse.kaibuild.core.presentation.utils.adaptive

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.UiMediaScope
import androidx.compose.ui.computedMediaQuery
import androidx.compose.ui.platform.LocalConfiguration
import kotlin.math.roundToInt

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
    val isLandscape: Boolean,
)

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
@OptIn(ExperimentalMediaQueryApi::class)
@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun rememberKaiBuildWindowInfo(): KaiBuildWindowInfo {
    val windowInfo by computedMediaQuery {
        val width = windowWidth
        val height = windowHeight

        KaiBuildWindowInfo(
            widthDp = width.value.roundToInt(),
            heightDp = height.value.roundToInt(),
            isLandscape = width > height,
        )
    }

    return windowInfo
}


@Composable
fun rememberIsLandscape(): Boolean =
    rememberKaiBuildWindowInfo().isLandscape
