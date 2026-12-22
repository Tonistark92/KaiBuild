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

private val light = KaiBuildLightColors
private val dark = KaiBuildDarkColors

val KaiBuildLightColorScheme: ColorScheme = lightColorScheme(
    primary = light.action.primary,
    onPrimary = light.action.onPrimary,
    primaryContainer = KaiBuildPalette.Brand.blue100,
    onPrimaryContainer = KaiBuildPalette.Brand.navy900,

    secondary = light.action.primary,
    onSecondary = light.action.onPrimary,
    secondaryContainer = light.background.canvas,
    onSecondaryContainer = light.text.primary,

    tertiary = KaiBuildPalette.Accent.teal,
    onTertiary = KaiBuildPalette.Neutral.white,
    tertiaryContainer = light.background.canvas,
    onTertiaryContainer = light.text.heading,

    error = light.status.error.main,
    onError = light.status.error.onMain,
    errorContainer = light.status.error.containerStrong,
    onErrorContainer = light.status.error.onContainer,

    background = light.background.screen,
    onBackground = light.text.primary,

    surface = light.background.surface,
    onSurface = light.text.primary,
    surfaceVariant = light.background.surfaceVariant,
    onSurfaceVariant = light.text.body,

    outline = light.border.strong,
    outlineVariant = light.border.default,
    scrim = KaiBuildPalette.Alpha.navyScrim,

    inverseSurface = KaiBuildPalette.Brand.navy900,
    inverseOnSurface = KaiBuildPalette.Neutral.neutral50,
    inversePrimary = KaiBuildPalette.Brand.blue200,

    surfaceTint = light.action.primary,
    surfaceDim = KaiBuildPalette.Slate.slate200,
    surfaceBright = light.background.surface,
    surfaceContainerLowest = light.background.surface,
    surfaceContainerLow = light.background.surfaceVariant,
    surfaceContainer = light.background.canvas,
    surfaceContainerHigh = KaiBuildPalette.Slate.slate200,
    surfaceContainerHighest = KaiBuildPalette.Neutral.neutral300,
)

val KaiBuildDarkColorScheme: ColorScheme = darkColorScheme(
    primary = dark.action.primary,
    onPrimary = dark.action.onPrimary,
    primaryContainer = KaiBuildPalette.Brand.blue800,
    onPrimaryContainer = KaiBuildPalette.Brand.blue100,

    secondary = KaiBuildPalette.Brand.blue300,
    onSecondary = dark.action.onPrimary,
    secondaryContainer = dark.background.surfaceVariant,
    onSecondaryContainer = dark.text.primary,

    tertiary = KaiBuildPalette.Accent.tealLight,
    onTertiary = KaiBuildPalette.Neutral.dark950,
    tertiaryContainer = KaiBuildPalette.Accent.tealContainerDark,
    onTertiaryContainer = KaiBuildPalette.Accent.onTealContainerDark,

    error = dark.status.error.main,
    onError = dark.status.error.onMain,
    errorContainer = dark.status.error.containerStrong,
    onErrorContainer = dark.status.error.onContainer,

    background = dark.background.screen,
    onBackground = dark.text.primary,

    surface = dark.background.surface,
    onSurface = dark.text.primary,
    surfaceVariant = dark.background.surfaceVariant,
    onSurfaceVariant = dark.text.body,

    outline = dark.border.strong,
    outlineVariant = dark.border.default,
    scrim = KaiBuildPalette.Alpha.blackScrim,

    inverseSurface = KaiBuildPalette.Neutral.neutral900,
    inverseOnSurface = KaiBuildPalette.Neutral.neutral50,
    inversePrimary = KaiBuildPalette.Brand.blue700,

    surfaceTint = dark.action.primary,
    surfaceDim = dark.background.canvas,
    surfaceBright = KaiBuildPalette.Neutral.dark700,
    surfaceContainerLowest = dark.background.canvas,
    surfaceContainerLow = dark.background.surface,
    surfaceContainer = dark.background.elevated,
    surfaceContainerHigh = dark.background.surfaceVariant,
    surfaceContainerHighest = KaiBuildPalette.Neutral.dark700,
)
