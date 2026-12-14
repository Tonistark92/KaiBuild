package tech.techouse.kaibuild.features.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tech.techouse.kaibuild.core.domain.repo.local.IPreferenceRepository

class SplashViewModel (
    private val preferenceRepository: IPreferenceRepository
) : ViewModel() {
    private val _route = MutableStateFlow(SplashDestination.Loading)
    val route = _route.asStateFlow()

    init {
        navigateUser()
    }

    private fun navigateUser() {
        viewModelScope.launch {
            delay(4200)
            if (preferenceRepository.getIsFirstTime().first()) {
                _route.update { SplashDestination.OnBoarding }
            } else if (preferenceRepository.getIsLogin().first().not()) {
                _route.update { SplashDestination.Auth }
            } else {
                _route.update { SplashDestination.Home }
            }
        }
    }
}

enum class SplashDestination {
    Loading, OnBoarding, Auth, Home
}