package tech.techouse.kaibuild.designsystem

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


@Immutable
data class KaiBuildShapes(
    val control: Shape,       // buttons, text fields
    val media: Shape,         // images, thumbnails, previews
    val pill: Shape,          // chips, indicators, avatars
    val sheetOuter: Dp,       // big corner of a bottom/side sheet
    val sheetInner: Dp,       // small corner of a bottom/side sheet
)

val DefaultKaiBuildShapes = KaiBuildShapes(
    control = RoundedCornerShape(DefaultKaiBuildRadius.extraSmall), // was 8.dp in the onboarding button: confirm 8 vs 10 with design
    media = RoundedCornerShape(DefaultKaiBuildRadius.small),
    pill = CircleShape,
    sheetOuter = DefaultKaiBuildRadius.extraLarge,
    sheetInner = DefaultKaiBuildRadius.medium,
)

internal val LocalKaiBuildShapes = staticCompositionLocalOf { DefaultKaiBuildShapes }
