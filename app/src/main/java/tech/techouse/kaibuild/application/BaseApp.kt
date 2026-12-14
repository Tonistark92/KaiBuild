package tech.techouse.kaibuild.application


import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import tech.techouse.kaibuild.core.di.KaibuildCoreModule
import tech.techouse.kaibuild.di.mainModule
import tech.techouse.kaibuild.features.splash.di.splashModule
import tech.techouse.kaibuild.navigation.di.navigationModule

class BaseApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@BaseApp)

            modules(
                mainModule,
                splashModule,
                KaibuildCoreModule,
                navigationModule,
            )
        }
    }
}