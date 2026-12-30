
package tech.techouse.kaibuild.core.di

import android.content.pm.ApplicationInfo
import android.util.Log
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.ihsanbal.logging.Level
import com.ihsanbal.logging.Logger
import com.ihsanbal.logging.LoggingInterceptor
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import tech.techouse.kaibuild.core.BuildConfig
import tech.techouse.kaibuild.core.data.datasource.remote.ApiService
import tech.techouse.kaibuild.core.data.datasource.remote.INetworkProvider
import tech.techouse.kaibuild.core.data.datasource.remote.RetrofitNetworkProvider
import tech.techouse.kaibuild.core.data.datasource.remote.auth.AuthRefreshApi
import tech.techouse.kaibuild.core.data.datasource.remote.auth.DefaultSessionTokenStore
import tech.techouse.kaibuild.core.data.datasource.remote.auth.SessionEvents
import tech.techouse.kaibuild.core.data.datasource.remote.auth.TokenAuthenticator
import tech.techouse.kaibuild.core.data.datasource.remote.auth.SessionTokenStore
import tech.techouse.kaibuild.core.data.datasource.remote.headers.HeaderInterceptor
import tech.techouse.kaibuild.core.data.repo.TokenRefreshRepositoryImpl
import tech.techouse.kaibuild.core.domain.repo.remote.TokenRefreshRepository
import tech.techouse.kaibuild.core.utils.crypto.CryptoManager
import java.io.File
import java.util.concurrent.TimeUnit

private const val REFRESH = "refresh"
private const val HTTP_CACHE_BYTES = 10L * 1024 * 1024

internal val networkModule = module {

    // ---- Serialization ----

    single<Gson> {
        GsonBuilder().create()
    }

    single<Json> {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            explicitNulls = false
            coerceInputValues = true
        }
    }

    // ---- Session ----

    single {
        SessionEvents()
    }
    single {
        CryptoManager()
    }

    single<SessionTokenStore> {
        DefaultSessionTokenStore(get())
    }

    // ---- Logging ----

    single<LoggingInterceptor> {
        // Real runtime check: true whenever the installed app is a debuggable build
        val debuggable = (androidContext().applicationInfo.flags and
                ApplicationInfo.FLAG_DEBUGGABLE) != 0

        LoggingInterceptor.Builder()
            .setLevel(if (debuggable) Level.BASIC else Level.NONE)
            .log(Log.INFO)
            .logger(object : Logger {
                override fun log(level: Int, tag: String?, msg: String?) {
                    Log.println(level, "KaiBuild-Http", "${tag.orEmpty()} ${msg.orEmpty()}")
                }
            })
            .request("Request")
            .response("Response")
            .build()
    }

    // ---- Header interceptor ----

    single {
        HeaderInterceptor(get())
    }

    // ---- Refresh client ----

    single<OkHttpClient>(named(REFRESH)) {
        baseClient()
            .addInterceptor(get<HeaderInterceptor>())
            .addInterceptor(get<LoggingInterceptor>())
            .build()
    }

    // ---- Refresh Retrofit ----

    single<Retrofit>(named(REFRESH)) {
        Retrofit.Builder()
            .client(get(named(REFRESH)))
            .baseUrl(BuildConfig.REMOTE_URL)
            .addConverterFactory(
                get<Json>().asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    // ---- Refresh API ----

    single<AuthRefreshApi> {
        get<Retrofit>(named(REFRESH))
            .create(AuthRefreshApi::class.java)
    }

    // ---- Token refresh repository ----

    single<TokenRefreshRepository> {
        TokenRefreshRepositoryImpl(
            refreshApi = get(),
            errorHandler = get(),
        )
    }

    // ---- Authenticator ----

    single {
        TokenAuthenticator(get(), get(), get())
    }

    // ---- Main client ----

    single<OkHttpClient> {
        baseClient()
            // Cache is only configured on the main client.
            .cache(
                Cache(
                    File(androidContext().cacheDir, "http_cache"),
                    HTTP_CACHE_BYTES,
                )
            )
            .addInterceptor(get<HeaderInterceptor>())
            .addInterceptor(get<LoggingInterceptor>())
            .authenticator(get<TokenAuthenticator>())
            .build()
            .also { client ->
                android.util.Log.d(
                    "KaiBuild-Network",
                    "Main client created. " +
                            "DEBUG=${BuildConfig.DEBUG}, " +
                            "interceptors=${client.interceptors.map { it.javaClass.simpleName }}",
                )
            }
    }

    // ---- Main Retrofit ----

    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl(BuildConfig.REMOTE_URL)
            .client(get<OkHttpClient>())
            .addConverterFactory(
                get<Json>().asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    // ---- Main API ----

    single<ApiService> {
        get<Retrofit>().create(ApiService::class.java)
    }

    // ---- Network provider ----

    single<INetworkProvider> {
        RetrofitNetworkProvider(get())
    }
}

private fun baseClient(): OkHttpClient.Builder =
    OkHttpClient.Builder()
        .addInterceptor { chain ->
            Log.d("KaiBuild-Net", "→ ${chain.request().method} ${chain.request().url}")
            chain.proceed(chain.request())
        }
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
