package tech.techouse.kaibuild.core.presentation.base


import android.util.Log
import tech.techouse.kaibuild.core.data.datasource.remote.DataState
import tech.techouse.kaibuild.core.data.datasource.remote.util.StatusCodes
import tech.techouse.kaibuild.core.data.model.base.BaseResponse
import tech.techouse.kaibuild.core.data.model.base.ErrorMessages

interface ExtensionsActions {
    fun onLoad(showLoading: Boolean) {}
    fun onCommonError(exceptionMsgId: Int) {}
    fun onShowSuccessToast(msg: String?) {}
    fun onFail(message: String?, errorMessages: ErrorMessages?) {}
    fun authorizationFail(msg: String? = null) {}
    fun block() {}
    fun authorizationNeedActive(msg: String, data: BaseResponse<*>) {}
}

fun <T> DataState<T>.reduceNetworkActions(
    extensionsActions: ExtensionsActions,
    showLoading: Boolean = true,
    showSuccessToast: Boolean = false,
    onSuccess: (T) -> Unit = {},
) {
    when (this) {
        is DataState.Loading -> {
            if (showLoading) extensionsActions.onLoad(true)
        }

        is DataState.Success -> {
            extensionsActions.onLoad(false)
            val msg = (data as BaseResponse<*>).message
            when ((data as BaseResponse<*>).statusCode) {
                StatusCodes.SUCCESS -> {
                    if (showSuccessToast) extensionsActions.onShowSuccessToast(msg)
                    onSuccess(this.data)
                }

                StatusCodes.UN_AUTHORIZED, StatusCodes.BLOCKED -> {
                    extensionsActions.authorizationFail(msg)
                }

                else -> {
                    Log.i(
                        "applyCommonSideEffects",
                        "applyCommonSideEffects: ${(data as BaseResponse<*>).message}"
                    )
//                    networkExtensionsActions.onFail(
//                        (data as BaseResponse<*>).message,
//                        (data as BaseResponse<*>).errors?.getErrorMessages()
//                    )
                }
            }
        }

        is DataState.Error -> {
            extensionsActions.onLoad(false)
//            handleError(networkExtensionsActions, throwable, this.data)
        }

        DataState.Idle -> {
            extensionsActions.onLoad(false)
        }
    }
}
