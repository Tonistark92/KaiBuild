package tech.techouse.kaibuild.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ------------------------------------------------------------
// Material 3 Color Schemes
// ------------------------------------------------------------

private val KaiBuildLightColorScheme =
    lightColorScheme(
        primary = KaiBuildLightColorTokens.Primary,
        onPrimary = KaiBuildLightColorTokens.OnPrimary,
        primaryContainer = KaiBuildLightColorTokens.PrimaryContainer,
        onPrimaryContainer = KaiBuildLightColorTokens.OnPrimaryContainer,
        secondary = KaiBuildLightColorTokens.Secondary,
        onSecondary = KaiBuildLightColorTokens.OnSecondary,
        secondaryContainer = KaiBuildLightColorTokens.SecondaryContainer,
        onSecondaryContainer = KaiBuildLightColorTokens.OnSecondaryContainer,
        tertiary = KaiBuildLightColorTokens.Tertiary,
        onTertiary = KaiBuildLightColorTokens.OnTertiary,
        tertiaryContainer = KaiBuildLightColorTokens.TertiaryContainer,
        onTertiaryContainer = KaiBuildLightColorTokens.OnTertiaryContainer,
        error = KaiBuildLightColorTokens.Error,
        onError = KaiBuildLightColorTokens.OnError,
        errorContainer = KaiBuildLightColorTokens.ErrorContainer,
        onErrorContainer = KaiBuildLightColorTokens.OnErrorContainer,
        background = KaiBuildLightColorTokens.Background,
        onBackground = KaiBuildLightColorTokens.OnBackground,
        surface = KaiBuildLightColorTokens.Surface,
        onSurface = KaiBuildLightColorTokens.OnSurface,
        surfaceVariant = KaiBuildLightColorTokens.SurfaceVariant,
        onSurfaceVariant = KaiBuildLightColorTokens.OnSurfaceVariant,
        outline = KaiBuildLightColorTokens.Outline,
        outlineVariant = KaiBuildLightColorTokens.OutlineVariant,
        scrim = KaiBuildLightColorTokens.Scrim,
        inverseSurface = KaiBuildLightColorTokens.InverseSurface,
        inverseOnSurface = KaiBuildLightColorTokens.InverseOnSurface,
        inversePrimary = KaiBuildLightColorTokens.InversePrimary,
        surfaceTint = KaiBuildLightColorTokens.Primary,
        surfaceDim = KaiBuildLightColorTokens.SurfaceDim,
        surfaceBright = KaiBuildLightColorTokens.SurfaceBright,
        surfaceContainerLowest = KaiBuildLightColorTokens.SurfaceContainerLowest,
        surfaceContainerLow = KaiBuildLightColorTokens.SurfaceContainerLow,
        surfaceContainer = KaiBuildLightColorTokens.SurfaceContainer,
        surfaceContainerHigh = KaiBuildLightColorTokens.SurfaceContainerHigh,
        surfaceContainerHighest = KaiBuildLightColorTokens.SurfaceContainerHighest,
    )

private val KaiBuildDarkColorScheme =
    darkColorScheme(
        primary = KaiBuildDarkColorTokens.Primary,
        onPrimary = KaiBuildDarkColorTokens.OnPrimary,
        primaryContainer = KaiBuildDarkColorTokens.PrimaryContainer,
        onPrimaryContainer = KaiBuildDarkColorTokens.OnPrimaryContainer,
        secondary = KaiBuildDarkColorTokens.Secondary,
        onSecondary = KaiBuildDarkColorTokens.OnSecondary,
        secondaryContainer = KaiBuildDarkColorTokens.SecondaryContainer,
        onSecondaryContainer = KaiBuildDarkColorTokens.OnSecondaryContainer,
        tertiary = KaiBuildDarkColorTokens.Tertiary,
        onTertiary = KaiBuildDarkColorTokens.OnTertiary,
        tertiaryContainer = KaiBuildDarkColorTokens.TertiaryContainer,
        onTertiaryContainer = KaiBuildDarkColorTokens.OnTertiaryContainer,
        error = KaiBuildDarkColorTokens.Error,
        onError = KaiBuildDarkColorTokens.OnError,
        errorContainer = KaiBuildDarkColorTokens.ErrorContainer,
        onErrorContainer = KaiBuildDarkColorTokens.OnErrorContainer,
        background = KaiBuildDarkColorTokens.Background,
        onBackground = KaiBuildDarkColorTokens.OnBackground,
        surface = KaiBuildDarkColorTokens.Surface,
        onSurface = KaiBuildDarkColorTokens.OnSurface,
        surfaceVariant = KaiBuildDarkColorTokens.SurfaceVariant,
        onSurfaceVariant = KaiBuildDarkColorTokens.OnSurfaceVariant,
        outline = KaiBuildDarkColorTokens.Outline,
        outlineVariant = KaiBuildDarkColorTokens.OutlineVariant,
        scrim = KaiBuildDarkColorTokens.Scrim,
        inverseSurface = KaiBuildDarkColorTokens.InverseSurface,
        inverseOnSurface = KaiBuildDarkColorTokens.InverseOnSurface,
        inversePrimary = KaiBuildDarkColorTokens.InversePrimary,
        surfaceTint = KaiBuildDarkColorTokens.Primary,
        surfaceDim = KaiBuildDarkColorTokens.SurfaceDim,
        surfaceBright = KaiBuildDarkColorTokens.SurfaceBright,
        surfaceContainerLowest = KaiBuildDarkColorTokens.SurfaceContainerLowest,
        surfaceContainerLow = KaiBuildDarkColorTokens.SurfaceContainerLow,
        surfaceContainer = KaiBuildDarkColorTokens.SurfaceContainer,
        surfaceContainerHigh = KaiBuildDarkColorTokens.SurfaceContainerHigh,
        surfaceContainerHighest = KaiBuildDarkColorTokens.SurfaceContainerHighest,
    )

