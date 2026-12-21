package tech.techouse.kaibuild.designsystem.styles.typography

import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import tech.techouse.kaibuild.designsystem.foundations.typography.LocalKaiBuildTypography
import tech.techouse.kaibuild.designsystem.styles.KaiBuildStyleLocals

@OptIn(ExperimentalFoundationStyleApi::class)
object KaiBuildTextStyles {

    // Display
    val displayLarge = role { displayLarge }
    val displayMedium = role { displayMedium }
    val displaySmall = role { displaySmall }

    // Headlines
    val headlineLarge = role { headlineLarge }
    val headlineMedium = role { headlineMedium }
    val headlineSmall = role { headlineSmall }

    // Titles
    val titleLarge = role { titleLarge }
    val titleMedium = role { titleMedium }
    val titleSmall = role { titleSmall }

    // Body
    val bodyLarge = role { bodyLarge }
    val bodyMedium = role { bodyMedium }
    val bodySmall = role { bodySmall }

    // Labels
    val labelLarge = role { labelLarge }
    val labelMedium = role { labelMedium }
    val labelSmall = role { labelSmall }

    private fun role(
        slot: Typography.() -> TextStyle,
    ): CommonStyle = CommonStyle {
        KaiBuildStyleLocals.typoStyleProperty.provide(
            LocalKaiBuildTypography.currentValue.slot()
        )
    }
}
