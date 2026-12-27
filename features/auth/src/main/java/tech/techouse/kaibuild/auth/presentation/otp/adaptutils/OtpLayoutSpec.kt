package tech.techouse.kaibuild.auth.presentation.otp.adaptutils


import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.KaiLayout

enum class OtpArrangement {
    SingleColumn,
    Card,
    SplitPane,
}

@Immutable
data class OtpLayoutSpec(
    val arrangement: OtpArrangement,
    val contentMaxWidth: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val cardWidthFraction: Float = 0.8f,
    val cardMinWidth: Dp = 440.dp,
    val cardMaxWidth: Dp = 560.dp,
    val brandShare: Float = 0.34f,
)

/**
 * Derives the OTP layout from the global KaiLayout.
 *
 * KaiLayout owns window classification and global spacing.
 * This spec owns only OTP-specific layout decisions.
 */
fun KaiLayout.otpSpec(): OtpLayoutSpec {
    val arrangement = when {
        isShort && isTablet -> OtpArrangement.SplitPane
        isPhone -> OtpArrangement.SingleColumn
        else -> OtpArrangement.Card
    }

    return when (arrangement) {
        OtpArrangement.SingleColumn -> OtpLayoutSpec(
            arrangement = arrangement,
            contentMaxWidth = 480.dp,
            horizontalPadding = margin,
            verticalPadding = verticalMargin,
        )

        OtpArrangement.Card -> {
            val portraitTablet = isTabletPortrait

            OtpLayoutSpec(
                arrangement = arrangement,
                contentMaxWidth = contentMaxWidth,
                horizontalPadding = margin,
                verticalPadding = verticalMargin,
                cardWidthFraction = if (portraitTablet) 0.80f else 0.62f,
                cardMinWidth = if (portraitTablet) 440.dp else 480.dp,
                cardMaxWidth = if (portraitTablet) 560.dp else 600.dp,
            )
        }

        OtpArrangement.SplitPane -> OtpLayoutSpec(
            arrangement = arrangement,
            contentMaxWidth = 440.dp,
            horizontalPadding = margin,
            verticalPadding = verticalMargin,
            brandShare = 0.34f,
        )
    }
}
