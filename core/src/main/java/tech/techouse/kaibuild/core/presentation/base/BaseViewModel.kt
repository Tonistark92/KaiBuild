package tech.techouse.kaibuild.core.presentation.base

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import tech.techouse.kaibuild.core.presentation.error.UiText
import tech.techouse.kaibuild.core.presentation.error.fromExceptionToMessage
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.runBlocking
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import tech.techouse.kaibuild.core.R
import tech.techouse.kaibuild.core.data.model.base.Resource
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.repo.local.IPreferenceRepository
import tech.techouse.kaibuild.core.presentation.error.ErrorKind
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter
import tech.techouse.kaibuild.core.presentation.error.asString
import kotlin.text.toIntOrNull
import kotlin.text.toLongOrNull

open class BaseViewModel : ViewModel(), KoinComponent {

    protected var job: Job? = null

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable -> onError(throwable) }
    protected val viewModelScopeWithHandler = viewModelScope + exceptionHandler

    protected open val uiRepo: UIRepo by inject()                              // open for tests
    protected open val preferenceRepository: IPreferenceRepository by inject() // open for tests

    protected fun onLoad(showLoading: Boolean) {
        if (showLoading) uiRepo.showLoading() else uiRepo.hideLoading()
    }

    // 401: session-expired dialog once, then logout
    protected open fun authorizationFail(msg: String?) {
        if (!uiRepo.tryHandleSessionExpiry()) return
        viewModelScope.launch {
            uiRepo.showDialog(
                titleResId = R.string.session_expired_title,
                message = msg,
                messageResId = if (msg.isNullOrBlank()) R.string.session_expired_message else null,
                positiveButtonResId = R.string.login,
                onPositiveAction = {
                    viewModelScope.launch { uiRepo.emitNavigationEvent(NavigationEvent.NavigateToLogin) }
                },
            )
            logout()
        }
    }

    protected open fun block() {
        viewModelScope.launch {
            uiRepo.showDialog(
                titleResId = R.string.account_blocked_title,
                messageResId = R.string.account_blocked_message,
                onPositiveAction = {
                    viewModelScope.launch { uiRepo.emitNavigationEvent(NavigationEvent.NavigateToLogin) }
                },
            )
            logout()
        }
    }

    protected open fun onError(throwable: Throwable) {
        onLoad(false)                                   // a crash must never leave the overlay on
        Log.e("BaseViewModel", "Unhandled exception in viewModelScopeWithHandler", throwable)
    }

    protected fun setUserIsLoggedIn(isLoggedIn: Boolean) {
        runBlocking { preferenceRepository.setIsLogin(isLoggedIn) }
    }

    protected suspend fun getUserId(): String = preferenceRepository.getUserId().first()
    protected suspend fun getUserToken(): String = preferenceRepository.getToken().first()

    protected fun cancelJobIfExist() {
        if (job?.isActive == true) job?.cancel()
    }

    fun observeFcmUpdates(key: String, expectedValue: Any?, onUpdate: () -> Unit) {
        viewModelScope.launch {
            uiRepo.fcmUpdate.collect { data ->
                val fcmValue = data[key]
                when (expectedValue) {
                    is Int -> if (fcmValue?.toIntOrNull() == expectedValue) onUpdate()
                    is Long -> if (fcmValue?.toLongOrNull() == expectedValue) onUpdate()
                    else -> if (fcmValue == expectedValue) onUpdate()   // String and anything else
                }
            }
        }
    }

    open suspend fun logout() { preferenceRepository.onLogout() }

    override fun onCleared() {
        super.onCleared()
        onLoad(false)
        cancelJobIfExist()
    }

    fun <D> Resource<D>.handle(
        errorMapper: (AppException) -> ErrorMessageUiPresenter = {
            it.fromExceptionToMessage()
        },
        showGlobalMessage: Boolean = true,
        shouldShowErrorMessage: (ErrorMessageUiPresenter) -> Boolean = { true },
        handleUnAuthorized: Boolean = true,
        handleBlocked: Boolean = true,
        showDefaultLoading: Boolean = false,
        successMessage: UiText? = null,
        onLoading: (Boolean) -> Unit = {},
        onHandlingErrorMessage: (UiText, UIMessageType) -> Unit = { _, _ -> },
        onFailure: (ErrorMessageUiPresenter) -> Unit = {},
        onSuccess: (D) -> Unit,
    ){
        when (this) {
            is Resource.Progress -> {
                if (showDefaultLoading) onLoad(loading)
                onLoading(loading)
            }

            is Resource.Success -> {
                if (showDefaultLoading) onLoad(false)
                onLoading(false)
                successMessage?.let { emitMessage(it, UIMessageType.SUCCESS, showGlobalMessage, onHandlingErrorMessage) }
                onSuccess(model)
            }

            is Resource.Failure -> {
                if (showDefaultLoading) onLoad(false)
                onLoading(false)
                val ui = errorMapper(exception)

                if (ui.kind == ErrorKind.Blocked && handleBlocked) {
                    block()
                    return
                }

                if (ui.kind == ErrorKind.Unauthorized && handleUnAuthorized) {
                    authorizationFail(null)
                    return
                }

                onFailure(ui)
                ui.toastText.firstOrNull()?.let {
                    emitMessage(it, UIMessageType.ERROR, showGlobalMessage, onHandlingErrorMessage)
                }
            }
        }
    }

    private fun emitMessage(
        text: UiText,
        type: UIMessageType,
        showSnackbar: Boolean,
        onMessage: (UiText, UIMessageType) -> Unit,
    ) {
        onMessage(text, type)                       // always delivered to the caller
        if (showSnackbar) showUiText(text, type)    // only this one is optional
    }

    private fun showUiText(text: UiText, type: UIMessageType) {
        viewModelScope.launch {
            when (text) {
                is UiText.Res -> {
                    uiRepo.showMsg(text.id, type)
                }

                is UiText.Dynamic -> {
                    uiRepo.showMsg(text.value, type)
                }

                is UiText.Plural -> {
                    uiRepo.showPluralMsg(
                        pluralResId = text.id,
                        quantity = text.quantity,
                        args = text.args,
                        type = type,
                    )
                }
            }
        }
    }

}