package tech.techouse.kaibuild.core.presentation.base

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaitech.core.presentation.base.UIRepo
import com.kaitech.core.presentation.error.UiText
import com.kaitech.core.presentation.error.fromExceptionToMessage
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.runBlocking
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.java.KoinJavaComponent.inject
import tech.techouse.kaibuild.core.R
import tech.techouse.kaibuild.core.data.datasource.remote.Resource
import tech.techouse.kaibuild.core.data.model.base.BaseResponse
import tech.techouse.kaibuild.core.data.model.base.ErrorMessages
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.repo.local.PreferenceRepository
import tech.techouse.kaibuild.core.presentation.error.ErrorKind
import tech.techouse.kaibuild.core.presentation.error.ErrorMessageUiPresenter
import kotlin.text.toIntOrNull
import kotlin.text.toLongOrNull

open class BaseViewModel : ViewModel(), ExtensionsActions, KoinComponent {

    protected var job: Job? = null

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError(throwable)
    }

    protected val viewModelScopeWithHandler =
        viewModelScope + exceptionHandler

    // Made open for tests.
    protected open val uiRepo: UIRepo by inject()
    // made it open for tests
    protected open val preferenceRepository: PreferenceRepository by inject()

    override fun onLoad(showLoading: Boolean) {
        if (showLoading) uiRepo.showLoading()
        else uiRepo.hideLoading()
    }

    override fun onCommonError(exceptionMsgId: Int) {
        onLoad(false)

        viewModelScope.launch {
            uiRepo.showMsg(
                exceptionMsgId,
                UIMessageType.ERROR
            )
        }
    }

    override fun onShowSuccessToast(msg: String?) {
        msg?.takeIf { it.isNotEmpty() }?.let {
            viewModelScope.launch {
                uiRepo.showMsg(
                    it,
                    UIMessageType.SUCCESS
                )
            }
        }
    }

    override fun onFail(message: String?, errorMessages: ErrorMessages?) {
        message?.takeIf { it.isNotEmpty() }?.let {
            viewModelScope.launch {
                uiRepo.showMsg(
                    it,
                    UIMessageType.ERROR
                )
            }
        }
    }

    override fun authorizationNeedActive(msg: String, data: BaseResponse<*>) {
        msg.takeIf { it.isNotEmpty() }?.let {
            viewModelScope.launch {
                uiRepo.showMsg(
                    it,
                    UIMessageType.ERROR
                )
            }
        }
        //
        viewModelScope.launch {
            logout()
            uiRepo.emitNavigationEvent(NavigationEvent.NavigateToLogin)
        }
    }

    override fun authorizationFail(msg: String?) {
        handleLogoutUnAuthorizedUser(msg)
    }

    private fun handleLogoutUnAuthorizedUser(msg: String?) {
        if (!uiRepo.tryHandleSessionExpiry()) return
        viewModelScope.launch {
            uiRepo.showDialog(
                titleResId = R.string.session_expired_title,
                message = msg,
                messageResId = if (msg.isNullOrBlank()) R.string.session_expired_message else null,
                positiveButtonResId = R.string.login,
                onPositiveAction = {
                    viewModelScope.launch {
                        uiRepo.emitNavigationEvent(NavigationEvent.NavigateToLogin)
                    }
                }
            )
            logout()
        }
    }

    override fun block() {
        viewModelScope.launch {
            uiRepo.showDialog(
                titleResId = R.string.account_blocked_title,
                messageResId = R.string.account_blocked_message,
                onPositiveAction = {
                    viewModelScope.launch {
                        uiRepo.emitNavigationEvent(NavigationEvent.NavigateToLogin)
                    }
                }
            )
            logout()
        }
    }

    protected open fun onError(throwable: Throwable) {
        onLoad(false)
        Log.e("BaseViewModel", "Unhandled exception in viewModelScopeWithHandler", throwable)
    }

//    protected fun saveUser(user: User) {
//        uiRepo.resetSessionExpiry()
//        runBlocking {
//            preferenceRepository.getOrCreateInstallationId()
//
//            preferenceRepository.setUserData(user.toJson())
//            preferenceRepository.setToken(user.token ?: "")
//            preferenceRepository.setUserId(user.id.toString())
//        }
//    }

    protected fun setUserIsLoggedIn(isLoggedIn: Boolean) {
        runBlocking {
            preferenceRepository.setIsLogin(isLoggedIn)
        }
    }

    protected suspend fun getUserId(): String {
        return preferenceRepository.getUserId().first()
    }

    protected suspend fun getUserToken(): String {
        return preferenceRepository.getToken().first()
    }

    protected fun cancelJobIfExist() {
        if (job != null && job?.isActive == true) {
            job?.cancel()
        }
    }

    fun observeFcmUpdates(
        key: String,
        expectedValue: Any?,
        onUpdate: () -> Unit
    ) {
        viewModelScope.launch {
            uiRepo.fcmUpdate.collect { data ->
                val fcmValue = data[key]
                when (expectedValue) {
                    is Int -> if (fcmValue?.toIntOrNull() == expectedValue) onUpdate()
                    is String -> if (fcmValue == expectedValue) onUpdate()
                    is Long -> if (fcmValue?.toLongOrNull() == expectedValue) onUpdate()
                    else -> if (fcmValue == expectedValue) onUpdate()
                }
            }
        }
    }

    open suspend fun logout() {
        preferenceRepository.onLogout()
    }

    override fun onCleared() {
        super.onCleared()

        onLoad(false)
        cancelJobIfExist()
    }

    fun <D> Resource<D>.handle(
        errorMapper: (AppException) -> ErrorMessageUiPresenter = { it.fromExceptionToMessage() },
        showGlobalMessage: Boolean = true,               // false = no global snackbar
        handleUnAuthorized: Boolean = true,
        handleBlocked: Boolean = true,
        showDefaultLoading: Boolean = false,              // true = use the global overlay
        successMessage: UiText? = null,
        onLoading: (Boolean) -> Unit = {},
        onHandlingErrorMessage: (UiText, UIMessageType) -> Unit = { _, _ -> },
        onFailure: (ErrorMessageUiPresenter) -> Unit = {},
        onSuccess: (D) -> Unit,
    ) {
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
                is UiText.Res -> uiRepo.showMsg(text.id, type)
                is UiText.Dynamic -> uiRepo.showMsg(text.value, type)
            }
        }
    }

}