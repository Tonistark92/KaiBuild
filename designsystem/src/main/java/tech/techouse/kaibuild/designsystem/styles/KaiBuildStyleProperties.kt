package tech.techouse.kaibuild.designsystem.styles


import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.stylePropertyOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit

@OptIn(ExperimentalFoundationStyleApi::class)
object KaiBuildStyleProperties {

    // Appearance
    val containerColor = stylePropertyOf<Color>(
        name = "KaiBuild.ContainerColor",
        defaultValue = { Color.Unspecified },
    )

    val borderColor = stylePropertyOf<Color>(
        name = "KaiBuild.BorderColor",
        defaultValue = { Color.Unspecified },
    )

    val borderWidth = stylePropertyOf<Dp>(
        name = "KaiBuild.BorderWidth",
        defaultValue = { Dp.Unspecified },
    )

    val shape = stylePropertyOf<Shape>(
        name = "KaiBuild.Shape",
        defaultValue = { RectangleShape },
    )

    // Dimensions
    val height = stylePropertyOf<Dp>(
        name = "KaiBuild.Height",
        defaultValue = { Dp.Unspecified },
    )

    val horizontalPadding = stylePropertyOf<Dp>(
        name = "KaiBuild.HorizontalPadding",
        defaultValue = { Dp.Unspecified },
    )

    val verticalPadding = stylePropertyOf<Dp>(
        name = "KaiBuild.VerticalPadding",
        defaultValue = { Dp.Unspecified },
    )

    // Typography
    val fontSize = stylePropertyOf<TextUnit>(
        name = "KaiBuild.FontSize",
        defaultValue = { TextUnit.Unspecified },
    )
}
