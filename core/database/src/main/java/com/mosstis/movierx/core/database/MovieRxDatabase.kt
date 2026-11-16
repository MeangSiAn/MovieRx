package com.mosstis.movierx.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mosstis.movierx.core.database.dao.BookmarkDao
import com.mosstis.movierx.core.database.model.BookmarkEntity

@Database(entities = [BookmarkEntity::class], version = 1, exportSchema = true)
abstract class MovieRxDatabase : RoomDatabase(){
    abstract fun bookmarkDao() : BookmarkDao
}