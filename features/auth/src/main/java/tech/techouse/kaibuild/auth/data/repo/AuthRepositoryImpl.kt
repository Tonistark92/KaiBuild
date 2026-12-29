package tech.techouse.kaibuild.auth.data.repo


import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import tech.techouse.kaibuild.auth.data.model.request.LoginRequest
import tech.techouse.kaibuild.auth.data.model.request.VerifyOtpRequest
import tech.techouse.kaibuild.auth.data.model.response.AuthenticatedUserDto
import tech.techouse.kaibuild.auth.data.model.response.LoginChallengeDto
import tech.techouse.kaibuild.auth.data.model.response.ResendOtpDto
import tech.techouse.kaibuild.auth.domain.model.AuthenticatedUser
import tech.techouse.kaibuild.auth.domain.model.LoginChallenge
import tech.techouse.kaibuild.auth.domain.repo.AuthRepository
import tech.techouse.kaibuild.core.data.datasource.remote.INetworkProvider
import tech.techouse.kaibuild.core.data.datasource.remote.auth.TokenStore
import tech.techouse.kaibuild.core.data.mapper.Mapper
import tech.techouse.kaibuild.core.data.mapper.OperationMapperQualifier
import tech.techouse.kaibuild.core.data.model.base.BaseResponse
import tech.techouse.kaibuild.core.data.model.base.OperationResponseDto
import tech.techouse.kaibuild.core.data.model.base.OperationResult
import tech.techouse.kaibuild.core.data.model.base.requireSuccess
import tech.techouse.kaibuild.core.domain.model.error.AppException

class AuthRepositoryImpl(
    private val network: INetworkProvider,
    private val loginChallengeMapper: Mapper<LoginChallengeDto, LoginChallenge, Unit>,
    private val authenticatedUserMapper: Mapper<AuthenticatedUserDto, AuthenticatedUser, Unit>,
    @OperationMapperQualifier
    private val operationMapper: Mapper<OperationResponseDto, OperationResult, Unit>,
    private val tokenStore: TokenStore,
) : AuthRepository {

    override suspend fun login(
        request: LoginRequest,
    ): LoginChallenge {
        val response = network.post<
                BaseResponse<LoginChallengeDto>,
                HashMap<String, Any>
                >(
            responseWrappedModel = loginChallengeResponseType,
            pathUrl = LOGIN_ENDPOINT,
            headers = request.remoteMap.requestHeaders,
            queryParams = request.remoteMap.requestQueries,
            requestBody = request.remoteMap.requestBody,
        )

        response.requireSuccess()

        val data = response.data
            ?: throw AppException.Remote.InvalidResponse(
                reason = "Login response did not contain challenge data.",
            )

        if (data.userId.isBlank()) {
            throw AppException.Remote.InvalidResponse(
                reason = "Login response did not contain a valid user ID.",
            )
        }

        return loginChallengeMapper.dtoToDomain(data)
    }

    override suspend fun verifyOtp(
        request: VerifyOtpRequest,
    ): AuthenticatedUser {
        val response = network.post<
                BaseResponse<AuthenticatedUserDto>,
                HashMap<String, Any>
                >(
            responseWrappedModel = authenticatedUserResponseType,
            pathUrl = VERIFY_OTP_ENDPOINT,
            headers = request.remoteMap.requestHeaders,
            queryParams = request.remoteMap.requestQueries,
            requestBody = request.remoteMap.requestBody,
        )

        response.requireSuccess()

        val data = response.data
            ?: throw AppException.Remote.InvalidResponse(
                reason = "OTP response did not contain authenticated user data.",
            )

        if (data.token.isBlank()) {
            throw AppException.Remote.InvalidResponse(
                reason = "OTP response did not contain an access token.",
            )
        }

        if (data.id.isBlank()) {
            throw AppException.Remote.InvalidResponse(
                reason = "OTP response did not contain a valid user ID.",
            )
        }

        if (data.requiresOtpVerification) {
            throw AppException.Remote.InvalidResponse(
                reason = "OTP verification was not completed successfully.",
            )
        }

        // The interceptor captures the refresh cookie from Set-Cookie.
        // Saving a null refresh value must preserve the existing cookie.
        withContext(Dispatchers.IO) { tokenStore.save(access = data.token, refresh = null) }
        return authenticatedUserMapper.dtoToDomain(data)
    }

    override suspend fun resendOtp(
        request: ResendOtpDto,
    ): OperationResult {
        val response = network.post<
                OperationResponseDto,
                HashMap<String, Any>
                >(
            responseWrappedModel = operationResponseType,
            pathUrl = RESEND_OTP_ENDPOINT,
            headers = request.remoteMap.requestHeaders,
            queryParams = request.remoteMap.requestQueries,
            requestBody = request.remoteMap.requestBody,
        )

        response.requireSuccess()

        return operationMapper.dtoToDomain(response)
    }

    private companion object {
        const val LOGIN_ENDPOINT = "auth/login"
        const val VERIFY_OTP_ENDPOINT = "auth/verify-otp"
        private const val RESEND_OTP_ENDPOINT = "auth/resend-otp"
        val loginChallengeResponseType =
            TypeToken.getParameterized(
                BaseResponse::class.java,
                LoginChallengeDto::class.java,
            ).type

        val authenticatedUserResponseType =
            TypeToken.getParameterized(
                BaseResponse::class.java,
                AuthenticatedUserDto::class.java,
            ).type


        val operationResponseType =
            TypeToken.getParameterized(
                BaseResponse::class.java,
                Unit::class.java,
            ).type
    }
}