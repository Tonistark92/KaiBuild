package tech.techouse.kaibuild.auth.presentation.passwordreset.adaptutil

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.KaiLayout
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass

enum class PasswordArrangement { SingleColumn, Card, SplitPane }

@Immutable
data class PasswordLayoutSpec(
    val arrangement: PasswordArrangement,
    val contentMaxWidth: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val checklistColumns: Int,
    val brandShare: Float = 0.38f,
    val cardMaxWidth: Dp = 560.dp,
)

fun KaiLayout.passwordSpec(): PasswordLayoutSpec {
    val arrangement = when {
        isShort -> PasswordArrangement.SplitPane // any landscape phone or short window
        isPhone -> PasswordArrangement.SingleColumn
        else -> PasswordArrangement.Card
    }

    return PasswordLayoutSpec(
        arrangement = arrangement,
        contentMaxWidth = if (arrangement == PasswordArrangement.SplitPane) 420.dp else contentMaxWidth,
        horizontalPadding = margin,
        verticalPadding = verticalMargin,
        checklistColumns = if (window.width == KaiBuildWidthClass.SmallPhone) 1 else 2,
    )
}