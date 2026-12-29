package tech.techouse.kaibuild.auth.presentation.login.adaptutils

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.KaiLayout
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass

enum class FormArrangement {
    SingleColumn,
    Card,
    SplitPane,
}

@Immutable
data class FormLayoutSpec(
    val arrangement: FormArrangement,
    val contentMaxWidth: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val brandShare: Float = 0f,
    val checklistColumns: Int = 2,
    val cardWidthFraction: Float = 0.6f,
    val cardMinWidth: Dp = 480.dp,
    val cardMaxWidth: Dp = 720.dp,
)

/**
 * Derives the auth/form layout from the global KaiLayout.
 *
 * Global window classification and spacing are owned by KaiLayout.
 * This extension contains only form-specific decisions.
 */
fun KaiLayout.formSpec(): FormLayoutSpec {
    val arrangement = when {
        // Short tablet windows need the split layout.
        isShort && isTablet -> FormArrangement.SplitPane

        // Phones use the full available width.
        isPhone -> FormArrangement.SingleColumn

        // Tablets and larger windows use a centered card.
        else -> FormArrangement.Card
    }

    return when (arrangement) {
        FormArrangement.SingleColumn -> FormLayoutSpec(
            arrangement = arrangement,
            contentMaxWidth = contentMaxWidth,
            horizontalPadding = margin,
            verticalPadding = verticalMargin,
            checklistColumns = if (
                window.width == KaiBuildWidthClass.SmallPhone
            ) {
                1
            } else {
                2
            },
        )

        FormArrangement.SplitPane -> FormLayoutSpec(
            arrangement = arrangement,
            contentMaxWidth = 420.dp,
            horizontalPadding = margin,
            verticalPadding = verticalMargin,
            brandShare = 0.34f,
        )

        FormArrangement.Card -> {
            val portraitTablet = isTabletPortrait

            FormLayoutSpec(
                arrangement = arrangement,
                contentMaxWidth = contentMaxWidth,
                horizontalPadding = margin,
                verticalPadding = verticalMargin,
                cardWidthFraction = if (portraitTablet) 0.80f else 0.62f,
                cardMinWidth = if (portraitTablet) 480.dp else 520.dp,
                cardMaxWidth = if (portraitTablet) 640.dp else 760.dp,
            )
        }
    }
}
