package com.mosstis.movierx.core.database.di

import android.content.Context
import androidx.room.Room
import com.mosstis.movierx.core.database.MovieRxDatabase
import com.mosstis.movierx.core.database.dao.BookmarkDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context) : MovieRxDatabase =
        Room.databaseBuilder(context, MovieRxDatabase::class.java, "movierx.db").build()

    @Provides
    fun provideBookmarkDao(database: MovieRxDatabase) : BookmarkDao = database.bookmarkDao()
}