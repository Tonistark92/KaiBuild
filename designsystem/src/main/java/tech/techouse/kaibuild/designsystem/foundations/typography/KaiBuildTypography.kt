package tech.techouse.kaibuild.designsystem.foundations.typography

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass

// ------------------------------------------------------------
// Typography style builders
// ------------------------------------------------------------

private fun headingStyle(
    fontSize: Int,
    lineHeight: Int,
    fontWeight: FontWeight = FontWeight.SemiBold,
) = TextStyle(
    fontFamily = KaiBuildFontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
)

private fun bodyStyle(
    fontSize: Int,
    lineHeight: Int,
) = TextStyle(
    fontFamily = KaiBuildFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = fontSize.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
)

private fun labelStyle(
    fontSize: Int,
    lineHeight: Int,
) = TextStyle(
    fontFamily = KaiBuildFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = fontSize.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.5.sp,
)

// ------------------------------------------------------------
// Base typography
// Compact is the reference design from Figma.
// ------------------------------------------------------------

private val CompactTypography = Typography(

    // Display
    displayLarge = headingStyle(40, 48, FontWeight.Light),
    displayMedium = headingStyle(36, 43, FontWeight.Light),
    displaySmall = headingStyle(32, 38, FontWeight.Light),

    // Headlines
    headlineLarge = headingStyle(32, 38),
    headlineMedium = headingStyle(26, 31),
    headlineSmall = headingStyle(23, 28),

    // Titles
    titleLarge = headingStyle(23, 28),
    titleMedium = headingStyle(20, 24),
    titleSmall = headingStyle(16, 19),

    // Body
    bodyLarge = bodyStyle(13, 20),
    bodyMedium = bodyStyle(13, 20),
    bodySmall = bodyStyle(11, 17),

    // Labels
    labelLarge = labelStyle(13, 16),
    labelMedium = labelStyle(12, 15),
    labelSmall = labelStyle(11, 14),
)

// ------------------------------------------------------------
// Typography scaling
// ------------------------------------------------------------

private fun TextStyle.scaled(factor: Float): TextStyle = copy(
    fontSize = fontSize * factor,
    lineHeight = lineHeight * factor,
)

/**
 * Applies adaptive scaling by typography role group.
 *
 * Labels are intentionally excluded because they should remain
 * consistent across different window sizes.
 */
private fun Typography.scaledBy(
    scale: KaiBuildTypographyScale,
): Typography = copy(

    // Display
    displayLarge = displayLarge.scaled(scale.display),
    displayMedium = displayMedium.scaled(scale.display),
    displaySmall = displaySmall.scaled(scale.display),

    // Headlines
    headlineLarge = headlineLarge.scaled(scale.headline),
    headlineMedium = headlineMedium.scaled(scale.headline),
    headlineSmall = headlineSmall.scaled(scale.headline),

    // Titles
    titleLarge = titleLarge.scaled(scale.title),
    titleMedium = titleMedium.scaled(scale.title),
    titleSmall = titleSmall.scaled(scale.title),

    // Body
    bodyLarge = bodyLarge.scaled(scale.body),
    bodyMedium = bodyMedium.scaled(scale.body),
    bodySmall = bodySmall.scaled(scale.body),
)

// ------------------------------------------------------------
// Public typography resolver
// ------------------------------------------------------------

/**
 * Returns the Material 3 typography for the supplied width class.
 *
 * Compact is the base Figma typography.
 * Other width classes apply their respective adaptive scales.
 */
fun kaiBuildTypography(
    widthClass: KaiBuildWidthClass,
): Typography {
    val scale = kaiBuildTypographyScale(widthClass)

    return if (widthClass == KaiBuildWidthClass.Compact) {
        CompactTypography
    } else {
        CompactTypography.scaledBy(scale)
    }
}

/**
 * Typography resolved by KaiBuildTheme.
 *
 * Style roles read this value so they always use the same
 * responsive typography as MaterialTheme.
 */
internal val LocalKaiBuildTypography =
    staticCompositionLocalOf { CompactTypography }
