package com.mosstis.movierx.data.movie.mapper

import com.mosstis.movierx.core.network.model.MovieOttResponse
import com.mosstis.movierx.core.network.model.RandomMovieData
import com.mosstis.movierx.core.network.model.RandomMovieResponse
import com.mosstis.movierx.domain.movie.model.RecommendMovie
import com.mosstis.movierx.domain.movie.model.RecommendMovieData
import com.mosstis.movierx.domain.movie.model.RecommendOtt

internal fun RandomMovieResponse.toDomain() : RecommendMovieData {
    return RecommendMovieData(
        movies = this.movieList.map {
            it.toDomain()
        }
    )
}

/** DTO에서 비어 있을 수 있는 값은 domain이 non-null이라 기본값으로 채운다. */
internal fun RandomMovieData.toDomain() : RecommendMovie {
    return RecommendMovie(
        id = this.id,
        title = this.movieTitle,
        content = this.overview.orEmpty(),
        year = this.year?.toString().orEmpty(),
        point = this.rating?.toFloat() ?: 0f,
        runningTime = this.runtime ?: 0,
        smallPoster = posterSmall ?: "",
        ottList = this.ottList.map { it.toDomain() }
    )
}

internal fun MovieOttResponse.toDomain() : RecommendOtt {
    return RecommendOtt(
        id = this.id,
        ottName = this.nameKo,
        logoImg = this.logo
    )
}