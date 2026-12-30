
package tech.techouse.kaibuild.core.data.datasource.remote.auth

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.runBlocking
import tech.techouse.kaibuild.core.domain.repo.local.IPreferenceRepository

/**
 * The single owner of the session tokens.
 *
 * Every token write must go through this interface,
 * never through IPreferenceRepository directly,
 * otherwise the in-memory copy can become stale.
 */
interface SessionTokenStore {

    val accessToken: String?

    val refreshToken: String?

    /**
     * Saves the access token and optionally updates the refresh token.
     * A null refresh token never overwrites the existing one.
     */
    fun save(access: String, refresh: String?)

    /**
     * Updates only the refresh token.
     * The existing access token remains untouched.
     */
    fun saveRefreshToken(refresh: String)

    fun clear()
}

class DefaultSessionTokenStore(
    private val prefs: IPreferenceRepository,
) : SessionTokenStore {

    @Volatile
    private var _access: String? = null

    @Volatile
    private var _refresh: String? = null

    // Called on OkHttp threads. Do not access these blocking getters from the main thread.
    override val accessToken: String?
        get() = _access ?: runBlocking {
            prefs.getToken()
                .firstOrNull()
                ?.takeIf { it.isNotBlank() }
        }?.also {
            _access = it
        }

    override val refreshToken: String?
        get() = _refresh ?: runBlocking {
            prefs.getRefreshToken()
                .firstOrNull()
                ?.takeIf { it.isNotBlank() }
        }?.also {
            _refresh = it
        }

    @Synchronized
    override fun save(access: String, refresh: String?) {
        runBlocking {
            prefs.setToken(access)

            refresh?.let {
                prefs.setRefreshToken(it)
            }
        }

        _access = access

        if (refresh != null) {
            _refresh = refresh
        }
    }
    @Synchronized
    override fun saveRefreshToken(refresh: String) {
        require(refresh.isNotBlank()) {
            "Refresh token must not be blank."
        }

        _refresh = refresh

        runBlocking {
            prefs.setRefreshToken(refresh)
        }
    }

    @Synchronized
    override fun clear() {
        _access = null
        _refresh = null

        runBlocking {
            prefs.onLogout()
        }
    }
}

class SessionEvents {

    private val channel = Channel<Unit>(Channel.CONFLATED)

    val expired = channel.receiveAsFlow()

    fun notifyExpired() {
        channel.trySend(Unit)
    }
}
