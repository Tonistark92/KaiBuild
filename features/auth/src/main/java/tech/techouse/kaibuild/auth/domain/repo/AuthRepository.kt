package tech.techouse.kaibuild.auth.domain.repo

import tech.techouse.kaibuild.auth.data.model.request.LoginRequest
import tech.techouse.kaibuild.auth.data.model.request.VerifyOtpRequest
import tech.techouse.kaibuild.auth.domain.model.AuthenticatedUser
import tech.techouse.kaibuild.auth.domain.model.LoginChallenge


interface AuthRepository {

    suspend fun login(request: LoginRequest): LoginChallenge

    suspend fun verifyOtp(request: VerifyOtpRequest): AuthenticatedUser
}