package tech.techouse.kaibuild.auth.presentation.adaptutils

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiHeightClass
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiWindowClass
import tech.techouse.kaibuild.designsystem.foundations.spacing.KaiBuildSpacing


enum class FormArrangement { SingleColumn, Card, SplitPane }

@Immutable
data class FormLayoutSpec(
    val arrangement: FormArrangement,
    val contentMaxWidth: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val brandShare: Float = 0f,       // SplitPane only
    val checklistColumns: Int = 2,    // password checklist
)

fun formLayoutSpec(window: KaiWindowClass, spacing: KaiBuildSpacing): FormLayoutSpec = when {
    // Short and wide: phone or tablet landscape in split-screen, and so on
    window.height == KaiHeightClass.Compact && window.isTablet ->
        FormLayoutSpec(
            arrangement = FormArrangement.SplitPane,
            contentMaxWidth = 440.dp,
            horizontalPadding = spacing.extraLarge,
            verticalPadding = spacing.medium,
            brandShare = 0.40f,
        )

    window.width == KaiBuildWidthClass.SmallPhone ->
        FormLayoutSpec(
            arrangement = FormArrangement.SingleColumn,
            contentMaxWidth = 560.dp,
            horizontalPadding = spacing.medium, // tighter on 320dp
            verticalPadding = spacing.small,
            checklistColumns = 1,               // two columns don't fit
        )

    window.width == KaiBuildWidthClass.Compact ->
        FormLayoutSpec(
            arrangement = FormArrangement.SingleColumn,
            contentMaxWidth = 560.dp,
            horizontalPadding = spacing.large,
            verticalPadding = spacing.medium,
        )

    window.width == KaiBuildWidthClass.TabletPortrait ->
        FormLayoutSpec(
            arrangement = FormArrangement.Card,
            contentMaxWidth = 520.dp,           // narrower than the tablet, so lines stay readable
            horizontalPadding = spacing.huge,
            verticalPadding = spacing.huge,
        )

    else -> // Medium and Expanded: landscape tablets, foldables, desktop windows
        FormLayoutSpec(
            arrangement = FormArrangement.Card,
            contentMaxWidth = 480.dp,
            horizontalPadding = spacing.extraLarge,
            verticalPadding = spacing.extraLarge,
        )
}