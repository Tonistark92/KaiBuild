package tech.techouse.kaibuild.core.data.repo

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import tech.techouse.kaibuild.core.data.datasource.local.preference.IPreferenceDataSource
import tech.techouse.kaibuild.core.data.datasource.local.preference.PreferenceConstants
import tech.techouse.kaibuild.core.domain.repo.local.IPreferenceRepository
import tech.techouse.kaibuild.core.utils.crypto.CryptoManager
import tech.techouse.kaibuild.core.utils.crypto.ICryptoManager
import java.util.UUID

class PreferenceRepositoryImpl(
    private val preferenceDataSource: IPreferenceDataSource,
    private val crypto: ICryptoManager,
) : IPreferenceRepository {

    // ---- Encrypted values ----

    override suspend fun getToken() = readSecure(PreferenceConstants.TOKEN)

    override suspend fun setToken(mToken: String) =
        writeSecure(PreferenceConstants.TOKEN, mToken)

    override suspend fun getRefreshToken(): Flow<String> =
        readSecure(PreferenceConstants.REFRESH_TOKEN)

    override suspend fun setRefreshToken(refreshToken: String) =
        writeSecure(PreferenceConstants.REFRESH_TOKEN, refreshToken)

    override suspend fun getUserId(): Flow<String> =
        readSecure(PreferenceConstants.USER_ID)

    override suspend fun setUserId(userId: String) =
        writeSecure(PreferenceConstants.USER_ID, userId)

    override suspend fun getUserData() = readSecure(PreferenceConstants.USER_DATA)

    override suspend fun setUserData(userData: String) =
        writeSecure(PreferenceConstants.USER_DATA, userData)

    // ---- Plain values ----

    override suspend fun getNotifyStatus() = read(NOTIFY_STATUS, "true")

    override suspend fun setNotifyStatus(status: String) =
        write(NOTIFY_STATUS, status)

    override suspend fun getFirebaseToken() =
        read(PreferenceConstants.FIREBASE_TOKEN, "")

    override suspend fun setFirebaseToken(token: String) =
        write(PreferenceConstants.FIREBASE_TOKEN, token)

    override suspend fun getAvailabilityStatus() =
        read(PreferenceConstants.AVAILABILITY, true)

    override suspend fun setAvailabilityStatus(status: Boolean) =
        write(PreferenceConstants.AVAILABILITY, status)

    override suspend fun getUserType() = read(PreferenceConstants.USER_TYPE, "user")

    override suspend fun setUserType(type: String) =
        write(PreferenceConstants.USER_TYPE, type)

    override suspend fun getIsFirstTime() =
        read(PreferenceConstants.IS_FIRST_TIME, true)

    override suspend fun setIsFirstTime(firstTime: Boolean) =
        write(PreferenceConstants.IS_FIRST_TIME, firstTime)

    override suspend fun getIsLogin() = read(PreferenceConstants.IS_LOGIN, false)

    override suspend fun setIsLogin(isLogin: Boolean) =
        write(PreferenceConstants.IS_LOGIN, isLogin)

    override suspend fun getCountries() = read(PreferenceConstants.COUNTRIES, "")

    override suspend fun setCountries(countries: String) =
        write(PreferenceConstants.COUNTRIES, countries)

    override suspend fun getCertificateNamePromptCheckedAt() =
        read(PreferenceConstants.CERTIFICATE_NAME_PROMPT_CHECKED_AT, 0L)

    override suspend fun setCertificateNamePromptCheckedAt(timestamp: Long) =
        write(PreferenceConstants.CERTIFICATE_NAME_PROMPT_CHECKED_AT, timestamp)

    override suspend fun getPendingGatewayCreatedAt() =
        read(PreferenceConstants.PENDING_GATEWAY_CREATED_AT, 0L)

    override suspend fun setPendingGatewayCreatedAt(timestamp: Long) =
        write(PreferenceConstants.PENDING_GATEWAY_CREATED_AT, timestamp)

    override suspend fun getRoles(): Flow<List<String>> {
        TODO("Not yet implemented")
    }

    override suspend fun setRoles(roles: List<String>) {
        TODO("Not yet implemented")
    }

    override suspend fun getInstallationId() =
        read(PreferenceConstants.INSTALLATION_ID, "")

    override suspend fun setInstallationId(installationId: String) =
        write(PreferenceConstants.INSTALLATION_ID, installationId)

    override suspend fun getOrCreateInstallationId(): String {
        val existingId = getInstallationId().first()
        if (existingId.isNotBlank()) return existingId

        return UUID.randomUUID().toString().also { setInstallationId(it) }
    }

    // ---- Session ----

    override suspend fun onLogout() {
        setToken("")
        setRefreshToken("")
        setUserId("")
        setUserData("")
        setIsLogin(false)
        setCertificateNamePromptCheckedAt(0L)
        setPendingGatewayCreatedAt(0L)
    }

    // ---- Helpers ----

    private suspend inline fun <reified T : Any> read(key: String, default: T): Flow<T> =
        preferenceDataSource.getValue(key, default).map { it as T }

    private suspend fun write(key: String, value: Any) {
        preferenceDataSource.setValue(key, value)
    }

    /** Emits "" if nothing is stored or the value can't be decrypted. */
    private suspend fun readSecure(key: String): Flow<String> =
        read(key, "")
            .map { if (it.isEmpty()) "" else crypto.decrypt(it).orEmpty() }
            .flowOn(Dispatchers.IO)

    /** An empty value is stored as is, which clears the entry. */
    private suspend fun writeSecure(key: String, value: String) {
        val stored = withContext(Dispatchers.IO) {
            if (value.isEmpty()) "" else crypto.encrypt(value)
        }
        write(key, stored)
    }

    private companion object {
        const val NOTIFY_STATUS = "notify_status"
    }
}