package tech.techouse.kaibuild.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import tech.techouse.kaibuild.designsystem.foundations.color.KaiBuildColors
import tech.techouse.kaibuild.designsystem.foundations.color.KaiBuildLightColors
import tech.techouse.kaibuild.designsystem.foundations.icons.KaiBuildAppIcons
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildLayout
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass
import tech.techouse.kaibuild.designsystem.foundations.shape.KaiBuildRadius
import tech.techouse.kaibuild.designsystem.foundations.shape.KaiBuildShapes
import tech.techouse.kaibuild.designsystem.foundations.spacing.KaiBuildSpacing
import tech.techouse.kaibuild.designsystem.foundations.typography.kaiBuildTypography

internal val LocalKaiBuildColors =
    staticCompositionLocalOf<KaiBuildColors> {
        KaiBuildLightColors
    }

internal val LocalKaiBuildTypography =
    staticCompositionLocalOf<Typography> {
        kaiBuildTypography(KaiBuildWidthClass.Compact)
    }

internal val LocalKaiBuildSpacing =
    staticCompositionLocalOf<KaiBuildSpacing> {
        DefaultKaiBuildSpacing
    }

internal val LocalKaiBuildLayout =
    staticCompositionLocalOf<KaiBuildLayout> {
        DefaultKaiBuildLayout
    }

internal val LocalKaiBuildShapes =
    staticCompositionLocalOf<KaiBuildShapes> {
        DefaultKaiBuildShapes
    }

internal val LocalKaiBuildRadius =
    staticCompositionLocalOf<KaiBuildRadius> {
        DefaultKaiBuildRadius
    }

internal val LocalKaiBuildAppIcons =
    staticCompositionLocalOf<KaiBuildAppIcons> {
        KaiBuildAppIcons
    }