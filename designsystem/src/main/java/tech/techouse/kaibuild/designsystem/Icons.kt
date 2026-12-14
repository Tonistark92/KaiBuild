package tech.techouse.kaibuild.designsystem

import androidx.compose.runtime.staticCompositionLocalOf


object KaiBuildAppIcons {
    // Example:
    // val Bill: ImageVector
    //     @Composable
    //     get() = ImageVector.vectorResource(R.drawable.bill_ic)
}

internal val LocalKaiBuildAppIcons =
    staticCompositionLocalOf { KaiBuildAppIcons }