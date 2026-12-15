package tech.techouse.kaibuild.onboarding

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tech.techouse.kaibuild.core.presentation.base.mvvm.MVVMViewModel
import tech.techouse.kaibuild.onboarding.domain.model.OnboardingPage

class OnBoardingViewModel  : MVVMViewModel<List<OnboardingPage>>(emptyList()) {

    init {
        loadOnBoardingPages()
    }

    private fun loadOnBoardingPages() {
        updateState {
            listOf(
                OnboardingPage(
                    imageRes = R.drawable.onboarding_1,
                    titleResId = R.string.onboarding_documents_title,
                    descriptionResId = R.string.onboarding_documents_subtitle
                ),
                OnboardingPage(
                    imageRes = R.drawable.onboarding_2,
                    titleResId = R.string.onboarding_progress_title,
                    descriptionResId = R.string.onboarding_progress_subtitle
                ),
                OnboardingPage(
                    imageRes = R.drawable.onboarding_3,
                    titleResId = R.string.onboarding_approval_title,
                    descriptionResId = R.string.onboarding_approval_subtitle
                ),
            )
        }
    }

    fun setIsNotFirstTime() {
//        viewModelScope.launch {
//            preferenceRepository.setIsFirstTime(false)
//        }
    }
}