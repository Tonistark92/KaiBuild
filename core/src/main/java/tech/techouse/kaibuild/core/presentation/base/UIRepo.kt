package com.kaitech.core.presentation.base

import com.kaitech.core.presentation.error.UiText
import com.kaitech.core.presentation.utils.UIMessage
import com.kaitech.core.presentation.utils.UIMessageDuration
import com.kaitech.core.presentation.utils.UIMessageType
import com.kaitech.core.presentation.utils.navigation.NavigationEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UIRepo @Inject constructor() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _navigationEvent = Channel<NavigationEvent>()
    val navigationEvent = _navigationEvent.receiveAsFlow()

    // One-time UI messages (Snackbar/Dialog)
    private val _uiMessage = MutableSharedFlow<UIMessage>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val uiMessage: SharedFlow<UIMessage> = _uiMessage.asSharedFlow()

    fun showLoading() {
        _isLoading.value = true
    }

    fun hideLoading() {
        _isLoading.value = false
    }

    private fun defaultDuration(type: UIMessageType): UIMessageDuration {
        return when (type) {
            UIMessageType.ERROR -> UIMessageDuration.STICKY
            UIMessageType.SUCCESS,
            UIMessageType.NORMAL -> UIMessageDuration.SHORT
        }
    }

    suspend fun showMsg(
        message: String,
        type: UIMessageType = UIMessageType.NORMAL,
        duration: UIMessageDuration = defaultDuration(type),
    ) {
        _uiMessage.emit(
            UIMessage.Text(
                message = message,
                type = type,
                duration = duration
            )
        )
    }

    suspend fun showMsg(
        messageResId: Int,
        type: UIMessageType = UIMessageType.NORMAL,
        duration: UIMessageDuration = defaultDuration(type),
    ) {
        _uiMessage.emit(
            UIMessage.Resource(
                messageResId = messageResId,
                type = type,
                duration = duration
            )
        )
    }

    suspend fun showMsg(text: UiText, type: UIMessageType = UIMessageType.NORMAL) {
        when (text) {
            is UiText.Res -> showMsg(text.id, type)
            is UiText.Dynamic -> showMsg(text.value, type)
        }
    }

    suspend fun showDialog(
        title: String? = null,
        titleResId: Int? = null,
        message: String? = null,
        messageResId: Int? = null,
        positiveButtonText: String? = null,
        positiveButtonResId: Int? = null,
        onPositiveAction: (() -> Unit)? = null
    ) {
        _uiMessage.emit(
            UIMessage.Dialog(
                title = title,
                titleResId = titleResId,
                message = message,
                messageResId = messageResId,
                positiveButtonText = positiveButtonText,
                positiveButtonResId = positiveButtonResId,
                onPositiveAction = onPositiveAction
            )
        )
    }

    private val _fcmUpdate =
        MutableSharedFlow<Map<String, String>>(
            replay = 0,
            extraBufferCapacity = 1
        )

    val fcmUpdate = _fcmUpdate.asSharedFlow()

    suspend fun emitFcmUpdate(data: Map<String, String>) {
        _fcmUpdate.emit(data)
    }

    suspend fun emitNavigationEvent(event: NavigationEvent) {
        _navigationEvent.send(event)
    }

    // Several requests usually fail with 401 together;
    // only the first one should log out.
    private val sessionExpiryHandled = AtomicBoolean(false)

    fun tryHandleSessionExpiry(): Boolean =
        sessionExpiryHandled.compareAndSet(false, true)

    fun resetSessionExpiry() {
        sessionExpiryHandled.set(false)
    }
}