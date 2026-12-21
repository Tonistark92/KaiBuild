
package tech.techouse.kaibuild.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import tech.techouse.kaibuild.core.presentation.utils.KaiBuildWidthClass
import tech.techouse.kaibuild.core.presentation.utils.rememberKaiBuildWidthClass


// ------------------------------------------------------------
// Material 3 color schemes
// ------------------------------------------------------------

private val KaiBuildLightColorScheme =
    lightColorScheme(
        primary = KaiBuildPalette.Brand.blue500,
        onPrimary = KaiBuildPalette.Neutral.white,
        primaryContainer = KaiBuildPalette.Brand.blue100,
        onPrimaryContainer = KaiBuildPalette.Brand.navy900,

        secondary = Color(0xFF016FBA),
        onSecondary = KaiBuildPalette.Neutral.white,
        secondaryContainer = KaiBuildPalette.Neutral.neutral100,
        onSecondaryContainer = KaiBuildPalette.Neutral.neutral900,

        tertiary = KaiBuildPalette.Accent.teal,
        onTertiary = KaiBuildPalette.Neutral.white,
        tertiaryContainer = KaiBuildPalette.Neutral.neutral150,
        onTertiaryContainer = KaiBuildPalette.Brand.navy900,

        error = KaiBuildPalette.Red.red700,
        onError = KaiBuildPalette.Neutral.white,
        errorContainer = KaiBuildPalette.Red.red100,
        onErrorContainer = KaiBuildPalette.Red.red950,

        background = KaiBuildLightColors.background.canvas,
        onBackground = KaiBuildLightColors.text.primary,

        surface = KaiBuildLightColors.background.surface,
        onSurface = KaiBuildLightColors.text.primary,
        surfaceVariant = KaiBuildLightColors.background.surfaceVariant,
        onSurfaceVariant = KaiBuildLightColors.text.body,

        outline = KaiBuildLightColors.border.default,
        outlineVariant = KaiBuildLightColors.border.strong,
        scrim = KaiBuildPalette.Alpha.navyScrim,

        inverseSurface = KaiBuildPalette.Brand.navy900,
        inverseOnSurface = KaiBuildPalette.Neutral.neutral50,
        inversePrimary = KaiBuildPalette.Brand.blue200,

        surfaceTint = KaiBuildPalette.Brand.blue500,
        surfaceDim = Color(0xFFD8DAE0),
        surfaceBright = KaiBuildPalette.Neutral.white,
        surfaceContainerLowest = KaiBuildPalette.Neutral.white,
        surfaceContainerLow = KaiBuildPalette.Neutral.neutral50,
        surfaceContainer = KaiBuildPalette.Neutral.neutral100,
        surfaceContainerHigh = Color(0xFFECEEF3),
        surfaceContainerHighest = KaiBuildPalette.Neutral.neutral200,
    )

private val KaiBuildDarkColorScheme =
    darkColorScheme(
        primary = KaiBuildPalette.Brand.blue300,
        onPrimary = KaiBuildPalette.Brand.navy900,
        primaryContainer = KaiBuildPalette.Brand.blue800,
        onPrimaryContainer = KaiBuildPalette.Brand.blue100,

        secondary = Color(0xFF8FC8F0),
        onSecondary = KaiBuildPalette.Neutral.dark950,
        secondaryContainer = KaiBuildPalette.Neutral.dark800,
        onSecondaryContainer = KaiBuildPalette.Neutral.darkTextPrimary,

        tertiary = Color(0xFF80C7CF),
        onTertiary = KaiBuildPalette.Neutral.dark950,
        tertiaryContainer = Color(0xFF244B52),
        onTertiaryContainer = Color(0xFFC0E9EC),

        error = Color(0xFFFF8A80),
        onError = Color(0xFF3B0A08),
        errorContainer = Color(0xFF5C1E1A),
        onErrorContainer = Color(0xFFFFDAD6),

        background = KaiBuildDarkColors.background.canvas,
        onBackground = KaiBuildDarkColors.text.primary,

        surface = KaiBuildDarkColors.background.surface,
        onSurface = KaiBuildDarkColors.text.primary,
        surfaceVariant = KaiBuildDarkColors.background.surfaceVariant,
        onSurfaceVariant = KaiBuildDarkColors.text.body,

        outline = KaiBuildDarkColors.border.default,
        outlineVariant = KaiBuildDarkColors.border.subtle,
        scrim = Color(0x99000000),

        inverseSurface = KaiBuildPalette.Neutral.neutral900,
        inverseOnSurface = KaiBuildPalette.Neutral.neutral50,
        inversePrimary = KaiBuildPalette.Brand.blue700,

        surfaceTint = KaiBuildPalette.Brand.blue300,
        surfaceDim = KaiBuildPalette.Neutral.dark950,
        surfaceBright = KaiBuildPalette.Neutral.dark700,
        surfaceContainerLowest = KaiBuildPalette.Neutral.dark950,
        surfaceContainerLow = KaiBuildPalette.Neutral.dark900,
        surfaceContainer = KaiBuildPalette.Neutral.dark850,
        surfaceContainerHigh = KaiBuildPalette.Neutral.dark800,
        surfaceContainerHighest = KaiBuildPalette.Neutral.dark700,
    )

// ------------------------------------------------------------
// Composition local
// ------------------------------------------------------------

private val LocalKaiBuildColors =
    staticCompositionLocalOf {
        KaiBuildLightColors
    }

// ------------------------------------------------------------
// Theme access
// ------------------------------------------------------------
object KaiBuildTheme {

    val colors: KaiBuildColors
        @Composable
        get() = LocalKaiBuildColors.current

    val colorscheme: ColorScheme
        @Composable
        get() = MaterialTheme.colorScheme

    val spacing: KaiBuildSpacing
        @Composable
        get() = LocalKaiBuildSpacing.current

    val layout: KaiBuildLayout
        @Composable
        get() = LocalKaiBuildLayout.current

    val shapes: KaiBuildShapes
        @Composable
        get() = LocalKaiBuildShapes.current

    val radius: KaiBuildRadius
        @Composable
        get() = LocalKaiBuildRadius.current

    val icons: KaiBuildAppIcons
        @Composable
        get() = LocalKaiBuildAppIcons.current

    val typography: androidx.compose.material3.Typography
        @Composable
        get() = MaterialTheme.typography
}

// ------------------------------------------------------------
// Main theme
// ------------------------------------------------------------

@Composable
fun KaiBuildTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    widthClassOverride: KaiBuildWidthClass? = null,
    content: @Composable () -> Unit,
) {
    // Adaptive values
    val widthClass = widthClassOverride ?: rememberKaiBuildWidthClass()
    val typography = kaiBuildTypography(widthClass)
    val layout = kaiBuildLayout(widthClass)

    // Material 3 color scheme
    val colorScheme = if (darkTheme) {
        KaiBuildDarkColorScheme
    } else {
        KaiBuildLightColorScheme
    }

    // KaiBuild custom colors
    val colors = if (darkTheme) {
        KaiBuildDarkColors
    } else {
        KaiBuildLightColors
    }

    CompositionLocalProvider(
        LocalKaiBuildColors provides colors,
        LocalKaiBuildTypography provides typography,
        LocalKaiBuildSpacing provides DefaultKaiBuildSpacing,
        LocalKaiBuildLayout provides layout,
        LocalKaiBuildShapes provides DefaultKaiBuildShapes,
        LocalKaiBuildRadius provides DefaultKaiBuildRadius,
        LocalKaiBuildAppIcons provides KaiBuildAppIcons,
    ) {

        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}