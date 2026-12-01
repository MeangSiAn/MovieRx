package com.mosstis.movierx.data.movie.mapper

import com.mosstis.movierx.core.network.model.TitleSummaryResponse
import com.mosstis.movierx.core.network.model.TitleListResponse
import com.mosstis.movierx.domain.movie.model.MovieGenre
import com.mosstis.movierx.domain.movie.model.TitleSummary
import com.mosstis.movierx.domain.movie.model.TitleList

internal fun TitleListResponse.toDomain() : TitleList {
    return TitleList(
        page = this.page,
        limit = this.limit,
        total = this.total,
        totalPage = this.total_pages,
        movies = this.movieList.map {
            it.toDomain()
        }
    )
}

/** DTO에서 비어 있을 수 있는 값은 domain이 non-null이라 기본값으로 채운다. */
internal fun TitleSummaryResponse.toDomain() : TitleSummary {
    return TitleSummary(
        id = this.id,
        mediaType = this.mediaType,
        title = this.movieTitle,
        content = this.overview.orEmpty(),
        year = this.year?.toString().orEmpty(),
        point = this.rating?.toFloat() ?: 0f,
        runningTime = this.runtime ?: 0,
        smallPoster = posterSmall ?: "",
        largePoster = this.poster.orEmpty(),
        backdrop = this.backdrop.orEmpty(),
        genres = this.genres.map { MovieGenre(id = it.id, name = it.name) },
        ottList = this.ottList.map { it.toDomain() }
    )
}
