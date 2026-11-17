package com.mosstis.movierx.data.movie.mapper

import com.mosstis.movierx.core.database.model.BookmarkEntity
import com.mosstis.movierx.domain.movie.model.RequestBookMark
import com.mosstis.movierx.domain.movie.model.ResponseBookMark

internal fun RequestBookMark.toEntity() : BookmarkEntity {
    return BookmarkEntity(
        itemId = this.id,
        mediaType = this.mediaType,
        title = this.title,
        posterUrl = this.poster,
        savedAt = this.savedAt,
        overView = this.overView
    )
}

internal fun BookmarkEntity.toDomain() : ResponseBookMark {
    return ResponseBookMark(
        id = this.itemId,
        mediaType = this.mediaType,
        poster = this.posterUrl,
        title = this.title,
        overView = this.overView,
        savedAt = this.savedAt
    )
}