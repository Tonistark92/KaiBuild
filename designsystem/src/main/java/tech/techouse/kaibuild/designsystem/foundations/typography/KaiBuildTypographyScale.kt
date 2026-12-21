package tech.techouse.kaibuild.designsystem.foundations.typography

import androidx.compose.runtime.Immutable
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass

/**
 * Adaptive typography scaling factors.
 *
 * Each factor applies to a typography role group.
 * Labels intentionally remain fixed across window sizes.
 */
@Immutable
data class KaiBuildTypographyScale(
    val display: Float = 1f,
    val headline: Float = 1f,
    val title: Float = 1f,
    val body: Float = 1f,
) {
    companion object {

        val SmallPhone = KaiBuildTypographyScale(
            display = 0.90f,
            headline = 0.92f,
        )

        val Compact = KaiBuildTypographyScale()

        val Medium = KaiBuildTypographyScale(
            display = 1.40f,
            headline = 1.40f,
            title = 1.40f,
        )

        val Expanded = KaiBuildTypographyScale(
            display = 1.65f,
            headline = 1.65f,
            title = 1.40f,
            body = 1.40f,
        )

        val TabletPortrait = KaiBuildTypographyScale(
            display = 1.60f,
            headline = 1.65f,
            title = 1.60f,
            body = 1.60f,
        )
    }
}

/**
 * Returns the typography scale for the current window width class.
 */
internal fun kaiBuildTypographyScale(
    widthClass: KaiBuildWidthClass,
): KaiBuildTypographyScale = when (widthClass) {
    KaiBuildWidthClass.SmallPhone -> KaiBuildTypographyScale.SmallPhone
    KaiBuildWidthClass.Compact -> KaiBuildTypographyScale.Compact
    KaiBuildWidthClass.Medium -> KaiBuildTypographyScale.Medium
    KaiBuildWidthClass.Expanded -> KaiBuildTypographyScale.Expanded
    KaiBuildWidthClass.TabletPortrait -> KaiBuildTypographyScale.TabletPortrait
}
