
package tech.techouse.kaibuild.designsystem.foundations.color

import androidx.compose.ui.graphics.Color

/**
 * Raw KaiBuild color values.
 *
 * This is an implementation detail of the design system.
 * Screens should consume KaiBuildTheme.colors or MaterialTheme.colorScheme,
 * not this palette directly.
 */
internal object KaiBuildPalette {

    object Brand {
        // Primary KaiBuild blue
        val blue50 = Color(0xFFEAF5FB)
        val blue100 = Color(0xFFD2E9F9)
        val blue200 = Color(0xFFA3D4F2)
        val blue300 = Color(0xFF70B9E8)
        val blue400 = Color(0xFF3D9DDD)
        val blue500 = Color(0xFF0681D5)
        val blue600 = Color(0xFF016FBA)
        val blue700 = Color(0xFF015A95)
        val blue800 = Color(0xFF014876)
        val blue900 = Color(0xFF003653)

        // Brand navy
        val navy900 = Color(0xFF021528)
        val navy800 = Color(0xFF111C2C)

        // Gradient banner
        val GradiantStart = Color(0xFF04385E)
        val GradiantEnd = Color(0xFF0170BA)
    }

    object Neutral {
        val white = Color(0xFFFFFFFF)
        val black = Color(0xFF000000)

        val neutral0 = Color(0xFFFFFFFF)
        val neutral50 = Color(0xFFF8FAFB)
        val neutral100 = Color(0xFFF2F3F7)
        val neutral150 = Color(0xFFEFF2F7)
        val neutral200 = Color(0xFFE6E8EE)
        val neutral300 = Color(0xFFCED4DA)
        val neutral400 = Color(0xFFADB5BD)
        val neutral500 = Color(0xFF8E8E93)
        val neutral600 = Color(0xFF74788D)
        val neutral700 = Color(0xFF495057)
        val neutral800 = Color(0xFF343A40)
        val neutral900 = Color(0xFF212529)
        val neutral950 = Color(0xFF152B37)

        // Additional existing project colors
        val grayBackground = Color(0xFFC7C7CC)
        val grayBorder = Color(0xFFF0F0F0)
        val lightGray = Color(0xFFF2F2F7)
        val textPrimaryGray = Color(0xFF6D7682)
        val textDescription = Color(0xFF404750)
        val textSecondary = Color(0xFF434654)
        val borderLight = Color(0xFFE3E6D6)

        // Dark-mode neutral values
        val dark950 = Color(0xFF101820)
        val dark900 = Color(0xFF17232D)
        val dark850 = Color(0xFF1E2D39)
        val dark800 = Color(0xFF243542)
        val dark700 = Color(0xFF344653)

        val darkTextPrimary = Color(0xFFF3F6F8)
        val darkTextSecondary = Color(0xFFB8C4CE)
        val darkTextMuted = Color(0xFF91A0AC)
    }

    object Green {
        val green500 = Color(0xFF00A09C)
        val green600 = Color(0xFF1F9468)
        val green700 = Color(0xFF216744)
        val green800 = Color(0xFF137333)
        val green300 = Color(0xFF34C38F)

        val green50 = Color(0xFFECF8F1)
        val green650 = Color(0xFF147D4D)
        val green900 = Color(0xFF0D422B)
        val teal700 = Color(0xFF006E6A)
        val green100 = Color(0xFFB8E3C8)
        val greenAlpha = Color(0x9C00A0A0)
    }

    object Slate {
        val slate50 = Color(0xFFF6F9FB)
        val slate100 = Color(0xFFEEF3F6)
        val slate200 = Color(0xFFD5E0E7)

        val slate500 = Color(0xFF6D818F)
        val slate600 = Color(0xFF536875)
        val slate700 = Color(0xFF3D505D)

        val slate900 = Color(0xFF1B2B36)
        val slate950 = Color(0xFF152B37)
    }

    object Amber {
        val amber500 = Color(0xFFF1B44C)
        val amber100 = Color(0xFFFFC693)

        val amber50 = Color(0xFFFFF8E8)
        val amber200 = Color(0xFFF9D890)
        val amber700 = Color(0xFF8A5A00)
        val amber900 = Color(0xFF5A3A00)
    }

    object Red {
        // Semantic error
        val red700 = Color(0xFFB42318)
        val red100 = Color(0xFFFFDAD6)
        val red950 = Color(0xFF410002)

        val red50 = Color(0xFFFEF3F2)
        val red200 = Color(0xFFFECACA)
        val red800 = Color(0xFF7A271A)

        // Brand danger accent
        val danger = Color(0xFFFF383C)
        val dangerSoft = Color(0xE1FFB2B2)

        // Existing legacy accent
        val darkRed = Color(0xFF8D2833)
    }

    object Info {
        val blue500 = Color(0xFF50A5F1)
        val blue700 = Color(0xFF145A66)
    }

    /**
     * Semantic status colors used by light and dark themes.
     *
     * The dark status roles are intentionally defined here rather than
     * being hardcoded inside KaiBuildDarkColors.
     */
    object Status {
        // Light-theme info color
        val lightInfoMain = Color(0xFF1769AA)

        // Success
        val successMain = Color(0xFF3BBF88)
        val successOnMain = Color(0xFF10251D)
        val successContainer = Color(0xFF15382A)
        val successOnContainer = Color(0xFFB8E3C8)
        val successContainerStrong = Color(0xFF194B38)

        // Warning
        val warningMain = Color(0xFFF6C15E)
        val warningOnMain = Color(0xFF30230A)
        val warningContainer = Color(0xFF3D3015)
        val warningOnContainer = Color(0xFFFFDFA3)
        val warningContainerStrong = Color(0xFF51401D)

        // Info
        val infoMain = Color(0xFF70B9F3)
        val infoOnMain = Color(0xFF10283B)
        val infoContainer = Color(0xFF132F45)
        val infoOnContainer = Color(0xFFD2E9F9)
        val infoContainerStrong = Color(0xFF183D5A)

        // Error
        val errorMain = Color(0xFFFF8A80)
        val errorOnMain = Color(0xFF3B0A08)
        val errorContainer = Color(0xFF4A1713)
        val errorOnContainer = Color(0xFFFFDAD6)
        val errorContainerStrong = Color(0xFF5C1E1A)

        // Loading shares the info supporting colors.
        val loadingMain = Brand.blue400
        val loadingOnMain = infoOnMain
        val loadingContainer = infoContainer
        val loadingOnContainer = infoOnContainer
        val loadingContainerStrong = infoContainerStrong
    }

    object Accent {
        val orange = Color(0xFFFF8D28)
        val purple = Color(0xFF543592)
        val teal = Color(0xFF145A66)
        val tealLight = Color(0xFF80C7CF)
        val tealContainerDark = Color(0xFF244B52)
        val onTealContainerDark = Color(0xFFC0E9EC)
    }

    object Alpha {
        val transparent = Color.Transparent

        // Media overlays
        val white90 = Color(0xE6FFFFFF)
        val white12 = Color(0x1FFFFFFF)
        val white18 = Color(0x2EFFFFFF)
        val white15 = Color(0x26FFFFFF)
        val white20 = Color(0x33FFFFFF)

        val black = Color(0xFF000000)
        val navyScrim = Color(0x73021528)
        val blackScrim = Color(0x99000000)
    }
}
