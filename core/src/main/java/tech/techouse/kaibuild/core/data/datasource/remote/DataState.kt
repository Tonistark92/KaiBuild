package tech.techouse.kaibuild.core.data.datasource.remote

import tech.techouse.kaibuild.core.data.model.base.BaseResponse


sealed class DataState<out R> {
    data class Success<out T>(val data: T) : DataState<T>()
    data class Error(val throwable: Throwable, val data: BaseResponse<*>? = null) :
        DataState<Nothing>()

    data object Loading : DataState<Nothing>()
    data object Idle : DataState<Nothing>()
}