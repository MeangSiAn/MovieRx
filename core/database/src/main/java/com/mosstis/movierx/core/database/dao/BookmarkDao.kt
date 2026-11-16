package com.mosstis.movierx.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mosstis.movierx.core.database.model.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    // 저장목록 조회
    @Query("SELECT * FROM bookmark ORDER BY saved_at DESC")
    fun observeAll() : Flow<List<BookmarkEntity>>

    // 저장 및 수정 처리
    @Upsert
    suspend fun upsert(entity : BookmarkEntity)

    // 저장한 영화 삭제
    @Query("DELETE FROM bookmark WHERE item_id = :itemId AND media_type = :mediaType")
    suspend fun delete(itemId : Int, mediaType: String)
}