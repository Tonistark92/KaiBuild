package tech.techouse.kaibuild.designsystem

import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Style
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val KaiBuildFontFamily = FontFamily(
    Font(R.font.poppins_light, FontWeight.Light),
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

enum class KaiBuildTypographySize {
    SmallPhone,
    Compact,
    Medium,
    Expanded,
}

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

/**
 * Scales font size and line height together
 * to preserve their proportions.
 */
private fun TextStyle.scaled(factor: Float) = copy(
    fontSize = fontSize * factor,
    lineHeight = lineHeight * factor,
)

private val CompactTypography = Typography(
    displayLarge = headingStyle(40, 48, FontWeight.Light),
    displayMedium = headingStyle(36, 43, FontWeight.Light),
    displaySmall = headingStyle(32, 38, FontWeight.Light),

    headlineLarge = headingStyle(32, 38),
    headlineMedium = headingStyle(26, 31),
    headlineSmall = headingStyle(23, 28),

    titleLarge = headingStyle(23, 28),
    titleMedium = headingStyle(20, 24),
    titleSmall = headingStyle(16, 19),

    bodyLarge = bodyStyle(13, 20),
    bodyMedium = bodyStyle(13, 20),
    bodySmall = bodyStyle(11, 17),

    labelLarge = labelStyle(13, 16),
    labelMedium = labelStyle(12, 15),
    labelSmall = labelStyle(11, 14),
)

private val SmallPhoneTypography = CompactTypography.copy(
    displayLarge = CompactTypography.displayLarge.scaled(0.90f),
    displayMedium = CompactTypography.displayMedium.scaled(0.90f),
    displaySmall = CompactTypography.displaySmall.scaled(0.90f),

    headlineLarge = CompactTypography.headlineLarge.scaled(0.90f),
    headlineMedium = CompactTypography.headlineMedium.scaled(0.95f),
    headlineSmall = CompactTypography.headlineSmall.scaled(0.95f),
)

private val MediumTypography = CompactTypography.copy(
    displayLarge = CompactTypography.displayLarge.scaled(1.10f),
    displayMedium = CompactTypography.displayMedium.scaled(1.10f),
    displaySmall = CompactTypography.displaySmall.scaled(1.10f),

    headlineLarge = CompactTypography.headlineLarge.scaled(1.10f),
    headlineMedium = CompactTypography.headlineMedium.scaled(1.10f),
    headlineSmall = CompactTypography.headlineSmall.scaled(1.10f),
)

private val ExpandedTypography = CompactTypography.copy(
    displayLarge = CompactTypography.displayLarge.scaled(1.25f),
    displayMedium = CompactTypography.displayMedium.scaled(1.25f),
    displaySmall = CompactTypography.displaySmall.scaled(1.25f),

    headlineLarge = CompactTypography.headlineLarge.scaled(1.25f),
    headlineMedium = CompactTypography.headlineMedium.scaled(1.25f),
    headlineSmall = CompactTypography.headlineSmall.scaled(1.25f),

    titleLarge = CompactTypography.titleLarge.scaled(1.15f),
)

/**
 * Returns the Material typography configuration for the given window category.
 */
fun kaiBuildTypography(
    size: KaiBuildTypographySize,
): Typography = when (size) {
    KaiBuildTypographySize.SmallPhone -> SmallPhoneTypography
    KaiBuildTypographySize.Compact -> CompactTypography
    KaiBuildTypographySize.Medium -> MediumTypography
    KaiBuildTypographySize.Expanded -> ExpandedTypography
}

/**
 * Reads the current screen-width category.
 *
 * This uses LocalConfiguration instead of the newer media-query APIs,
 * keeping the implementation compatible with older Compose UI versions.
 */
@Composable
fun rememberKaiBuildTypographySize(): KaiBuildTypographySize {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp

    return when {
        screenWidthDp < 360 -> KaiBuildTypographySize.SmallPhone
        screenWidthDp < 600 -> KaiBuildTypographySize.Compact
        screenWidthDp < 840 -> KaiBuildTypographySize.Medium
        else -> KaiBuildTypographySize.Expanded
    }
}

/**
 * Foundation Style API roles.
 *
 * These roles use the base compact typography. For adaptive typography,
 * use MaterialTheme.typography inside composables.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
object KaiBuildTextStyles {

    val displayLarge = role(CompactTypography.displayLarge)
    val displayMedium = role(CompactTypography.displayMedium)
    val displaySmall = role(CompactTypography.displaySmall)

    val headlineLarge = role(CompactTypography.headlineLarge)
    val headlineMedium = role(CompactTypography.headlineMedium)
    val headlineSmall = role(CompactTypography.headlineSmall)

    val titleLarge = role(CompactTypography.titleLarge)
    val titleMedium = role(CompactTypography.titleMedium)
    val titleSmall = role(CompactTypography.titleSmall)

    val bodyLarge = role(CompactTypography.bodyLarge)
    val bodyMedium = role(CompactTypography.bodyMedium)
    val bodySmall = role(CompactTypography.bodySmall)

    val labelLarge = role(CompactTypography.labelLarge)
    val labelMedium = role(CompactTypography.labelMedium)
    val labelSmall = role(CompactTypography.labelSmall)

    private fun role(style: TextStyle): Style = Style {
        textStyle(style)
    }
}