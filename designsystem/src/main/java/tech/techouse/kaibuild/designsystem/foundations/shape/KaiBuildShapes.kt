package tech.techouse.kaibuild.designsystem.foundations.shape

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

@Immutable
data class KaiBuildShapes(
    val control: Shape,
    val media: Shape,
    val card: Shape,
    val sheet: Shape,
    val dialog: Shape,
    val pill: Shape,
    val sheetOuter: Dp,
    val sheetInner: Dp,
)

internal fun kaiBuildShapes(
    radius: KaiBuildRadius = DefaultKaiBuildRadius,
): KaiBuildShapes = KaiBuildShapes(
    control = RoundedCornerShape(radius.small),
    media = RoundedCornerShape(radius.medium),
    card = RoundedCornerShape(radius.large),
    sheet = RoundedCornerShape(
        topStart = radius.extraLarge,
        topEnd = radius.extraLarge,
    ),
    dialog = RoundedCornerShape(radius.extraLarge),
    pill = CircleShape,
    sheetOuter = radius.extraLarge,
    sheetInner = radius.medium,
)

internal val DefaultKaiBuildShapes = kaiBuildShapes()
