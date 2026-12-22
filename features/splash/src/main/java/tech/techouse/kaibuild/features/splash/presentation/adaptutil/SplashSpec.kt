package tech.techouse.kaibuild.features.splash.presentation.adaptutil

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class SplashSpec(
    val mainLogoWidth: Dp,
    val footerLogoWidth: Dp,
    val contentSpacing: Dp,
    val footerPadding: Dp,
    val loaderSize: Dp,
    val isCompactHeight: Boolean,
    val isCompactWidth: Boolean,
    val isExpandedWidth: Boolean,
)

internal fun splashSpec(
    maxWidth: Dp,
    maxHeight: Dp,
): SplashSpec {
    val isCompactHeight = maxHeight < 480.dp
    val isCompactWidth = maxWidth < 360.dp
    val isExpandedWidth = maxWidth >= 600.dp

    return SplashSpec(
        mainLogoWidth = minOf(
            maxWidth * 0.72f,
            maxHeight * 0.8f,
            if (isExpandedWidth) 360.dp else 280.dp,
        ),
        footerLogoWidth = minOf(
            maxWidth * 0.48f,
            maxHeight * 0.45f,
            if (isExpandedWidth) 240.dp else 210.dp,
        ),
        contentSpacing = if (isCompactHeight) 12.dp else 24.dp,
        footerPadding = if (isCompactHeight) 8.dp else 24.dp,
        loaderSize = if (isCompactHeight) 32.dp else 40.dp,
        isCompactHeight = isCompactHeight,
        isCompactWidth = isCompactWidth,
        isExpandedWidth = isExpandedWidth,
    )
}