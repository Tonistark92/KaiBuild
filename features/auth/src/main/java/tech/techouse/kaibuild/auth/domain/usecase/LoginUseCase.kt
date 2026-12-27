package tech.techouse.kaibuild.auth.domain.usecase

import android.util.Log
import kotlinx.coroutines.flow.Flow
import tech.techouse.kaibuild.auth.data.model.request.LoginRequest
import tech.techouse.kaibuild.auth.domain.errors.login.LoginFailure
import tech.techouse.kaibuild.auth.domain.model.LoginChallenge
import tech.techouse.kaibuild.auth.domain.repo.AuthRepository
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.ErrorHandler
import tech.techouse.kaibuild.core.domain.usecase.BaseUseCase
import tech.techouse.kaibuild.core.domain.util.coroutine.DispatcherProvider

class LoginUseCase(
    private val repository: AuthRepository,
    errorHandler: ErrorHandler,
    dispatchers: DispatcherProvider,
) : BaseUseCase<LoginChallenge, LoginRequest>(
    errorHandler = errorHandler,
    dispatchers = dispatchers,
) {
    override fun mapError(error: AppException): AppException =
        when (error) {
            is AppException.Business.InputValidation ->
                LoginFailure.Validation(
                    fields = error.fields,
                    requestClass = error.requestClass,
                )

            is AppException.Remote.Unauthorized ->
                LoginFailure.InvalidCredentials(
                    apiError = error.apiError,
                )

            else -> {
                Log.d("ISLAM", error.toString())

                error}
        }

    override fun executeDS(
        body: LoginRequest?,
    ): Flow<LoginChallenge> = kotlinx.coroutines.flow.flow {
        val request = requireBody(
            body = body,
            requestClass = LoginRequest::class,
        )
        Log.d("ISLAM", "LoginUC called ")
        Log.d("ISLAM", request.toString())


        emit(repository.login(request))
    }
}