// ------------------------------------------------------------
// Extended Colors
// Custom semantic colors not covered by Material 3.
// ------------------------------------------------------------

data class KaiBuildExtendedColors(
    val primaryHover: Color,
    val primaryActive: Color,
    val cardBackground: Color,
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val onWarning: Color,
    val info: Color,
    val onInfo: Color,
    val border: Color,
    val line: Color,
    val textPrimary: Color,
    val textBold: Color,
    val textRegular: Color,
    val textHint: Color,
    val textHeading: Color,
    val iconColor: Color,
    val iconTint: Color,
    val lightGray: Color,
    val gray: Color,
    val grayBackground: Color,
    val indicator: Color,
    val grayBorder: Color,
    val navyBlue: Color,
    val supportiveOrange: Color,
    val orangeBackground: Color,
    val orangeDark: Color,
    val orange: Color,
    val green: Color,
    val greenBackground: Color,
    val completedGreen: Color,
    val secondaryGreen: Color,
    val purple: Color,
    val red: Color,
    val redLight: Color,
    val redDark: Color,
    val redErrorBackground: Color,
    val current: Color,
    val placeholderColor: Color,
    val textFieldColor: Color,
    val textPrimaryGrayColor: Color,
    val textDescriptionColor: Color,
    val darkPrimary: Color,
    val navyDark: Color,
    val colorPrimaryLightAccent: Color,
    val textSecondary: Color,
    val borderLight: Color,
    val greenText: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val chipBorder: Color,
    val media: KaiBuildMediaColors,
)

@Immutable
data class KaiBuildMediaColors(
    val onMedia: Color,
    val onMediaMuted: Color,
    val scrim: Color,
    val glass: Color,
    val glassBorder: Color,
    val glassChip: Color,
    val indicatorInactive: Color,
    val buttonContainer: Color,
)
// ------------------------------------------------------------
// Light Extended Colors
// ------------------------------------------------------------

