package tech.techouse.kaibuild.designsystem.theme

import tech.techouse.kaibuild.designsystem.foundations.icons.KaiBuildAppIcons
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import tech.techouse.kaibuild.designsystem.components.adaptive.ProvideKaiLayout
import tech.techouse.kaibuild.designsystem.foundations.color.KaiBuildColors
import tech.techouse.kaibuild.designsystem.foundations.color.KaiBuildDarkColors
import tech.techouse.kaibuild.designsystem.foundations.color.KaiBuildLightColors
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildLayout
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass
import tech.techouse.kaibuild.designsystem.foundations.layout.kaiBuildLayout
import tech.techouse.kaibuild.designsystem.foundations.layout.rememberKaiBuildWidthClass
import tech.techouse.kaibuild.designsystem.foundations.shape.KaiBuildRadius
import tech.techouse.kaibuild.designsystem.foundations.shape.KaiBuildShapes
import tech.techouse.kaibuild.designsystem.foundations.spacing.KaiBuildSpacing
import tech.techouse.kaibuild.designsystem.foundations.typography.kaiBuildTypography

// ---------------------------------------------------------------------------------------------
// Theme access
// ---------------------------------------------------------------------------------------------

object KaiBuildTheme {

    val colors: KaiBuildColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildColors.current

    val colorscheme: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography

    val spacing: KaiBuildSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildSpacing.current

    val layout: KaiBuildLayout
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildLayout.current

    val shapes: KaiBuildShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildShapes.current

    val radius: KaiBuildRadius
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildRadius.current

    val icons: KaiBuildAppIcons
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildAppIcons.current
}

// ---------------------------------------------------------------------------------------------
// Main theme
// ---------------------------------------------------------------------------------------------

@Composable
fun KaiBuildTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    widthClassOverride: KaiBuildWidthClass? = null,
    content: @Composable () -> Unit,
) {
    // Adaptive values
    val widthClass = widthClassOverride ?: rememberKaiBuildWidthClass()

    val typography = kaiBuildTypography(widthClass)

    val layout = kaiBuildLayout(
        widthClass = widthClass,
        spacing = DefaultKaiBuildSpacing,
    )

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
        ProvideKaiLayout {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = typography,
                content = content,
            )
        }
    }
}
