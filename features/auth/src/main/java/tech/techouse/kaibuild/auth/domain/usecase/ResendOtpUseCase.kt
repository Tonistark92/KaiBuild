package tech.techouse.kaibuild.auth.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import tech.techouse.kaibuild.auth.data.model.response.ResendOtpDto
import tech.techouse.kaibuild.auth.domain.errors.otp.ResendOtpFailure
import tech.techouse.kaibuild.auth.domain.repo.AuthRepository
import tech.techouse.kaibuild.core.data.model.base.OperationResult
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.ErrorHandler
import tech.techouse.kaibuild.core.domain.usecase.BaseUseCase
import tech.techouse.kaibuild.core.domain.util.coroutine.DispatcherProvider

class ResendOtpUseCase(
    private val repository: AuthRepository,
    errorHandler: ErrorHandler,
    dispatchers: DispatcherProvider,
) : BaseUseCase<OperationResult, ResendOtpDto>(
    errorHandler = errorHandler,
    dispatchers = dispatchers,
) {

    override fun mapError(error: AppException): AppException =
        when (error) {
            is AppException.Business.InputValidation ->
                ResendOtpFailure.Validation(
                    fields = error.fields,
                    requestClass = error.requestClass,
                )

            is AppException.Remote.Unauthorized ->
                ResendOtpFailure.Rejected(
                    apiError = error.apiError,
                )

            is AppException.Remote.ApiRejected ->
                ResendOtpFailure.Rejected(
                    apiError = error.apiError,
                )

            else -> error
        }

    override fun executeDS(
        body: ResendOtpDto?,
    ): Flow<OperationResult> = flow {
        val request = requireBody(
            body = body,
            requestClass = ResendOtpDto::class,
        )

        val result = repository.resendOtp(request)

        emit(result)
    }
}