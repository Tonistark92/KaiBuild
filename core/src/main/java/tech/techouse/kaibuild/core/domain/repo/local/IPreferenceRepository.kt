package tech.techouse.kaibuild.core.domain.repo.local


import kotlinx.coroutines.flow.Flow

interface IPreferenceRepository {

    suspend fun getToken(): Flow<String>
    suspend fun setToken(mToken: String)

    suspend fun getUserId(): Flow<String>
    suspend fun setUserId(userId: String)

    suspend fun getRefreshToken(): Flow<String>
    suspend fun setRefreshToken(refreshToken: String)

    suspend fun getNotifyStatus(): Flow<String>
    suspend fun setNotifyStatus(status: String)

    suspend fun getUserData(): Flow<String>
    suspend fun setUserData(userData: String)

    suspend fun getFirebaseToken(): Flow<String>
    suspend fun setFirebaseToken(token: String)

    suspend fun getUserType(): Flow<String>
    suspend fun setUserType(type: String)

    suspend fun setAvailabilityStatus(status: Boolean)

    suspend fun getAvailabilityStatus(): Flow<Boolean>

    suspend fun getIsFirstTime(): Flow<Boolean>
    suspend fun setIsFirstTime(firstTime: Boolean)

    suspend fun getIsLogin(): Flow<Boolean>
    suspend fun setIsLogin(isLogin: Boolean)

    suspend fun getCountries(): Flow<String>
    suspend fun setCountries(countries: String)

    suspend fun getInstallationId(): Flow<String>
    suspend fun setInstallationId(installationId: String)
    suspend fun getOrCreateInstallationId(): String

    suspend fun getCertificateNamePromptCheckedAt(): Flow<Long>
    suspend fun setCertificateNamePromptCheckedAt(timestamp: Long)

    suspend fun getPendingGatewayCreatedAt(): Flow<Long>
    suspend fun setPendingGatewayCreatedAt(timestamp: Long)


    suspend fun getRoles(): Flow<List<String>>
    suspend fun setRoles(roles: List<String>)
    suspend fun onLogout()

}