package tech.techouse.kaibuild.application

import android.app.Application
import androidx.compose.foundation.ComposeFoundationFlags
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.ExperimentalComposeUiApi
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import tech.techouse.kaibuild.auth.di.authFeatureModule
import tech.techouse.kaibuild.core.di.KaibuildCoreModule
import tech.techouse.kaibuild.di.mainModule
import tech.techouse.kaibuild.features.splash.di.splashModule
import tech.techouse.kaibuild.navigation.di.navigationModule
import tech.techouse.kaibuild.onboarding.di.onBoardingModule

class BaseApp : Application() {

    @OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
    override fun onCreate() {
        super.onCreate()
        ComposeUiFlags.isMediaQueryIntegrationEnabled = true
        ComposeFoundationFlags.isInheritedTextStyleEnabled = true
        startKoin {
            androidLogger()
            androidContext(this@BaseApp)

            modules(
                mainModule,
                splashModule,
                onBoardingModule,
                authFeatureModule,
                KaibuildCoreModule,
                navigationModule,
            )
        }
    }
}