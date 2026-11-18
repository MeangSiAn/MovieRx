package com.mosstis.movierx.di

import com.mosstis.movierx.BuildConfig
import com.mosstis.movierx.core.common.AppInfo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideAppInfo() : AppInfo = object : AppInfo {
        override val versionName: String
            get() = BuildConfig.VERSION_NAME

    }
}