
package tech.techouse.kaibuild.designsystem.foundations.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.derivedMediaQuery
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMediaQueryApi::class)
@Composable
fun rememberKaiBuildWidthClass(): KaiBuildWidthClass {
    val widthClass by derivedMediaQuery {
        when {
            windowWidth < 360.dp ->
                KaiBuildWidthClass.SmallPhone

            windowWidth < 600.dp ->
                KaiBuildWidthClass.Compact

            windowWidth >= 600.dp &&
                    windowWidth < 840.dp &&
                    windowHeight > windowWidth ->
                KaiBuildWidthClass.TabletPortrait

            windowWidth < 840.dp ->
                KaiBuildWidthClass.Medium

            else ->
                KaiBuildWidthClass.Expanded
        }
    }

    return widthClass
}