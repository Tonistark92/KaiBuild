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
        val blue50 = Color(0xFFEAF5FC)
        val blue100 = Color(0xFFD2E9F9)
        val blue200 = Color(0xFFA3D4F2)
        val blue300 = Color(0xFF70B9E8)
        val blue400 = Color(0xFF3D9DDD)
        val blue500 = Color(0xFF0681D5)
        val blue600 = Color(0xFF0681D5)
        val blue700 = Color(0xFF015A95)
        val blue800 = Color(0xFF014876)
        val blue900 = Color(0xFF003653)

        // Brand navy
        val navy900 = Color(0xFF021528)
        val navy800 = Color(0xFF111C2C)

        // Gradiant banner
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
        val green100 = Color(0xFFB8E3C8)
        val greenAlpha = Color(0x9C00A0A0)
    }

    object Amber {
        val amber500 = Color(0xFFF1B44C)
        val amber100 = Color(0xFFFFC693)
    }

    object Red {
        // Semantic error
        val red700 = Color(0xFFB42318)
        val red100 = Color(0xFFFFDAD6)
        val red950 = Color(0xFF410002)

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

    object Accent {
        val orange = Color(0xFFFF8D28)
        val purple = Color(0xFF543592)
        val teal = Color(0xFF145A66)
        val darkPrimary = Color(0xFF00598F)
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
    }
}