private val KaiBuildLightExtendedColors =
    KaiBuildExtendedColors(
        primaryHover = KaiBuildLightColorTokens.PrimaryHover,
        primaryActive = KaiBuildLightColorTokens.PrimaryActive,
        cardBackground = KaiBuildLightColorTokens.CardBackground,
        success = KaiBuildLightColorTokens.Success,
        onSuccess = KaiBuildLightColorTokens.OnSuccess,
        warning = KaiBuildLightColorTokens.Warning,
        onWarning = KaiBuildLightColorTokens.OnWarning,
        info = KaiBuildLightColorTokens.Info,
        onInfo = KaiBuildLightColorTokens.OnInfo,
        border = KaiBuildLightColorTokens.Border,
        line = KaiBuildLightColorTokens.Line,
        textPrimary = KaiBuildLightColorTokens.TextPrimary,
        textBold = KaiBuildLightColorTokens.TextBold,
        textRegular = KaiBuildLightColorTokens.TextRegular,
        textHint = KaiBuildLightColorTokens.TextHint,
        textHeading = KaiBuildLightColorTokens.TextHeading,
        iconColor = KaiBuildLightColorTokens.IconColor,
        iconTint = KaiBuildLightColorTokens.IconTint,
        lightGray = KaiBuildLightColorTokens.LightGray,
        gray = KaiBuildLightColorTokens.Gray,
        grayBackground = KaiBuildLightColorTokens.GrayBackground,
        grayBorder = KaiBuildLightColorTokens.GrayBorder,
        navyBlue = KaiBuildLightColorTokens.NavyBlue,
        supportiveOrange = KaiBuildLightColorTokens.SupportiveOrange,
        orangeBackground = KaiBuildLightColorTokens.OrangeBackground,
        orangeDark = KaiBuildLightColorTokens.OrangeDark,
        orange = KaiBuildLightColorTokens.Orange,
        green = KaiBuildLightColorTokens.Green,
        greenBackground = KaiBuildLightColorTokens.greenBackground,
        completedGreen = KaiBuildLightColorTokens.CompletedGreen,
        secondaryGreen = KaiBuildLightColorTokens.SecondaryGreen,
        purple = KaiBuildLightColorTokens.Purple,
        red = KaiBuildLightColorTokens.Red,
        redLight = KaiBuildLightColorTokens.RedLight,
        redDark = KaiBuildLightColorTokens.RedDark,
        redErrorBackground = KaiBuildLightColorTokens.RedErrorBackground,
        current = KaiBuildLightColorTokens.Current,
        placeholderColor = KaiBuildLightColorTokens.PlaceholderColor,
        textFieldColor = KaiBuildLightColorTokens.TextFieldColor,
        textPrimaryGrayColor = KaiBuildLightColorTokens.TextPrimaryGrayColor,
        textDescriptionColor = KaiBuildLightColorTokens.TextDescriptionColor,
        darkPrimary = KaiBuildLightColorTokens.DarkPrimary,
        navyDark = KaiBuildLightColorTokens.NavyDark,
        colorPrimaryLightAccent = KaiBuildLightColorTokens.ColorPrimaryLightAccent,
        textSecondary = KaiBuildLightColorTokens.TextSecondary,
        borderLight = KaiBuildLightColorTokens.BorderLight,
        greenText = KaiBuildLightColorTokens.GreenText,
        heroGradientStart = KaiBuildLightColorTokens.HeroGradientStart,
        heroGradientEnd = KaiBuildLightColorTokens.HeroGradientEnd,
        chipBorder = KaiBuildLightColorTokens.ChipBorder,
        media =
            KaiBuildMediaColors(
                onMedia = KaiBuildLightColorTokens.OnMedia,
                onMediaMuted = KaiBuildLightColorTokens.OnMediaMuted,
                scrim = KaiBuildLightColorTokens.MediaScrim,
                glass = KaiBuildLightColorTokens.MediaGlass,
                glassBorder = KaiBuildLightColorTokens.MediaGlassBorder,
                glassChip = KaiBuildLightColorTokens.MediaGlassChip,
                indicatorInactive = KaiBuildLightColorTokens.MediaIndicatorInactive,
                buttonContainer = KaiBuildLightColorTokens.MediaButtonContainer,
            ),
        indicator = KaiBuildLightColorTokens.IconColor,
    )

// ------------------------------------------------------------
// Dark Extended Colors
// ------------------------------------------------------------

