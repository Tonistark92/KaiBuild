package tech.techouse.kaibuild.designsystem.styles



import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalFoundationStyleApi::class)
object KaiBuildStyles {

    object Button {

        @Composable
        fun primary(): CommonStyle {
            val colorScheme = MaterialTheme.colorScheme

            return remember(colorScheme) {
                CommonStyle {
                    KaiBuildStyleProperties.containerColor.provide(
                        colorScheme.primary
                    )

                    KaiBuildStyleLocals.contentColor.provide(
                        colorScheme.onPrimary
                    )

                    KaiBuildStyleProperties.shape.provide(
                        RoundedCornerShape(12.dp)
                    )

                    KaiBuildStyleProperties.height.provide(48.dp)

                    KaiBuildStyleProperties.horizontalPadding.provide(20.dp)

                    KaiBuildStyleProperties.verticalPadding.provide(12.dp)
                }
            }
        }

        @OptIn(ExperimentalFoundationStyleApi::class)
        @Composable
        fun secondary(): CommonStyle {
            val colorScheme = MaterialTheme.colorScheme

            return remember(colorScheme) {
                CommonStyle {
                    KaiBuildStyleProperties.containerColor.provide(
                        colorScheme.surfaceVariant
                    )

                    KaiBuildStyleLocals.contentColor.provide(
                        colorScheme.onSurfaceVariant
                    )

                    KaiBuildStyleProperties.shape.provide(
                        RoundedCornerShape(12.dp)
                    )

                    KaiBuildStyleProperties.height.provide(48.dp)

                    KaiBuildStyleProperties.horizontalPadding.provide(20.dp)

                    KaiBuildStyleProperties.verticalPadding.provide(12.dp)
                }
            }
        }
    }
}
