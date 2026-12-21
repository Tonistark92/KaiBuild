package tech.techouse.kaibuild.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.color.KaiBuildPalette
import tech.techouse.kaibuild.designsystem.foundations.color.KaiBuildLightColors
import tech.techouse.kaibuild.designsystem.foundations.color.KaiBuildDarkColors
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass
import tech.techouse.kaibuild.designsystem.foundations.layout.kaiBuildLayout
import tech.techouse.kaibuild.designsystem.foundations.spacing.KaiBuildSpacing
import tech.techouse.kaibuild.designsystem.foundations.shape.KaiBuildRadius
import tech.techouse.kaibuild.designsystem.foundations.shape.KaiBuildShapes
import tech.techouse.kaibuild.designsystem.foundations.shape.kaiBuildShapes

// ---------------------------------------------------------------------------------------------
// Spacing defaults
// ---------------------------------------------------------------------------------------------

val DefaultKaiBuildSpacing = KaiBuildSpacing(
    extraSmall = 4.dp,
    small = 8.dp,
    medium = 16.dp,
    large = 24.dp,
    extraLarge = 32.dp,
    huge = 64.dp,
)

// ---------------------------------------------------------------------------------------------
// Layout defaults
// ---------------------------------------------------------------------------------------------

val DefaultKaiBuildLayout = kaiBuildLayout(
    widthClass = KaiBuildWidthClass.Compact,
    spacing = DefaultKaiBuildSpacing,
)

// ---------------------------------------------------------------------------------------------
// Radius defaults
// ---------------------------------------------------------------------------------------------

val DefaultKaiBuildRadius = KaiBuildRadius(
    extraSmall = 10.dp,
    small = 20.dp,
    medium = 40.dp,
    large = 50.dp,
    extraLarge = 60.dp,
)

// ---------------------------------------------------------------------------------------------
// Shape defaults
// ---------------------------------------------------------------------------------------------

val DefaultKaiBuildShapes: KaiBuildShapes = kaiBuildShapes(
    radius = DefaultKaiBuildRadius,
)

// ---------------------------------------------------------------------------------------------
// Material 3 light color scheme
// ---------------------------------------------------------------------------------------------

val KaiBuildLightColorScheme: ColorScheme = lightColorScheme(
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

// ---------------------------------------------------------------------------------------------
// Material 3 dark color scheme
// ---------------------------------------------------------------------------------------------

val KaiBuildDarkColorScheme: ColorScheme = darkColorScheme(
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
