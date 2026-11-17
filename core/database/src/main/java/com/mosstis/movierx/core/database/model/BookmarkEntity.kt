package com.mosstis.movierx.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
@Entity(tableName = "bookmark", primaryKeys = ["item_id","media_type"])
data class BookmarkEntity(
    @ColumnInfo(name = "item_id") val itemId: Int,
    @ColumnInfo(name = "media_type") val mediaType: String,
    val title: String,
    val overView : String,
    @ColumnInfo(name = "poster_url") val posterUrl: String,
    @ColumnInfo(name = "saved_at") val savedAt: Long,
)
