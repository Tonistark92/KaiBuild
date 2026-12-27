package tech.techouse.kaibuild.auth.domain.usecase

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import tech.techouse.kaibuild.auth.data.model.request.VerifyOtpRequest
import tech.techouse.kaibuild.auth.domain.errors.otp.VerifyOtpFailure
import tech.techouse.kaibuild.auth.domain.model.AuthenticatedUser
import tech.techouse.kaibuild.auth.domain.repo.AuthRepository
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.ErrorHandler
import tech.techouse.kaibuild.core.domain.usecase.BaseUseCase
import tech.techouse.kaibuild.core.domain.util.coroutine.DispatcherProvider

class VerifyOtpUseCase(
    private val repository: AuthRepository,
    errorHandler: ErrorHandler,
    dispatchers: DispatcherProvider,
) : BaseUseCase<AuthenticatedUser, VerifyOtpRequest>(
    errorHandler = errorHandler,
    dispatchers = dispatchers,
) {

    override fun mapError(error: AppException): AppException =
        when (error) {
            is AppException.Business.InputValidation ->
                VerifyOtpFailure.Validation(
                    fields = error.fields,
                    requestClass = error.requestClass,
                )

            is AppException.Remote.Unauthorized ->
                VerifyOtpFailure.InvalidCode(
                    apiError = error.apiError,
                )

            is AppException.Remote.ApiRejected ->
                VerifyOtpFailure.Rejected(
                    apiError = error.apiError,
                )

            else -> error
        }

    override fun executeDS(
        body: VerifyOtpRequest?,
    ): Flow<AuthenticatedUser> = flow {
        val request = requireBody(
            body = body,
            requestClass = VerifyOtpRequest::class,
        )

        Log.d("ISLAM", "verfy otp called ")
        Log.d("ISLAM", request.toString())

        emit(repository.verifyOtp(request))
    }
}