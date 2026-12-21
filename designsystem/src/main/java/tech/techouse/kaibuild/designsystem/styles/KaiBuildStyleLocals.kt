package tech.techouse.kaibuild.designsystem.styles


import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.ProvidableStyleProperty
import androidx.compose.foundation.style.styleLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle

@OptIn(ExperimentalFoundationStyleApi::class)
object KaiBuildStyleLocals {

    val contentColor = styleLocalOf<Color>(
        name = "KaiBuild.ContentColor",
        defaultValue = { Color.Unspecified },
    )

    val contentTextStyle = styleLocalOf<TextStyle>(
        name = "KaiBuild.ContentTextStyle",
        defaultValue = { TextStyle.Default },
    )

    val contentShape = styleLocalOf<Shape>(
        name = "KaiBuild.ContentShape",
        defaultValue = { RectangleShape },
    )

    val typoStyleProperty = ProvidableStyleProperty(
        name = "KaiBuild.TypoStyle",
        local = true,
        defaultValue = { TextStyle.Default },
    )
}
