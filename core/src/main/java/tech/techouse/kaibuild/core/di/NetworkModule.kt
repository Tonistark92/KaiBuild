package tech.techouse.kaibuild.core.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import tech.techouse.kaibuild.core.data.datasource.remote.auth.DefaultTokenStore
import tech.techouse.kaibuild.core.data.datasource.remote.auth.SessionEvents
import tech.techouse.kaibuild.core.data.datasource.remote.auth.TokenAuthenticator
import tech.techouse.kaibuild.core.data.datasource.remote.auth.TokenStore
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import tech.techouse.kaibuild.core.BuildConfig
import tech.techouse.kaibuild.core.data.datasource.remote.ApiService
import tech.techouse.kaibuild.core.data.datasource.remote.INetworkProvider
import tech.techouse.kaibuild.core.data.datasource.remote.RetrofitNetworkProvider
import tech.techouse.kaibuild.core.data.datasource.remote.auth.AuthRefreshApi
import tech.techouse.kaibuild.core.data.datasource.remote.headers.HeaderInterceptor
import tech.techouse.kaibuild.core.data.repo.TokenRefreshRepositoryImpl
import tech.techouse.kaibuild.core.domain.repo.remote.TokenRefreshRepository
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.jvm.java

private const val REFRESH = "refresh"
private const val HTTP_CACHE_BYTES = 10L * 1024 * 1024

internal val networkModule = module {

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

    single<TokenStore> {
        DefaultTokenStore(get())
    }

    // ---- Refresh client ----
    single<OkHttpClient>(named(REFRESH)) {
        baseClient(logBodies = false)
            .addInterceptor(get<HeaderInterceptor>())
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
    single<TokenRefreshRepository> {
        TokenRefreshRepositoryImpl(
            refreshApi = get(),
            errorHandler = get(),
        )
    }

    single { TokenAuthenticator(get(), get(), get()) }
    single { HeaderInterceptor(get()) }

    // ---- Main client ----
    single<OkHttpClient> {
        baseClient(logBodies = true)
            // Cache lives only here: two caches on one directory are not supported.
            .cache(Cache(File(androidContext().cacheDir, "http_cache"), HTTP_CACHE_BYTES))
            .addInterceptor(get<HeaderInterceptor>())
            .authenticator(get<TokenAuthenticator>())
            .build()
    }

    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl(BuildConfig.REMOTE_URL)
            .client(get<OkHttpClient>())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
    }

    single<ApiService> { get<Retrofit>().create(ApiService::class.java) }
    single<INetworkProvider> { RetrofitNetworkProvider(get()) }
}

private fun baseClient(logBodies: Boolean): OkHttpClient.Builder =
    OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = if (logBodies) {
                            HttpLoggingInterceptor.Level.BODY
                        } else {
                            HttpLoggingInterceptor.Level.BASIC
                        }

                        redactHeader("Authorization")
                        redactHeader("Cookie")
                        redactHeader("Set-Cookie")
                    }
                )
            } else {
                // Add certificate pinning here when configured.
                // certificatePinner(certificatePinner())  // release only; applies to BOTH clients
            }
        }