package tech.techouse.kaibuild.auth.di


import org.koin.dsl.module

val authFeatureModule = module {

    includes(
        authMapperModule,
        authDataModule,
        authDomainModule,
        authPresentationModule,
    )
}