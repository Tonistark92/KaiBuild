package tech.techouse.kaibuild.core.data.datasource.remote

import tech.techouse.kaibuild.core.domain.model.error.AppException

// A generic class that contains data and status about loading this data.
sealed class Resource<out Model> {
    data class Progress<Model>(
        val loading: Boolean,
        val partialData: Model? = null,
    ) : Resource<Model>()

    data class Success<out Model>(
        val model: Model,
    ) : Resource<Model>()

    data class Failure(
        val exception: AppException,
    ) : Resource<Nothing>()

    companion object {
        fun <Model> loading(
            loading: Boolean = true,
            partialData: Model? = null,
        ): Resource<Model> = Progress(loading, partialData)

        fun <Model> success(model: Model): Resource<Model> = Success(model)

        fun <Model> failure(exception: AppException): Resource<Model> = Failure(exception)
    }
}