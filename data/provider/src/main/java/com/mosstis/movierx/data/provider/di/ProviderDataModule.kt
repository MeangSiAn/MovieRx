package com.mosstis.movierx.data.provider.di

import com.mosstis.movierx.data.provider.repository.ProviderRepositoryImpl
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ProviderDataModule {
    @Binds
    @Singleton
    abstract fun bindProviderRepository(impl: ProviderRepositoryImpl): ProviderRepository
}
