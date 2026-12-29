
package tech.techouse.kaibuild.designsystem.components.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.LocalUiMediaScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiHeightClass
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiWindowClass
import tech.techouse.kaibuild.designsystem.foundations.layout.kaiWindowClassOf
import tech.techouse.kaibuild.designsystem.foundations.spacing.KaiBuildSpacing
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

enum class KaiLayoutDensity {
    Compact,
    Regular,
    Spacious,
}

@Immutable
data class KaiLayout(
    val window: KaiWindowClass,
    val margin: Dp,
    val verticalMargin: Dp,
    val gutter: Dp,
    val columns: Int,
    val contentMaxWidth: Dp,
    val density: KaiLayoutDensity,
) {
    val isShort: Boolean
        get() = window.height == KaiHeightClass.Compact

    val isPhone: Boolean
        get() = window.isPhone

    val isTablet: Boolean
        get() = window.isTablet

    val isTabletPortrait: Boolean
        get() = window.width == KaiBuildWidthClass.TabletPortrait

    val isExpanded: Boolean
        get() = window.width == KaiBuildWidthClass.Expanded

    val isMediumOrWider: Boolean
        get() = window.width == KaiBuildWidthClass.Medium ||
                window.width == KaiBuildWidthClass.TabletPortrait ||
                window.width == KaiBuildWidthClass.Expanded
}

/**
 * Selects a value according to the global layout density.
 */
fun <T> KaiLayout.pick(
    compact: T,
    regular: T = compact,
    spacious: T = regular,
): T = when (density) {
    KaiLayoutDensity.Compact -> compact
    KaiLayoutDensity.Regular -> regular
    KaiLayoutDensity.Spacious -> spacious
}

private data class BaseLayoutValues(
    val margin: Dp,
    val verticalMargin: Dp,
    val gutter: Dp,
    val columns: Int,
    val contentMaxWidth: Dp,
    val density: KaiLayoutDensity,
)

fun kaiLayoutOf(
    width: Dp,
    height: Dp,
    spacing: KaiBuildSpacing,
): KaiLayout {
    val window = kaiWindowClassOf(width, height)

    val base = when (window.width) {
        KaiBuildWidthClass.SmallPhone -> BaseLayoutValues(
            margin = spacing.medium,
            verticalMargin = spacing.small,
            gutter = spacing.small,
            columns = 4,
            contentMaxWidth = 560.dp,
            density = KaiLayoutDensity.Compact,
        )

        KaiBuildWidthClass.Compact -> BaseLayoutValues(
            margin = spacing.large,
            verticalMargin = spacing.medium,
            gutter = spacing.medium,
            columns = 4,
            contentMaxWidth = 560.dp,
            density = KaiLayoutDensity.Regular,
        )

        KaiBuildWidthClass.Medium -> BaseLayoutValues(
            margin = spacing.extraLarge,
            verticalMargin = spacing.extraLarge,
            gutter = spacing.medium,
            columns = 8,
            contentMaxWidth = 720.dp,
            density = KaiLayoutDensity.Regular,
        )

        KaiBuildWidthClass.TabletPortrait -> BaseLayoutValues(
            margin = spacing.huge,
            verticalMargin = spacing.huge,
            gutter = spacing.large,
            columns = 8,
            contentMaxWidth = 640.dp,
            density = KaiLayoutDensity.Spacious,
        )

        KaiBuildWidthClass.Expanded -> BaseLayoutValues(
            margin = spacing.huge,
            verticalMargin = spacing.extraLarge,
            gutter = spacing.large,
            columns = 12,
            contentMaxWidth = 840.dp,
            density = KaiLayoutDensity.Spacious,
        )
    }

    // Short windows need compact vertical and component spacing,
    // even when their width is large.
    val isShort = window.height == KaiHeightClass.Compact

    return KaiLayout(
        window = window,
        margin = if (isShort) spacing.large else base.margin,
        verticalMargin = if (isShort) spacing.small else base.verticalMargin,
        gutter = base.gutter,
        columns = base.columns,
        contentMaxWidth = base.contentMaxWidth,
        density = if (isShort) {
            KaiLayoutDensity.Compact
        } else {
            base.density
        },
    )
}

val LocalKaiLayout = staticCompositionLocalOf<KaiLayout> {
    error(
        "KaiLayout not provided. " +
                "Wrap your content in KaiBuildTheme or ProvideKaiLayout."
    )
}

@OptIn(ExperimentalMediaQueryApi::class)
@Composable
fun ProvideKaiLayout(content: @Composable () -> Unit) {
    val media = LocalUiMediaScope.current
    val spacing = KaiBuildTheme.spacing

    val layout by remember(media, spacing) {
        derivedStateOf(structuralEqualityPolicy()) {
            kaiLayoutOf(media.windowWidth, media.windowHeight, spacing)
        }
    }

    CompositionLocalProvider(LocalKaiLayout provides layout, content = content)
}


@Composable
fun ProvideKaiLayout(
    width: Dp,
    height: Dp,
    content: @Composable () -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    val layout = remember(width, height, spacing) {
        kaiLayoutOf(
            width = width,
            height = height,
            spacing = spacing,
        )
    }

    CompositionLocalProvider(
        LocalKaiLayout provides layout,
        content = content,
    )
}