package tech.techouse.kaibuild.core.data.datasource.remote.auth

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.runBlocking
import tech.techouse.kaibuild.core.domain.repo.local.IPreferenceRepository

/**
 * The single owner of the session tokens. Every token write must go through here,
 * never through preferenceRepository directly, or the in-memory copy goes stale.
 */
interface TokenStore {
    val accessToken: String?
    val refreshToken: String?

    fun save(access: String, refresh: String?)

    fun clear()
}

class DefaultTokenStore(
    private val prefs: IPreferenceRepository,
) : TokenStore {

    @Volatile private var _access: String? = null
    @Volatile private var _refresh: String? = null

    // Called on OkHttp threads, so blocking reads are fine. Do not call from the main thread.
    override val accessToken: String?
        get() = _access ?: runBlocking {
            prefs.getToken().firstOrNull()?.takeIf { it.isNotBlank() }
        }?.also { _access = it }

    override val refreshToken: String?
        get() = _refresh ?: runBlocking {
            prefs.getRefreshToken().firstOrNull()?.takeIf { it.isNotBlank() }
        }?.also { _refresh = it }

    @Synchronized
    override fun save(access: String, refresh: String?) {
        _access = access
        if (refresh != null) _refresh = refresh // never wipe the refresh token with null
        runBlocking {
            prefs.setToken(access)
            refresh?.let { prefs.setRefreshToken(it) }
        }
    }

    @Synchronized
    override fun clear() {
        _access = null
        _refresh = null
        runBlocking { prefs.onLogout() }
    }
}

class SessionEvents {
    private val channel = Channel<Unit>(Channel.CONFLATED)
    val expired = channel.receiveAsFlow()

    fun notifyExpired() {
        channel.trySend(Unit)
    }
}