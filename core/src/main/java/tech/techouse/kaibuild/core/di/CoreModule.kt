
package tech.techouse.kaibuild.core.di

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import tech.techouse.kaibuild.core.BuildConfig
import tech.techouse.kaibuild.core.data.datasource.local.preference.IPreferenceDataSource
import tech.techouse.kaibuild.core.data.datasource.local.preference.PreferenceDataSource
import tech.techouse.kaibuild.core.data.mapper.Mapper
import tech.techouse.kaibuild.core.data.mapper.OperationMapper
import tech.techouse.kaibuild.core.data.model.base.OperationResponseDto
import tech.techouse.kaibuild.core.data.model.base.OperationResult
import tech.techouse.kaibuild.core.data.repo.PreferenceRepositoryImpl
import tech.techouse.kaibuild.core.domain.model.error.ErrorHandler
import tech.techouse.kaibuild.core.domain.model.error.GeneralErrorHandlerImpl
import tech.techouse.kaibuild.core.domain.repo.local.IPreferenceRepository
import tech.techouse.kaibuild.core.domain.util.coroutine.DefaultDispatcherProvider
import tech.techouse.kaibuild.core.domain.util.coroutine.DispatcherProvider
import tech.techouse.kaibuild.core.presentation.base.UIRepo
import tech.techouse.kaibuild.core.utils.crypto.CryptoManager
import tech.techouse.kaibuild.core.utils.crypto.ICryptoManager

val KaibuildCoreModule = module {

    includes(
        networkModule,
        coroutineModule,
    )
    single<Context> { get<Application>() }

    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.create(
            produceFile = {
                androidContext().preferencesDataStoreFile(
                    BuildConfig.KAIBUILD_DATASTORE_NAME,
                )
            },
        )
    }
    single<IPreferenceDataSource> {
        PreferenceDataSource(
            dataStore = get(),
        )
    }

    single<IPreferenceRepository> {
        PreferenceRepositoryImpl(
            preferenceDataSource = get<IPreferenceDataSource>(),
            crypto = get<ICryptoManager>()
        )
    }

    single <ICryptoManager>{ CryptoManager() }

    // Mappers.
    single<Mapper<OperationResponseDto, OperationResult, Unit>>(
        named("operationMapper")
    ) {
        OperationMapper()
    }

    // Coroutine Dispatcher Provider.
    single<DispatcherProvider> {
        DefaultDispatcherProvider()
    }

    // Shared UI repository.
    single {
        UIRepo()
    }

    // Error Handler.
    single<ErrorHandler> {
        GeneralErrorHandlerImpl()
    }
}
