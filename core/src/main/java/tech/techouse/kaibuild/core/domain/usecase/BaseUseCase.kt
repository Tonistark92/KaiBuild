package tech.techouse.kaibuild.core.domain.usecase


import tech.techouse.kaibuild.core.domain.util.coroutine.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import tech.techouse.kaibuild.core.data.model.base.Resource
import tech.techouse.kaibuild.core.data.datasource.remote.request.IRequestValidation
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.ErrorHandler
import kotlin.reflect.KClass

abstract class BaseUseCase<Domain, in Body>(
    private val errorHandler: ErrorHandler,
    private val dispatchers: DispatcherProvider,
) {

    protected fun requireBody(
        body: Body?,
        requestClass: KClass<*>,
    ): @UnsafeVariance Body =
        body ?: throw AppException.Programming.InvalidRequestContract(
            requestClass = requestClass,
            reason = "UseCase body is required but was null."
        )
    protected abstract fun executeDS(body: Body? = null): Flow<Domain>

    /**
     * Validates the request before executing the data source.
     * Requests without IRequestValidation skip this step.
     */
    private fun execute(body: Body?): Flow<Domain> = flow {
        (body as? IRequestValidation)?.validate()

        emitAll(executeDS(body))
    }

    // Callback style (used from ViewModels)
    operator fun invoke(
        scope: CoroutineScope,
        body: Body? = null,
        multipleInvoke: Boolean = false,
        onResult: (Resource<Domain>) -> Unit,
    ) {
        scope.launch(dispatchers.main) {
            if (!multipleInvoke) {
                onResult(Resource.loading())
            }

            runFlow(execute(body), onResult).collect {
                onResult(Resource.success(it))

                if (!multipleInvoke) {
                    onResult(Resource.loading(false))
                }
            }
        }
    }

    // Flow style (easier to test / compose)
    operator fun invoke(
        body: Body? = null,
        multipleInvoke: Boolean = false,
    ): Flow<Resource<Domain>> =
        channelFlow {
            if (!multipleInvoke) {
                send(Resource.loading())
            }

            runFlow(execute(body)) { send(it) }.collect {
                send(Resource.success(it))

                if (!multipleInvoke) {
                    send(Resource.loading(false))
                }
            }
        }

    private val source = this::class.simpleName.orEmpty()        // "LoginUC": the scope, for free

    /** Feature hook: give generic errors a business meaning. Default: unchanged. */
    protected open fun mapError(error: AppException): AppException = error

    private fun <M> runFlow(
        requestExecution: Flow<M>,
        onResult: suspend (Resource<Domain>) -> Unit,
    ): Flow<M> =
        requestExecution
            .flowOn(dispatchers.io)
            .catch { throwable ->
                val exception = errorHandler.getError(throwable, source)
                val mappedException = mapError(exception)

                onResult(Resource.failure(mappedException))
                onResult(Resource.loading(false))
            }
}

