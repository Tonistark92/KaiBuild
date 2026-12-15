package tech.techouse.kaibuild.onboarding.domain.model

import androidx.annotation.DrawableRes

data class OnboardingPage(
    @DrawableRes val imageRes: Int,
    val titleResId: Int,
    val descriptionResId: Int
)