
package tech.techouse.kaibuild.auth.presentation.forgetpassword.adaptutil

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.KaiLayout
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass

enum class ForgetPasswordArrangement {
    SingleColumn,
    Card,
    SplitPane,
}

@Immutable
data class ForgetPasswordLayoutSpec(
    val arrangement: ForgetPasswordArrangement,
    val contentMaxWidth: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val checklistColumns: Int,
    val brandShare: Float = 0.38f,
    val cardMaxWidth: Dp = 560.dp,
)

fun KaiLayout.forgetPasswordSpec(): ForgetPasswordLayoutSpec {
    val arrangement = when {
        isShort -> ForgetPasswordArrangement.SplitPane
        isPhone -> ForgetPasswordArrangement.SingleColumn
        else -> ForgetPasswordArrangement.Card
    }

    return ForgetPasswordLayoutSpec(
        arrangement = arrangement,
        contentMaxWidth = if (
            arrangement == ForgetPasswordArrangement.SplitPane
        ) {
            420.dp
        } else {
            contentMaxWidth
        },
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
}