private val KaiBuildDarkExtendedColors =
    KaiBuildExtendedColors(
        primaryHover = KaiBuildDarkColorTokens.PrimaryHover,
        primaryActive = KaiBuildDarkColorTokens.PrimaryActive,
        cardBackground = KaiBuildDarkColorTokens.CardBackground,
        success = KaiBuildDarkColorTokens.Success,
        onSuccess = KaiBuildDarkColorTokens.OnSuccess,
        warning = KaiBuildDarkColorTokens.Warning,
        onWarning = KaiBuildDarkColorTokens.OnWarning,
        info = KaiBuildDarkColorTokens.Info,
        onInfo = KaiBuildDarkColorTokens.OnInfo,
        border = KaiBuildDarkColorTokens.Border,
        line = KaiBuildDarkColorTokens.Line,
        textPrimary = KaiBuildDarkColorTokens.TextPrimary,
        textBold = KaiBuildDarkColorTokens.TextBold,
        textRegular = KaiBuildDarkColorTokens.TextRegular,
        textHint = KaiBuildDarkColorTokens.TextHint,
        textHeading = KaiBuildDarkColorTokens.TextHeading,
        iconColor = KaiBuildDarkColorTokens.IconColor,
        iconTint = KaiBuildDarkColorTokens.IconTint,
        lightGray = KaiBuildDarkColorTokens.LightGray,
        gray = KaiBuildDarkColorTokens.Gray,
        grayBackground = KaiBuildDarkColorTokens.SurfaceVariant,
        grayBorder = KaiBuildDarkColorTokens.GrayBorder,
        navyBlue = KaiBuildDarkColorTokens.NavyBlue,
        supportiveOrange = KaiBuildDarkColorTokens.SupportiveOrange,
        orangeBackground = KaiBuildDarkColorTokens.Warning,
        orangeDark = KaiBuildDarkColorTokens.Warning,
        orange = KaiBuildDarkColorTokens.Orange,
        green = KaiBuildDarkColorTokens.Green,
        greenBackground = KaiBuildDarkColorTokens.Success,
        completedGreen = KaiBuildDarkColorTokens.CompletedGreen,
        secondaryGreen = KaiBuildDarkColorTokens.SecondaryGreen,
        purple = KaiBuildDarkColorTokens.Purple,
        red = KaiBuildDarkColorTokens.Red,
        redLight = KaiBuildDarkColorTokens.Error,
        redDark = KaiBuildDarkColorTokens.Error,
        redErrorBackground = KaiBuildDarkColorTokens.ErrorContainer,
        current = KaiBuildDarkColorTokens.Current,
        placeholderColor = KaiBuildDarkColorTokens.PlaceholderColor,
        textFieldColor = KaiBuildDarkColorTokens.TextFieldColor,
        textPrimaryGrayColor = KaiBuildDarkColorTokens.TextPrimaryGrayColor,
        textDescriptionColor = KaiBuildDarkColorTokens.TextDescriptionColor,
        darkPrimary = KaiBuildDarkColorTokens.DarkPrimary,
        navyDark = KaiBuildDarkColorTokens.NavyDark,
        colorPrimaryLightAccent = KaiBuildDarkColorTokens.PrimaryContainer,
        textSecondary = KaiBuildDarkColorTokens.TextSecondary,
        borderLight = KaiBuildDarkColorTokens.Border,
        greenText = KaiBuildDarkColorTokens.Success,
        heroGradientStart = KaiBuildDarkColorTokens.HeroGradientStart,
        heroGradientEnd = KaiBuildDarkColorTokens.HeroGradientEnd,
        chipBorder = KaiBuildDarkColorTokens.ChipBorder,
        media =
            KaiBuildMediaColors(
                onMedia = KaiBuildLightColorTokens.OnMedia,
                onMediaMuted = KaiBuildLightColorTokens.OnMediaMuted,
                scrim = KaiBuildLightColorTokens.MediaScrim,
                glass = KaiBuildLightColorTokens.MediaGlass,
                glassBorder = KaiBuildLightColorTokens.MediaGlassBorder,
                glassChip = KaiBuildLightColorTokens.MediaGlassChip,
                indicatorInactive = KaiBuildLightColorTokens.MediaIndicatorInactive,
                buttonContainer = KaiBuildLightColorTokens.MediaButtonContainer,
            ),
        indicator = KaiBuildLightColorTokens.IconColor,
    )

private val LocalKaiBuildColors =
    staticCompositionLocalOf { KaiBuildLightExtendedColors }

/**
 * Access extended colors from the current theme
 */
object KaiBuildTheme {

    val colors: KaiBuildExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildColors.current

    val colorScheme: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    val spacing: KaiBuildAppSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildAppSpacing.current

    val shapes: KaiBuildAppShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildAppShapes.current

    val radius: KaiBuildAppRadius
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildAppRadius.current

    val icons: KaiBuildAppIcons
        @Composable
        @ReadOnlyComposable
        get() = LocalKaiBuildAppIcons.current

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography
}

// ------------------------------------------------------------
// Main Theme
// ------------------------------------------------------------

@Composable
fun KaiBuildTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme =
        if (darkTheme) {
            KaiBuildDarkColorScheme
        } else {
            KaiBuildLightColorScheme
        }

    val extendedColors =
        if (darkTheme) {
            KaiBuildDarkExtendedColors
        } else {
            KaiBuildLightExtendedColors
        }

    CompositionLocalProvider(
        LocalKaiBuildColors provides extendedColors,
        LocalKaiBuildAppSpacing provides KaiBuildSpacing,
        LocalKaiBuildAppShapes provides KaiBuildShapes,
        LocalKaiBuildAppRadius provides KaiBuildRadius,
        LocalKaiBuildAppIcons provides KaiBuildAppIcons,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KaiBuildTypography,
            content = content,
        )
    }
}