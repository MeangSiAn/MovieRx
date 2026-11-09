package com.mosstis.movierx.data.system.di

import com.mosstis.movierx.data.system.repository.SystemRepositoryImpl
import com.mosstis.movierx.domain.system.repository.SystemRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class SystemDataModule {
    @Binds
    @Singleton
    abstract fun bindSystemRepository(impl : SystemRepositoryImpl) : SystemRepository
}