package tech.techouse.kaibuild.designsystem.components.toolbar.model

import tech.techouse.kaibuild.designsystem.components.toolbar.NavScreen
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class BottomAppBarModel(
    @StringRes val title: Int,
    @DrawableRes val icon: Int,
    val navScreen: NavScreen,
)