package tech.techouse.kaibuild.main


import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import tech.techouse.kaibuild.core.presentation.base.NavigationEvent
import tech.techouse.kaibuild.core.presentation.base.UIRepo

class MainViewModel (
    private val uiRepo: UIRepo,
) : ViewModel() {

    // Observe general application UI state.
    val isLoading = uiRepo.isLoading
    val uiMessages = uiRepo.uiMessage

    // Events emitted by UIRepo and handled by MainActivity.
    val navigationEvents = uiRepo.navigationEvent

    // Store notification navigation while splash is active.
    private val _pendingNavigationEvent =
        MutableStateFlow<NavigationEvent?>(null)

    val pendingNavigationEvent =
        _pendingNavigationEvent.asStateFlow()

    fun setPendingNavigationEvent(event: NavigationEvent) {
        _pendingNavigationEvent.value = event
    }

    fun consumePendingNavigationEvent(): NavigationEvent? {
        val event = _pendingNavigationEvent.value
        _pendingNavigationEvent.value = null
        return event
    }

}