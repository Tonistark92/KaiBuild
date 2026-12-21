package tech.techouse.kaibuild.designsystem.foundations.color



import androidx.compose.ui.graphics.Color

internal val KaiBuildLightColors =
    KaiBuildColors(
        text = TextColors(
            primary = KaiBuildPalette.Neutral.neutral900,
            heading = KaiBuildPalette.Brand.navy900,
            body = KaiBuildPalette.Neutral.neutral700,
            secondary = KaiBuildPalette.Neutral.textSecondary,
            muted = KaiBuildPalette.Neutral.neutral600,
            placeholder = KaiBuildPalette.Neutral.neutral600,
            disabled = KaiBuildPalette.Neutral.textPrimaryGray,
        ),

        background = BackgroundColors(
            canvas = Color(0xFFEEF3F6),
            surface = KaiBuildPalette.Neutral.white,
            surfaceVariant = KaiBuildPalette.Neutral.neutral150,
            elevated = KaiBuildPalette.Neutral.neutral100,
            card = KaiBuildPalette.Neutral.white,
        ),

        border = BorderColors(
            default = KaiBuildPalette.Neutral.neutral400,
            subtle = KaiBuildPalette.Neutral.grayBorder,
            strong = KaiBuildPalette.Neutral.neutral300,
            focus = KaiBuildPalette.Brand.blue500,
        ),

        icon = IconColors(
            primary = KaiBuildPalette.Neutral.neutral700,
            secondary = KaiBuildPalette.Neutral.neutral400,
            muted = KaiBuildPalette.Neutral.neutral500,
            inactive = KaiBuildPalette.Neutral.neutral400,
        ),

        status = StatusColors(
            success = StatusRole(
                main = KaiBuildPalette.Green.green700,
                onMain = KaiBuildPalette.Neutral.white,
                container = KaiBuildPalette.Green.green100,
                onContainer = KaiBuildPalette.Green.green700,
            ),
            warning = StatusRole(
                main = KaiBuildPalette.Amber.amber500,
                onMain = Color(0xFF2A2D2D),
                container = KaiBuildPalette.Amber.amber100,
                onContainer = Color(0xFF5C3B00),
            ),
            info = StatusRole(
                main = Color(0xFF1769AA),
                onMain = KaiBuildPalette.Neutral.white,
                container = KaiBuildPalette.Brand.blue100,
                onContainer = KaiBuildPalette.Brand.navy900,
            ),
            error = StatusRole(
                main = KaiBuildPalette.Red.red700,
                onMain = KaiBuildPalette.Neutral.white,
                container = KaiBuildPalette.Red.red100,
                onContainer = KaiBuildPalette.Red.red950,
            ),
        ),

        static = StaticColors(
            white = KaiBuildPalette.Neutral.white,
            black = KaiBuildPalette.Neutral.black,
            transparent = KaiBuildPalette.Alpha.transparent,
        ),

        action = ActionColors(
            primaryHover = KaiBuildPalette.Brand.blue700,
            primaryPressed = KaiBuildPalette.Brand.blue800,
        ),

        gradiant = GradiantColors(
            gradientStart = KaiBuildPalette.Brand.GradiantStart,
            gradientEnd = KaiBuildPalette.Brand.GradiantEnd,
            chipBorder = KaiBuildPalette.Alpha.white20,
        ),

        textField = TextFieldColors(
            container = KaiBuildPalette.Neutral.white,
            disabledContainer = KaiBuildPalette.Neutral.neutral100,
        ),

        media = MediaColors(
            onMedia = KaiBuildPalette.Neutral.white,
            onMediaMuted = KaiBuildPalette.Alpha.white90,
            scrim = KaiBuildPalette.Alpha.black,
            glass = KaiBuildPalette.Alpha.white12,
            glassBorder = KaiBuildPalette.Alpha.white18,
            glassChip = KaiBuildPalette.Alpha.white15,
            indicatorInactive = KaiBuildPalette.Neutral.white,
            buttonContainer = KaiBuildPalette.Neutral.white,
        ),
    )




