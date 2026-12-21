package tech.techouse.kaibuild.designsystem

import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Style
import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import tech.techouse.kaibuild.core.presentation.utils.KaiBuildWidthClass

val KaiBuildFontFamily = FontFamily(
    Font(R.font.poppins_light, FontWeight.Light),
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

// ---------------------------------------------------------------------------------------------
// Style builders
// ---------------------------------------------------------------------------------------------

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
 * Scales font size and line height together to preserve their proportions.
 * Assumes both are specified (they always are in the builders above).
 */
private fun TextStyle.scaled(factor: Float) = copy(
    fontSize = fontSize * factor,
    lineHeight = lineHeight * factor,
)

// ---------------------------------------------------------------------------------------------
// Base scale: Compact (the Figma phone design). Every other class derives from it.
// ---------------------------------------------------------------------------------------------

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

/**
 * Derives a scale from the base by role GROUP. Every group has a default of 1x, so a role can
 * never be forgotten: if a screen uses titleMedium, it is covered by `title`.
 * Labels stay fixed on purpose (small UI text should not grow with the window).
 */
private fun Typography.scaledBy(
    display: Float = 1f,
    headline: Float = 1f,
    title: Float = 1f,
    body: Float = 1f,
) = copy(
    displayLarge = displayLarge.scaled(display),
    displayMedium = displayMedium.scaled(display),
    displaySmall = displaySmall.scaled(display),

    headlineLarge = headlineLarge.scaled(headline),
    headlineMedium = headlineMedium.scaled(headline),
    headlineSmall = headlineSmall.scaled(headline),

    titleLarge = titleLarge.scaled(title),
    titleMedium = titleMedium.scaled(title),
    titleSmall = titleSmall.scaled(title),

    bodyLarge = bodyLarge.scaled(body),
    bodyMedium = bodyMedium.scaled(body),
    bodySmall = bodySmall.scaled(body),
)

// Factors are starting points: tune them with design.
private val SmallPhoneTypography = CompactTypography.scaledBy(
    display = 0.90f,
    headline = 0.92f,
)

private val MediumTypography = CompactTypography.scaledBy(
    display = 1.10f,
    headline = 1.10f,
    title = 1.10f,
)

private val ExpandedTypography = CompactTypography.scaledBy(
    display = 1.25f,
    headline = 1.25f,
    title = 1.20f,
    body = 1.10f,
)

/**
 * Returns the Material typography for the given width class.
 * Used by the theme: MaterialTheme(typography = kaiBuildTypography(widthClass), ...)
 */
fun kaiBuildTypography(
    size: KaiBuildWidthClass,
): Typography = when (size) {
    KaiBuildWidthClass.SmallPhone -> SmallPhoneTypography
    KaiBuildWidthClass.Compact -> CompactTypography
    KaiBuildWidthClass.Medium -> MediumTypography
    KaiBuildWidthClass.Expanded -> ExpandedTypography
}

/** The typography the theme resolved for the current width class. Styles read this. */
internal val LocalKaiBuildTypography = staticCompositionLocalOf { CompactTypography }

// ---------------------------------------------------------------------------------------------
// Style API roles (experimental).
// One Style per text role. Styles hold no sizes of their own: they read whatever typography the
// theme resolved for the current width class, so there is a single breakpoint source.
// NOTE: Material `Text(style = ...)` takes a TextStyle, not a Style. For standalone text use
// KaiBuildTheme.typography.x; apply these with Modifier.styleable on containers.
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalFoundationStyleApi::class)
object KaiBuildTextStyles {

    val displayLarge = role { displayLarge }
    val displayMedium = role { displayMedium }
    val displaySmall = role { displaySmall }

    val headlineLarge = role { headlineLarge }
    val headlineMedium = role { headlineMedium }
    val headlineSmall = role { headlineSmall }

    val titleLarge = role { titleLarge }
    val titleMedium = role { titleMedium }
    val titleSmall = role { titleSmall }

    val bodyLarge = role { bodyLarge }
    val bodyMedium = role { bodyMedium }
    val bodySmall = role { bodySmall }

    val labelLarge = role { labelLarge }
    val labelMedium = role { labelMedium }
    val labelSmall = role { labelSmall }

    private fun role(slot: Typography.() -> TextStyle): Style = Style {
        textStyle(LocalKaiBuildTypography.currentValue.slot())
    }
}