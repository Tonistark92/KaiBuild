package tech.techouse.kaibuild.core.presentation.utils.adaptive

import androidx.compose.ui.tooling.preview.Preview

/**
 * Small and regular phone windows.
 */
@Preview(
    name = "Small phone",
    group = "KaiBuild - Phone",
    widthDp = 320,
    heightDp = 720,
    showBackground = true,
)
@Preview(
    name = "Phone",
    group = "KaiBuild - Phone",
    widthDp = 360,
    heightDp = 800,
    showBackground = true,
)
annotation class KaiBuildPhonePreviews

/**
 * Phone and tablet windows.
 */
@Preview(
    name = "Phone",
    group = "KaiBuild - Phone and Tablet",
    widthDp = 360,
    heightDp = 800,
    showBackground = true,
)
@Preview(
    name = "Tablet portrait",
    group = "KaiBuild - Phone and Tablet",
    widthDp = 800,
    heightDp = 1280,
    showBackground = true,
)
annotation class KaiBuildPhoneAndTabletPreviews

/**
 * A broader set of window sizes for adaptive UI testing.
 *
 * Foldable entries represent window dimensions only.
 * They do not simulate a physical hinge or fold posture.
 */
@Preview(
    name = "Small phone",
    group = "KaiBuild - Adaptive",
    widthDp = 320,
    heightDp = 720,
    showBackground = true,
)
@Preview(
    name = "Phone portrait",
    group = "KaiBuild - Adaptive",
    widthDp = 360,
    heightDp = 800,
    showBackground = true,
)
@Preview(
    name = "Phone landscape",
    group = "KaiBuild - Adaptive",
    widthDp = 800,
    heightDp = 360,
    showBackground = true,
)
@Preview(
    name = "Foldable cover",
    group = "KaiBuild - Adaptive",
    widthDp = 360,
    heightDp = 800,
    showBackground = true,
)
@Preview(
    name = "Foldable unfolded",
    group = "KaiBuild - Adaptive",
    widthDp = 673,
    heightDp = 841,
    showBackground = true,
)
@Preview(
    name = "Tablet portrait",
    group = "KaiBuild - Adaptive",
    widthDp = 800,
    heightDp = 1280,
    showBackground = true,
)
@Preview(
    name = "Tablet landscape",
    group = "KaiBuild - Adaptive",
    widthDp = 1280,
    heightDp = 800,
    showBackground = true,
)
annotation class KaiBuildAdaptivePreviews