internal val KaiBuildDarkColors =
    KaiBuildColors(
        text = TextColors(
            primary = KaiBuildPalette.Neutral.darkTextPrimary,
            heading = KaiBuildPalette.Neutral.darkTextPrimary,
            body = KaiBuildPalette.Neutral.darkTextSecondary,
            secondary = KaiBuildPalette.Neutral.darkTextSecondary,
            muted = KaiBuildPalette.Neutral.darkTextMuted,
            placeholder = KaiBuildPalette.Neutral.darkTextMuted,
            disabled = KaiBuildPalette.Neutral.darkTextMuted,
        ),

        background = BackgroundColors(
            canvas = KaiBuildPalette.Neutral.dark950,
            surface = KaiBuildPalette.Neutral.dark900,
            surfaceVariant = KaiBuildPalette.Neutral.dark800,
            elevated = KaiBuildPalette.Neutral.dark850,
            card = KaiBuildPalette.Neutral.dark900,
        ),

        border = BorderColors(
            default = KaiBuildPalette.Neutral.dark700,
            subtle = KaiBuildPalette.Neutral.dark800,
            strong = KaiBuildPalette.Neutral.dark700,
            focus = KaiBuildPalette.Brand.blue400,
        ),

        icon = IconColors(
            primary = KaiBuildPalette.Neutral.darkTextPrimary,
            secondary = KaiBuildPalette.Neutral.darkTextSecondary,
            muted = KaiBuildPalette.Neutral.darkTextMuted,
            inactive = KaiBuildPalette.Neutral.dark700,
        ),

        status = StatusColors(
            success = StatusRole(
                main = Color(0xFF3BBF88),
                onMain = Color(0xFF10251D),
                container = Color(0xFF194B38),
                onContainer = Color(0xFFB8E3C8),
            ),
            warning = StatusRole(
                main = Color(0xFFF6C15E),
                onMain = Color(0xFF30230A),
                container = Color(0xFF51401D),
                onContainer = Color(0xFFFFDFA3),
            ),
            info = StatusRole(
                main = Color(0xFF70B9F3),
                onMain = Color(0xFF10283B),
                container = Color(0xFF183D5A),
                onContainer = Color(0xFFD2E9F9),
            ),
            error = StatusRole(
                main = Color(0xFFFF8A80),
                onMain = Color(0xFF3B0A08),
                container = Color(0xFF5C1E1A),
                onContainer = Color(0xFFFFDAD6),
            ),
        ),

        static = StaticColors(
            white = KaiBuildPalette.Neutral.white,
            black = KaiBuildPalette.Neutral.black,
            transparent = KaiBuildPalette.Alpha.transparent,
        ),

        action = ActionColors(
            primaryHover = KaiBuildPalette.Brand.blue300,
            primaryPressed = KaiBuildPalette.Brand.blue400,
        ),

        gradiant = GradiantColors(
            gradientStart = KaiBuildPalette.Brand.GradiantStart,
            gradientEnd = KaiBuildPalette.Brand.GradiantEnd,
            chipBorder = KaiBuildPalette.Alpha.white20,
        ),

        textField = TextFieldColors(
            container = KaiBuildPalette.Neutral.dark850,
            disabledContainer = KaiBuildPalette.Neutral.dark800,
        ),

        media = MediaColors(
            onMedia = KaiBuildPalette.Neutral.white,
            onMediaMuted = KaiBuildPalette.Alpha.white90,
            scrim = KaiBuildPalette.Alpha.black,
            glass = KaiBuildPalette.Alpha.white12,
            glassBorder = KaiBuildPalette.Alpha.white18,
            glassChip = KaiBuildPalette.Alpha.white15,
            indicatorInactive = KaiBuildPalette.Neutral.white,
            buttonContainer = KaiBuildPalette.Neutral.white,
        ),
    )
