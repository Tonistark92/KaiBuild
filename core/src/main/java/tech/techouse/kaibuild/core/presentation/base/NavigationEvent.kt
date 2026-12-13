package tech.techouse.kaibuild.core.presentation.base

sealed class NavigationEvent {
    data object NavigateToHome : NavigationEvent()
    data object NavigateToLogin : NavigationEvent()
}